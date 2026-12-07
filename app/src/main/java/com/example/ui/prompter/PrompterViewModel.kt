package com.example.ui.prompter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.PrompterPreferencesRepository
import com.example.data.local.PrompterSettings
import com.example.data.local.PrompterTextColor
import com.example.data.local.ScriptEntity
import com.example.data.local.VideoQualityOption
import com.example.data.repository.ScriptRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PrompterViewModel(
    private val scriptId: Long,
    private val scriptRepository: ScriptRepository,
    private val prefsRepository: PrompterPreferencesRepository
) : ViewModel() {

    private val _script = MutableStateFlow<ScriptEntity?>(null)
    val script: StateFlow<ScriptEntity?> = _script.asStateFlow()

    val settings: StateFlow<PrompterSettings> = prefsRepository.settings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PrompterSettings()
        )

    private val _supportedQualities = MutableStateFlow(
        setOf(VideoQualityOption.HD_720P, VideoQualityOption.FHD_1080P)
    )
    val supportedQualities: StateFlow<Set<VideoQualityOption>> = _supportedQualities.asStateFlow()

    init {
        viewModelScope.launch {
            _script.value = scriptRepository.getScriptById(scriptId)
        }
    }

    fun updateSupportedQualities(supported: Set<VideoQualityOption>) {
        _supportedQualities.value = supported
        val currentQuality = settings.value.videoQuality
        if (currentQuality !in supported) {
            val fallback = when {
                VideoQualityOption.FHD_1080P in supported -> VideoQualityOption.FHD_1080P
                VideoQualityOption.HD_720P in supported -> VideoQualityOption.HD_720P
                else -> supported.firstOrNull() ?: VideoQualityOption.HD_720P
            }
            setVideoQuality(fallback)
        }
    }

    fun setAppTheme(theme: com.example.data.local.AppTheme) {
        viewModelScope.launch { prefsRepository.setAppTheme(theme) }
    }

    fun setScrollSpeed(speed: Float) {
        viewModelScope.launch { prefsRepository.setScrollSpeed(speed) }
    }

    fun setTextSizeSp(sizeSp: Float) {
        viewModelScope.launch { prefsRepository.setTextSizeSp(sizeSp) }
    }

    fun setDimAlpha(alpha: Float) {
        viewModelScope.launch { prefsRepository.setDimAlpha(alpha) }
    }

    fun setMirrored(mirrored: Boolean) {
        viewModelScope.launch { prefsRepository.setMirrored(mirrored) }
    }

    fun setCountdownEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setCountdownEnabled(enabled) }
    }

    fun setTextColor(color: PrompterTextColor) {
        viewModelScope.launch { prefsRepository.setTextColor(color) }
    }

    fun setVideoQuality(quality: VideoQualityOption) {
        viewModelScope.launch { prefsRepository.setVideoQuality(quality) }
    }

    fun toggleCameraLens() {
        viewModelScope.launch {
            prefsRepository.setUseFrontCamera(!settings.value.useFrontCamera)
        }
    }

    class Factory(
        private val scriptId: Long,
        private val scriptRepository: ScriptRepository,
        private val prefsRepository: PrompterPreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PrompterViewModel(scriptId, scriptRepository, prefsRepository) as T
        }
    }
}
