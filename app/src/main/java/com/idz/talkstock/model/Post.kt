package com.idz.talkstock.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue

@Entity(tableName = "posts")
data class Post(
    @PrimaryKey
    val id: String,
    val ownerId: String,
    val userName: String,
    val userProfileImage: String?,
    val stockSymbol: String?,
    val content: String,
    val imageUrl: String?,
    val timestamp: Long,
    val likedBy: List<String> = emptyList(),
    val comments: List<Comment> = emptyList(),
    val priceAtCreation: Double? = null,
    val lastUpdated: Long? = null
) {

    companion object {

        const val ID_KEY = "id"
        /** Legacy / alternate id for author (merged from feature branch). */
        const val USER_ID_KEY = "userId"
        const val OWNER_ID_KEY = "ownerId"
        const val USER_NAME_KEY = "userName"
        const val USER_AVATAR_URL_KEY = "userAvatarUrl"
        const val USER_PROFILE_IMAGE_KEY = "userProfileImage"
        const val TEXT_KEY = "text"
        const val CONTENT_KEY = "content"
        const val IMAGE_URL_KEY = "imageUrl"
        const val STOCK_TICKER_KEY = "stockTicker"
        const val STOCK_SYMBOL_KEY = "stockSymbol"
        const val TIMESTAMP_KEY = "timestamp"
        const val LIKED_BY_KEY = "likedBy"
        const val COMMENTS_KEY = "comments"
        const val PRICE_AT_CREATION_KEY = "priceAtCreation"
        const val LAST_UPDATED_KEY = "lastUpdated"

        /**
         * @param documentIdFallback Firestore document id when the stored map has no [ID_KEY] (legacy / partial writes).
         */
        fun fromJson(json: Map<String, Any?>, documentIdFallback: String? = null): Post {
            val id = stringField(json[ID_KEY]).ifBlank { documentIdFallback?.trim().orEmpty() }

            val ownerId = firstNonBlankString(json, OWNER_ID_KEY, USER_ID_KEY)
            val userName = firstNonBlankString(json, USER_NAME_KEY).ifBlank { "Unknown" }
            val userProfileImage = firstNonBlankStringOrNull(
                json,
                USER_PROFILE_IMAGE_KEY,
                USER_AVATAR_URL_KEY
            )
            val content = firstNonBlankString(json, CONTENT_KEY, TEXT_KEY)
            val imageUrl = stringFieldOrNull(json[IMAGE_URL_KEY])
            val stockSymbol = firstNonBlankStringOrNull(json, STOCK_SYMBOL_KEY, STOCK_TICKER_KEY)

            val timestamp = parsePostTimestampMillis(json)
            val lastUpdated = parseLastUpdatedOptional(json)

            val likedBy = (json[LIKED_BY_KEY] as? List<*>)?.filterIsInstance<String>() ?: emptyList()
            val commentsJson = json[COMMENTS_KEY] as? List<*> ?: emptyList<Any>()
            val comments = commentsJson.filterIsInstance<Map<String, Any?>>().map { Comment.fromJson(it) }
            val priceAtCreation = (json[PRICE_AT_CREATION_KEY] as? Number)?.toDouble()

            return Post(
                id = id,
                ownerId = ownerId,
                userName = userName,
                userProfileImage = userProfileImage,
                content = content,
                imageUrl = imageUrl,
                stockSymbol = stockSymbol,
                timestamp = timestamp,
                likedBy = likedBy,
                comments = comments,
                priceAtCreation = priceAtCreation,
                lastUpdated = lastUpdated
            )
        }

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

        /** Post creation time — prefers [TIMESTAMP_KEY] (main); falls back like main when missing. */
        private fun parsePostTimestampMillis(json: Map<String, Any?>): Long {
            return when (val v = json[TIMESTAMP_KEY]) {
                is Timestamp -> v.toDate().time
                is Number -> v.toLong()
                else -> System.currentTimeMillis()
            }
        }

        /** Sync cursor field — nullable when absent (feature branch behaviour). */
        private fun parseLastUpdatedOptional(json: Map<String, Any?>): Long? {
            return when (val v = json[LAST_UPDATED_KEY]) {
                is Timestamp -> v.toDate().time
                is Number -> v.toLong()
                else -> null
            }
        }
    }

    val toJson: Map<String, Any>
        get() {
            val map = hashMapOf<String, Any>(
                ID_KEY to id,
                OWNER_ID_KEY to ownerId,
                USER_NAME_KEY to userName,
                CONTENT_KEY to content,
                TIMESTAMP_KEY to timestamp,
                LIKED_BY_KEY to likedBy,
                COMMENTS_KEY to comments.map { it.toJson },
                LAST_UPDATED_KEY to FieldValue.serverTimestamp()
            )
            userProfileImage?.let { map[USER_PROFILE_IMAGE_KEY] = it }
            stockSymbol?.let { map[STOCK_SYMBOL_KEY] = it }
            imageUrl?.let { map[IMAGE_URL_KEY] = it }
            priceAtCreation?.let { map[PRICE_AT_CREATION_KEY] = it }
            return map
        }
}
