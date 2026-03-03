package com.idz.talkstock.data.repository

import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.idz.talkstock.base.BooleanCompletion
import com.idz.talkstock.base.Completion
import com.idz.talkstock.dao.AppLocalDB
import com.idz.talkstock.dao.AppLocalDbRepository
import com.idz.talkstock.data.models.FirebaseAuthModel
import com.idz.talkstock.data.models.FirebaseStorageModel
import com.idz.talkstock.model.User
import java.util.concurrent.Executors

class UserRepository private constructor() {

    private val firebaseAuth = FirebaseAuthModel()
    private val firebaseStorage = FirebaseStorageModel()
    private val db = Firebase.firestore

    private val executor = Executors.newSingleThreadExecutor()
    private val database: AppLocalDbRepository = AppLocalDB.db

    companion object {
        val shared = UserRepository()
        private const val USERS_COLLECTION = "users"
    }

    fun isLoggedIn(): Boolean {
        return firebaseAuth.isLoggedIn()
    }

    fun getCurrentUserId(): String? {
        return firebaseAuth.getCurrentUser()?.uid
    }

    fun signIn(email: String, password: String, completion: BooleanCompletion) {
        firebaseAuth.signIn(email, password, completion)
    }

    fun signUp(email: String, password: String, displayName: String, avatar: Bitmap?, completion: BooleanCompletion) {
        firebaseAuth.signUp(email, password) { uid ->
            if (uid != null) {
                if (avatar != null) {
                    firebaseStorage.uploadImage(avatar, "avatars/$uid.jpg") { avatarUrl ->
                        saveUserToFirestore(uid, email, displayName, avatarUrl) {
                            completion(true)
                        }
                    }
                } else {
                    saveUserToFirestore(uid, email, displayName, null) {
                        completion(true)
                    }
                }
            } else {
                completion(false)
            }
        }
    }

    private fun saveUserToFirestore(uid: String, email: String, displayName: String, avatarUrl: String?, completion: Completion) {
        val user = User(id = uid, email = email, displayName = displayName, avatarUrl = avatarUrl)
        db.collection(USERS_COLLECTION)
            .document(uid)
            .set(user.toJson)
            .addOnSuccessListener {
                executor.execute {
                    database.userDao.insertUser(user)
                }
                completion()
            }
            .addOnFailureListener { completion() }
    }

    fun signOut() {
        firebaseAuth.signOut()
    }

    fun getUserById(userId: String, completion: (User?) -> Unit) {
        executor.execute {
            val localUser = database.userDao.getUserById(userId)
            if (localUser != null) {
                completion(localUser)
            } else {
                db.collection(USERS_COLLECTION)
                    .document(userId)
                    .get()
                    .addOnSuccessListener { document ->
                        document.data?.let {
                            val user = User.fromJson(it)
                            executor.execute {
                                database.userDao.insertUser(user)
                            }
                            completion(user)
                        } ?: completion(null)
                    }
                    .addOnFailureListener { completion(null) }
            }
        }
    }

    fun updateProfile(displayName: String, avatar: Bitmap?, completion: BooleanCompletion) {
        val uid = getCurrentUserId()
        val currentEmail = firebaseAuth.getCurrentUser()?.email

        if (uid == null || currentEmail.isNullOrBlank()) {
            completion(false)
            return
        }

        if (avatar != null) {
            firebaseStorage.uploadImage(avatar, "avatars/$uid.jpg") { avatarUrl ->
                updateUserDoc(uid, currentEmail, displayName, avatarUrl, completion)
            }
        } else {
            // לא משנים תמונה
            getUserById(uid) { existing ->
                val keepAvatarUrl = existing?.avatarUrl
                updateUserDoc(uid, currentEmail, displayName, keepAvatarUrl, completion)
            }
        }
    }

    private fun updateUserDoc(
        uid: String,
        email: String,
        displayName: String,
        avatarUrl: String?,
        completion: BooleanCompletion
    ) {
        val user = User(id = uid, email = email, displayName = displayName, avatarUrl = avatarUrl)

        db.collection(USERS_COLLECTION)
            .document(uid)
            .set(user.toJson)
            .addOnSuccessListener {
                executor.execute {
                    database.userDao.insertUser(user)
                }
                completion(true)
            }
            .addOnFailureListener {
                completion(false)
            }
    }
}
