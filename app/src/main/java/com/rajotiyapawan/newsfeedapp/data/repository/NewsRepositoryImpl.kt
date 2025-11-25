package com.rajotiyapawan.newsfeedapp.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.rajotiyapawan.newsfeedapp.data.local.NewsDatabase
import com.rajotiyapawan.newsfeedapp.data.remote.NewsApi
import com.rajotiyapawan.newsfeedapp.data.remote.NewsRemoteMediator
import com.rajotiyapawan.newsfeedapp.domain.model.CommentEntity
import com.rajotiyapawan.newsfeedapp.domain.model.NewsArticle
import com.rajotiyapawan.newsfeedapp.domain.repository.NewsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.w3c.dom.Comment
import javax.inject.Inject

@OptIn(ExperimentalPagingApi::class)
class NewsRepositoryImpl @Inject constructor(
    private val newsApi: NewsApi,
    private val newsDatabase: NewsDatabase
) : NewsRepository {

    override fun getNewsArticles(): Flow<PagingData<NewsArticle>> {
        val pagingSourceFactory = { newsDatabase.newsArticleDao().pagingSource() }
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false
            ),
            remoteMediator = NewsRemoteMediator(
                api = newsApi,
                db = newsDatabase
            ),
            pagingSourceFactory = pagingSourceFactory
        ).flow
    }

    override suspend fun updateLike(id: Int, liked: Boolean) {
        newsDatabase.newsArticleDao().updateLike(id, liked)
    }

    override suspend fun insertComment(id: Int, comment: String) {
        val commentEntity = CommentEntity(
            articleId = id,
            comment = comment
        )

        // Insert into comments table
        newsDatabase.commentsDao().insert(commentEntity)

        // Optionally increment comment count in article table
        newsDatabase.newsArticleDao().incrementCommentCount(id)
    }

    override fun getComments(articleId: Int): Flow<List<CommentEntity>> =
        newsDatabase.commentsDao().getComments(articleId)
}
