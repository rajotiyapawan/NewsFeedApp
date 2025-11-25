package com.rajotiyapawan.newsfeedapp.data.remote

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.rajotiyapawan.newsfeedapp.data.local.NewsDatabase
import com.rajotiyapawan.newsfeedapp.domain.model.MetaDataEntity
import com.rajotiyapawan.newsfeedapp.domain.model.NewsArticle
import com.rajotiyapawan.newsfeedapp.domain.model.NewsRemoteKey
import javax.inject.Inject

private const val CACHE_TIMEOUT = 60 * 60 * 1000L   // 60 min

@OptIn(ExperimentalPagingApi::class)
class NewsRemoteMediator @Inject constructor(
    private val api: NewsApi,
    private val db: NewsDatabase
) : RemoteMediator<Int, NewsArticle>() {

    private val articleDao = db.newsArticleDao()
    private val remoteKeysDao = db.remoteKeysDao()

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, NewsArticle>
    ): MediatorResult {

        val page = when (loadType) {
            LoadType.REFRESH -> {
                val remoteKey = getClosestKey(state)
                remoteKey?.nextPage?.minus(1) ?: 1
            }

            LoadType.PREPEND -> {
                val remoteKey = getFirstKey(state)
                val prev = remoteKey?.prevPage
                    ?: return MediatorResult.Success(endOfPaginationReached = true)
                prev
            }

            LoadType.APPEND -> {
                val remoteKey = getLastKey(state)
                val next = remoteKey?.nextPage
                    ?: return MediatorResult.Success(endOfPaginationReached = true)
                next
            }
        }

        try {
            val response = api.getNews(page, state.config.pageSize)
            val articles = response.articles
            val endOfPagination = articles.isEmpty()

            db.withTransaction {
                if (loadType == LoadType.REFRESH) {
                    articleDao.clearAll()
                    remoteKeysDao.clearKeys()
                    db.metadataDao().upsert(
                        MetaDataEntity(
                            key = "news",
                            lastUpdated = System.currentTimeMillis()
                        )
                    )
                }

                val keys = articles.map { article ->
                    NewsRemoteKey(
                        articleId = article.id,
                        prevPage = if (page == 1) null else page - 1,
                        nextPage = if (endOfPagination) null else page + 1
                    )
                }

                remoteKeysDao.insertAll(keys)
                articleDao.insertAll(articles)
            }

            return MediatorResult.Success(endOfPaginationReached = endOfPagination)

        } catch (e: Exception) {
            return MediatorResult.Error(e)
        }
    }

    override suspend fun initialize(): InitializeAction {
        val lastUpdated = db.metadataDao().getLastUpdated("news") ?: 0L
        val isCacheExpired = System.currentTimeMillis() - lastUpdated > CACHE_TIMEOUT

        return if (isCacheExpired) {
            InitializeAction.LAUNCH_INITIAL_REFRESH
        } else {
            InitializeAction.SKIP_INITIAL_REFRESH
        }
    }


    private suspend fun getFirstKey(state: PagingState<Int, NewsArticle>): NewsRemoteKey? {
        return state.pages.firstOrNull()?.data?.firstOrNull()?.let {
            remoteKeysDao.getKey(it.id)
        }
    }

    private suspend fun getLastKey(state: PagingState<Int, NewsArticle>): NewsRemoteKey? {
        return state.pages.lastOrNull()?.data?.lastOrNull()?.let {
            remoteKeysDao.getKey(it.id)
        }
    }

    private suspend fun getClosestKey(state: PagingState<Int, NewsArticle>): NewsRemoteKey? {
        return state.anchorPosition?.let { pos ->
            state.closestItemToPosition(pos)?.id?.let { id ->
                remoteKeysDao.getKey(id)
            }
        }
    }
}

