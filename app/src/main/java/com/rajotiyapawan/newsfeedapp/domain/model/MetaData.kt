package com.rajotiyapawan.newsfeedapp.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "metadata")
data class MetaDataEntity(
    @PrimaryKey val key: String,
    val lastUpdated: Long
)
