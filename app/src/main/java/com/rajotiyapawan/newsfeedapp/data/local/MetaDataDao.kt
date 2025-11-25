package com.rajotiyapawan.newsfeedapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rajotiyapawan.newsfeedapp.domain.model.MetaDataEntity

@Dao
interface MetadataDao {

    @Query("SELECT lastUpdated FROM metadata WHERE key = :key LIMIT 1")
    suspend fun getLastUpdated(key: String): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(metadata: MetaDataEntity)
}
