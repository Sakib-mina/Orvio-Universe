package com.healal.orviouniverse.data.repository

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.healal.orviouniverse.core.Nodes
import com.healal.orviouniverse.core.Resource
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FocusRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    fun getUserCoins(uid: String) = firestore.collection(Nodes.USER).document(uid)

    suspend fun addFocusReward(uid: String): Resource<String> {
        return try {
            firestore.collection(Nodes.USER).document(uid)
                .update("coins", FieldValue.increment(100L))
                .await()
            Resource.Success("Congratulations! 100 coins added.")
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to add reward")
        }
    }

    fun listenToUserCoins(uid: String): Flow<Long> = callbackFlow {
        val subscription = firestore.collection(Nodes.USER).document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    val coins = snapshot.getLong("coins") ?: 0L
                    trySend(coins)
                }
            }
        awaitClose { subscription.remove() }
    }
}