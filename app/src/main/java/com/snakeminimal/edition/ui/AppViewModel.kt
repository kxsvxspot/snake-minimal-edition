package com.snakeminimal.edition.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.snakeminimal.edition.SnakeApplication
import com.snakeminimal.edition.domain.ControlScheme
import com.snakeminimal.edition.domain.ThemeOption
import com.snakeminimal.edition.domain.UserData
import com.snakeminimal.edition.domain.UserDataRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(private val repository: UserDataRepository) : ViewModel() {

    /** null mientras se lee del disco. */
    val userData: StateFlow<UserData?> = repository.userData
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun setTheme(theme: ThemeOption) {
        viewModelScope.launch { repository.setTheme(theme) }
    }

    fun setControls(controls: ControlScheme) {
        viewModelScope.launch { repository.setControls(controls) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as SnakeApplication
                AppViewModel(app.userDataRepository)
            }
        }
    }
}
