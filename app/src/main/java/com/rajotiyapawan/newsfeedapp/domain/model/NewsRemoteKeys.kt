package com.rajotiyapawan.newsfeedapp.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "NewsRemoteKey")
data class NewsRemoteKey(
    @PrimaryKey val articleId: Int,
    val prevPage: Int?,
    val nextPage: Int?
)
