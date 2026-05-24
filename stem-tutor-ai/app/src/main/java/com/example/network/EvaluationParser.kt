package com.example.network

import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

data class ParsedEvaluation(
    val problemBreakdown: String,
    val workflowAnalysis: String,
    val masteredSkills: List<String>,
    val skillGaps: List<String>,
    val recommendation: String
)

object EvaluationParser {
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val listType = Types.newParameterizedType(List::class.java, String::class.java)
    private val jsonAdapter = moshi.adapter<List<String>>(listType)

    private val parsedEvaluationAdapter = moshi.adapter(ParsedEvaluation::class.java)

    fun listToJson(list: List<String>): String {
        return jsonAdapter.toJson(list)
    }

    fun jsonToList(json: String): List<String> {
        return try {
            jsonAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun parseJsonResponse(jsonStr: String): ParsedEvaluation? {
        return try {
            parsedEvaluationAdapter.fromJson(jsonStr)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun parseMarkdown(text: String): ParsedEvaluation {
        val trimmed = text.trim()
        if (trimmed.startsWith("{") && trimmed.endsWith("}")) {
            val parsedJson = parseJsonResponse(trimmed)
            if (parsedJson != null) {
                return parsedJson
            }
        }

        // Splitting using section headers
        val problemBreakdownMarker = listOf("## 1. Problem Breakdown", "1. Problem Breakdown", "## 1.")
        val workflowMarker = listOf("## 2. Student Workflow Analysis", "2. Student Workflow Analysis", "## 2.")
        val skillsDemonstratedMarker = listOf("## 3. Skills Demonstrated (Mastered)", "3. Skills Demonstrated", "## 3.")
        val skillGapsMarker = listOf("## 4. Skill Gaps (Areas for Improvement)", "4. Skill Gaps", "## 4.")
        val nextStepMarker = listOf("## 5. Next Step Recommendation", "5. Next Step", "## 5.")

        val sections = mutableMapOf<Int, String>()
        
        // Find indices
        val indices = listOf(
            problemBreakdownMarker,
            workflowMarker,
            skillsDemonstratedMarker,
            skillGapsMarker,
            nextStepMarker
        ).map { markers ->
            var foundIdx = -1
            for (marker in markers) {
                foundIdx = text.indexOf(marker, ignoreCase = true)
                if (foundIdx != -1) {
                    foundIdx += marker.length
                    break
                }
            }
            foundIdx
        }

        // Extract sections
        val s1 = extractSection(text, indices[0], indices[1])
        val s2 = extractSection(text, indices[1], indices[2])
        val s3Raw = extractSection(text, indices[2], indices[3])
        val s4Raw = extractSection(text, indices[3], indices[4])
        val s5 = extractSection(text, indices[4], -1)

        val masteredList = parseBullets(s3Raw)
        val gapList = parseBullets(s4Raw)

        return ParsedEvaluation(
            problemBreakdown = s1.trim().replace(Regex("^[\n\r:#\\s]+"), ""),
            workflowAnalysis = s2.trim().replace(Regex("^[\n\r:#\\s]+"), ""),
            masteredSkills = masteredList,
            skillGaps = gapList,
            recommendation = s5.trim().replace(Regex("^[\n\r:#\\s]+"), "")
        )
    }

    private fun extractSection(fullText: String, startIdx: Int, endIdx: Int): String {
        if (startIdx == -1) return "Information not provided in this assessment."
        val end = if (endIdx == -1 || endIdx <= startIdx) {
            fullText.length
        } else {
            // Adjust end to avoid matching the next marker title
            val segment = fullText.substring(startIdx, endIdx)
            // find where the next heading header begins
            val lastHash = segment.lastIndexOf("##")
            if (lastHash != -1 && lastHash > 0) {
                startIdx + lastHash
            } else {
                endIdx
            }
        }
        return if (end > startIdx && end <= fullText.length) {
            fullText.substring(startIdx, end)
        } else {
            "Information not provided in this assessment."
        }
    }

    private fun parseBullets(rawText: String): List<String> {
        val lines = rawText.split("\n")
        val bullets = mutableListOf<String>()
        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.startsWith("-") || trimmed.startsWith("*") || trimmed.startsWith("•") || (trimmed.isNotEmpty() && trimmed[0].isDigit() && trimmed.contains(". "))) {
                val bulletText = trimmed.replace(Regex("^([\\-*•\\d]+\\.\\s*|\\-\\s*|\\*\\s*)"), "").trim()
                if (bulletText.isNotEmpty()) {
                    bullets.add(bulletText)
                }
            } else if (trimmed.isNotEmpty() && !trimmed.startsWith("##") && trimmed.length > 3) {
                // Treat solid line of text as bullet fallback if there's no lists
                bullets.add(trimmed)
            }
        }
        return bullets
    }
}
