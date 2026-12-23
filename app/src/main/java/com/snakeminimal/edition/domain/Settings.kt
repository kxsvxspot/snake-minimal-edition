package com.snakeminimal.edition.domain

import kotlinx.coroutines.flow.Flow

enum class ThemeOption { LIGHT, DARK, BURGUNDY }

enum class ControlScheme { JOYSTICK, ARROWS, SWIPE }

enum class Language(val tag: String) { SPANISH("es"), ENGLISH("en") }

enum class GraphicsQuality { LOW, MEDIUM, HIGH }

data class Progress(
    val bestScore: Int = 0,
    val bestLevel: Int = 1,
    val gamesPlayed: Int = 0,
    val totalFood: Int = 0,
    val gamesWon: Int = 0,
    val coinsEarned: Int = 0,
)

data class UserData(
    val theme: ThemeOption = ThemeOption.DARK,
    val controls: ControlScheme = ControlScheme.SWIPE,
    /** null: todavía no se eligió, se usa el idioma del sistema. */
    val language: Language? = null,
    val quality: GraphicsQuality = GraphicsQuality.MEDIUM,
    val account: Account = Account(),
)

interface UserDataRepository {
    val userData: Flow<UserData>
    suspend fun setTheme(theme: ThemeOption)
    suspend fun setControls(controls: ControlScheme)
    suspend fun setLanguage(language: Language)
    suspend fun setQuality(quality: GraphicsQuality)

    /** Seguro de repetir: nunca premia dos veces lo mismo. */
    suspend fun settleGame(report: GameReport)
    suspend fun purchase(itemId: String): PurchaseResult
    suspend fun equip(itemId: String)
    suspend fun unequip(category: ItemCategory)
}
