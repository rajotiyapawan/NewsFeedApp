package com.rajotiyapawan.newsfeedapp.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey(autoGenerate = true) val commentId: Int = 0,
    val articleId: Int,
    val comment: String,
    val timestamp: Long = System.currentTimeMillis()
)
