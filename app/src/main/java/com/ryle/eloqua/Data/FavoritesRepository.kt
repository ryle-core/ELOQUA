package com.ryle.eloqua.Data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.ryle.eloqua.Models.FavoriteItem

class FavoritesRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()
) {

    private fun favoritesReference() =
        auth.currentUser?.uid?.let { uid ->
            database.reference
                .child("users")
                .child(uid)
                .child("favorites")
        }

    fun loadFavorites(
        onSuccess: (List<FavoriteItem>) -> Unit,
        onError: (String) -> Unit
    ) {
        val reference = favoritesReference()

        if (reference == null) {
            onError("Please sign in to access your favorites.")
            return
        }

        reference.addListenerForSingleValueEvent(
            object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val items = snapshot.children.mapNotNull {
                        it.getValue(FavoriteItem::class.java)
                    }

                    onSuccess(items)
                }

                override fun onCancelled(error: DatabaseError) {
                    onError(error.message)
                }
            }
        )
    }

    fun addFavorite(
        item: FavoriteItem,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        val reference = favoritesReference()

        if (reference == null) {
            onError("Please sign in to save favorites.")
            return
        }

        if (item.id.isBlank()) {
            onError("This favorite has an invalid ID.")
            return
        }

        reference.child(item.id)
            .setValue(item)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { exception ->
                onError(
                    exception.message ?: "Unable to save favorite."
                )
            }
    }

    fun removeFavorite(
        itemId: String,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        val reference = favoritesReference()

        if (reference == null) {
            onError("Please sign in to remove favorites.")
            return
        }

        if (itemId.isBlank()) {
            onError("Invalid favorite ID.")
            return
        }

        reference.child(itemId)
            .removeValue()
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { exception ->
                onError(
                    exception.message ?: "Unable to remove favorite."
                )
            }
    }
}
