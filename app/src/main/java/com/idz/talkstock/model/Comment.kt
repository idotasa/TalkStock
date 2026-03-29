package com.idz.talkstock.model

import com.google.firebase.Timestamp

data class Comment(
    val id: String,
    val ownerId: String,
    val userName: String,
    val userProfileImage: String?,
    val content: String,
    val timestamp: Long
) {
    companion object {
        fun fromJson(json: Map<String, Any?>): Comment {
            val timestampVal = json["timestamp"]
            val timestamp = when (timestampVal) {
                is Long -> timestampVal
                is Timestamp -> timestampVal.toDate().time
                else -> System.currentTimeMillis()
            }
            return Comment(
                id = (json["id"] as? String).orEmpty(),
                ownerId = (json["ownerId"] as? String).orEmpty(),
                userName = (json["userName"] as? String) ?: "Anonymous",
                userProfileImage = json["userProfileImage"] as? String?,
                content = (json["content"] as? String).orEmpty(),
                timestamp = timestamp
            )
        }
    }

    val toJson: Map<String, Any>
        get() {
            val map = hashMapOf<String, Any>(
                "id" to id,
                "ownerId" to ownerId,
                "userName" to userName,
                "content" to content,
                "timestamp" to timestamp
            )
            userProfileImage?.let { map["userProfileImage"] = it }
            return map
        }
}
