import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.example.mob_dev_portfolio.search.Trainer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("trainer_prefs")

// Datastore for saved trainers
class TrainerPreferences(context: Context) {
    private val dataStore = context.dataStore

    companion object {
        private val SAVED_TRAINERS_KEY = stringSetPreferencesKey("saved_trainers")
    }

    // Get saved trainers as a Flow
    val savedTrainers: Flow<Set<String>> = dataStore.data.map { preferences ->
        preferences[SAVED_TRAINERS_KEY] ?: emptySet()
    }

    // Save or remove a trainer
    suspend fun toggleTrainer(trainer: Trainer) {
        dataStore.edit { preferences ->
            val currentTrainers = preferences[SAVED_TRAINERS_KEY]?.toMutableSet() ?: mutableSetOf()
            if (trainer.name in currentTrainers) {
                currentTrainers.remove(trainer.name) // Remove if already saved
            } else {
                currentTrainers.add(trainer.name) // Add if not saved
            }
            preferences[SAVED_TRAINERS_KEY] = currentTrainers
        }
    }
}
