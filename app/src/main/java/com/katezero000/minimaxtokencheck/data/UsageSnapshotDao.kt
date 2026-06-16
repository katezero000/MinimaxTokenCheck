package com.katezero000.minimaxtokencheck.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface UsageSnapshotDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(snapshot: UsageSnapshot)

    @Query("SELECT * FROM usage_snapshot ORDER BY createdAtMillis DESC")
    suspend fun getAllDesc(): List<UsageSnapshot>
}
