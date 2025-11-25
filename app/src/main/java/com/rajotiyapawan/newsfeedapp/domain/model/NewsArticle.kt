package com.rajotiyapawan.newsfeedapp.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "NewsArticle")
data class NewsArticle(
    @PrimaryKey
    val id: Int = 0,
    val title: String,
    val description: String,
    val imageUrl: String,
    val author: String,
    val publishedAt: String,
    val videoUrl: String? = null,
    val isLiked: Boolean = false,
    val likes: Int = 0,
    val comments: Int = 0
)
