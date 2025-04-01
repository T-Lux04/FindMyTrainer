//package com.example.mob_dev_portfolio.search
//
//import android.util.Log
//import com.google.firebase.firestore.FirebaseFirestore
//import kotlinx.coroutines.tasks.await
//
//class TrainerRepository {
//
//    private val db = FirebaseFirestore.getInstance()
//
//    // Function to fetch all trainers from Firebase
//    suspend fun fetchTrainers(): List<Trainer> {
//        return try {
//            val result = db.collection("users")
//                .whereEqualTo("role", "Trainer")
//                .get()
//                .await()
//
//            val trainersList = mutableListOf<Trainer>()
//            for (document in result) {
//                val trainer = Trainer.fromDocument(document)
//                trainersList.add(trainer)
//            }
//            trainersList
//        } catch (e: Exception) {
//            // Handle the error if the fetch fails
//            Log.e("TrainerRepository", "Error fetching trainers: ${e.message}", e)
//            emptyList<Trainer>()
//        }
//    }
//}
package com.example.mob_dev_portfolio.search

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import backupDataStore
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString

class TrainerRepository(private val context: Context) {

    private val db = FirebaseFirestore.getInstance()

    // DataStore for storing trainers in case of failure in Firebase fetching
    private val Context.trainerDataStore: DataStore<Preferences> by preferencesDataStore(name = "trainer_data")

    // Function to fetch all trainers
    suspend fun fetchTrainers(): List<Trainer> {
        return try {
            // Try fetching from Firebase first
            val trainersFromFirebase = fetchTrainersFromFirebase()
            Log.d("trainerFromFirebase", "$trainersFromFirebase")
            trainersFromFirebase.ifEmpty {
                // If Firebase fails, fetch from DataStore
                val trainersFromDataStore = fetchTrainersFromDataStore()
                Log.d("trainerFromDataStore", "$trainersFromFirebase")

                trainersFromDataStore.ifEmpty {
                    // If both Firebase and DataStore fail, return an empty list
                    emptyList()
                }
            }
        } catch (e: Exception) {
            // Log any errors that occur during the fetching process
            Log.e("TrainerRepository", "Error fetching trainers: ${e.message}", e)
            emptyList()
        }
    }

    // Function to fetch trainers from Firebase
    private suspend fun fetchTrainersFromFirebase(): List<Trainer> {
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
            // Save the fetched data to DataStore for future use
//            saveTrainersToDataStore(trainersList)
            trainersList
        } catch (e: Exception) {
            Log.e("TrainerRepository", "Error fetching trainers from Firebase: ${e.message}", e)
            emptyList()
        }
    }

    // Function to fetch trainers from DataStore
    private suspend fun fetchTrainersFromDataStore(): List<Trainer> {
        return try {
            Log.d("testfetch", "test")
            // Read the stored trainers as JSON from DataStore
            val preferences = context.backupDataStore.data.first()
            Log.d("testfetch", "Preferences retrieved: $preferences")
            val trainersJson = preferences[BackupTrainerPreferences.TRAINER_LIST_KEY] ?: return emptyList()
            // Deserialize the JSON string back into a list of Trainer objects
            Log.d("trainersData", "$trainersJson")
            Json.decodeFromString(trainersJson)

        } catch (e: Exception) {
            Log.e("TrainerRepository", "Error fetching trainers from DataStore: ${e.message}", e)
            emptyList()
        }
    }

    // Function to save trainers list to DataStore
//    private suspend fun saveTrainersToDataStore(trainers: List<Trainer>) {
//        withContext(Dispatchers.IO) {
//            try {
//                val trainersJson = Json.encodeToString(trainers)
//                context.trainerDataStore.edit { preferences ->
//                    preferences[PreferencesKeys.TRAINERS] = trainersJson
//                }
//            } catch (e: Exception) {
//                Log.e("TrainerRepository", "Error saving trainers to DataStore: ${e.message}", e)
//            }
//        }
//    }

}
