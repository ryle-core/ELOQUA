
package com.ryle.eloqua.Data

import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.FirebaseDatabase
import com.ryle.eloqua.Models.UserProfile

class UserRepository {

    companion object {
        private const val DATABASE_URL =
            "https://eloqua-97300-default-rtdb.europe-west1.firebasedatabase.app"
    }

    private val database = FirebaseDatabase
        .getInstance(DATABASE_URL)
        .reference
        .child("users")

    fun saveUserProfile(
        user: FirebaseUser,
        fullName: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        val profile = UserProfile(
            uid = user.uid,
            fullName = fullName.trim(),
            email = user.email ?: "",
            createdAt = System.currentTimeMillis()
        )

        database.child(user.uid)
            .child("profile")
            .setValue(profile)
            .addOnSuccessListener {
                onResult(Result.success(Unit))
            }
            .addOnFailureListener { error ->
                onResult(Result.failure(error))
            }
    }

    fun getUserProfile(
        uid: String,
        onResult: (Result<UserProfile?>) -> Unit
    ) {
        database.child(uid)
            .child("profile")
            .get()
            .addOnSuccessListener { snapshot ->
                val profile = snapshot.getValue(UserProfile::class.java)
                onResult(Result.success(profile))
            }
            .addOnFailureListener { error ->
                onResult(Result.failure(error))
            }
    }
}
