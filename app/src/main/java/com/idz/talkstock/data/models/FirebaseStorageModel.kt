package com.idz.talkstock.data.models

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.storage.storage
import com.idz.talkstock.base.StringCompletion
import java.io.ByteArrayOutputStream

class FirebaseStorageModel {

    fun uploadImage(bitmap: Bitmap, path: String, completion: StringCompletion) {
        val bytes = ByteArrayOutputStream().use { stream ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, stream)
            stream.toByteArray()
        }

        val ref = Firebase.storage.reference.child(path)
        ref.putBytes(bytes)
            .continueWithTask { uploadTask ->
                if (!uploadTask.isSuccessful) {
                    uploadTask.exception?.let { throw it }
                }
                ref.downloadUrl
            }
            .addOnSuccessListener { uri -> completion(uri.toString()) }
            .addOnFailureListener { completion(null) }
    }
}
