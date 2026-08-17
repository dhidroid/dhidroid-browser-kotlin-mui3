package com.dhidroid.dhidroidbrowser.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tabs")
data class TabEntity(
    @PrimaryKey
    val id: String,
    val url: String,
    val title: String,
    val isPrivate: Boolean,
    val orderIndex: Int
)
