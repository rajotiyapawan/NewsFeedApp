package com.rajotiyapawan.newsfeedapp.domain.repository

import androidx.paging.PagingData
import com.rajotiyapawan.newsfeedapp.domain.model.CommentEntity
import com.rajotiyapawan.newsfeedapp.domain.model.NewsArticle
import kotlinx.coroutines.flow.Flow
import org.w3c.dom.Comment

interface NewsRepository {
    fun getNewsArticles(): Flow<PagingData<NewsArticle>>

    suspend fun updateLike(id: Int, liked: Boolean)

    suspend fun insertComment(id: Int, comment: String)

    fun getComments(articleId: Int): Flow<List<CommentEntity>>
}