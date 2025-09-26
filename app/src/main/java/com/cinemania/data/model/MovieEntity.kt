package com.cinemania.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey




@Entity(tableName = "movies")
data class Movie(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val image: String,
    val trailer: String,
)


data class UserMovie(
    val movieId: String,
    val favorite: Boolean,
    val watchlist: Boolean
)

data class UserMovieOverride(
    val movieId: String,
    val favorite: Boolean? = null,
    val watchlist: Boolean? = null
)