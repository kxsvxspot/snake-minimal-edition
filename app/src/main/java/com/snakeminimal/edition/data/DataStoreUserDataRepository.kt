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
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.snakeminimal.edition.domain.Account
import com.snakeminimal.edition.domain.ControlScheme
import com.snakeminimal.edition.domain.Economy
import com.snakeminimal.edition.domain.GameReport
import com.snakeminimal.edition.domain.GraphicsQuality
import com.snakeminimal.edition.domain.ItemCategory
import com.snakeminimal.edition.domain.Language
import com.snakeminimal.edition.domain.Progress
import com.snakeminimal.edition.domain.PurchaseResult
import com.snakeminimal.edition.domain.ReceiptCodec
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

    override suspend fun setLanguage(language: Language) = save { it[LANGUAGE] = language.name }

    override suspend fun setQuality(quality: GraphicsQuality) = save { it[QUALITY] = quality.name }

    override suspend fun settleGame(report: GameReport) = updateAccount { Economy.settle(it, report) }

    override suspend fun purchase(itemId: String): PurchaseResult {
        var result = PurchaseResult.UNKNOWN_ITEM
        updateAccount { account ->
            val (updated, outcome) = Economy.purchase(account, itemId)
            result = outcome
            updated
        }
        return result
    }

    override suspend fun equip(itemId: String) = updateAccount { Economy.equip(it, itemId) }

    override suspend fun unequip(category: ItemCategory) =
        updateAccount { Economy.unequip(it, category) }

    /** Lee, aplica la regla y escribe en una sola transacción. */
    private suspend fun updateAccount(change: (Account) -> Account) = save {
        it.write(change(it.toAccount()))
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
            language = Language.entries.firstOrNull { it.name == this[LANGUAGE] },
            quality = GraphicsQuality.entries.firstOrNull { it.name == this[QUALITY] }
                ?: defaults.quality,
            account = toAccount(),
        )
    }

    private fun Preferences.toAccount() = Account(
        coins = this[COINS] ?: 0,
        owned = this[OWNED] ?: emptySet(),
        equipped = ItemCategory.entries.mapNotNull { category ->
            this[equippedKey(category)]?.let { category to it }
        }.toMap(),
        // Las cuatro primeras claves son las de la versión 1: se conservan.
        progress = Progress(
            bestScore = this[BEST_SCORE] ?: 0,
            bestLevel = this[BEST_LEVEL] ?: 1,
            gamesPlayed = this[GAMES_PLAYED] ?: 0,
            totalFood = this[TOTAL_FOOD] ?: 0,
            gamesWon = this[GAMES_WON] ?: 0,
            coinsEarned = this[COINS_EARNED] ?: 0,
        ),
        receipts = ReceiptCodec.decode(this[RECEIPTS].orEmpty()),
    )

    private fun MutablePreferences.write(account: Account) {
        this[COINS] = account.coins
        this[OWNED] = account.owned
        ItemCategory.entries.forEach { category ->
            val id = account.equipped[category]
            if (id == null) {
                remove(equippedKey(category))
            } else {
                this[equippedKey(category)] = id
            }
        }
        val progress = account.progress
        this[BEST_SCORE] = progress.bestScore
        this[BEST_LEVEL] = progress.bestLevel
        this[GAMES_PLAYED] = progress.gamesPlayed
        this[TOTAL_FOOD] = progress.totalFood
        this[GAMES_WON] = progress.gamesWon
        this[COINS_EARNED] = progress.coinsEarned
        this[RECEIPTS] = ReceiptCodec.encode(account.receipts)
    }

    private fun equippedKey(category: ItemCategory) =
        stringPreferencesKey("equipped_" + category.name.lowercase())

    private companion object {
        val THEME = stringPreferencesKey("theme")
        val CONTROLS = stringPreferencesKey("controls")
        val LANGUAGE = stringPreferencesKey("language")
        val QUALITY = stringPreferencesKey("quality")
        val BEST_SCORE = intPreferencesKey("best_score")
        val BEST_LEVEL = intPreferencesKey("best_level")
        val GAMES_PLAYED = intPreferencesKey("games_played")
        val TOTAL_FOOD = intPreferencesKey("total_food")
        val GAMES_WON = intPreferencesKey("games_won")
        val COINS_EARNED = intPreferencesKey("coins_earned")
        val COINS = intPreferencesKey("coins")
        val OWNED = stringSetPreferencesKey("owned_items")
        val RECEIPTS = stringPreferencesKey("game_receipts")
    }
}
