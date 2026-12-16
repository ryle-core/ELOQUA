package com.ryle.eloqua.Data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.ryle.eloqua.Models.CustomExpression

class CustomExpressionRepository {

    private val database = FirebaseDatabase.getInstance()
        .reference
        .child("customExpressions")

    private val auth = FirebaseAuth.getInstance()

    fun saveExpression(
        expression: CustomExpression,
        onResult: (Result<Unit>) -> Unit
    ) {
        val userId = auth.currentUser?.uid

        if (userId == null) {
            onResult(Result.failure(Exception("Please log in first.")))
            return
        }

        val expressionId = expression.id.ifBlank {
            database.child(userId).push().key
                ?: run {
                    onResult(Result.failure(Exception("Could not create picture ID.")))
                    return
                }
        }

        val savedExpression = expression.copy(
            id = expressionId,
            userId = userId,
            createdAt = if (expression.createdAt == 0L) {
                System.currentTimeMillis()
            } else {
                expression.createdAt
            }
        )

        database.child(userId)
            .child(expressionId)
            .setValue(savedExpression)
            .addOnSuccessListener {
                onResult(Result.success(Unit))
            }
            .addOnFailureListener { error ->
                onResult(Result.failure(error))
            }
    }

    fun getExpressions(
        onResult: (Result<List<CustomExpression>>) -> Unit
    ) {
        val userId = auth.currentUser?.uid

        if (userId == null) {
            onResult(Result.failure(Exception("Please log in first.")))
            return
        }

        database.child(userId)
            .get()
            .addOnSuccessListener { snapshot ->
                val expressions = snapshot.children.mapNotNull {
                    it.getValue(CustomExpression::class.java)
                }

                onResult(Result.success(expressions))
            }
            .addOnFailureListener { error ->
                onResult(Result.failure(error))
            }
    }

    fun deleteExpression(
        expressionId: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        val userId = auth.currentUser?.uid

        if (userId == null) {
            onResult(Result.failure(Exception("Please log in first.")))
            return
        }

        database.child(userId)
            .child(expressionId)
            .removeValue()
            .addOnSuccessListener {
                onResult(Result.success(Unit))
            }
            .addOnFailureListener { error ->
                onResult(Result.failure(error))
            }
    }
}
