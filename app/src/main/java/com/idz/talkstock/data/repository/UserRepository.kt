package com.idz.talkstock.data.repository

import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.Source
import com.idz.talkstock.base.BooleanCompletion
import com.idz.talkstock.base.Completion
import com.idz.talkstock.dao.AppLocalDB
import com.idz.talkstock.dao.AppLocalDbRepository
import com.idz.talkstock.data.models.FirebaseAuthModel
import com.idz.talkstock.data.models.FirebaseStorageModel
import com.idz.talkstock.model.User
import java.util.concurrent.Executors
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.SetOptions


class UserRepository private constructor() {

    private val firebaseAuth = FirebaseAuthModel()
    private val firebaseStorage = FirebaseStorageModel()
    private val db = Firebase.firestore

    private val executor = Executors.newSingleThreadExecutor()
    private val database: AppLocalDbRepository = AppLocalDB.db

    companion object {
        val shared = UserRepository()
        private const val USERS_COLLECTION = "users"
        fun userAvatarPath(uid: String): String = "users/$uid/avatar.jpg"
        fun postImagePath(uid: String, postId: String): String = "users/$uid/posts/$postId.jpg"

    }

    // ===== AUTH =====
    fun isLoggedIn(): Boolean = firebaseAuth.isLoggedIn()

    fun getCurrentUserId(): String? = firebaseAuth.getCurrentUser()?.uid

    fun signIn(email: String, password: String, completion: BooleanCompletion) {
        firebaseAuth.signIn(email, password, completion)
    }

    fun signOut() {
        firebaseAuth.signOut()
    }

    fun signUp(
        email: String,
        password: String,
        displayName: String,
        avatar: Bitmap?,
        completion: BooleanCompletion
    ) {
        firebaseAuth.signUp(email, password) { uid ->
            if (uid == null) {
                completion(false)
                return@signUp
            }

            if (avatar != null) {
                firebaseStorage.uploadImage(avatar, userAvatarPath(uid)) { avatarUrl ->
                    saveUserToFirestore(uid, email, displayName, avatarUrl) { completion(true) }
                }
            } else {
                saveUserToFirestore(uid, email, displayName, null) { completion(true) }
            }
        }
    }

    // ===== USERS (cache + firestore) =====
    private fun saveUserToFirestore(
        uid: String,
        email: String,
        displayName: String,
        avatarUrl: String?,
        completion: Completion
    ) {
        val user = User(id = uid, email = email, displayName = displayName, avatarUrl = avatarUrl)

        db.collection(USERS_COLLECTION)
            .document(uid)
            .set(user.toJson)
            .addOnSuccessListener {
                executor.execute { database.userDao.insertUser(user) }
                completion()
            }
            .addOnFailureListener { completion() }
    }

    fun getUserById(userId: String, completion: (User?) -> Unit) {
        executor.execute {
            val localUser = database.userDao.getUserById(userId)
            if (localUser != null) {
                completion(localUser)
                return@execute
            }

            db.collection(USERS_COLLECTION)
                .document(userId)
                .get()
                .addOnSuccessListener { document ->
                    document.data?.let {
                        val user = User.fromJson(it)
                        executor.execute { database.userDao.insertUser(user) }
                        completion(user)
                    } ?: completion(null)
                }
                .addOnFailureListener { completion(null) }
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
            firebaseStorage.uploadImage(avatar, userAvatarPath(uid)) { avatarUrl ->
                updateUserDoc(uid, currentEmail, displayName, avatarUrl, completion)
            }
        } else {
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
                executor.execute { database.userDao.insertUser(user) }
                completion(true)
            }
            .addOnFailureListener { completion(false) }
    }

    // ===== FOLLOW / UNFOLLOW =====
    fun getSuggestedUsers(limit: Long = 30, completion: (List<User>) -> Unit) {
        val myId = getCurrentUserId()

        db.collection(USERS_COLLECTION)
            .limit(limit)
            .get()
            .addOnSuccessListener { snap ->
                val users = snap.documents
                    .mapNotNull { it.data?.let(User::fromJson) }
                    .filter { it.id != myId }
                completion(users)
            }
            .addOnFailureListener { completion(emptyList()) }
    }

    fun getFollowingIds(completion: (Set<String>) -> Unit) {
        val myId = getCurrentUserId() ?: run { completion(emptySet()); return }

        db.collection(USERS_COLLECTION)
            .document(myId)
            .collection("following")
            .get(Source.SERVER) // חשוב!!
            .addOnSuccessListener { snap ->
                completion(snap.documents.map { it.id }.toSet())
            }
            .addOnFailureListener { e ->
                android.util.Log.e("UserRepository", "getFollowingIds failed", e)
                completion(emptySet())
            }
    }

    fun toggleFollow(
        targetUserId: String,
        shouldFollow: Boolean,
        completion: (Boolean) -> Unit
    ) {
        val myId = getCurrentUserId() ?: run { completion(false); return }

        val followingRef = db.collection(USERS_COLLECTION)
            .document(myId)
            .collection("following")
            .document(targetUserId)

        val followerRef = db.collection(USERS_COLLECTION)
            .document(targetUserId)
            .collection("followers")
            .document(myId)

        db.runBatch { batch ->
            if (shouldFollow) {
                batch.set(
                    followingRef,
                    mapOf("createdAt" to FieldValue.serverTimestamp()),
                    SetOptions.merge()
                )
                batch.set(
                    followerRef,
                    mapOf("createdAt" to FieldValue.serverTimestamp()),
                    SetOptions.merge()
                )
            } else {
                batch.delete(followingRef)
                batch.delete(followerRef)
            }
        }.addOnSuccessListener { completion(true) }
            .addOnFailureListener { e ->
                android.util.Log.e("UserRepository", "toggleFollow failed", e)
                completion(false)
            }
    }

    fun listenFollowingIds(onUpdate: (Set<String>) -> Unit, onError: (Exception) -> Unit): ListenerRegistration? {
        val myId = getCurrentUserId() ?: return null

        return db.collection(USERS_COLLECTION)
            .document(myId)
            .collection("following")
            .addSnapshotListener { snap, e ->
                if (e != null) {
                    onError(e)
                    return@addSnapshotListener
                }
                val ids = snap?.documents?.map { it.id }?.toSet() ?: emptySet()
                onUpdate(ids)
            }
    }

    /**
     * Listen to followers list for a given user id.
     * We store followers under: users/{userId}/followers/{followerId}
     */
    fun listenFollowersIds(
        userId: String,
        onUpdate: (Set<String>) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration? {
        return db.collection(USERS_COLLECTION)
            .document(userId)
            .collection("followers")
            .addSnapshotListener { snap, e ->
                if (e != null) {
                    onError(e)
                    return@addSnapshotListener
                }
                val ids = snap?.documents?.map { it.id }?.toSet() ?: emptySet()
                onUpdate(ids)
            }
    }
}