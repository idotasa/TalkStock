package com.idz.talkstock.model

import android.content.Context
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.idz.talkstock.base.MyApplication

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

        var lastUpdated: Long
            get() {
                return MyApplication.Globals.appContext
                    ?.getSharedPreferences("TAG", Context.MODE_PRIVATE)
                    ?.getLong(LAST_UPDATED_KEY, 0) ?: 0
            }
            set(value) {
                MyApplication.Globals.appContext
                    ?.getSharedPreferences("TAG", Context.MODE_PRIVATE)
                    ?.edit()
                    ?.putLong(LAST_UPDATED_KEY, value)
                    ?.apply()
            }

        const val ID_KEY = "id"
        const val USER_ID_KEY = "userId"
        const val USER_NAME_KEY = "userName"
        const val USER_AVATAR_URL_KEY = "userAvatarUrl"
        const val TEXT_KEY = "text"
        const val IMAGE_URL_KEY = "imageUrl"
        const val STOCK_TICKER_KEY = "stockTicker"
        const val LAST_UPDATED_KEY = "lastUpdated"

        fun fromJson(json: Map<String, Any?>): Post {
            val id = json[ID_KEY] as String
            val userId = json[USER_ID_KEY] as String
            val userName = json[USER_NAME_KEY] as String
            val userAvatarUrl = json[USER_AVATAR_URL_KEY] as String?
            val text = json[TEXT_KEY] as String
            val imageUrl = json[IMAGE_URL_KEY] as String?
            val stockTicker = json[STOCK_TICKER_KEY] as String?
            val timestamp = json[LAST_UPDATED_KEY] as? Timestamp
            val lastUpdatedLong = timestamp?.toDate()?.time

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
