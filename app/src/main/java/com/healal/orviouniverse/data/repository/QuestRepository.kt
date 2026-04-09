package com.healal.orviouniverse.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import com.healal.orviouniverse.data.model.Quest
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class QuestRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private val userId get() = auth.currentUser?.uid ?: ""

    fun getQuests() = firestore.collection("quests")
        .whereEqualTo("userId", userId)
        .snapshots()

    suspend fun addQuest(quest: Quest) {
        val doc = firestore.collection("quests").document()
        val finalQuest = quest.copy(id = doc.id, userId = userId)
        doc.set(finalQuest).await()
    }

    suspend fun updateQuest(quest: Quest) {
        if (quest.id.isNotEmpty()) {
            firestore.collection("quests").document(quest.id)
                .set(quest).await()
        }
    }

    suspend fun deleteQuest(questId: String) {
        if (questId.isNotEmpty()) {
            firestore.collection("quests").document(questId)
                .delete().await()
        }
    }
}