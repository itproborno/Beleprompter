package com.example.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.AppTheme
import com.example.data.local.ScriptEntity
import com.example.data.local.countWords
import com.example.data.local.estimateReadingMinutes
import com.example.ui.theme.LocalStudioColors
import com.example.ui.theme.PoppinsFontFamily
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onCreateNewScript: () -> Unit,
    onEditScript: (Long) -> Unit,
    onStartPrompter: (Long) -> Unit
) {
    val scripts by viewModel.scripts.collectAsStateWithLifecycle()
    val currentTheme by viewModel.appTheme.collectAsStateWithLifecycle()
    var scriptToDelete by remember { mutableStateOf<ScriptEntity?>(null) }
    var showThemePicker by remember { mutableStateOf(false) }

    val colorScheme = MaterialTheme.colorScheme
    val studioColors = LocalStudioColors.current

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colorScheme.primary.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.18f, 0f),
                        radius = size.maxDimension * 0.55f
                    ),
                    radius = size.maxDimension * 0.55f,
                    center = Offset(size.width * 0.18f, 0f)
                )
            }
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        val isLandscape = maxWidth > maxHeight
        val columns = if (isLandscape && maxWidth >= 600.dp) 2 else 1

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            HomeHeader(
                isLandscape = isLandscape,
                scriptCount = scripts.size,
                showThemePicker = showThemePicker,
                onToggleThemePicker = { showThemePicker = !showThemePicker },
                onCreateNewScript = onCreateNewScript
            )

            AnimatedVisibility(
                visible = showThemePicker,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                ThemeSelectorBanner(
                    currentTheme = currentTheme,
                    onSelectTheme = { theme ->
                        viewModel.setAppTheme(theme)
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (scripts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        EmptyScriptsState(
                            onCreateNewScript = onCreateNewScript,
                            onTrySampleScript = { viewModel.addStarterScript() }
                        )
                        CreatorCreditCard(
                            modifier = Modifier
                                .widthIn(max = 420.dp)
                                .padding(bottom = 16.dp)
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = if (isLandscape) 24.dp else 104.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(scripts, key = { it.id }) { script ->
                        ScriptCard(
                            script = script,
                            onClick = { onEditScript(script.id) },
                            onStartPrompter = { onStartPrompter(script.id) },
                            onDeleteClick = { scriptToDelete = script }
                        )
                    }

                    item(span = { GridItemSpan(columns) }) {
                        Spacer(modifier = Modifier.height(4.dp))
                        CreatorCreditCard(modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = !isLandscape && scripts.isNotEmpty(),
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Button(
                onClick = onCreateNewScript,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .height(58.dp)
                    .testTag("new_script_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorScheme.primary,
                    contentColor = colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.home_new_script),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp
                )
            }
        }
    }

    scriptToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { scriptToDelete = null },
            containerColor = colorScheme.surfaceVariant,
            titleContentColor = colorScheme.onBackground,
            textContentColor = colorScheme.onSurfaceVariant,
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    text = stringResource(R.string.home_delete_title),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.home_delete_message, target.title),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteScript(target.id)
                        scriptToDelete = null
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("confirm_delete_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = studioColors.recordRed,
                        contentColor = colorScheme.onBackground
                    )
                ) {
                    Text(
                        text = stringResource(R.string.action_delete),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { scriptToDelete = null },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(
                        text = stringResource(R.string.action_cancel),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }
        )
    }
}

@Composable
private fun HomeHeader(
    isLandscape: Boolean,
    scriptCount: Int,
    showThemePicker: Boolean,
    onToggleThemePicker: () -> Unit,
    onCreateNewScript: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.weight(1f)
        ) {
            BeleprompterCircleLogo(modifier = Modifier.size(50.dp))
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 25.sp,
                    color = colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.app_tagline),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.5.sp,
                    color = colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconButton(
                onClick = onToggleThemePicker,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("theme_switcher_button"),
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = if (showThemePicker) colorScheme.primary else colorScheme.surfaceVariant,
                    contentColor = if (showThemePicker) colorScheme.onPrimary else colorScheme.primary
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = stringResource(R.string.theme_button_desc)
                )
            }

            if (isLandscape) {
                Button(
                    onClick = onCreateNewScript,
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("new_script_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.primary,
                        contentColor = colorScheme.onPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.home_new_script),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                }
            } else if (scriptCount > 0) {
                Surface(
                    shape = CircleShape,
                    color = colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, colorScheme.outline)
                ) {
                    Text(
                        text = scriptCount.toString(),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeSelectorBanner(
    currentTheme: AppTheme,
    onSelectTheme: (AppTheme) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp),
        shape = RoundedCornerShape(20.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.theme_select_title),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AppTheme.entries.forEach { theme ->
                    val selected = theme == currentTheme
                    val labelRes = when (theme) {
                        AppTheme.AMBER -> R.string.theme_amber
                        AppTheme.TEAL -> R.string.theme_teal
                        AppTheme.COBALT -> R.string.theme_cobalt
                    }

                    Surface(
                        onClick = { onSelectTheme(theme) },
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("theme_option_${theme.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) {
                            theme.swatchColor.copy(alpha = 0.18f)
                        } else {
                            colorScheme.surfaceVariant
                        },
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) theme.swatchColor else colorScheme.outline
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .background(theme.swatchColor, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = colorScheme.background,
                                        modifier = Modifier.size(10.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(labelRes),
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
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

@Composable
private fun BeleprompterCircleLogo(modifier: Modifier = Modifier) {
    val accent = MaterialTheme.colorScheme.primary
    val surfaceElevated = MaterialTheme.colorScheme.surfaceVariant
    val bg = MaterialTheme.colorScheme.background
    val onBg = MaterialTheme.colorScheme.onBackground
    val recRed = LocalStudioColors.current.recordRed

    Canvas(modifier = modifier) {
        val r = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        // Outer circular dark disc with subtle metallic ring
        drawCircle(
            color = surfaceElevated,
            radius = r,
            center = center
        )

        // Subtle aperture segments around the outer bezel
        val apertureRadius = r * 0.72f
        for (i in 0 until 6) {
            val angleRad = Math.toRadians((i * 60).toDouble())
            val start = Offset(
                center.x + (apertureRadius * cos(angleRad)).toFloat(),
                center.y + (apertureRadius * sin(angleRad)).toFloat()
            )
            val endAngle = Math.toRadians((i * 60 + 38).toDouble())
            val end = Offset(
                center.x + (r * 0.90f * cos(endAngle)).toFloat(),
                center.y + (r * 0.90f * sin(endAngle)).toFloat()
            )
            drawLine(
                color = onBg.copy(alpha = 0.14f),
                start = start,
                end = end,
                strokeWidth = size.minDimension * 0.03f,
                cap = StrokeCap.Round
            )
        }

        // Inner obsidian lens core
        drawCircle(
            color = bg,
            radius = r * 0.68f,
            center = center
        )

        // Glowing accent outer ring
        drawCircle(
            color = accent,
            radius = r * 0.92f,
            center = center,
            style = Stroke(width = size.minDimension * 0.07f)
        )

        // Three centered teleprompter bars
        val barH = size.height * 0.065f
        val topW = size.width * 0.28f
        val midW = size.width * 0.40f
        val botW = size.width * 0.24f

        drawRoundRect(
            color = onBg,
            topLeft = Offset(center.x - topW / 2f, center.y - barH * 2.2f),
            size = Size(topW, barH),
            cornerRadius = CornerRadius(barH, barH)
        )
        drawRoundRect(
            color = onBg,
            topLeft = Offset(center.x - midW / 2f, center.y - barH * 0.5f),
            size = Size(midW, barH),
            cornerRadius = CornerRadius(barH, barH)
        )
        drawRoundRect(
            color = onBg,
            topLeft = Offset(center.x - botW / 2f, center.y + barH * 1.2f),
            size = Size(botW, barH),
            cornerRadius = CornerRadius(barH, barH)
        )

        // Red recording dot inside top-right ring
        drawCircle(
            color = recRed,
            radius = r * 0.12f,
            center = Offset(center.x + r * 0.50f, center.y - r * 0.50f)
        )
    }
}

@Composable
private fun CreatorCreditCard(modifier: Modifier = Modifier) {
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        modifier = modifier.testTag("creator_credit_card"),
        shape = RoundedCornerShape(18.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(colorScheme.primary.copy(alpha = 0.16f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.creator_credit_name),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.creator_credit_sub),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun ScriptCard(
    script: ScriptEntity,
    onClick: () -> Unit,
    onStartPrompter: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val studioColors = LocalStudioColors.current
    val words = remember(script.content) { countWords(script.content) }
    val minutes = remember(words) { estimateReadingMinutes(words) }
    val previewText = remember(script.content) {
        script.content.trim().replace(Regex("\\s+"), " ")
    }

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("script_card_${script.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
        border = BorderStroke(1.dp, colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = script.title,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colorScheme.primary.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = stringResource(R.string.home_words_count, words),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = colorScheme.primary
                        )
                    }
                    if (minutes > 0) {
                        Text(
                            text = stringResource(R.string.home_read_time, minutes),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = studioColors.textMuted
                        )
                    }
                }

                if (previewText.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = previewText,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("delete_script_${script.id}"),
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = colorScheme.surfaceVariant,
                        contentColor = studioColors.recordRed
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.action_delete)
                    )
                }

                IconButton(
                    onClick = onStartPrompter,
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("play_script_${script.id}"),
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = colorScheme.primary,
                        contentColor = colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(R.string.action_start_prompter),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyScriptsState(
    onCreateNewScript: () -> Unit,
    onTrySampleScript: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .widthIn(max = 420.dp)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .background(colorScheme.primary.copy(alpha = 0.14f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.VideoCall,
                contentDescription = null,
                tint = colorScheme.primary,
                modifier = Modifier.size(38.dp)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = stringResource(R.string.home_empty_title),
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 24.sp,
            color = colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.home_empty_subtitle),
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            lineHeight = 22.sp,
            color = colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(22.dp))

        Button(
            onClick = onCreateNewScript,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("empty_new_script_button"),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colorScheme.primary,
                contentColor = colorScheme.onPrimary
            )
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.home_new_script),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onTrySampleScript,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("load_sample_script_button"),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, colorScheme.outline),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = colorScheme.onBackground)
        ) {
            Text(
                text = stringResource(R.string.home_load_sample),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}
