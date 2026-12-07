package com.example.data.local

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CobaltAccent
import com.example.ui.theme.PrompterGreen
import com.example.ui.theme.PrompterYellow
import com.example.ui.theme.TealAccent
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.prompterDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "beleprompter_settings"
)

enum class AppTheme(val swatchColor: Color) {
    AMBER(AmberAccent),
    TEAL(TealAccent),
    COBALT(CobaltAccent)
}

enum class PrompterTextColor(val color: Color) {
    WHITE(TextPrimary),
    YELLOW(PrompterYellow),
    GREEN(PrompterGreen)
}

enum class VideoQualityOption(val label: String) {
    HD_720P("720p"),
    FHD_1080P("1080p"),
    UHD_4K("4K")
}

data class PrompterSettings(
    val appTheme: AppTheme = AppTheme.AMBER,
    val scrollSpeed: Float = 56f,
    val textSizeSp: Float = 64f,
    val dimAlpha: Float = 0.45f,
    val isMirrored: Boolean = false,
    val countdownEnabled: Boolean = true,
    val textColor: PrompterTextColor = PrompterTextColor.WHITE,
    val videoQuality: VideoQualityOption = VideoQualityOption.FHD_1080P,
    val useFrontCamera: Boolean = true
)

class PrompterPreferencesRepository(private val context: Context) {

    private object Keys {
        val APP_THEME = stringPreferencesKey("app_theme")
        val SCROLL_SPEED = floatPreferencesKey("scroll_speed")
        val TEXT_SIZE_SP = floatPreferencesKey("text_size_sp")
        val DIM_ALPHA = floatPreferencesKey("dim_alpha")
        val IS_MIRRORED = booleanPreferencesKey("is_mirrored")
        val COUNTDOWN_ENABLED = booleanPreferencesKey("countdown_enabled")
        val TEXT_COLOR = stringPreferencesKey("text_color")
        val VIDEO_QUALITY = stringPreferencesKey("video_quality")
        val USE_FRONT_CAMERA = booleanPreferencesKey("use_front_camera")
    }

    val settings: Flow<PrompterSettings> = context.prompterDataStore.data.map { prefs ->
        PrompterSettings(
            appTheme = prefs[Keys.APP_THEME]?.let { raw ->
                AppTheme.entries.firstOrNull { it.name == raw }
            } ?: AppTheme.AMBER,
            scrollSpeed = (prefs[Keys.SCROLL_SPEED] ?: 56f).coerceIn(16f, 180f),
            textSizeSp = (prefs[Keys.TEXT_SIZE_SP] ?: 64f).coerceIn(40f, 140f),
            dimAlpha = (prefs[Keys.DIM_ALPHA] ?: 0.45f).coerceIn(0f, 0.85f),
            isMirrored = prefs[Keys.IS_MIRRORED] ?: false,
            countdownEnabled = prefs[Keys.COUNTDOWN_ENABLED] ?: true,
            textColor = prefs[Keys.TEXT_COLOR]?.let { raw ->
                PrompterTextColor.entries.firstOrNull { it.name == raw }
            } ?: PrompterTextColor.WHITE,
            videoQuality = prefs[Keys.VIDEO_QUALITY]?.let { raw ->
                VideoQualityOption.entries.firstOrNull { it.name == raw }
            } ?: VideoQualityOption.FHD_1080P,
            useFrontCamera = prefs[Keys.USE_FRONT_CAMERA] ?: true
        )
    }

    suspend fun setAppTheme(theme: AppTheme) {
        context.prompterDataStore.edit { it[Keys.APP_THEME] = theme.name }
    }

    suspend fun setScrollSpeed(speed: Float) {
        context.prompterDataStore.edit { it[Keys.SCROLL_SPEED] = speed.coerceIn(16f, 180f) }
    }

    suspend fun setTextSizeSp(sizeSp: Float) {
        context.prompterDataStore.edit { it[Keys.TEXT_SIZE_SP] = sizeSp.coerceIn(40f, 140f) }
    }

    suspend fun setDimAlpha(alpha: Float) {
        context.prompterDataStore.edit { it[Keys.DIM_ALPHA] = alpha.coerceIn(0f, 0.85f) }
    }

    suspend fun setMirrored(mirrored: Boolean) {
        context.prompterDataStore.edit { it[Keys.IS_MIRRORED] = mirrored }
    }

    suspend fun setCountdownEnabled(enabled: Boolean) {
        context.prompterDataStore.edit { it[Keys.COUNTDOWN_ENABLED] = enabled }
    }

    suspend fun setTextColor(color: PrompterTextColor) {
        context.prompterDataStore.edit { it[Keys.TEXT_COLOR] = color.name }
    }

    suspend fun setVideoQuality(quality: VideoQualityOption) {
        context.prompterDataStore.edit { it[Keys.VIDEO_QUALITY] = quality.name }
    }

    suspend fun setUseFrontCamera(useFront: Boolean) {
        context.prompterDataStore.edit { it[Keys.USE_FRONT_CAMERA] = useFront }
    }
}
