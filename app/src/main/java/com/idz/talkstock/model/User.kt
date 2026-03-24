package com.idz.talkstock.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class User(

    @PrimaryKey
    val id: String,

    val email: String,
    val displayName: String,
    val avatarUrl: String?,
    val followersCount: Long = 0,
    val followingCount: Long = 0
) {

    companion object {
        const val FOLLOWERS_COUNT_KEY = "followersCount"
        const val FOLLOWING_COUNT_KEY = "followingCount"

        const val ID_KEY = "id"
        const val EMAIL_KEY = "email"
        const val DISPLAY_NAME_KEY = "displayName"
        const val AVATAR_URL_KEY = "avatarUrl"

        fun fromJson(json: Map<String, Any?>): User {
            val id = (json[ID_KEY] as? String)?.trim().orEmpty()
            val email = (json[EMAIL_KEY] as? String)?.trim().orEmpty()
            val displayName = (json[DISPLAY_NAME_KEY] as? String)?.trim().orEmpty().ifBlank { "User" }
            val avatarUrl = json[AVATAR_URL_KEY] as? String
            val followersCount = (json[FOLLOWERS_COUNT_KEY] as? Number)?.toLong() ?: 0L
            val followingCount = (json[FOLLOWING_COUNT_KEY] as? Number)?.toLong() ?: 0L

            return User(
                id = id,
                email = email,
                displayName = displayName,
                avatarUrl = avatarUrl,
                followersCount = followersCount,
                followingCount = followingCount
            )
        }
    }

    val toJson: Map<String, Any?>
        get() = hashMapOf(
            ID_KEY to id,
            EMAIL_KEY to email,
            DISPLAY_NAME_KEY to displayName,
            AVATAR_URL_KEY to avatarUrl,
            FOLLOWERS_COUNT_KEY to followersCount,
            FOLLOWING_COUNT_KEY to followingCount
        )
}
