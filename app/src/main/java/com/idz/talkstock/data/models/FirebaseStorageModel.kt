package com.idz.talkstock.data.models

import android.graphics.Bitmap
import com.idz.talkstock.base.StringCompletion

/**
 * Firebase Storage model — currently disabled.
 * TODO: Enable when Firebase Storage is added to the project.
 *
 * For now, all uploads immediately return null (no image URL).
 */
class FirebaseStorageModel {

    fun uploadImage(bitmap: Bitmap, path: String, completion: StringCompletion) {
        // Storage is not yet configured — return null immediately
        completion(null)
    }
}
