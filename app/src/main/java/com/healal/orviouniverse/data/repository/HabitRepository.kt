package com.healal.orviouniverse.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.healal.orviouniverse.core.Resource
import com.healal.orviouniverse.data.model.Habit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class HabitRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private val userId get() = auth.currentUser?.uid

    fun getHabits(): Flow<Resource<List<Habit>>> = callbackFlow {
        trySend(Resource.Loading())
        if (userId == null) {
            trySend(Resource.Error("User not logged in"))
            close()
            return@callbackFlow
        }

        val subscription = firestore.collection("habits")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.message ?: "Error fetching data"))
                    return@addSnapshotListener
                }
                val habits = snapshot?.toObjects(Habit::class.java) ?: emptyList()
                trySend(Resource.Success(habits))
            }
        awaitClose { subscription.remove() }
    }.flowOn(Dispatchers.IO)

    fun addHabit(habit: Habit): Flow<Resource<Boolean>> = callbackFlow {
        trySend(Resource.Loading())
        val habitId = firestore.collection("habits").document().id
        val newHabit = habit.copy(id = habitId, userId = userId ?: "")

        firestore.collection("habits").document(habitId).set(newHabit)
            .addOnSuccessListener { trySend(Resource.Success(true)); close() }
            .addOnFailureListener { trySend(Resource.Error(it.message ?: "Failed")); close() }
        awaitClose()
    }.flowOn(Dispatchers.IO)


    suspend fun toggleHabit(habitId: String, completedDays: List<String>, newStreak: Int) {
        firestore.collection("habits").document(habitId)
            .update(
                "completedDays", completedDays,
                "streak", newStreak
            )
            .await()
    }

    fun deleteHabit(habitId: String): Flow<Resource<Boolean>> = callbackFlow {
        trySend(Resource.Loading())
        if (userId == null) {
            trySend(Resource.Error("User not logged in"))
            close()
            return@callbackFlow
        }

        firestore.collection("habits").document(habitId)
            .delete()
            .addOnSuccessListener {
                trySend(Resource.Success(true))
                close()
            }
            .addOnFailureListener {
                trySend(Resource.Error(it.message ?: "Delete failed"))
                close()
            }
        awaitClose()
    }.flowOn(Dispatchers.IO)
}