package com.cinemania.data.database

import androidx.room.TypeConverter
import com.cinemania.data.model.UserMovie
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import com.squareup.moshi.Types

object Converters {
    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val listType = Types.newParameterizedType(List::class.java, UserMovie::class.java)
    private val adapter: JsonAdapter<List<UserMovie>> = moshi.adapter(listType)

    @TypeConverter
    @JvmStatic
    fun fromUserMovieList(value: List<UserMovie>?): String {
        return adapter.toJson(value ?: emptyList())
    }

    @TypeConverter
    @JvmStatic
    fun toUserMovieList(value: String?): List<UserMovie> {
        if (value.isNullOrEmpty()) return emptyList()
        return adapter.fromJson(value) ?: emptyList()
    }
}

