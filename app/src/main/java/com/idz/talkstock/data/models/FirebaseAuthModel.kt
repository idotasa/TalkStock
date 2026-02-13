package com.idz.talkstock.data.models

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.idz.talkstock.base.BooleanCompletion
import com.idz.talkstock.base.StringCompletion

class FirebaseAuthModel {

    private val auth = FirebaseAuth.getInstance()

    fun getCurrentUser(): FirebaseUser? {
        return auth.currentUser
    }

    fun isLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    fun signIn(email: String, password: String, completion: BooleanCompletion) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { completion(true) }
            .addOnFailureListener { completion(false) }
    }

    fun signUp(email: String, password: String, completion: StringCompletion) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                completion(result.user?.uid)
            }
            .addOnFailureListener {
                completion(null)
            }
    }

    fun signOut() {
        auth.signOut()
    }
}
