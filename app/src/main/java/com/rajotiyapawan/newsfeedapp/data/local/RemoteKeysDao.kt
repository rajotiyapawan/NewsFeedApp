package com.rajotiyapawan.newsfeedapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rajotiyapawan.newsfeedapp.domain.model.NewsRemoteKey

@Dao
interface RemoteKeysDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(keys: List<NewsRemoteKey>)

    @Query("SELECT * FROM NewsRemoteKey WHERE articleId = :id")
    suspend fun getKey(id: Int): NewsRemoteKey?

    @Query("DELETE FROM NewsRemoteKey")
    suspend fun clearKeys()
}
