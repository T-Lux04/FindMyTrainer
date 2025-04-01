import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.example.mob_dev_portfolio.search.Trainer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.Serializable

val Context.backupDataStore by preferencesDataStore(name = "trainer_backup")


class BackupTrainerPreferences(private val context: Context) {

    companion object {
        val TRAINER_LIST_KEY = stringPreferencesKey("trainer_list") // Store JSON
    }

    // Save Trainers List (as JSON String)
    suspend fun saveTrainers(trainers: List<Trainer>) {
        val jsonString = Json.encodeToString(ListSerializer(Trainer.serializer()), trainers) // Convert list to JSON
        context.backupDataStore.edit { preferences ->
            preferences[TRAINER_LIST_KEY] = jsonString
        }
    }

    // Retrieve Trainers List
    val trainersFlow: Flow<List<Trainer>> = context.backupDataStore.data.map { preferences ->
        val jsonString = preferences[TRAINER_LIST_KEY] ?: "[]"
        Json.decodeFromString(ListSerializer(Trainer.serializer()), jsonString) // Convert back to List<Trainer>
    }
}
