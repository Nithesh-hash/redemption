package com.dayform.app.academic

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class ExtractedClassDraft(
    val tempId: String,
    val dayOfWeek: Int, // 1..7
    val startTime: String, // HH:mm
    val endTime: String, // HH:mm
    val courseCode: String,
    val courseTitle: String,
    val slotCode: String,
    val roomNumber: String,
    val colorKey: String = "cobalt"
)

data class TimetableOcrResult(
    val drafts: List<ExtractedClassDraft>,
    val rawText: String
)

object VitTimetableParser {

    private val dayPatterns = listOf(
        1 to Regex("\\b(MON|MONDAY)\\b", RegexOption.IGNORE_CASE),
        2 to Regex("\\b(TUE|TUES|TUESDAY)\\b", RegexOption.IGNORE_CASE),
        3 to Regex("\\b(WED|WEDNESDAY)\\b", RegexOption.IGNORE_CASE),
        4 to Regex("\\b(THU|THUR|THURSDAY)\\b", RegexOption.IGNORE_CASE),
        5 to Regex("\\b(FRI|FRIDAY)\\b", RegexOption.IGNORE_CASE),
        6 to Regex("\\b(SAT|SATURDAY)\\b", RegexOption.IGNORE_CASE),
        7 to Regex("\\b(SUN|SUNDAY)\\b", RegexOption.IGNORE_CASE)
    )

    private val timeRangeRegex = Regex(
        """(\d{1,2}[:.]\d{2})\s*(AM|PM)?\s*(?:-|to|–|—)\s*(\d{1,2}[:.]\d{2})\s*(AM|PM)?""",
        RegexOption.IGNORE_CASE
    )

    // Matches VIT course codes like ISWE206L, ISTS202P, BCSE301L, CSE2001, MAT1011
    private val courseCodeRegex = Regex("""\b([A-Z]{2,5}\d{3,4}[A-Z]?)\b""")

    // Matches VIT buildings / rooms including ground floor e.g. SJT823, SJTG08, SJTG17, SJT-401, TT-104
    private val roomRegex = Regex(
        """\b((?:SJT|TT|PRP|SMV|SH|MB|GDN|CDMM|AB1|AB2|CBMR|MGB|LH|R)[-\s]?[A-Z]?\d{2,4}[A-Z]?)\b""",
        RegexOption.IGNORE_CASE
    )

    // Matches single or combined VIT slots like A1, A1+TA1, L53+L54, L31+L32, TAA1
    private val slotRegex = Regex("""\b((?:L\d{1,2}(?:\+L\d{1,2})?)|(?:T{0,2}[A-G][12](?:\+T{0,2}[A-G][12])?))\b""")

    // Matches VTOP grid tokens like A1-ISWE206L-TH-SJT823-ALL
    private val vtopCellRegex = Regex(
        """\b([A-Z0-9+]+)-([A-Z]{2,5}\d{3,4}[A-Z]?)-(TH|SS|LO|LA|ET|EL)-([A-Z0-9]+)-ALL\b""",
        RegexOption.IGNORE_CASE
    )

    private val paletteKeys = listOf("cobalt", "burgundy", "teal", "forest", "orange", "lavender", "mustard")

    suspend fun recognizeFromUris(context: Context, uris: List<Uri>): TimetableOcrResult {
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        val combinedText = StringBuilder()

        for (uri in uris) {
            val image = InputImage.fromFilePath(context, uri)
            val text = suspendCancellableCoroutine<String> { cont ->
                recognizer.process(image)
                    .addOnSuccessListener { result -> cont.resume(result.text) }
                    .addOnFailureListener { err -> cont.resumeWithException(err) }
            }
            if (text.isNotBlank()) {
                combinedText.appendLine(text)
                combinedText.appendLine("---")
            }
        }

        val raw = combinedText.toString().trim()
        val drafts = parseRawText(raw)
        return TimetableOcrResult(drafts = drafts, rawText = raw)
    }

    /**
     * Pure deterministic parser for VIT timetable OCR text (both VTOP and VITian card layouts).
     * Never fabricates courses: only extracts entries explicitly present in the OCR text.
     */
    fun parseRawText(rawText: String): List<ExtractedClassDraft> {
        if (rawText.isBlank()) return emptyList()
        val lines = rawText.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val results = mutableListOf<ExtractedClassDraft>()
        var currentDay = 1
        var colorIdx = 0

        var i = 0
        while (i < lines.size) {
            val line = lines[i]
            if (line == "---") {
                i++
                continue
            }

            val dayHeader = detectStandaloneDay(line)
            if (dayHeader != null) {
                currentDay = dayHeader
                i++
                continue
            }

            val timeMatch = timeRangeRegex.find(line)
            if (timeMatch != null) {
                val startNorm = normalizeTime(timeMatch.groupValues[1], timeMatch.groupValues[2])
                val endNorm = normalizeTime(timeMatch.groupValues[3], timeMatch.groupValues[4])
                if (startNorm != null && endNorm != null) {
                    // Collect up to 3 following lines belonging to this card before next time/day/separator
                    val cardParts = mutableListOf(line)
                    var j = i + 1
                    while (j < lines.size && cardParts.size < 4) {
                        val nextLine = lines[j]
                        if (nextLine == "---" ||
                            timeRangeRegex.containsMatchIn(nextLine) ||
                            detectStandaloneDay(nextLine) != null ||
                            nextLine.startsWith("Last Sync", ignoreCase = true)
                        ) {
                            break
                        }
                        cardParts.add(nextLine)
                        j++
                    }

                    val contextWindow = cardParts.joinToString(" ")
                    val vtopMatch = vtopCellRegex.find(contextWindow)

                    val code = vtopMatch?.groupValues?.getOrNull(2)?.uppercase()
                        ?: courseCodeRegex.find(contextWindow)?.groupValues?.getOrNull(1)?.uppercase().orEmpty()
                    val room = vtopMatch?.groupValues?.getOrNull(4)?.uppercase()
                        ?: roomRegex.find(contextWindow)?.groupValues?.getOrNull(1)?.uppercase()?.replace(" ", "").orEmpty()
                    val slot = vtopMatch?.groupValues?.getOrNull(1)?.uppercase()
                        ?: slotRegex.find(contextWindow)?.groupValues?.getOrNull(1)?.uppercase().orEmpty()

                    val cleanedTitle = contextWindow
                        .replace(timeMatch.value, " ")
                        .let { if (vtopMatch != null) it.replace(vtopMatch.value, " ") else it }
                        .let { if (code.isNotBlank()) it.replace(code, " ", ignoreCase = true) else it }
                        .let { if (room.isNotBlank()) it.replace(room, " ", ignoreCase = true) else it }
                        .let { if (slot.isNotBlank()) it.replace(slot, " ", ignoreCase = true) else it }
                        .replace(Regex("""\b(TH|SS|LO)\b"""), " ")
                        .replace(Regex("""[()|•\-]+"""), " ")
                        .replace(Regex("""\s+"""), " ")
                        .trim()

                    if (code.isNotBlank() || cleanedTitle.isNotBlank()) {
                        val dedupKey = "${currentDay}_${startNorm}_${endNorm}_${code}_${cleanedTitle}"
                        if (results.none { "${it.dayOfWeek}_${it.startTime}_${it.endTime}_${it.courseCode}_${it.courseTitle}" == dedupKey }) {
                            results.add(
                                ExtractedClassDraft(
                                    tempId = "ocr_${results.size}_${System.nanoTime()}",
                                    dayOfWeek = currentDay,
                                    startTime = startNorm,
                                    endTime = endNorm,
                                    courseCode = code,
                                    courseTitle = cleanedTitle.ifBlank { code },
                                    slotCode = slot,
                                    roomNumber = room,
                                    colorKey = paletteKeys[colorIdx % paletteKeys.size]
                                )
                            )
                            colorIdx++
                        }
                    }
                    i = j
                    continue
                }
            }
            i++
        }
        return results
    }

    /**
     * Only treat a line as a weekday header when it names a single weekday
     * (ignores tab bars like "MON TUE WED THU FRI" where all 5 appear together).
     */
    private fun detectStandaloneDay(line: String): Int? {
        val matches = dayPatterns.filter { (_, regex) -> regex.containsMatchIn(line) }
        return if (matches.size == 1 && line.length <= 20) matches.first().first else null
    }

    internal fun normalizeTime(raw: String, amPm: String): String? {
        val parts = raw.replace('.', ':').split(":")
        val hRaw = parts.getOrNull(0)?.toIntOrNull() ?: return null
        val mRaw = parts.getOrNull(1)?.toIntOrNull() ?: return null
        if (mRaw !in 0..59) return null
        var h = hRaw
        val marker = amPm.uppercase()
        if (marker == "PM" && h < 12) h += 12
        if (marker == "AM" && h == 12) h = 0
        // Heuristic for VIT afternoon slots written in 12h without AM/PM (1:00..7:59 -> 13:00..19:59)
        if (marker.isBlank() && h in 1..7) h += 12
        if (h !in 0..23) return null
        return String.format("%02d:%02d", h, mRaw)
    }
}
