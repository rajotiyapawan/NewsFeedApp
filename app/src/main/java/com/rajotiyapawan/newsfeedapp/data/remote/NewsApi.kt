package com.rajotiyapawan.newsfeedapp.data.remote

import com.rajotiyapawan.newsfeedapp.domain.model.NewsArticle
import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApi {

    @GET("news")
    suspend fun getNews(
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Int
    ): NewsResponse
}

data class NewsResponse(
    val articles: List<NewsArticle>
)
