package com.example.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppTheme
import com.example.data.local.PrompterPreferencesRepository
import com.example.data.local.ScriptEntity
import com.example.data.repository.ScriptRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    private val scriptRepository: ScriptRepository,
    private val prefsRepository: PrompterPreferencesRepository
) : ViewModel() {

    val scripts: StateFlow<List<ScriptEntity>> = scriptRepository.allScripts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val appTheme: StateFlow<AppTheme> = prefsRepository.settings
        .map { it.appTheme }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppTheme.AMBER
        )

    fun setAppTheme(theme: AppTheme) {
        viewModelScope.launch {
            prefsRepository.setAppTheme(theme)
        }
    }

    fun deleteScript(id: Long) {
        viewModelScope.launch {
            scriptRepository.deleteScript(id)
        }
    }

    fun addStarterScript() {
        viewModelScope.launch {
            scriptRepository.saveScript(
                id = null,
                title = "Welcome Take",
                content = """
                    Hey everyone, welcome back to the studio!

                    Today we are testing Beleprompter right on our phone. Notice how the text glides smoothly up past the reading line so your eyes stay locked right on the camera lens.

                    You can adjust the scroll speed, bump the text size up to 140 sp for reading from across the room, dim the background, or mirror the text for a glass rig.

                    Tap anywhere to hide the controls, hit record, and nail it in one take!
                """.trimIndent()
            )
        }
    }

    class Factory(
        private val scriptRepository: ScriptRepository,
        private val prefsRepository: PrompterPreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(scriptRepository, prefsRepository) as T
        }
    }
}
