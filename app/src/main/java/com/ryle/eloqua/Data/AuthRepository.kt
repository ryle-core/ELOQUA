
package com.ryle.eloqua.Data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser

class AuthRepository(
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val userRepository: UserRepository = UserRepository()
) {

    fun register(
        name: String,
        email: String,
        password: String,
        onResult: (Result<FirebaseUser>) -> Unit
    ) {
        firebaseAuth.createUserWithEmailAndPassword(
            email.trim(),
            password
        ).addOnCompleteListener { task ->

            if (task.isSuccessful) {
                val user = firebaseAuth.currentUser

                if (user != null) {
                    userRepository.saveUserProfile(user, name) { result ->
                        result.fold(
                            onSuccess = {
                                onResult(Result.success(user))
                            },
                            onFailure = { error ->
                                onResult(Result.failure(error))
                            }
                        )
                    }
                } else {
                    onResult(
                        Result.failure(
                            Exception("Account created, but user details could not be loaded.")
                        )
                    )
                }
            } else {
                onResult(
                    Result.failure(
                        task.exception ?: Exception("Registration failed.")
                    )
                )
            }
        }
    }

    fun login(
        email: String,
        password: String,
        onResult: (Result<FirebaseUser>) -> Unit
    ) {
        firebaseAuth.signInWithEmailAndPassword(
            email.trim(),
            password
        ).addOnCompleteListener { task ->

            if (task.isSuccessful) {
                val user = firebaseAuth.currentUser

                if (user != null) {
                    onResult(Result.success(user))
                } else {
                    onResult(
                        Result.failure(
                            Exception("Unable to load your account.")
                        )
                    )
                }
            } else {
                onResult(
                    Result.failure(
                        task.exception ?: Exception("Login failed.")
                    )
                )
            }
        }
    }

    fun sendPasswordReset(
        email: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        firebaseAuth.sendPasswordResetEmail(
            email.trim()
        ).addOnCompleteListener { task ->

            if (task.isSuccessful) {
                onResult(Result.success(Unit))
            } else {
                onResult(
                    Result.failure(
                        task.exception ?: Exception("Password reset failed.")
                    )
                )
            }
        }
    }

    fun logout() {
        firebaseAuth.signOut()
    }

    fun getCurrentUser(): FirebaseUser? {
        return firebaseAuth.currentUser
    }

    fun isLoggedIn(): Boolean {
        return firebaseAuth.currentUser != null
    }
}
