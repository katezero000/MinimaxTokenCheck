package com.katezero000.minimaxtokencheck.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usage_snapshot")
data class UsageSnapshot(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val createdAtMillis: Long,
    val tokensInFiveHours: Long,
    val tokensInWeek: Long
)
