package com.example.ui.prompter

import android.Manifest
import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.ImageFormat
import android.hardware.camera2.CameraCharacteristics
import android.media.CamcorderProfile
import android.media.MediaCodecList
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Size
import androidx.annotation.OptIn
import androidx.camera.camera2.interop.Camera2CameraInfo
import androidx.camera.camera2.interop.ExperimentalCamera2Interop
import androidx.camera.core.CameraInfo
import androidx.camera.core.CameraSelector
import androidx.camera.core.DynamicRange
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.FallbackStrategy
import androidx.camera.video.MediaStoreOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.example.data.local.VideoQualityOption
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PrompterCameraController(private val context: Context) {

    private var cameraProvider: ProcessCameraProvider? = null
    private var videoCapture: VideoCapture<Recorder>? = null
    private var activeRecording: Recording? = null

    private var boundCameraKey: String? = null
    private var boundRequestedOption: VideoQualityOption? = null
    private var canRecordVideo: Boolean = true

    val isRecording: Boolean
        get() = activeRecording != null

    fun bindCamera(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
        useFrontCamera: Boolean,
        videoQuality: VideoQualityOption,
        onQualitiesDetected: (Set<VideoQualityOption>) -> Unit,
        onCanFlipChanged: (Boolean) -> Unit,
        onCameraError: (String) -> Unit
    ) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener({
            try {
                val provider = providerFuture.get()
                cameraProvider = provider

                val hasFront = provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)
                val hasBack = provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)
                onCanFlipChanged(hasFront && hasBack)

                val selector = when {
                    useFrontCamera && hasFront -> CameraSelector.DEFAULT_FRONT_CAMERA
                    !useFrontCamera && hasBack -> CameraSelector.DEFAULT_BACK_CAMERA
                    hasFront -> CameraSelector.DEFAULT_FRONT_CAMERA
                    hasBack -> CameraSelector.DEFAULT_BACK_CAMERA
                    else -> {
                        onCameraError("No camera available on this device")
                        return@addListener
                    }
                }

                val targetCameraInfo = selector.filter(provider.availableCameraInfos).firstOrNull()
                if (targetCameraInfo == null) {
                    onCameraError("Selected camera is unavailable")
                    return@addListener
                }

                val cameraKey = getCameraIdentifier(targetCameraInfo, useFrontCamera)
                if (boundCameraKey == cameraKey && boundRequestedOption == videoQuality) {
                    return@addListener
                }

                val hasCamcorderProfiles = hasSystemCamcorderProfiles(targetCameraInfo)
                val rawSupported: List<Quality>
                val capabilitiesSource: Int

                if (hasCamcorderProfiles) {
                    capabilitiesSource = Recorder.VIDEO_CAPABILITIES_SOURCE_CAMCORDER_PROFILE
                    val capabilities = Recorder.getVideoCapabilities(targetCameraInfo, capabilitiesSource)
                    rawSupported = capabilities.getSupportedQualities(DynamicRange.SDR)
                } else {
                    // On emulators or virtual cameras without CamcorderProfiles, inspect
                    // StreamConfigurationMap + MediaCodecList directly before touching Recorder
                    // so we never trigger CapabilitiesByQuality error logs on unsupported cameras.
                    capabilitiesSource = Recorder.VIDEO_CAPABILITIES_SOURCE_CODEC_CAPABILITIES
                    rawSupported = getCodecSupportedQualities(targetCameraInfo)
                }

                val supportedOptions = buildSet {
                    if (Quality.HD in rawSupported) add(VideoQualityOption.HD_720P)
                    if (Quality.FHD in rawSupported) add(VideoQualityOption.FHD_1080P)
                    if (Quality.UHD in rawSupported) add(VideoQualityOption.UHD_4K)
                    if (isEmpty() && rawSupported.isNotEmpty()) {
                        add(VideoQualityOption.HD_720P)
                    }
                }

                val desiredQuality = when (videoQuality) {
                    VideoQualityOption.HD_720P -> Quality.HD
                    VideoQualityOption.FHD_1080P -> Quality.FHD
                    VideoQualityOption.UHD_4K -> Quality.UHD
                }

                val effectiveQuality = when {
                    rawSupported.isEmpty() -> null
                    desiredQuality in rawSupported -> desiredQuality
                    Quality.FHD in rawSupported -> Quality.FHD
                    Quality.HD in rawSupported -> Quality.HD
                    else -> rawSupported.first()
                }

                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                provider.unbindAll()

                if (effectiveQuality != null) {
                    val qualitySelector = QualitySelector.from(
                        effectiveQuality,
                        FallbackStrategy.lowerQualityOrHigherThan(effectiveQuality)
                    )
                    val recorder = Recorder.Builder()
                        .setVideoCapabilitiesSource(capabilitiesSource)
                        .setQualitySelector(qualitySelector)
                        .build()
                    val capture = VideoCapture.withOutput(recorder)

                    try {
                        provider.bindToLifecycle(
                            lifecycleOwner,
                            selector,
                            preview,
                            capture
                        )
                        videoCapture = capture
                        canRecordVideo = true
                    } catch (_: Exception) {
                        provider.unbindAll()
                        provider.bindToLifecycle(lifecycleOwner, selector, preview)
                        videoCapture = null
                        canRecordVideo = false
                    }
                } else {
                    provider.bindToLifecycle(lifecycleOwner, selector, preview)
                    videoCapture = null
                    canRecordVideo = false
                }

                boundCameraKey = cameraKey
                boundRequestedOption = videoQuality
                if (supportedOptions.isNotEmpty()) {
                    onQualitiesDetected(supportedOptions)
                }
            } catch (e: Exception) {
                onCameraError(e.localizedMessage ?: "Camera initialization failed")
            }
        }, ContextCompat.getMainExecutor(context))
    }

    @OptIn(ExperimentalCamera2Interop::class)
    private fun getCameraIdentifier(cameraInfo: CameraInfo, useFrontFallback: Boolean): String {
        return try {
            Camera2CameraInfo.from(cameraInfo).cameraId
        } catch (_: Exception) {
            if (useFrontFallback) "front" else "back"
        }
    }

    @Suppress("DEPRECATION")
    @OptIn(ExperimentalCamera2Interop::class)
    private fun hasSystemCamcorderProfiles(cameraInfo: CameraInfo): Boolean {
        val cameraIdInt = try {
            Camera2CameraInfo.from(cameraInfo).cameraId.toIntOrNull()
        } catch (_: Exception) {
            null
        } ?: return false

        val profilesToCheck = intArrayOf(
            CamcorderProfile.QUALITY_2160P,
            CamcorderProfile.QUALITY_1080P,
            CamcorderProfile.QUALITY_720P,
            CamcorderProfile.QUALITY_480P,
            CamcorderProfile.QUALITY_HIGH,
            CamcorderProfile.QUALITY_LOW
        )
        return profilesToCheck.any { profile ->
            try {
                CamcorderProfile.hasProfile(cameraIdInt, profile)
            } catch (_: Exception) {
                false
            }
        }
    }

    @OptIn(ExperimentalCamera2Interop::class)
    private fun getCodecSupportedQualities(cameraInfo: CameraInfo): List<Quality> {
        val privateSizes = try {
            val map = Camera2CameraInfo.from(cameraInfo)
                .getCameraCharacteristic(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)
            map?.getOutputSizes(ImageFormat.PRIVATE)?.toSet() ?: emptySet()
        } catch (_: Exception) {
            emptySet()
        }
        if (privateSizes.isEmpty()) return emptyList()

        val avcEncoders = try {
            MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos.filter { info ->
                info.isEncoder && info.supportedTypes.any { it.equals("video/avc", ignoreCase = true) }
            }
        } catch (_: Exception) {
            emptyList()
        }
        if (avcEncoders.isEmpty()) return emptyList()

        fun isSizeSupportedByCodec(size: Size): Boolean {
            if (size !in privateSizes) return false
            return avcEncoders.any { encoder ->
                try {
                    val caps = encoder.getCapabilitiesForType("video/avc").videoCapabilities
                    caps != null && (
                        caps.isSizeSupported(size.width, size.height) ||
                            caps.isSizeSupported(size.height, size.width)
                        )
                } catch (_: Exception) {
                    false
                }
            }
        }

        val supported = mutableListOf<Quality>()
        if (isSizeSupportedByCodec(Size(3840, 2160))) supported.add(Quality.UHD)
        if (isSizeSupportedByCodec(Size(1920, 1080))) supported.add(Quality.FHD)
        if (isSizeSupportedByCodec(Size(1280, 720))) supported.add(Quality.HD)
        if (isSizeSupportedByCodec(Size(720, 480)) || isSizeSupportedByCodec(Size(640, 480))) {
            supported.add(Quality.SD)
        }
        return supported
    }

    @SuppressLint("MissingPermission")
    fun startRecording(
        onStarted: () -> Unit,
        onDurationUpdate: (Long) -> Unit,
        onSaved: () -> Unit,
        onError: (String) -> Unit
    ) {
        val capture = videoCapture ?: run {
            onError(
                if (!canRecordVideo) {
                    "Video recording is not supported on this camera"
                } else {
                    "Camera not ready yet"
                }
            )
            return
        }
        if (activeRecording != null) return

        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, "Beleprompter_$timestamp")
            put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(
                    MediaStore.Video.Media.RELATIVE_PATH,
                    "${Environment.DIRECTORY_MOVIES}/Beleprompter"
                )
            }
        }

        val mediaStoreOutput = MediaStoreOutputOptions.Builder(
            context.contentResolver,
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        ).setContentValues(contentValues).build()

        var pending = capture.output.prepareRecording(context, mediaStoreOutput)
        val hasAudioPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasAudioPermission) {
            pending = pending.withAudioEnabled()
        }

        activeRecording = pending.start(ContextCompat.getMainExecutor(context)) { event ->
            when (event) {
                is VideoRecordEvent.Start -> {
                    onStarted()
                }
                is VideoRecordEvent.Status -> {
                    val seconds = event.recordingStats.recordedDurationNanos / 1_000_000_000L
                    onDurationUpdate(seconds)
                }
                is VideoRecordEvent.Finalize -> {
                    activeRecording = null
                    if (!event.hasError()) {
                        onSaved()
                    } else {
                        val msg = event.cause?.localizedMessage ?: "Error code ${event.error}"
                        onError(msg)
                    }
                }
            }
        }
    }

    fun stopRecording() {
        activeRecording?.stop()
    }

    fun release() {
        activeRecording?.stop()
        activeRecording = null
        boundCameraKey = null
        boundRequestedOption = null
        videoCapture = null
        cameraProvider?.unbindAll()
    }
}
