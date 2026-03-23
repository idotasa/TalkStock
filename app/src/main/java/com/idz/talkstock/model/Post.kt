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
    val likesCount: Int = 0,
    val isLikedByMe: Boolean = false,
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
        const val LIKES_COUNT_KEY = "likesCount"
        const val PRICE_AT_CREATION_KEY = "priceAtCreation"
        const val LAST_UPDATED_KEY = "lastUpdated"

        fun fromJson(json: Map<String, Any?>): Post {
            val id = json[ID_KEY] as String
            val ownerId = (json[OWNER_ID_KEY] ?: json["userId"]) as String
            val userName = json[USER_NAME_KEY] as String
            val userProfileImage = (json[USER_PROFILE_IMAGE_KEY] ?: json["userAvatarUrl"]) as String?
            val content = (json[CONTENT_KEY] ?: json["text"]) as String
            val imageUrl = json[IMAGE_URL_KEY] as String?
            val stockSymbol = (json[STOCK_SYMBOL_KEY] ?: json["stockTicker"]) as String?
            
            val timestampVal = json[TIMESTAMP_KEY]
            val timestamp = when (timestampVal) {
                is Long -> timestampVal
                is Timestamp -> timestampVal.toDate().time
                else -> System.currentTimeMillis()
            }

            val likesCount = (json[LIKES_COUNT_KEY] as? Long)?.toInt() ?: 0
            val priceAtCreation = json[PRICE_AT_CREATION_KEY] as? Double
            
            val lastUpdatedTimestamp = json[LAST_UPDATED_KEY] as? Timestamp
            val lastUpdated = lastUpdatedTimestamp?.toDate()?.time

            return Post(
                id = id,
                ownerId = ownerId,
                userName = userName,
                userProfileImage = userProfileImage,
                content = content,
                imageUrl = imageUrl,
                stockSymbol = stockSymbol,
                timestamp = timestamp,
                likesCount = likesCount,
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
                LIKES_COUNT_KEY to likesCount,
                LAST_UPDATED_KEY to FieldValue.serverTimestamp()
            )
            userProfileImage?.let { map[USER_PROFILE_IMAGE_KEY] = it }
            stockSymbol?.let { map[STOCK_SYMBOL_KEY] = it }
            imageUrl?.let { map[IMAGE_URL_KEY] = it }
            priceAtCreation?.let { map[PRICE_AT_CREATION_KEY] = it }
            return map
        }
}
