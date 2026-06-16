package com.katezero000.minimaxtokencheck.data

import com.katezero000.minimaxtokencheck.network.TokenUsageService

class UsageRepository(
    private val dao: UsageSnapshotDao,
    private val service: TokenUsageService = TokenUsageService()
) {
    suspend fun refresh(apiKey: String, nowMillis: Long = System.currentTimeMillis()): UsageSnapshot {
        val summary = service.fetchUsage(apiKey, nowMillis)
        val snapshot = UsageSnapshot(
            createdAtMillis = nowMillis,
            tokensInFiveHours = summary.tokensInFiveHours,
            tokensInWeek = summary.tokensInWeek
        )
        dao.insert(snapshot)
        return snapshot
    }

    suspend fun history(): List<UsageSnapshot> = dao.getAllDesc()
}
