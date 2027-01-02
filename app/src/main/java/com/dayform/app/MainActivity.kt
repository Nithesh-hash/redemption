package com.dayform.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.dayform.app.ui.DayFormViewModel
import com.dayform.app.ui.navigation.DayFormRoutes
import com.dayform.app.ui.screens.AnalyticsScreen
import com.dayform.app.ui.screens.AppLockGateScreen
import com.dayform.app.ui.screens.AppUpdateScreen
import com.dayform.app.ui.screens.ArchivedActivitiesScreen
import com.dayform.app.ui.screens.BackupRestoreScreen
import com.dayform.app.ui.screens.CalendarScreen
import com.dayform.app.ui.screens.CategoriesScreen
import com.dayform.app.ui.screens.HabitDetailScreen
import com.dayform.app.ui.screens.HabitEditScreen
import com.dayform.app.ui.screens.HabitsListScreen
import com.dayform.app.ui.screens.JournalScreen
import com.dayform.app.ui.screens.Journey2027Screen
import com.dayform.app.ui.screens.OnboardingScreen
import com.dayform.app.ui.screens.SettingsScreen
import com.dayform.app.ui.screens.SplashScreen
import com.dayform.app.ui.screens.TaskEditScreen
import com.dayform.app.ui.screens.TasksScreen
import com.dayform.app.ui.screens.TimetableImportScreen
import com.dayform.app.ui.screens.TodayScreen
import com.dayform.app.ui.screens.VitAcademicPlannerScreen
import com.dayform.app.ui.screens.YearInReviewScreen
import com.dayform.app.ui.theme.DayFormColors
import com.dayform.app.ui.theme.DayFormTheme
import com.dayform.app.ui.theme.PlayfairDisplayFamily
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val requestNotifPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestNotifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
            val vm: DayFormViewModel = viewModel()
            val prefs by vm.preferences.collectAsStateWithLifecycle()
            val appUnlocked by vm.appUnlocked.collectAsStateWithLifecycle()
            val initialOnboardingDone by vm.initialOnboardingCompleted.collectAsStateWithLifecycle()

            DayFormTheme(
                accentKey = prefs.accentKey,
                fontScale = prefs.fontScale
            ) {
                when {
                    initialOnboardingDone == null -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(DayFormColors.WarmIvory)
                        )
                    }
                    prefs.appLockEnabled && !appUnlocked -> {
                        AppLockGateScreen(onVerifyPin = vm::unlockWithPin)
                    }
                    else -> {
                        DayFormAppShell(
                            vm = vm,
                            skipSplashToToday = initialOnboardingDone == true
                        )
                    }
                }
            }
        }
    }
}

private data class BottomTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedColor: Color,
    val selectedSurface: Color
)

private data class DrawerEntry(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val tint: Color
)

@Composable
private fun DayFormAppShell(
    vm: DayFormViewModel,
    skipSplashToToday: Boolean
) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route

    val bottomTabs = listOf(
        BottomTab(DayFormRoutes.TODAY, "Today", Icons.Rounded.Home, DayFormColors.DeepBurgundy, DayFormColors.LightRose),
        BottomTab(DayFormRoutes.HABITS, "Habits", Icons.Rounded.AutoAwesome, DayFormColors.ForestGreen, DayFormColors.PaleMint),
        BottomTab(DayFormRoutes.TASKS, "Tasks", Icons.Rounded.TaskAlt, DayFormColors.BurntOrange, DayFormColors.SoftPeach),
        BottomTab(DayFormRoutes.CATEGORIES, "Categories", Icons.Rounded.Dashboard, DayFormColors.Lavender, DayFormColors.PaleLavender)
    )

    val drawerEntries = listOf(
        DrawerEntry(DayFormRoutes.CALENDAR, "Calendar", Icons.Rounded.CalendarMonth, DayFormColors.CobaltBlue),
        DrawerEntry(DayFormRoutes.ANALYTICS, "Analytics", Icons.Rounded.Analytics, DayFormColors.DeepBurgundy),
        DrawerEntry(DayFormRoutes.JOURNAL, "Notes / Journal", Icons.Rounded.Book, DayFormColors.DustyRose),
        DrawerEntry(DayFormRoutes.ACADEMIC, "Academic Planner", Icons.Rounded.School, DayFormColors.CobaltBlue),
        DrawerEntry(DayFormRoutes.JOURNEY_2027, "2027 Journey", Icons.Rounded.Stars, DayFormColors.MustardYellow),
        DrawerEntry(DayFormRoutes.ARCHIVED, "Archived Activities", Icons.Rounded.Archive, DayFormColors.TextSecondary),
        DrawerEntry(DayFormRoutes.SETTINGS, "Settings", Icons.Rounded.Settings, DayFormColors.ForestGreen),
        DrawerEntry(DayFormRoutes.BACKUP, "Backup & Restore", Icons.Rounded.Backup, DayFormColors.BurntOrange),
        DrawerEntry(DayFormRoutes.APP_UPDATE, "Update App", Icons.Rounded.SystemUpdate, DayFormColors.DeepBurgundy)
    )

    val hideChromeRoutes = setOf(DayFormRoutes.SPLASH, DayFormRoutes.ONBOARDING)
    val showBottomBar = currentRoute in bottomTabs.map { it.route }
    val drawerGesturesEnabled = currentRoute !in hideChromeRoutes

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(DayFormRoutes.TODAY) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerGesturesEnabled,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = DayFormColors.WarmIvory,
                modifier = Modifier.width(296.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = DayFormColors.LightRose,
                        border = BorderStroke(1.2.dp, DayFormColors.DeepBurgundy.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "REDEMPTION",
                                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = PlayfairDisplayFamily),
                                color = DayFormColors.DeepBurgundy
                            )
                            Text(
                                text = "Shape your days. Define your life.",
                                style = MaterialTheme.typography.bodySmall,
                                color = DayFormColors.TextSecondary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    drawerEntries.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationDrawerItem(
                            selected = selected,
                            onClick = {
                                scope.launch { drawerState.close() }
                                navigateTopLevel(item.route)
                            },
                            icon = { Icon(item.icon, contentDescription = null, tint = item.tint) },
                            label = { Text(item.label, style = MaterialTheme.typography.titleSmall) },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = DayFormColors.pastelForAccent(item.tint),
                                unselectedContainerColor = Color.Transparent
                            ),
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        onClick = {
                            scope.launch { drawerState.close() }
                            navigateTopLevel(DayFormRoutes.SETTINGS)
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = DayFormColors.PaperCream,
                        border = BorderStroke(1.dp, DayFormColors.Hairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.dev_nithesh),
                                contentDescription = "Nithesh Kumar T",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(38.dp)
                                    .border(1.5.dp, DayFormColors.DeepBurgundy, CircleShape)
                                    .clip(CircleShape)
                            )
                            Column {
                                Text("Nithesh Kumar T", style = MaterialTheme.typography.titleSmall)
                                Text("Personal Edition", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                            }
                        }
                    }
                }
            }
        }
    ) {
        Scaffold(
            containerColor = DayFormColors.WarmIvory,
            bottomBar = {
                if (showBottomBar) {
                    Surface(
                        color = DayFormColors.PaperCream,
                        border = BorderStroke(1.dp, DayFormColors.Hairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            bottomTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                Surface(
                                    onClick = { navigateTopLevel(tab.route) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) tab.selectedSurface else Color.Transparent,
                                    border = if (selected) BorderStroke(1.dp, tab.selectedColor.copy(alpha = 0.4f)) else null
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            imageVector = tab.icon,
                                            contentDescription = tab.label,
                                            tint = if (selected) tab.selectedColor else DayFormColors.TextSecondary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) tab.selectedColor else DayFormColors.TextSecondary
                                        )
                                        if (selected) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Box(
                                                modifier = Modifier
                                                    .width(18.dp)
                                                    .height(3.dp)
                                                    .clip(RoundedCornerShape(2.dp))
                                                    .background(tab.selectedColor)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .imePadding()
                    .then(if (!showBottomBar && currentRoute !in hideChromeRoutes) Modifier.statusBarsPadding() else Modifier)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = if (skipSplashToToday) DayFormRoutes.TODAY else DayFormRoutes.SPLASH,
                    enterTransition = { fadeIn(animationSpec = tween(150)) },
                    exitTransition = { fadeOut(animationSpec = tween(120)) },
                    popEnterTransition = { fadeIn(animationSpec = tween(150)) },
                    popExitTransition = { fadeOut(animationSpec = tween(120)) }
                ) {
                    composable(DayFormRoutes.SPLASH) {
                        val prefs by vm.preferences.collectAsStateWithLifecycle()
                        SplashScreen(
                            onGetStarted = {
                                val next = if (prefs.onboardingCompleted) DayFormRoutes.TODAY else DayFormRoutes.ONBOARDING
                                navController.navigate(next) {
                                    popUpTo(DayFormRoutes.SPLASH) { inclusive = true }
                                }
                            }
                        )
                    }
                    composable(DayFormRoutes.ONBOARDING) {
                        OnboardingScreen(
                            onFinish = {
                                vm.completeOnboarding()
                                navController.navigate(DayFormRoutes.TODAY) {
                                    popUpTo(DayFormRoutes.ONBOARDING) { inclusive = true }
                                }
                            }
                        )
                    }
                    composable(DayFormRoutes.TODAY) {
                        val selectedDate by vm.selectedDate.collectAsStateWithLifecycle()
                        val today by vm.today.collectAsStateWithLifecycle()
                        val prefs by vm.preferences.collectAsStateWithLifecycle()
                        val categories by vm.categories.collectAsStateWithLifecycle()
                        val habits by vm.habits.collectAsStateWithLifecycle()
                        val habitLogs by vm.habitLogs.collectAsStateWithLifecycle()
                        val tasks by vm.tasks.collectAsStateWithLifecycle()
                        val taskLogs by vm.taskLogs.collectAsStateWithLifecycle()
                        val journalEntries by vm.journalEntries.collectAsStateWithLifecycle()
                        val semesters by vm.semesters.collectAsStateWithLifecycle()
                        val timetableVersions by vm.timetableVersions.collectAsStateWithLifecycle()
                        val classSlots by vm.classSlots.collectAsStateWithLifecycle()
                        val academicExceptions by vm.academicExceptions.collectAsStateWithLifecycle()
                        val importantDates by vm.importantDates.collectAsStateWithLifecycle()

                        TodayScreen(
                            selectedDate = selectedDate,
                            today = today,
                            prefs = prefs,
                            categories = categories,
                            habits = habits,
                            habitLogs = habitLogs,
                            tasks = tasks,
                            taskLogs = taskLogs,
                            routines = emptyList(),
                            routineSteps = emptyList(),
                            routineLogs = emptyList(),
                            journalEntries = journalEntries,
                            semesters = semesters,
                            timetableVersions = timetableVersions,
                            classSlots = classSlots,
                            academicExceptions = academicExceptions,
                            importantDates = importantDates,
                            onSelectDate = vm::selectDate,
                            onOpenDrawer = { scope.launch { drawerState.open() } },
                            onOpenCalendar = { navigateTopLevel(DayFormRoutes.CALENDAR) },
                            onOpenJourney = { navController.navigate(DayFormRoutes.JOURNEY_2027) },
                            onOpenAcademic = { navigateTopLevel(DayFormRoutes.ACADEMIC) },
                            onOpenHabitDetail = { id -> navController.navigate(DayFormRoutes.habitDetail(id)) },
                            onToggleHabit = vm::toggleHabitCompletion,
                            onIncrementHabit = vm::incrementHabitValue,
                            onToggleTask = vm::toggleTaskCompleted,
                            onOpenTaskEdit = { id -> navController.navigate(DayFormRoutes.taskEdit(id)) },
                            onOpenAddHabit = { navController.navigate(DayFormRoutes.habitEdit(null)) },
                            onOpenAddTask = { rec -> navController.navigate(DayFormRoutes.taskEdit(null, rec)) }
                        )
                    }
                    composable(DayFormRoutes.HABITS) {
                        val today by vm.today.collectAsStateWithLifecycle()
                        val prefs by vm.preferences.collectAsStateWithLifecycle()
                        val habits by vm.habits.collectAsStateWithLifecycle()
                        val habitLogs by vm.habitLogs.collectAsStateWithLifecycle()
                        val categories by vm.categories.collectAsStateWithLifecycle()
                        HabitsListScreen(
                            today = today,
                            prefs = prefs,
                            habits = habits,
                            habitLogs = habitLogs,
                            categories = categories,
                            onOpenDrawer = { scope.launch { drawerState.open() } },
                            onAddHabit = { navController.navigate(DayFormRoutes.habitEdit(null)) },
                            onOpenHabitDetail = { id -> navController.navigate(DayFormRoutes.habitDetail(id)) },
                            onToggleHabit = vm::toggleHabitCompletion,
                            onIncrementHabit = vm::incrementHabitValue
                        )
                    }
                    composable(
                        route = DayFormRoutes.HABIT_EDIT,
                        arguments = listOf(navArgument("habitId") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        })
                    ) { backStack ->
                        val habitId = backStack.arguments?.getString("habitId")?.toLongOrNull()
                        val habits by vm.habits.collectAsStateWithLifecycle()
                        val prefs by vm.preferences.collectAsStateWithLifecycle()
                        val today by vm.today.collectAsStateWithLifecycle()
                        val categories by vm.categories.collectAsStateWithLifecycle()
                        val existing = habits.firstOrNull { it.id == habitId }
                        HabitEditScreen(
                            existingHabit = existing,
                            today = today,
                            categories = categories,
                            use24Hour = prefs.use24HourFormat,
                            onBack = { navController.popBackStack() },
                            onSave = vm::saveHabit
                        )
                    }
                    composable(
                        route = DayFormRoutes.HABIT_DETAIL,
                        arguments = listOf(navArgument("habitId") { type = NavType.LongType })
                    ) { backStack ->
                        val habitId = backStack.arguments?.getLong("habitId") ?: 0L
                        val habits by vm.habits.collectAsStateWithLifecycle()
                        val habitLogs by vm.habitLogs.collectAsStateWithLifecycle()
                        val today by vm.today.collectAsStateWithLifecycle()
                        val habit = habits.firstOrNull { it.id == habitId }
                        HabitDetailScreen(
                            habit = habit,
                            logs = habitLogs,
                            today = today,
                            onBack = { navController.popBackStack() },
                            onEdit = { id -> navController.navigate(DayFormRoutes.habitEdit(id)) },
                            onArchive = { h -> vm.archiveHabit(h, true) },
                            onDelete = vm::deleteHabit,
                            onToggleDate = vm::toggleHabitCompletion
                        )
                    }
                    composable(DayFormRoutes.TASKS) {
                        val today by vm.today.collectAsStateWithLifecycle()
                        val prefs by vm.preferences.collectAsStateWithLifecycle()
                        val tasks by vm.tasks.collectAsStateWithLifecycle()
                        val taskLogs by vm.taskLogs.collectAsStateWithLifecycle()
                        val subtasks by vm.subtasks.collectAsStateWithLifecycle()
                        val categories by vm.categories.collectAsStateWithLifecycle()
                        val customLists by vm.customLists.collectAsStateWithLifecycle()
                        TasksScreen(
                            today = today,
                            prefs = prefs,
                            tasks = tasks,
                            taskLogs = taskLogs,
                            subtasks = subtasks,
                            categories = categories,
                            customLists = customLists,
                            onOpenDrawer = { scope.launch { drawerState.open() } },
                            onAddTask = { rec -> navController.navigate(DayFormRoutes.taskEdit(null, rec)) },
                            onEditTask = { id -> navController.navigate(DayFormRoutes.taskEdit(id)) },
                            onToggleTask = vm::toggleTaskCompleted,
                            onToggleSubtask = vm::toggleSubtask,
                            onUpdateTask = vm::updateTask,
                            onDeleteTask = vm::deleteTask
                        )
                    }
                    composable(
                        route = DayFormRoutes.TASK_EDIT,
                        arguments = listOf(
                            navArgument("taskId") {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = null
                            },
                            navArgument("isRecurring") {
                                type = NavType.BoolType
                                defaultValue = false
                            }
                        )
                    ) { backStack ->
                        val taskId = backStack.arguments?.getString("taskId")?.toLongOrNull()
                        val initialRec = backStack.arguments?.getBoolean("isRecurring") ?: false
                        val tasks by vm.tasks.collectAsStateWithLifecycle()
                        val prefs by vm.preferences.collectAsStateWithLifecycle()
                        val subtasks by vm.subtasks.collectAsStateWithLifecycle()
                        val today by vm.today.collectAsStateWithLifecycle()
                        val categories by vm.categories.collectAsStateWithLifecycle()
                        val customLists by vm.customLists.collectAsStateWithLifecycle()
                        val existing = tasks.firstOrNull { it.id == taskId }
                        val existingSubs = subtasks.filter { it.taskId == taskId }
                        TaskEditScreen(
                            existingTask = existing,
                            existingSubtasks = existingSubs,
                            initialRecurring = initialRec,
                            today = today,
                            categories = categories,
                            customLists = customLists,
                            use24Hour = prefs.use24HourFormat,
                            onBack = { navController.popBackStack() },
                            onSave = vm::saveTaskWithSubtasks,
                            onDelete = vm::deleteTask
                        )
                    }
                    composable(DayFormRoutes.CATEGORIES) {
                        val categories by vm.categories.collectAsStateWithLifecycle()
                        val customLists by vm.customLists.collectAsStateWithLifecycle()
                        val habits by vm.habits.collectAsStateWithLifecycle()
                        val tasks by vm.tasks.collectAsStateWithLifecycle()
                        CategoriesScreen(
                            categories = categories,
                            customLists = customLists,
                            habits = habits,
                            tasks = tasks,
                            onOpenDrawer = { scope.launch { drawerState.open() } },
                            onSaveCategory = vm::saveCategory,
                            onDeleteCategory = vm::deleteCategory,
                            onSaveCustomList = vm::saveCustomList,
                            onDeleteCustomList = vm::deleteCustomList
                        )
                    }
                    composable(DayFormRoutes.CALENDAR) {
                        val selectedDate by vm.selectedDate.collectAsStateWithLifecycle()
                        val today by vm.today.collectAsStateWithLifecycle()
                        val prefs by vm.preferences.collectAsStateWithLifecycle()
                        val habits by vm.habits.collectAsStateWithLifecycle()
                        val habitLogs by vm.habitLogs.collectAsStateWithLifecycle()
                        val tasks by vm.tasks.collectAsStateWithLifecycle()
                        val taskLogs by vm.taskLogs.collectAsStateWithLifecycle()
                        val semesters by vm.semesters.collectAsStateWithLifecycle()
                        val timetableVersions by vm.timetableVersions.collectAsStateWithLifecycle()
                        val classSlots by vm.classSlots.collectAsStateWithLifecycle()
                        val academicExceptions by vm.academicExceptions.collectAsStateWithLifecycle()
                        val importantDates by vm.importantDates.collectAsStateWithLifecycle()
                        CalendarScreen(
                            selectedDate = selectedDate,
                            today = today,
                            prefs = prefs,
                            habits = habits,
                            habitLogs = habitLogs,
                            tasks = tasks,
                            taskLogs = taskLogs,
                            semesters = semesters,
                            timetableVersions = timetableVersions,
                            classSlots = classSlots,
                            academicExceptions = academicExceptions,
                            importantDates = importantDates,
                            onOpenDrawer = { scope.launch { drawerState.open() } },
                            onSelectDate = vm::selectDate,
                            onJumpToTodayScreen = { navigateTopLevel(DayFormRoutes.TODAY) }
                        )
                    }
                    composable(DayFormRoutes.ANALYTICS) {
                        val today by vm.today.collectAsStateWithLifecycle()
                        val habits by vm.habits.collectAsStateWithLifecycle()
                        val habitLogs by vm.habitLogs.collectAsStateWithLifecycle()
                        val tasks by vm.tasks.collectAsStateWithLifecycle()
                        val taskLogs by vm.taskLogs.collectAsStateWithLifecycle()
                        val timerSessions by vm.timerSessions.collectAsStateWithLifecycle()
                        val categories by vm.categories.collectAsStateWithLifecycle()
                        AnalyticsScreen(
                            today = today,
                            habits = habits,
                            habitLogs = habitLogs,
                            tasks = tasks,
                            taskLogs = taskLogs,
                            routines = emptyList(),
                            routineLogs = emptyList(),
                            timerSessions = timerSessions,
                            categories = categories,
                            onOpenDrawer = { scope.launch { drawerState.open() } }
                        )
                    }
                    composable(DayFormRoutes.JOURNAL) {
                        val today by vm.today.collectAsStateWithLifecycle()
                        val journalEntries by vm.journalEntries.collectAsStateWithLifecycle()
                        JournalScreen(
                            today = today,
                            entries = journalEntries,
                            onOpenDrawer = { scope.launch { drawerState.open() } },
                            onSaveEntry = vm::saveJournalEntry,
                            onDeleteEntry = vm::deleteJournalEntry
                        )
                    }
                    composable(DayFormRoutes.ACADEMIC) {
                        val today by vm.today.collectAsStateWithLifecycle()
                        val prefs by vm.preferences.collectAsStateWithLifecycle()
                        val semesters by vm.semesters.collectAsStateWithLifecycle()
                        val timetableVersions by vm.timetableVersions.collectAsStateWithLifecycle()
                        val classSlots by vm.classSlots.collectAsStateWithLifecycle()
                        val attendanceRecords by vm.attendanceRecords.collectAsStateWithLifecycle()
                        val studyPlanNotes by vm.studyPlanNotes.collectAsStateWithLifecycle()
                        val importantDates by vm.importantDates.collectAsStateWithLifecycle()
                        val courses by vm.courses.collectAsStateWithLifecycle()
                        val syllabusModules by vm.syllabusModules.collectAsStateWithLifecycle()
                        val internalItems by vm.internalItems.collectAsStateWithLifecycle()
                        VitAcademicPlannerScreen(
                            today = today,
                            prefs = prefs,
                            semesters = semesters,
                            versions = timetableVersions,
                            classSlots = classSlots,
                            attendanceRecords = attendanceRecords,
                            studyNotes = studyPlanNotes,
                            importantDates = importantDates,
                            courses = courses,
                            syllabusModules = syllabusModules,
                            internalItems = internalItems,
                            onOpenDrawer = { scope.launch { drawerState.open() } },
                            onSaveClassSlot = vm::saveClassSlot,
                            onRecordAttendance = vm::recordAttendance,
                            onSaveStudyNote = vm::saveStudyPlanNote,
                            onToggleImportantDate = vm::toggleImportantDate,
                            onSaveImportantDate = vm::saveImportantDate,
                            onToggleSyllabusModule = vm::toggleSyllabusModule,
                            onToggleInternalItem = vm::toggleInternalItem,
                            onUpdateInternalScore = vm::updateInternalScore
                        )
                    }
                    composable(DayFormRoutes.TIMETABLE_IMPORT) {
                        val semesters by vm.semesters.collectAsStateWithLifecycle()
                        val timetableVersions by vm.timetableVersions.collectAsStateWithLifecycle()
                        val importState by vm.importState.collectAsStateWithLifecycle()
                        TimetableImportScreen(
                            semesters = semesters,
                            versions = timetableVersions,
                            importState = importState,
                            onBack = {
                                vm.clearImportState()
                                navController.popBackStack()
                            },
                            onPickImages = vm::processTimetableImages,
                            onUpdateDraft = vm::updateImportDraft,
                            onAddManualDraft = vm::addEmptyImportDraft,
                            onRemoveDraft = vm::removeImportDraft,
                            onSaveApproved = { semId, verId ->
                                vm.commitImportedDrafts(semId, verId) {
                                    navController.popBackStack()
                                }
                            }
                        )
                    }
                    composable(DayFormRoutes.ARCHIVED) {
                        val habits by vm.habits.collectAsStateWithLifecycle()
                        val tasks by vm.tasks.collectAsStateWithLifecycle()
                        ArchivedActivitiesScreen(
                            habits = habits,
                            tasks = tasks,
                            onOpenDrawer = { scope.launch { drawerState.open() } },
                            onRestoreHabit = { vm.archiveHabit(it, false) },
                            onDeleteHabit = vm::deleteHabit,
                            onRestoreTask = { vm.updateTask(it.copy(status = "PENDING")) },
                            onDeleteTask = vm::deleteTask
                        )
                    }
                    composable(DayFormRoutes.SETTINGS) {
                        val prefs by vm.preferences.collectAsStateWithLifecycle()
                        SettingsScreen(
                            prefs = prefs,
                            onOpenDrawer = { scope.launch { drawerState.open() } },
                            onOpenBackup = { navController.navigate(DayFormRoutes.BACKUP) },
                            onOpenAppUpdate = { navController.navigate(DayFormRoutes.APP_UPDATE) },
                            onSetAccentKey = vm::setAccentKey,
                            onSetFontSize = vm::setFontSize,
                            onSetNotifications = vm::setNotificationsEnabled,
                            onSetQuietHours = vm::setQuietHours,
                            onSetWeekStart = vm::setWeekStartDay,
                            onSet24Hour = vm::setUse24HourFormat,
                            onSetDayStartHour = vm::setCustomDayStartHour,
                            onSetAppLock = vm::setAppLock
                        )
                    }
                    composable(DayFormRoutes.BACKUP) {
                        BackupRestoreScreen(
                            onBack = { navController.popBackStack() },
                            onExportJson = vm::exportBackupJson,
                            onExportCsv = vm::exportCsv,
                            onParseBackup = vm::parseBackupPreview,
                            onRestoreBackup = vm::restoreBackup
                        )
                    }
                    composable(DayFormRoutes.APP_UPDATE) {
                        val prefs by vm.preferences.collectAsStateWithLifecycle()
                        AppUpdateScreen(
                            savedUpdateUrl = prefs.updateUrl,
                            onSaveUpdateUrl = vm::setUpdateUrl,
                            onExportBackupJson = vm::exportBackupJson,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(DayFormRoutes.JOURNEY_2027) {
                        val today by vm.today.collectAsStateWithLifecycle()
                        val habits by vm.habits.collectAsStateWithLifecycle()
                        val habitLogs by vm.habitLogs.collectAsStateWithLifecycle()
                        val tasks by vm.tasks.collectAsStateWithLifecycle()
                        val taskLogs by vm.taskLogs.collectAsStateWithLifecycle()
                        val categories by vm.categories.collectAsStateWithLifecycle()
                        val journeyPrepNotes by vm.journeyPrepNotes.collectAsStateWithLifecycle()
                        Journey2027Screen(
                            today = today,
                            habits = habits,
                            habitLogs = habitLogs,
                            tasks = tasks,
                            taskLogs = taskLogs,
                            routineLogs = emptyList(),
                            timerSessions = emptyList(),
                            categories = categories,
                            prepNotes = journeyPrepNotes,
                            onBack = { navController.popBackStack() },
                            onOpenYearInReview = { navController.navigate(DayFormRoutes.YEAR_IN_REVIEW) },
                            onSavePrepNote = vm::saveJourneyPrepNote,
                            onDeletePrepNote = vm::deleteJourneyPrepNote
                        )
                    }
                    composable(DayFormRoutes.YEAR_IN_REVIEW) {
                        val today by vm.today.collectAsStateWithLifecycle()
                        val habits by vm.habits.collectAsStateWithLifecycle()
                        val habitLogs by vm.habitLogs.collectAsStateWithLifecycle()
                        val tasks by vm.tasks.collectAsStateWithLifecycle()
                        val taskLogs by vm.taskLogs.collectAsStateWithLifecycle()
                        val categories by vm.categories.collectAsStateWithLifecycle()
                        YearInReviewScreen(
                            today = today,
                            habits = habits,
                            habitLogs = habitLogs,
                            tasks = tasks,
                            taskLogs = taskLogs,
                            routineLogs = emptyList(),
                            timerSessions = emptyList(),
                            categories = categories,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
