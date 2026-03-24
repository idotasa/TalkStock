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
    val lastUpdated: Long? = null // For sync logic
) {

    companion object {
        const val ID_KEY = "id"
        const val OWNER_ID_KEY = "ownerId"
        const val USER_NAME_KEY = "userName"
        const val USER_PROFILE_IMAGE_KEY = "userProfileImage"
        const val CONTENT_KEY = "content"
        const val IMAGE_URL_KEY = "imageUrl"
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
            val id = (json[ID_KEY] as? String)?.trim().orEmpty()
                .ifBlank { documentIdFallback?.trim().orEmpty() }
            
            // Support both new structured keys and legacy keys from main safely
            val ownerId = (json[OWNER_ID_KEY] as? String ?: json["userId"] as? String)?.trim().orEmpty()
            val userName = (json[USER_NAME_KEY] as? String)?.trim().orEmpty().ifBlank { "Unknown" }
            val userProfileImage = json[USER_PROFILE_IMAGE_KEY] as? String ?: json["userAvatarUrl"] as? String
            val content = (json[CONTENT_KEY] as? String ?: json["text"] as? String)?.trim().orEmpty()
            val imageUrl = json[IMAGE_URL_KEY] as? String
            val stockSymbol = json[STOCK_SYMBOL_KEY] as? String ?: json["stockTicker"] as? String

            val timestampVal = json[TIMESTAMP_KEY]
            val timestamp = when (timestampVal) {
                is Timestamp -> timestampVal.toDate().time
                is Number -> timestampVal.toLong()
                else -> System.currentTimeMillis()
            }

            val lastUpdated = when (val v = json[LAST_UPDATED_KEY]) {
                is Timestamp -> v.toDate().time
                is Number -> v.toLong()
                else -> null
            }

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
