package com.katezero000.minimaxtokencheck.domain

import org.json.JSONArray
import org.json.JSONObject

data class TokenUsageSummary(
    val tokensInFiveHours: Long,
    val tokensInWeek: Long
)

object UsageParser {
    fun parse(rawJson: String, nowMillis: Long): TokenUsageSummary {
        val root = JSONObject(rawJson)
        val directFiveHour = readLong(root, "tokensInFiveHours")
            ?: readLong(root, "tokens_5h")
            ?: readLong(root, "fiveHourTokens")
        val directWeek = readLong(root, "tokensInWeek")
            ?: readLong(root, "tokens_week")
            ?: readLong(root, "weekTokens")

        if (directFiveHour != null || directWeek != null) {
            return TokenUsageSummary(directFiveHour ?: 0L, directWeek ?: 0L)
        }

        val records = findRecords(root)
        val fiveHourStart = nowMillis - FIVE_HOURS_MILLIS
        val weekStart = nowMillis - WEEK_MILLIS

        var fiveHourSum = 0L
        var weekSum = 0L

        for (i in 0 until records.length()) {
            val item = records.optJSONObject(i) ?: continue
            val timestamp = readTimestampMillis(item) ?: continue
            val tokens = readLong(item, "tokens")
                ?: readLong(item, "token")
                ?: readLong(item, "usage")
                ?: readLong(item, "used_tokens")
                ?: 0L

            if (timestamp >= weekStart) {
                weekSum += tokens
            }
            if (timestamp >= fiveHourStart) {
                fiveHourSum += tokens
            }
        }

        return TokenUsageSummary(fiveHourSum, weekSum)
    }

    private fun findRecords(root: JSONObject): JSONArray {
        return when {
            root.has("records") -> root.optJSONArray("records") ?: JSONArray()
            root.has("usages") -> root.optJSONArray("usages") ?: JSONArray()
            root.has("data") && root.opt("data") is JSONArray -> root.optJSONArray("data") ?: JSONArray()
            root.has("data") && root.opt("data") is JSONObject -> {
                val data = root.optJSONObject("data") ?: JSONObject()
                data.optJSONArray("records") ?: data.optJSONArray("usages") ?: JSONArray()
            }
            else -> JSONArray()
        }
    }

    private fun readTimestampMillis(item: JSONObject): Long? {
        val raw = readLong(item, "timestamp")
            ?: readLong(item, "time")
            ?: readLong(item, "ts")
            ?: readLong(item, "created_at")
            ?: return null
        return if (raw < 10_000_000_000L) raw * 1000 else raw
    }

    private fun readLong(jsonObject: JSONObject, key: String): Long? {
        if (!jsonObject.has(key) || jsonObject.isNull(key)) return null
        return when (val value = jsonObject.get(key)) {
            is Number -> value.toLong()
            is String -> value.toLongOrNull()
            else -> null
        }
    }

    private const val FIVE_HOURS_MILLIS = 5 * 60 * 60 * 1000L
    private const val WEEK_MILLIS = 7 * 24 * 60 * 60 * 1000L
}
