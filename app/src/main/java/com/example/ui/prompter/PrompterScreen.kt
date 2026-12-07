package com.example.ui.prompter

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.ViewGroup
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.theme.PoppinsFontFamily
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PrompterScreen(
    viewModel: PrompterViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val colorScheme = MaterialTheme.colorScheme

    val script by viewModel.script.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val supportedQualities by viewModel.supportedQualities.collectAsStateWithLifecycle()

    val requiredPermissions = remember {
        buildList {
            add(Manifest.permission.CAMERA)
            add(Manifest.permission.RECORD_AUDIO)
            if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
                add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }.toTypedArray()
    }

    var hasPermissions by remember {
        mutableStateOf(checkAllPermissionsGranted(context, requiredPermissions))
    }
    var permissionRequestedOnce by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        hasPermissions = requiredPermissions.all { perm ->
            results[perm] == true ||
                ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
        }
        permissionRequestedOnce = true
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        hasPermissions = checkAllPermissionsGranted(context, requiredPermissions)
    }

    LaunchedEffect(Unit) {
        if (!hasPermissions) {
            permissionLauncher.launch(requiredPermissions)
        }
    }

    // Keep screen awake during prompting and recording
    DisposableEffect(context) {
        val window = (context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    if (!hasPermissions) {
        PermissionRequiredScreen(
            showSettingsHint = permissionRequestedOnce,
            onRequestPermissions = { permissionLauncher.launch(requiredPermissions) },
            onOpenSettings = {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                }
                context.startActivity(intent)
            },
            onBack = onBack
        )
        return
    }

    val cameraController = remember(context) { PrompterCameraController(context) }
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }
    var canFlipCamera by remember { mutableStateOf(true) }

    var isScrolling by remember { mutableStateOf(false) }
    var controlsVisible by remember { mutableStateOf(true) }
    var showSettings by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableLongStateOf(0L) }
    var countdownValue by remember { mutableStateOf<Int?>(null) }
    var countdownJob by remember { mutableStateOf<Job?>(null) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    val scrollState = rememberScrollState()
    val density = LocalDensity.current

    DisposableEffect(Unit) {
        onDispose {
            countdownJob?.cancel()
            cameraController.release()
        }
    }

    // Bind CameraX whenever lens or quality changes (while not recording)
    LaunchedEffect(previewViewRef, settings.useFrontCamera, settings.videoQuality) {
        val previewView = previewViewRef ?: return@LaunchedEffect
        if (!cameraController.isRecording) {
            cameraController.bindCamera(
                lifecycleOwner = lifecycleOwner,
                previewView = previewView,
                useFrontCamera = settings.useFrontCamera,
                videoQuality = settings.videoQuality,
                onQualitiesDetected = viewModel::updateSupportedQualities,
                onCanFlipChanged = { canFlipCamera = it },
                onCameraError = { err -> statusBanner = err }
            )
        }
    }

    // Frame-synced smooth upward scroll (reads live settings.scrollSpeed every frame)
    LaunchedEffect(isScrolling) {
        if (!isScrolling) return@LaunchedEffect
        var lastNanos = 0L
        var carry = 0f
        while (true) {
            val deltaPx = withFrameNanos { now ->
                val dt = if (lastNanos == 0L) 0f else ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = now
                val pxPerSec = settings.scrollSpeed * density.density
                carry += pxPerSec * dt
                val whole = carry.toInt()
                carry -= whole
                whole.toFloat()
            }
            if (deltaPx > 0f) {
                val consumed = scrollState.scrollBy(deltaPx)
                if (consumed <= 0.1f && scrollState.value >= scrollState.maxValue && scrollState.maxValue > 0) {
                    isScrolling = false
                    break
                }
            }
        }
    }

    // Auto-hide controls while scrolling
    LaunchedEffect(isScrolling, controlsVisible, showSettings) {
        if (isScrolling && controlsVisible && !showSettings) {
            delay(2500L)
            controlsVisible = false
        }
    }

    // Auto-dismiss status banner
    LaunchedEffect(statusBanner) {
        if (statusBanner != null) {
            delay(2800L)
            statusBanner = null
        }
    }

    fun beginRecordingSession() {
        recordingSeconds = 0L
        isScrolling = true
        controlsVisible = false
        showSettings = false
        cameraController.startRecording(
            onStarted = {
                isRecording = true
            },
            onDurationUpdate = { secs ->
                recordingSeconds = secs
            },
            onSaved = {
                isRecording = false
                isScrolling = false
                controlsVisible = true
                statusBanner = context.getString(R.string.prompter_saved_gallery)
            },
            onError = { err ->
                isRecording = false
                isScrolling = false
                controlsVisible = true
                statusBanner = context.getString(R.string.prompter_record_error, err)
            }
        )
    }

    fun handleRecordClick() {
        if (isRecording) {
            cameraController.stopRecording()
            isScrolling = false
            controlsVisible = true
            return
        }
        if (countdownValue != null) {
            countdownJob?.cancel()
            countdownValue = null
            return
        }
        if (settings.countdownEnabled) {
            showSettings = false
            controlsVisible = false
            countdownJob = scope.launch {
                for (count in 3 downTo 1) {
                    countdownValue = count
                    delay(1000L)
                }
                countdownValue = null
                beginRecordingSession()
            }
        } else {
            beginRecordingSession()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        if (countdownValue != null) {
                            countdownJob?.cancel()
                            countdownValue = null
                            controlsVisible = true
                        } else {
                            controlsVisible = !controlsVisible
                            if (!controlsVisible) {
                                showSettings = false
                            }
                        }
                    }
                )
            }
    ) {
        val isLandscape = maxWidth > maxHeight
        val viewportHeight = maxHeight
        val horizontalScriptPadding = if (isLandscape) (maxWidth * 0.12f).coerceAtLeast(32.dp) else 24.dp

        // 1. Live full-screen CameraX preview
        AndroidView(
            factory = { ctx ->
                PreviewView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                    previewViewRef = this
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // 2. Semi-transparent dark layer behind script text
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = settings.dimAlpha))
        )

        // 3. Auto-scrolling centered teleprompter text (ExtraBold Poppins, 40-140sp, lineHeight 1.4x)
        val displayScript = remember(script) {
            val content = script?.content?.trim().orEmpty()
            content.ifEmpty { "Ready to read. Tap Back to write your script." }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = if (settings.isMirrored) -1f else 1f
                }
                .verticalScroll(scrollState)
                .padding(horizontal = horizontalScriptPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(viewportHeight * 0.40f))

            Text(
                text = displayScript,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 900.dp)
                    .testTag("prompter_script_text"),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = settings.textSizeSp.sp,
                lineHeight = (settings.textSizeSp * 1.4f).sp,
                color = settings.textColor.color,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(viewportHeight * 0.68f))
        }

        // 4. Thin reading-guide line at ~40% from the top
        val accentColor = colorScheme.primary
        Canvas(modifier = Modifier.fillMaxSize()) {
            val guideY = size.height * 0.40f
            val markerSize = 10.dp.toPx()
            drawLine(
                color = accentColor.copy(alpha = 0.65f),
                start = Offset(0f, guideY),
                end = Offset(size.width, guideY),
                strokeWidth = 2.dp.toPx()
            )
            val leftChevron = Path().apply {
                moveTo(0f, guideY - markerSize * 0.65f)
                lineTo(markerSize, guideY)
                lineTo(0f, guideY + markerSize * 0.65f)
                close()
            }
            val rightChevron = Path().apply {
                moveTo(size.width, guideY - markerSize * 0.65f)
                lineTo(size.width - markerSize, guideY)
                lineTo(size.width, guideY + markerSize * 0.65f)
                close()
            }
            drawPath(leftChevron, color = accentColor)
            drawPath(rightChevron, color = accentColor)
        }

        // 5. Controls HUD
        PrompterControlsOverlay(
            scriptTitle = script?.title ?: stringResource(R.string.app_name),
            isLandscape = isLandscape,
            controlsVisible = controlsVisible && countdownValue == null,
            showSettings = showSettings,
            isScrolling = isScrolling,
            isRecording = isRecording,
            recordingSeconds = recordingSeconds,
            canFlipCamera = canFlipCamera,
            settings = settings,
            supportedQualities = supportedQualities,
            onBack = {
                if (isRecording) {
                    cameraController.stopRecording()
                }
                onBack()
            },
            onFlipCamera = { viewModel.toggleCameraLens() },
            onTogglePlayPause = { isScrolling = !isScrolling },
            onResetToTop = {
                isScrolling = false
                scope.launch { scrollState.animateScrollTo(0) }
            },
            onRecordClick = ::handleRecordClick,
            onToggleSettings = { showSettings = !showSettings },
            onSpeedChange = viewModel::setScrollSpeed,
            onTextSizeChange = viewModel::setTextSizeSp,
            onDimChange = viewModel::setDimAlpha,
            onMirrorToggle = viewModel::setMirrored,
            onCountdownToggle = viewModel::setCountdownEnabled,
            onTextColorSelect = viewModel::setTextColor,
            onQualitySelect = viewModel::setVideoQuality,
            onThemeSelect = viewModel::setAppTheme
        )

        // 6. 3-2-1 Countdown Overlay
        countdownValue?.let { count ->
            CountdownOverlay(count = count)
        }

        // 7. Gallery Saved / Error Status Banner
        AnimatedVisibility(
            visible = statusBanner != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = 64.dp, start = 24.dp, end = 24.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, colorScheme.primary)
            ) {
                Box(modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                    Text(
                        text = statusBanner.orEmpty(),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun CountdownOverlay(count: Int) {
    val colorScheme = MaterialTheme.colorScheme
    val scale = remember(count) { Animatable(1.35f) }
    LaunchedEffect(count) {
        scale.animateTo(1.0f, animationSpec = tween(durationMillis = 320))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = count.toString(),
            modifier = Modifier.graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            },
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 132.sp,
            color = colorScheme.primary
        )
    }
}

@Composable
private fun PermissionRequiredScreen(
    showSettingsHint: Boolean,
    onRequestPermissions: () -> Unit,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp)
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .size(48.dp)
                .testTag("permission_back_button"),
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = colorScheme.surfaceVariant,
                contentColor = colorScheme.onBackground
            )
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.action_back)
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 440.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .background(colorScheme.primary.copy(alpha = 0.16f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.VideocamOff,
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(38.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = stringResource(R.string.permission_title),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 24.sp,
                color = colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (showSettingsHint) {
                    stringResource(R.string.permission_denied_permanently)
                } else {
                    stringResource(R.string.permission_rationale)
                },
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onRequestPermissions,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("grant_permissions_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorScheme.primary,
                    contentColor = colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = stringResource(R.string.permission_grant),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )
            }

            if (showSettingsHint) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("open_app_settings_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, colorScheme.outline),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colorScheme.onBackground)
                ) {
                    Text(
                        text = stringResource(R.string.permission_open_settings),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

private fun checkAllPermissionsGranted(context: Context, permissions: Array<String>): Boolean {
    return permissions.all { perm ->
        ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
    }
}
