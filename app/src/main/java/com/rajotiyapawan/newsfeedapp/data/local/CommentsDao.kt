package com.rajotiyapawan.newsfeedapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.rajotiyapawan.newsfeedapp.domain.model.CommentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CommentsDao {
    @Insert
    suspend fun insert(comment: CommentEntity)

    @Query("SELECT * FROM comments WHERE articleId = :articleId ORDER BY timestamp DESC")
    fun getComments(articleId: Int): Flow<List<CommentEntity>>

    @Query("DELETE FROM comments")
    suspend fun clearAll()
}
