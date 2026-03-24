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
        /** Alternate key used on some branches / legacy docs. */
        const val OWNER_ID_KEY = "ownerId"
        const val USER_NAME_KEY = "userName"
        const val USER_AVATAR_URL_KEY = "userAvatarUrl"
        /** Alternate key from main branch. */
        const val USER_PROFILE_IMAGE_KEY = "userProfileImage"
        const val TEXT_KEY = "text"
        /** Alternate key from main branch. */
        const val CONTENT_KEY = "content"
        const val IMAGE_URL_KEY = "imageUrl"
        const val STOCK_TICKER_KEY = "stockTicker"
        /** Alternate key from main branch. */
        const val STOCK_SYMBOL_KEY = "stockSymbol"
        const val LAST_UPDATED_KEY = "lastUpdated"
        /** Alternate key from main branch. */
        const val TIMESTAMP_KEY = "timestamp"

        /**
         * @param documentIdFallback Firestore document id when the stored map has no [ID_KEY] (legacy / partial writes).
         */
        fun fromJson(json: Map<String, Any?>, documentIdFallback: String? = null): Post {
            val id = stringField(json[ID_KEY]).ifBlank { documentIdFallback?.trim().orEmpty() }
            val userId = firstNonBlankString(json, USER_ID_KEY, OWNER_ID_KEY)
            val userName = firstNonBlankString(json, USER_NAME_KEY).ifBlank { "Unknown" }
            val userAvatarUrl = firstNonBlankStringOrNull(
                json,
                USER_AVATAR_URL_KEY,
                USER_PROFILE_IMAGE_KEY
            )
            val text = firstNonBlankString(json, TEXT_KEY, CONTENT_KEY)
            val imageUrl = stringFieldOrNull(json[IMAGE_URL_KEY])
            val stockTicker = firstNonBlankStringOrNull(json, STOCK_TICKER_KEY, STOCK_SYMBOL_KEY)
            val lastUpdatedLong = parseLastUpdatedMillis(json)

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

        private fun firstNonBlankString(json: Map<String, Any?>, vararg keys: String): String {
            for (k in keys) {
                val s = stringField(json[k])
                if (s.isNotBlank()) return s
            }
            return ""
        }

        private fun firstNonBlankStringOrNull(json: Map<String, Any?>, vararg keys: String): String? {
            for (k in keys) {
                val s = stringFieldOrNull(json[k])
                if (!s.isNullOrBlank()) return s
            }
            return null
        }

        /** Prefer [TIMESTAMP_KEY], then [LAST_UPDATED_KEY] (Firestore may store Timestamp or millis). */
        private fun parseLastUpdatedMillis(json: Map<String, Any?>): Long? {
            val v = json[TIMESTAMP_KEY] ?: json[LAST_UPDATED_KEY]
            return when (v) {
                is Timestamp -> v.toDate().time
                is Number -> v.toLong()
                else -> null
            }
        }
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
