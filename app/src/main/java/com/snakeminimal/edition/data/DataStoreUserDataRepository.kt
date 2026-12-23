package com.snakeminimal.edition.data

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.snakeminimal.edition.domain.ControlScheme
import com.snakeminimal.edition.domain.Progress
import com.snakeminimal.edition.domain.ThemeOption
import com.snakeminimal.edition.domain.UserData
import com.snakeminimal.edition.domain.UserDataRepository
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "snake_user_data",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

class DataStoreUserDataRepository(private val context: Context) : UserDataRepository {

    override val userData: Flow<UserData> = context.dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { it.toUserData() }

    override suspend fun setTheme(theme: ThemeOption) = save { it[THEME] = theme.name }

    override suspend fun setControls(controls: ControlScheme) = save { it[CONTROLS] = controls.name }

    override suspend fun recordGame(score: Int, level: Int, foodEaten: Int) = save {
        it[BEST_SCORE] = maxOf(it[BEST_SCORE] ?: 0, score)
        it[BEST_LEVEL] = maxOf(it[BEST_LEVEL] ?: 1, level)
        it[GAMES_PLAYED] = (it[GAMES_PLAYED] ?: 0) + 1
        it[TOTAL_FOOD] = (it[TOTAL_FOOD] ?: 0) + foodEaten
    }

    private suspend fun save(change: (MutablePreferences) -> Unit) {
        try {
            context.dataStore.edit { change(it) }
        } catch (error: IOException) {
            Log.w("UserData", "No se pudo guardar", error)
        }
    }

    private fun Preferences.toUserData(): UserData {
        val defaults = UserData()
        return UserData(
            theme = ThemeOption.entries.firstOrNull { it.name == this[THEME] } ?: defaults.theme,
            controls = ControlScheme.entries.firstOrNull { it.name == this[CONTROLS] }
                ?: defaults.controls,
            progress = Progress(
                bestScore = this[BEST_SCORE] ?: 0,
                bestLevel = this[BEST_LEVEL] ?: 1,
                gamesPlayed = this[GAMES_PLAYED] ?: 0,
                totalFood = this[TOTAL_FOOD] ?: 0,
            ),
        )
    }

    private companion object {
        val THEME = stringPreferencesKey("theme")
        val CONTROLS = stringPreferencesKey("controls")
        val BEST_SCORE = intPreferencesKey("best_score")
        val BEST_LEVEL = intPreferencesKey("best_level")
        val GAMES_PLAYED = intPreferencesKey("games_played")
        val TOTAL_FOOD = intPreferencesKey("total_food")
    }
}
