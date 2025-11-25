package com.rajotiyapawan.newsfeedapp.di

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.room.Room
import com.google.gson.Gson
import com.rajotiyapawan.newsfeedapp.data.local.NewsArticleDao
import com.rajotiyapawan.newsfeedapp.data.local.NewsDatabase
import com.rajotiyapawan.newsfeedapp.data.remote.NewsApi
import com.rajotiyapawan.newsfeedapp.data.remote.NewsResponse
import com.rajotiyapawan.newsfeedapp.data.repository.NewsRepositoryImpl
import com.rajotiyapawan.newsfeedapp.domain.model.NewsArticle
import com.rajotiyapawan.newsfeedapp.domain.repository.NewsRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindNewsRepository(impl: NewsRepositoryImpl): NewsRepository

    companion object {
        @Provides
        @Singleton
        fun provideNewsDatabase(app: Application): NewsDatabase {
            return Room.databaseBuilder(
                app,
                NewsDatabase::class.java,
                "news_database"
            ).fallbackToDestructiveMigration().build()
        }

        @Provides
        @Singleton
        fun provideNewsArticleDao(database: NewsDatabase): NewsArticleDao {
            return database.newsArticleDao()
        }

        @Provides
        @Singleton
        fun provideSharedPreferences(app: Application): SharedPreferences {
            return app.getSharedPreferences("news_feed_prefs", Context.MODE_PRIVATE)
        }

        @Provides
        @Singleton
        fun provideNewsApi(): NewsApi {
            val interceptor = Interceptor { chain ->
                val url = chain.request().url
                val page = url.queryParameter("page")?.toIntOrNull() ?: 1
                val pageSize = url.queryParameter("pageSize")?.toIntOrNull() ?: 20

                val all = createDummyArticles()
                val from = (page - 1) * pageSize
                val to = minOf(from + pageSize, all.size)

                val pageItems = if (from < all.size) all.subList(from, to) else emptyList()

                val response = Gson().toJson(NewsResponse(pageItems)).toResponseBody(null)

                Response.Builder()
                    .code(200)
                    .message("OK")
                    .protocol(okhttp3.Protocol.HTTP_1_1)
                    .request(chain.request())
                    .body(response)
                    .build()
            }

            val okHttpClient = OkHttpClient.Builder()
                .addInterceptor(interceptor)
                .build()

            return Retrofit.Builder()
                .baseUrl("https://dummy-api.com/")
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(NewsApi::class.java)
        }

        private fun createDummyArticles(): List<NewsArticle> {
            return (1..100).map {
                NewsArticle(
                    id = it,
                    title = "Title $it",
                    description = "Description $it",
                    imageUrl = "https://picsum.photos/id/$it/2000/3000",
                    author = "Author $it",
                    publishedAt = "PublishedAt $it",
                    videoUrl = if (it % 5 == 0) "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4" else null,
                    isLiked = false,
                    likes = (it * 3 + 7) % 100, // Changed to be deterministic
                    comments = 0
                )
            }
        }
    }
}
