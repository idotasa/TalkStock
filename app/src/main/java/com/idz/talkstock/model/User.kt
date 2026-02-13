package com.idz.talkstock.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class User(

    @PrimaryKey
    val id: String,

    val email: String,
    val displayName: String,
    val avatarUrl: String?
) {

    companion object {

        const val ID_KEY = "id"
        const val EMAIL_KEY = "email"
        const val DISPLAY_NAME_KEY = "displayName"
        const val AVATAR_URL_KEY = "avatarUrl"

        fun fromJson(json: Map<String, Any?>): User {
            val id = json[ID_KEY] as String
            val email = json[EMAIL_KEY] as String
            val displayName = json[DISPLAY_NAME_KEY] as String
            val avatarUrl = json[AVATAR_URL_KEY] as String?

            return User(
                id = id,
                email = email,
                displayName = displayName,
                avatarUrl = avatarUrl
            )
        }
    }

    val toJson: Map<String, Any?>
        get() = hashMapOf(
            ID_KEY to id,
            EMAIL_KEY to email,
            DISPLAY_NAME_KEY to displayName,
            AVATAR_URL_KEY to avatarUrl
        )
}
