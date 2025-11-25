package com.rajotiyapawan.newsfeedapp.data.local

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rajotiyapawan.newsfeedapp.domain.model.CommentEntity
import com.rajotiyapawan.newsfeedapp.domain.model.NewsArticle

@Dao
interface NewsArticleDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(articles: List<NewsArticle>)

    @Query("DELETE FROM NewsArticle")
    suspend fun clearAll()

    @Query("SELECT * FROM NewsArticle ORDER BY id ASC")
    fun pagingSource(): PagingSource<Int, NewsArticle>

    @Query("UPDATE NewsArticle SET isLiked = :liked, likes = likes + CASE WHEN :liked THEN 1 ELSE -1 END WHERE id = :id")
    suspend fun updateLike(id: Int, liked: Boolean): Int

    @Query("UPDATE NewsArticle SET comments = comments + 1 WHERE id = :id")
    suspend fun incrementCommentCount(id: Int) :Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: CommentEntity)
}
