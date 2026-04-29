import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.tourDataStore by preferencesDataStore(name = "tour_prefs")

private val KEY_TOUR_DONE = booleanPreferencesKey("tour_completed")
private val KEY_TOUR_SKIPPED = booleanPreferencesKey("tour_skipped")

fun tourShouldShowDialog(context: Context): Flow<Boolean> =
    context.tourDataStore.data.map { prefs ->
        val done = prefs[KEY_TOUR_DONE] ?: false
        val skipped = prefs[KEY_TOUR_SKIPPED] ?: false
        !done && !skipped
    }

suspend fun markTourCompleted(context: Context) {
    context.tourDataStore.edit {
        it[KEY_TOUR_DONE] = true
        it[KEY_TOUR_SKIPPED] = false
    }
}

suspend fun markTourSkipped(context: Context) {
    context.tourDataStore.edit {
        it[KEY_TOUR_SKIPPED] = true
    }
}
