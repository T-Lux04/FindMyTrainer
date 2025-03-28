package com.example.mob_dev_portfolio.search

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class TrainerRepository {

    private val db = FirebaseFirestore.getInstance()

    // Function to fetch all trainers from Firebase
    suspend fun fetchTrainers(): List<Trainer> {
        return try {
            val result = db.collection("users")
                .whereEqualTo("role", "Trainer")
                .get()
                .await()

            val trainersList = mutableListOf<Trainer>()
            for (document in result) {
                val trainer = Trainer.fromDocument(document)
                trainersList.add(trainer)
            }
            trainersList
        } catch (e: Exception) {
            // Handle the error if the fetch fails
            Log.e("TrainerRepository", "Error fetching trainers: ${e.message}", e)
            emptyList<Trainer>()
        }
    }
}
