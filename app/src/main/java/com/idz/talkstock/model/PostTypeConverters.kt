package com.idz.talkstock.model

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class PostTypeConverters {
    private val gson = Gson()

    @TypeConverter
    fun fromStringList(list: List<String>): String {
        return gson.toJson(list)
    }

    @TypeConverter
    fun toStringList(data: String): List<String> {
        val listType = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(data, listType) ?: emptyList()
    }

    @TypeConverter
    fun fromCommentList(list: List<Comment>): String {
        return gson.toJson(list)
    }

    @TypeConverter
    fun toCommentList(data: String): List<Comment> {
        val listType = object : TypeToken<List<Comment>>() {}.type
        return gson.fromJson(data, listType) ?: emptyList()
    }
}
