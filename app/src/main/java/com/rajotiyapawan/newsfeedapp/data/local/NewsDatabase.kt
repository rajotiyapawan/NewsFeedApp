package com.rajotiyapawan.newsfeedapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.rajotiyapawan.newsfeedapp.domain.model.CommentEntity
import com.rajotiyapawan.newsfeedapp.domain.model.MetaDataEntity
import com.rajotiyapawan.newsfeedapp.domain.model.NewsArticle
import com.rajotiyapawan.newsfeedapp.domain.model.NewsRemoteKey

@Database(entities = [NewsArticle::class, NewsRemoteKey::class, CommentEntity::class, MetaDataEntity::class], version = 1)
abstract class NewsDatabase : RoomDatabase() {
    abstract fun newsArticleDao(): NewsArticleDao
    abstract fun remoteKeysDao(): RemoteKeysDao
    abstract fun commentsDao(): CommentsDao
    abstract fun metadataDao(): MetadataDao
}