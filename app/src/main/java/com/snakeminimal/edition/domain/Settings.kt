package com.snakeminimal.edition.domain

import kotlinx.coroutines.flow.Flow

enum class ThemeOption { LIGHT, DARK, BURGUNDY }

enum class ControlScheme { JOYSTICK, ARROWS, SWIPE }

data class Progress(
    val bestScore: Int = 0,
    val bestLevel: Int = 1,
    val gamesPlayed: Int = 0,
    val totalFood: Int = 0,
)

data class UserData(
    val theme: ThemeOption = ThemeOption.DARK,
    val controls: ControlScheme = ControlScheme.SWIPE,
    val progress: Progress = Progress(),
)

interface UserDataRepository {
    val userData: Flow<UserData>
    suspend fun setTheme(theme: ThemeOption)
    suspend fun setControls(controls: ControlScheme)
    suspend fun recordGame(score: Int, level: Int, foodEaten: Int)
}
