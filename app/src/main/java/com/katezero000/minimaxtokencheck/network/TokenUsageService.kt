package com.katezero000.minimaxtokencheck.network

import com.katezero000.minimaxtokencheck.domain.TokenUsageSummary
import com.katezero000.minimaxtokencheck.domain.UsageParser
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

class TokenUsageService(
    private val endpoint: String = "https://api.minimax.chat/v1/token/usage"
) {
    fun fetchUsage(apiKey: String, nowMillis: Long = System.currentTimeMillis()): TokenUsageSummary {
        val connection = URL(endpoint).openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.setRequestProperty(AUTH_HEADER, bearerToken(apiKey))
        connection.setRequestProperty("Accept", "application/json")
        connection.connectTimeout = 10_000
        connection.readTimeout = 10_000

        return try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val payload = stream?.bufferedReader()?.use { it.readText() }.orEmpty()

            if (code !in 200..299) {
                throw IOException("API request failed with status $code: $payload")
            }
            UsageParser.parse(payload, nowMillis)
        } finally {
            connection.disconnect()
        }
    }

    private fun bearerToken(apiKey: String): String = AUTH_SCHEME + " " + apiKey

    private companion object {
        const val AUTH_HEADER = "Authorization"
        const val AUTH_SCHEME = "Bearer"
    }
}
