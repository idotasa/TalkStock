package com.idz.talkstock.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue

@Entity
data class Post(

    @PrimaryKey
    val id: String,

    val userId: String,
    val userName: String,
    val userAvatarUrl: String?,
    val text: String,
    val imageUrl: String?,
    val stockTicker: String?,
    val lastUpdated: Long?
) {

    companion object {

        const val ID_KEY = "id"
        const val USER_ID_KEY = "userId"
        const val USER_NAME_KEY = "userName"
        const val USER_AVATAR_URL_KEY = "userAvatarUrl"
        const val TEXT_KEY = "text"
        const val IMAGE_URL_KEY = "imageUrl"
        const val STOCK_TICKER_KEY = "stockTicker"
        const val LAST_UPDATED_KEY = "lastUpdated"

        /**
         * @param documentIdFallback Firestore document id when the stored map has no [ID_KEY] (legacy / partial writes).
         */
        fun fromJson(json: Map<String, Any?>, documentIdFallback: String? = null): Post {
            val id = stringField(json[ID_KEY]).ifBlank { documentIdFallback?.trim().orEmpty() }
            val userId = stringField(json[USER_ID_KEY])
            val userName = stringField(json[USER_NAME_KEY]).ifBlank { "Unknown" }
            val userAvatarUrl = stringFieldOrNull(json[USER_AVATAR_URL_KEY])
            val text = stringField(json[TEXT_KEY])
            val imageUrl = stringFieldOrNull(json[IMAGE_URL_KEY])
            val stockTicker = stringFieldOrNull(json[STOCK_TICKER_KEY])
            val lastUpdatedLong = when (val v = json[LAST_UPDATED_KEY]) {
                is Timestamp -> v.toDate().time
                is Number -> v.toLong()
                else -> null
            }

            return Post(
                id = id,
                userId = userId,
                userName = userName,
                userAvatarUrl = userAvatarUrl,
                text = text,
                imageUrl = imageUrl,
                stockTicker = stockTicker,
                lastUpdated = lastUpdatedLong
            )
        }

        /** Skip bad docs instead of crashing the feed. */
        fun fromJsonOrNull(json: Map<String, Any?>, documentIdFallback: String? = null): Post? {
            val post = fromJson(json, documentIdFallback)
            return if (post.id.isBlank()) null else post
        }

        private fun stringField(value: Any?): String = when (value) {
            is String -> value.trim()
            is Number -> value.toString()
            null -> ""
            else -> value.toString().trim()
        }

        private fun stringFieldOrNull(value: Any?): String? =
            stringField(value).ifBlank { null }
    }

    val toJson: Map<String, Any?>
        get() = hashMapOf(
            ID_KEY to id,
            USER_ID_KEY to userId,
            USER_NAME_KEY to userName,
            USER_AVATAR_URL_KEY to userAvatarUrl,
            TEXT_KEY to text,
            IMAGE_URL_KEY to imageUrl,
            STOCK_TICKER_KEY to stockTicker,
            LAST_UPDATED_KEY to FieldValue.serverTimestamp()
        )
}
