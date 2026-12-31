-keepattributes *Annotation*
-keepclassmembers class * extends androidx.room.RoomDatabase {
    public <init>();
}
-keep class com.dayform.app.data.backup.** { *; }
