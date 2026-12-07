package com.example.ui.prompter

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AppTheme
import com.example.data.local.PrompterSettings
import com.example.data.local.PrompterTextColor
import com.example.data.local.VideoQualityOption
import com.example.ui.theme.LocalStudioColors
import com.example.ui.theme.PoppinsFontFamily
import kotlin.math.roundToInt

@Composable
fun PrompterControlsOverlay(
    scriptTitle: String,
    isLandscape: Boolean,
    controlsVisible: Boolean,
    showSettings: Boolean,
    isScrolling: Boolean,
    isRecording: Boolean,
    recordingSeconds: Long,
    canFlipCamera: Boolean,
    settings: PrompterSettings,
    supportedQualities: Set<VideoQualityOption>,
    onBack: () -> Unit,
    onFlipCamera: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onResetToTop: () -> Unit,
    onRecordClick: () -> Unit,
    onToggleSettings: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onTextSizeChange: (Float) -> Unit,
    onDimChange: (Float) -> Unit,
    onMirrorToggle: (Boolean) -> Unit,
    onCountdownToggle: (Boolean) -> Unit,
    onTextColorSelect: (PrompterTextColor) -> Unit,
    onQualitySelect: (VideoQualityOption) -> Unit,
    onThemeSelect: (AppTheme) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val studioColors = LocalStudioColors.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Minimal live recording badge when controls auto-hide while recording
        AnimatedVisibility(
            visible = isRecording && !controlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopStart)
        ) {
            RecordingBadge(seconds = recordingSeconds)
        }

        // Full controls HUD
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(180)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Top bar
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("prompter_back_button"),
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = colorScheme.surface.copy(alpha = 0.85f),
                                contentColor = colorScheme.onBackground
                            )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.action_back)
                            )
                        }

                        if (isRecording) {
                            RecordingBadge(seconds = recordingSeconds)
                        } else {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colorScheme.surface.copy(alpha = 0.78f),
                                border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = 0.7f))
                            ) {
                                Text(
                                    text = scriptTitle,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (canFlipCamera) {
                            IconButton(
                                onClick = onFlipCamera,
                                enabled = !isRecording,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("prompter_flip_camera_button"),
                                colors = IconButtonDefaults.iconButtonColors(
                                    containerColor = colorScheme.surface.copy(alpha = 0.85f),
                                    contentColor = colorScheme.onBackground,
                                    disabledContainerColor = colorScheme.surface.copy(alpha = 0.45f),
                                    disabledContentColor = studioColors.textMuted
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Cameraswitch,
                                    contentDescription = stringResource(R.string.prompter_flip_camera)
                                )
                            }
                        }

                        IconButton(
                            onClick = onToggleSettings,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("prompter_settings_button"),
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = if (showSettings) colorScheme.primary else colorScheme.surface.copy(alpha = 0.85f),
                                contentColor = if (showSettings) colorScheme.onPrimary else colorScheme.onBackground
                            )
                        ) {
                            Icon(
                                imageVector = if (showSettings) Icons.Rounded.Close else Icons.Rounded.Tune,
                                contentDescription = stringResource(R.string.prompter_settings)
                            )
                        }
                    }
                }

                // Expandable Settings Panel
                AnimatedVisibility(
                    visible = showSettings,
                    enter = fadeIn(tween(180)) + slideInVertically { it / 4 },
                    exit = fadeOut(tween(180)) + slideOutVertically { it / 4 },
                    modifier = Modifier
                        .align(if (isLandscape) Alignment.CenterStart else Alignment.Center)
                        .padding(
                            top = 60.dp,
                            bottom = if (isLandscape) 72.dp else 110.dp,
                            end = if (isLandscape) 104.dp else 0.dp
                        )
                ) {
                    PrompterSettingsPanel(
                        settings = settings,
                        supportedQualities = supportedQualities,
                        isRecording = isRecording,
                        onSpeedChange = onSpeedChange,
                        onTextSizeChange = onTextSizeChange,
                        onDimChange = onDimChange,
                        onMirrorToggle = onMirrorToggle,
                        onCountdownToggle = onCountdownToggle,
                        onTextColorSelect = onTextColorSelect,
                        onQualitySelect = onQualitySelect,
                        onThemeSelect = onThemeSelect
                    )
                }

                // Large Red Record Button: right side in landscape, bottom center in portrait
                if (isLandscape) {
                    RecordButton(
                        isRecording = isRecording,
                        onClick = onRecordClick,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .testTag("prompter_record_button")
                    )

                    // Playback transport dock at bottom-center in landscape
                    PlaybackDock(
                        isScrolling = isScrolling,
                        scrollSpeed = settings.scrollSpeed,
                        onTogglePlayPause = onTogglePlayPause,
                        onResetToTop = onResetToTop,
                        onSpeedChange = onSpeedChange,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(end = 96.dp)
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        PlaybackDock(
                            isScrolling = isScrolling,
                            scrollSpeed = settings.scrollSpeed,
                            onTogglePlayPause = onTogglePlayPause,
                            onResetToTop = onResetToTop,
                            onSpeedChange = onSpeedChange
                        )

                        RecordButton(
                            isRecording = isRecording,
                            onClick = onRecordClick,
                            modifier = Modifier.testTag("prompter_record_button")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecordingBadge(seconds: Long) {
    val colorScheme = MaterialTheme.colorScheme
    val recordRed = LocalStudioColors.current.recordRed
    val infiniteTransition = rememberInfiniteTransition(label = "rec_dot")
    val dotAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rec_dot_alpha"
    )
    val mins = seconds / 60
    val secs = seconds % 60
    val formatted = String.format(java.util.Locale.US, "%02d:%02d", mins, secs)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colorScheme.background.copy(alpha = 0.85f),
        border = BorderStroke(1.5.dp, recordRed.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(recordRed.copy(alpha = dotAlpha), CircleShape)
            )
            Text(
                text = "REC $formatted",
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = colorScheme.onBackground
            )
        }
    }
}

@Composable
private fun RecordButton(
    isRecording: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val recordRed = LocalStudioColors.current.recordRed
    val innerSize by animateDpAsState(
        targetValue = if (isRecording) 30.dp else 58.dp,
        label = "record_inner_size"
    )
    val innerCorner by animateDpAsState(
        targetValue = if (isRecording) 8.dp else 29.dp,
        label = "record_inner_corner"
    )
    val description = if (isRecording) {
        stringResource(R.string.prompter_stop)
    } else {
        stringResource(R.string.prompter_record)
    }

    Box(
        modifier = modifier
            .size(78.dp)
            .clip(CircleShape)
            .background(colorScheme.background.copy(alpha = 0.65f))
            .border(width = 4.dp, color = colorScheme.onBackground, shape = CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(innerSize)
                .background(recordRed, RoundedCornerShape(innerCorner))
        )
    }
}

@Composable
private fun PlaybackDock(
    isScrolling: Boolean,
    scrollSpeed: Float,
    onTogglePlayPause: () -> Unit,
    onResetToTop: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        modifier = modifier.widthIn(max = 480.dp),
        shape = RoundedCornerShape(22.dp),
        color = colorScheme.surface.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconButton(
                onClick = onResetToTop,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("prompter_reset_button"),
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = colorScheme.surfaceVariant,
                    contentColor = colorScheme.onBackground
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Replay,
                    contentDescription = stringResource(R.string.prompter_reset)
                )
            }

            IconButton(
                onClick = onTogglePlayPause,
                modifier = Modifier
                    .size(52.dp)
                    .testTag("prompter_play_pause_button"),
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = colorScheme.primary,
                    contentColor = colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = if (isScrolling) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isScrolling) {
                        stringResource(R.string.prompter_pause)
                    } else {
                        stringResource(R.string.prompter_play)
                    },
                    modifier = Modifier.size(28.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.prompter_speed),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = String.format(java.util.Locale.US, "%.1fx", scrollSpeed / 56f),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        color = colorScheme.primary
                    )
                }
                Slider(
                    value = scrollSpeed,
                    onValueChange = onSpeedChange,
                    valueRange = 16f..180f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                        .testTag("prompter_speed_slider"),
                    colors = SliderDefaults.colors(
                        thumbColor = colorScheme.primary,
                        activeTrackColor = colorScheme.primary,
                        inactiveTrackColor = colorScheme.outline
                    )
                )
            }
        }
    }
}

@Composable
private fun PrompterSettingsPanel(
    settings: PrompterSettings,
    supportedQualities: Set<VideoQualityOption>,
    isRecording: Boolean,
    onSpeedChange: (Float) -> Unit,
    onTextSizeChange: (Float) -> Unit,
    onDimChange: (Float) -> Unit,
    onMirrorToggle: (Boolean) -> Unit,
    onCountdownToggle: (Boolean) -> Unit,
    onTextColorSelect: (PrompterTextColor) -> Unit,
    onQualitySelect: (VideoQualityOption) -> Unit,
    onThemeSelect: (AppTheme) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val studioColors = LocalStudioColors.current

    Surface(
        modifier = Modifier
            .widthIn(max = 460.dp)
            .heightIn(max = 430.dp)
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            ),
        shape = RoundedCornerShape(24.dp),
        color = colorScheme.surface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Scroll Speed Slider
            SettingSliderRow(
                label = stringResource(R.string.prompter_speed),
                valueLabel = String.format(java.util.Locale.US, "%.1fx", settings.scrollSpeed / 56f),
                value = settings.scrollSpeed,
                valueRange = 16f..180f,
                onValueChange = onSpeedChange,
                testTag = "settings_speed_slider"
            )

            // Text Size Slider (40..140 sp)
            SettingSliderRow(
                label = stringResource(R.string.prompter_text_size),
                valueLabel = "${settings.textSizeSp.roundToInt()} sp",
                value = settings.textSizeSp,
                valueRange = 40f..140f,
                onValueChange = onTextSizeChange,
                testTag = "settings_text_size_slider"
            )

            // Background Dimming Slider
            SettingSliderRow(
                label = stringResource(R.string.prompter_dimming),
                valueLabel = "${(settings.dimAlpha * 100).roundToInt()}%",
                value = settings.dimAlpha,
                valueRange = 0f..0.85f,
                onValueChange = onDimChange,
                testTag = "settings_dim_slider"
            )

            // Toggles: Mirror Text & 3-2-1 Countdown
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SettingToggleChip(
                    label = stringResource(R.string.prompter_mirror),
                    checked = settings.isMirrored,
                    onCheckedChange = onMirrorToggle,
                    modifier = Modifier.weight(1f),
                    testTag = "settings_mirror_toggle"
                )
                SettingToggleChip(
                    label = stringResource(R.string.prompter_countdown),
                    checked = settings.countdownEnabled,
                    onCheckedChange = onCountdownToggle,
                    modifier = Modifier.weight(1f),
                    testTag = "settings_countdown_toggle"
                )
            }

            // Text Color Selector (White, Yellow, Green)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.prompter_text_color),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PrompterTextColor.entries.forEach { option ->
                        val selected = settings.textColor == option
                        val labelRes = when (option) {
                            PrompterTextColor.WHITE -> R.string.color_white
                            PrompterTextColor.YELLOW -> R.string.color_yellow
                            PrompterTextColor.GREEN -> R.string.color_green
                        }
                        Surface(
                            onClick = { onTextColorSelect(option) },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("color_option_${option.name.lowercase()}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) colorScheme.primary.copy(alpha = 0.18f) else colorScheme.surfaceVariant,
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) colorScheme.primary else colorScheme.outline
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .background(option.color, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(labelRes),
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = colorScheme.onBackground
                                )
                            }
                        }
                    }
                }
            }

            // Video Quality Selector (720p, 1080p, 4K if supported)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.prompter_video_quality),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    VideoQualityOption.entries.forEach { quality ->
                        val supported = quality in supportedQualities
                        val selected = settings.videoQuality == quality
                        Surface(
                            onClick = { if (supported && !isRecording) onQualitySelect(quality) },
                            enabled = supported && !isRecording,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("quality_option_${quality.label.lowercase()}"),
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                selected -> colorScheme.primary
                                supported -> colorScheme.surfaceVariant
                                else -> colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            },
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (selected) colorScheme.primary else colorScheme.outline
                            )
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = quality.label,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = when {
                                        selected -> colorScheme.onPrimary
                                        supported -> colorScheme.onBackground
                                        else -> studioColors.textMuted
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // App Theme Selector (Amber Gold, Cyber Teal, Cobalt Pro)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.theme_select_title),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AppTheme.entries.forEach { theme ->
                        val selected = settings.appTheme == theme
                        val labelRes = when (theme) {
                            AppTheme.AMBER -> R.string.theme_amber
                            AppTheme.TEAL -> R.string.theme_teal
                            AppTheme.COBALT -> R.string.theme_cobalt
                        }
                        Surface(
                            onClick = { onThemeSelect(theme) },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("prompter_theme_option_${theme.name.lowercase()}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) theme.swatchColor.copy(alpha = 0.18f) else colorScheme.surfaceVariant,
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) theme.swatchColor else colorScheme.outline
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(11.dp)
                                        .background(theme.swatchColor, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = stringResource(labelRes),
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSliderRow(
    label: String,
    valueLabel: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    testTag: String
) {
    val colorScheme = MaterialTheme.colorScheme

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = colorScheme.onSurfaceVariant
            )
            Text(
                text = valueLabel,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = colorScheme.primary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
            colors = SliderDefaults.colors(
                thumbColor = colorScheme.primary,
                activeTrackColor = colorScheme.primary,
                inactiveTrackColor = colorScheme.outline
            )
        )
    }
}

@Composable
private fun SettingToggleChip(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        onClick = { onCheckedChange(!checked) },
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = colorScheme.surfaceVariant,
        border = BorderStroke(
            width = 1.dp,
            color = if (checked) colorScheme.primary else colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(6.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = colorScheme.onPrimary,
                    checkedTrackColor = colorScheme.primary,
                    uncheckedThumbColor = colorScheme.onSurfaceVariant,
                    uncheckedTrackColor = colorScheme.outline
                )
            )
        }
    }
}
