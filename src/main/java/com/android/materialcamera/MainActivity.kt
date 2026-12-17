package com.android.materialcamera

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.RecoverableSecurityException
import android.app.usage.StorageStatsManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CaptureRequest
import android.location.Location
import android.location.LocationManager
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.os.storage.StorageManager
import android.provider.MediaStore
import android.provider.Settings
import android.util.Range
import android.view.KeyEvent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.camera2.interop.Camera2CameraInfo
import androidx.camera.camera2.interop.Camera2Interop
import androidx.camera.camera2.interop.ExperimentalCamera2Interop
import androidx.camera.core.AspectRatio
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.extensions.ExtensionMode
import androidx.camera.extensions.ExtensionsManager
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.MediaStoreOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FlashAuto
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.documentfile.provider.DocumentFile
import androidx.exifinterface.media.ExifInterface
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.delay
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.math.roundToInt

private const val PREFS_NAME = "material_camera_prefs"
private const val KEY_ASPECT_RATIO = "aspect_ratio"
private const val KEY_REMEMBER_LAST_USED = "remember_last_used"
private const val KEY_LAST_MODE = "last_mode"
private const val KEY_LAST_TIMER = "last_timer"
private const val KEY_LAST_FLASH = "last_flash"
private const val KEY_LAST_EXPOSURE = "last_exposure"
private const val KEY_LAST_PRO_ISO = "last_pro_iso"
private const val KEY_LAST_PRO_SHUTTER = "last_pro_shutter"
private const val KEY_LAST_PRO_WB = "last_pro_wb"
private const val KEY_LAST_PRO_FOCUS_DIOPTERS = "last_pro_focus_diopters"
private const val KEY_LAST_VIDEO_QUALITY = "last_video_quality"
private const val KEY_LAST_BACK_CAMERA = "last_back_camera"
private const val KEY_LAST_ZOOM = "last_zoom"

private const val KEY_SHOW_GRID = "pref_show_grid"
private const val KEY_SHOW_HORIZON = "pref_show_horizon"
private const val KEY_SHOW_FOCUS = "pref_show_focus"
private const val KEY_KEEP_SCREEN_ON = "pref_keep_screen_on"
private const val KEY_MIRROR_SELFIE = "pref_mirror_selfie"
private const val KEY_RECORD_AUDIO = "pref_record_audio"
private const val KEY_SAVE_FOLDER = "pref_save_folder"
private const val KEY_CUSTOM_SAVE_URI = "pref_custom_save_uri"
private const val KEY_VIDEO_STABILIZATION = "pref_video_stabilization"
private const val KEY_VIDEO_TARGET_FPS = "pref_video_target_fps"
private const val KEY_SAVE_LOCATION_EXIF = "pref_save_location_exif"

private fun cameraPrefs(context: Context) =
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

private fun loadSavedAspectRatio(context: Context): CameraAspectRatio {
    val savedName = cameraPrefs(context).getString(KEY_ASPECT_RATIO, null)
    return CameraAspectRatio.entries.firstOrNull { it.name == savedName }
        ?: CameraAspectRatio.RATIO_4_3
}

private fun saveAspectRatioPref(context: Context, ratio: CameraAspectRatio) {
    cameraPrefs(context).edit().putString(KEY_ASPECT_RATIO, ratio.name).apply()
}

private fun loadRememberLastUsed(context: Context): Boolean {
    return cameraPrefs(context).getBoolean(KEY_REMEMBER_LAST_USED, true)
}

private fun saveRememberLastUsedPref(context: Context, enabled: Boolean) {
    cameraPrefs(context).edit().putBoolean(KEY_REMEMBER_LAST_USED, enabled).apply()
}

private fun saveLastSessionState(
    context: Context,
    mode: CameraMode,
    timerSeconds: Int,
    flashMode: Int,
    exposureIndex: Int,
    proIso: Int,
    proShutterMs: Float,
    proWhiteBalance: WhiteBalancePreset,
    proFocusDiopters: Float,
    videoQuality: VideoQualityOption,
    useBackCamera: Boolean,
    zoomRatio: Float
) {
    cameraPrefs(context).edit()
        .putString(KEY_LAST_MODE, mode.name)
        .putInt(KEY_LAST_TIMER, timerSeconds)
        .putInt(KEY_LAST_FLASH, flashMode)
        .putInt(KEY_LAST_EXPOSURE, exposureIndex)
        .putInt(KEY_LAST_PRO_ISO, proIso)
        .putFloat(KEY_LAST_PRO_SHUTTER, proShutterMs)
        .putString(KEY_LAST_PRO_WB, proWhiteBalance.name)
        .putFloat(KEY_LAST_PRO_FOCUS_DIOPTERS, proFocusDiopters)
        .putString(KEY_LAST_VIDEO_QUALITY, videoQuality.name)
        .putBoolean(KEY_LAST_BACK_CAMERA, useBackCamera)
        .putFloat(KEY_LAST_ZOOM, zoomRatio)
        .apply()
}

private fun clearLastSessionState(context: Context) {
    cameraPrefs(context).edit()
        .remove(KEY_LAST_MODE)
        .remove(KEY_LAST_TIMER)
        .remove(KEY_LAST_FLASH)
        .remove(KEY_LAST_EXPOSURE)
        .remove(KEY_LAST_PRO_ISO)
        .remove(KEY_LAST_PRO_SHUTTER)
        .remove(KEY_LAST_PRO_WB)
        .remove(KEY_LAST_PRO_FOCUS_DIOPTERS)
        .remove(KEY_LAST_VIDEO_QUALITY)
        .remove(KEY_LAST_BACK_CAMERA)
        .remove(KEY_LAST_ZOOM)
        .apply()
}

private data class SessionCaptureItem(
    val uri: Uri,
    val thumb: Bitmap?,
    val isVideo: Boolean
)

private data class MediaDetailsInfo(
    val title: String,
    val dimensions: String,
    val fileSize: String,
    val dateTaken: String,
    val extra: String
)

enum class CameraMode(val label: String) {
    PHOTO("Photo"),
    PORTRAIT("Portrait"),
    NIGHT("Night"),
    VIDEO("Video"),
    PRO("Pro")
}

enum class CameraAspectRatio(
    val label: String,
    val cameraXRatio: Int,
    val ratioFloat: Float?
) {
    RATIO_1_1("1:1", AspectRatio.RATIO_4_3, 1f),
    RATIO_4_3("4:3", AspectRatio.RATIO_4_3, 3f / 4f),
    RATIO_16_9("16:9", AspectRatio.RATIO_16_9, 9f / 16f),
    RATIO_FULL("Full", AspectRatio.RATIO_16_9, null)
}

enum class VideoQualityOption(
    val label: String,
    val quality: Quality
) {
    SD("SD (480p)", Quality.SD),
    HD("HD (720p)", Quality.HD),
    FHD("FHD (1080p)", Quality.FHD)
}

enum class WhiteBalancePreset(
    val label: String,
    val awbMode: Int?
) {
    AUTO("Auto", CaptureRequest.CONTROL_AWB_MODE_AUTO),
    DAYLIGHT("Day", CaptureRequest.CONTROL_AWB_MODE_DAYLIGHT),
    CLOUDY("Cloud", CaptureRequest.CONTROL_AWB_MODE_CLOUDY_DAYLIGHT),
    TUNGSTEN("Warm", CaptureRequest.CONTROL_AWB_MODE_INCANDESCENT),
    FLUORESCENT("Cool", CaptureRequest.CONTROL_AWB_MODE_FLUORESCENT)
}

private enum class TopSheetTab {
    NONE,
    FLASH,
    TIMER,
    ZOOM
}

private data class StorageSummary(
    val usedBytes: Long,
    val freeBytes: Long,
    val totalBytes: Long
) {
    val usedFraction: Float
        get() = if (totalBytes > 0L) {
            (usedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
}

private fun formatGigabytes(bytes: Long): String {
    val gb = bytes.toDouble() / (1024.0 * 1024.0 * 1024.0)
    return if (gb >= 10.0) {
        String.format(Locale.US, "%.1f GB", gb)
    } else {
        String.format(Locale.US, "%.2f GB", gb)
    }
}

private fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return "Unknown"
    val mb = bytes.toDouble() / (1024.0 * 1024.0)
    return if (mb >= 1.0) {
        String.format(Locale.US, "%.1f MB", mb)
    } else {
        String.format(Locale.US, "%.0f KB", bytes.toDouble() / 1024.0)
    }
}

private fun formatRecordingDuration(seconds: Long): String {
    val mins = seconds / 60L
    val secs = seconds % 60L
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}

private fun formatMediaDurationMs(durationMs: Long): String {
    val totalSeconds = (durationMs.coerceAtLeast(0L) / 1000L)
    val mins = totalSeconds / 60L
    val secs = totalSeconds % 60L
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}

private fun readDeviceStorageSummary(context: Context): StorageSummary {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        try {
            val statsManager = context.getSystemService(StorageStatsManager::class.java)
            val total = statsManager.getTotalBytes(StorageManager.UUID_DEFAULT)
            val free = statsManager.getFreeBytes(StorageManager.UUID_DEFAULT)
            if (total > 0L) {
                val used = (total - free).coerceAtLeast(0L)
                return StorageSummary(
                    usedBytes = used,
                    freeBytes = free.coerceAtLeast(0L),
                    totalBytes = total
                )
            }
        } catch (_: Exception) {
        }
    }
    return try {
        val stat = StatFs(Environment.getDataDirectory().path)
        val total = stat.totalBytes.coerceAtLeast(0L)
        val free = stat.availableBytes.coerceAtLeast(0L)
        val used = (total - free).coerceAtLeast(0L)
        StorageSummary(usedBytes = used, freeBytes = free, totalBytes = total)
    } catch (_: Exception) {
        StorageSummary(usedBytes = 0L, freeBytes = 0L, totalBytes = 0L)
    }
}

private fun buildResolutionSelector(aspectRatio: CameraAspectRatio): ResolutionSelector {
    val strategy = AspectRatioStrategy(
        aspectRatio.cameraXRatio,
        AspectRatioStrategy.FALLBACK_RULE_AUTO
    )
    return ResolutionSelector.Builder()
        .setAspectRatioStrategy(strategy)
        .build()
}

private fun hasAnyLocationPermission(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
}

private fun openAppSettingsPage(context: Context) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", context.packageName, null)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "Unable to open app settings", Toast.LENGTH_SHORT).show()
    }
}

private fun openDefaultAppsSettings(context: Context) {
    val intents = listOf(
        Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        },
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    )
    for (intent in intents) {
        try {
            context.startActivity(intent)
            return
        } catch (_: Exception) {
        }
    }
    Toast.makeText(context, "Unable to open Default Apps settings", Toast.LENGTH_SHORT).show()
}

@SuppressLint("MissingPermission")
private fun getCurrentLocationForExif(context: Context): Location? {
    if (!hasAnyLocationPermission(context)) return null

    return try {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val providers = listOfNotNull(
            if (hasFine) LocationManager.GPS_PROVIDER else null,
            LocationManager.NETWORK_PROVIDER,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) LocationManager.FUSED_PROVIDER else null
        )
        var best: Location? = null
        for (provider in providers) {
            try {
                val loc = lm.getLastKnownLocation(provider)
                if (loc != null && (best == null || loc.time > best.time)) {
                    best = loc
                }
            } catch (_: Exception) {
            }
        }
        best
    } catch (_: Exception) {
        null
    }
}

private fun writeExifGpsIfPossible(context: Context, uri: Uri, location: Location?) {
    if (location == null) return
    try {
        context.contentResolver.openFileDescriptor(uri, "rw")?.use { pfd ->
            val exif = ExifInterface(pfd.fileDescriptor)
            exif.setGpsInfo(location)
            exif.saveAttributes()
        }
    } catch (_: Exception) {
    }
}

private val FallbackDarkColors = darkColorScheme(
    primary = Color(0xFFA8C7FA),
    onPrimary = Color(0xFF062E6F),
    primaryContainer = Color(0xFF0842A0),
    onPrimaryContainer = Color(0xFFD3E3FD),
    secondary = Color(0xFFC2C7CF),
    secondaryContainer = Color(0xFF3E4759),
    onSecondaryContainer = Color(0xFFD8E2FF),
    surface = Color(0xFF0E0F12),
    onSurface = Color(0xFFE3E2E6)
)

private val ExpressiveSpringBouncy = spring<Float>(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness = Spring.StiffnessMediumLow
)

private val ExpressiveSpringSnappy = spring<Float>(
    dampingRatio = Spring.DampingRatioLowBouncy,
    stiffness = Spring.StiffnessMedium
)

@Composable
private fun ExpressiveM3Switch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val switchScale by animateFloatAsState(
        targetValue = if (checked) 1.05f else 0.98f,
        animationSpec = ExpressiveSpringBouncy,
        label = "m3SwitchScale"
    )
    Switch(
        checked = checked,
        onCheckedChange = { nextChecked ->
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onCheckedChange(nextChecked)
        },
        modifier = modifier.scale(switchScale),
        thumbContent = {
            AnimatedContent(
                targetState = checked,
                transitionSpec = {
                    (scaleIn(ExpressiveSpringBouncy) + fadeIn(tween(120))) togetherWith
                            (scaleOut(tween(100)) + fadeOut(tween(100)))
                },
                label = "m3SwitchThumbIcon"
            ) { isChecked ->
                if (isChecked) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(SwitchDefaults.IconSize)
                    )
                }
            }
        },
        colors = SwitchDefaults.colors(
            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
            checkedTrackColor = MaterialTheme.colorScheme.primary,
            checkedIconColor = MaterialTheme.colorScheme.primary,
            uncheckedThumbColor = MaterialTheme.colorScheme.outline,
            uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            uncheckedBorderColor = MaterialTheme.colorScheme.outline
        )
    )
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val rowInteraction = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .indication(
                interactionSource = rowInteraction,
                indication = ripple(
                    bounded = true,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )
            .clickable(
                interactionSource = rowInteraction,
                indication = null
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCheckedChange(!checked)
            }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
            )
        }
        ExpressiveM3Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

class MainActivity : ComponentActivity() {
    private var volumeShutterHandler: ((Int) -> Boolean)? = null

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            if (volumeShutterHandler?.invoke(keyCode) == true) {
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val monetScheme = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                dynamicDarkColorScheme(context)
            } else {
                FallbackDarkColors
            }
            MaterialTheme(colorScheme = monetScheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Black
                ) {
                    CameraTestScreen(
                        onRegisterVolumeShutter = { handler -> volumeShutterHandler = handler }
                    )
                }
            }
        }
    }
}

@Composable
fun CameraTestScreen(
    onRegisterVolumeShutter: ((Int) -> Boolean) -> Unit = {}
) {
    val context = LocalContext.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    if (hasCameraPermission) {
        CameraScreen(onRegisterVolumeShutter = onRegisterVolumeShutter)
    } else {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Button(
                shape = RoundedCornerShape(28.dp),
                onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) }
            ) {
                Text("Allow Camera Access")
            }
        }
    }
}

private fun applyExifOrientation(
    context: Context,
    uri: Uri,
    bitmap: Bitmap
): Bitmap {
    val orientation = try {
        context.contentResolver.openInputStream(uri)?.use { exifStream ->
            ExifInterface(exifStream).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        } ?: ExifInterface.ORIENTATION_NORMAL
    } catch (_: Exception) {
        ExifInterface.ORIENTATION_NORMAL
    }

    val matrix = Matrix()
    when (orientation) {
        ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
        ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
        ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
        ExifInterface.ORIENTATION_TRANSPOSE -> {
            matrix.postRotate(90f)
            matrix.preScale(-1f, 1f)
        }
        ExifInterface.ORIENTATION_TRANSVERSE -> {
            matrix.postRotate(270f)
            matrix.preScale(-1f, 1f)
        }
        else -> return bitmap
    }

    return try {
        Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    } catch (_: Exception) {
        bitmap
    }
}

private fun mirrorBitmapHorizontallyIfNeeded(
    context: Context,
    uri: Uri,
    bitmap: Bitmap,
    shouldMirror: Boolean,
    isFrontCamera: Boolean
): Bitmap {
    if (!shouldMirror || !isFrontCamera) return bitmap
    return try {
        val m = Matrix().apply { preScale(-1f, 1f) }
        val mirrored = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, m, true)
        context.contentResolver.openOutputStream(uri, "rwt")?.use { out ->
            mirrored.compress(Bitmap.CompressFormat.JPEG, 94, out)
        }
        mirrored
    } catch (_: Exception) {
        bitmap
    }
}

private fun loadBitmapFromUri(
    context: Context,
    uri: Uri,
    sampleSize: Int
): Bitmap? {
    return try {
        val decoded = context.contentResolver.openInputStream(uri)?.use { inputStream ->
            val options = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
            }
            BitmapFactory.decodeStream(inputStream, null, options)
        } ?: return null
        applyExifOrientation(context, uri, decoded)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

private fun loadVideoFrameBitmap(
    context: Context,
    uri: Uri
): Bitmap? {
    return try {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            val frame = retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            if (frame != null) applyExifOrientation(context, uri, frame) else null
        } finally {
            retriever.release()
        }
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

private fun isVideoUri(context: Context, uri: Uri): Boolean {
    return context.contentResolver.getType(uri)?.startsWith("video/") == true
}

private fun inspectMediaInfo(context: Context, uri: Uri): MediaDetailsInfo {
    val isVid = isVideoUri(context, uri)
    var displayName = uri.lastPathSegment ?: "Capture"
    var sizeBytes = 0L
    var dateMillis = 0L

    try {
        context.contentResolver.query(
            uri,
            arrayOf(
                MediaStore.MediaColumns.DISPLAY_NAME,
                MediaStore.MediaColumns.SIZE,
                MediaStore.MediaColumns.DATE_ADDED
            ),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIdx = cursor.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME)
                val sizeIdx = cursor.getColumnIndex(MediaStore.MediaColumns.SIZE)
                val dateIdx = cursor.getColumnIndex(MediaStore.MediaColumns.DATE_ADDED)
                if (nameIdx >= 0 && !cursor.isNull(nameIdx)) displayName = cursor.getString(nameIdx)
                if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) sizeBytes = cursor.getLong(sizeIdx)
                if (dateIdx >= 0 && !cursor.isNull(dateIdx)) dateMillis = cursor.getLong(dateIdx) * 1000L
            }
        }
    } catch (_: Exception) {
    }

    if (sizeBytes <= 0L) {
        try {
            context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { afd ->
                if (afd.length > 0L) sizeBytes = afd.length
            }
        } catch (_: Exception) {
        }
    }

    val dateStr = if (dateMillis > 0L) {
        SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(dateMillis))
    } else {
        "Recent"
    }

    return if (isVid) {
        var dims = "Video"
        var durStr = ""
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            val w = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
            val h = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
            if (w != null && h != null) dims = "${w}×${h}"
            val durMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
            if (durMs != null && durMs > 0L) {
                durStr = formatRecordingDuration(durMs / 1000L)
            }
        } catch (_: Exception) {
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
        MediaDetailsInfo(
            title = displayName,
            dimensions = dims,
            fileSize = formatFileSize(sizeBytes),
            dateTaken = dateStr,
            extra = if (durStr.isNotEmpty()) "Duration $durStr" else "MP4 Video"
        )
    } else {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, opts)
            }
        } catch (_: Exception) {
        }
        val dims = if (opts.outWidth > 0 && opts.outHeight > 0) {
            "${opts.outWidth}×${opts.outHeight}"
        } else {
            "Photo"
        }
        val gpsText = try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                val latLong = exif.latLong
                if (latLong != null) {
                    String.format(Locale.US, "GPS %.4f, %.4f", latLong[0], latLong[1])
                } else {
                    ""
                }
            } ?: ""
        } catch (_: Exception) {
            ""
        }
        MediaDetailsInfo(
            title = displayName,
            dimensions = dims,
            fileSize = formatFileSize(sizeBytes),
            dateTaken = dateStr,
            extra = if (gpsText.isNotEmpty()) "JPEG Image · $gpsText" else "JPEG Image"
        )
    }
}

private fun movePhotoToRelativePath(
    context: Context,
    uri: Uri,
    targetRelativePath: String
): Boolean {
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.RELATIVE_PATH, targetRelativePath)
            }
            context.contentResolver.update(uri, values, null, null) > 0
        } else {
            false
        }
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }
}

private fun copyPhotoToPickedFolder(
    context: Context,
    sourceUri: Uri,
    treeUri: Uri
): Uri? {
    return try {
        val pickedDir = DocumentFile.fromTreeUri(context, treeUri) ?: return null
        val isVid = isVideoUri(context, sourceUri)
        val prefix = if (isVid) "VID_" else "IMG_"
        val ext = if (isVid) "mp4" else "jpg"
        val mime = if (isVid) "video/mp4" else "image/jpeg"
        val fileName = "$prefix${
            SimpleDateFormat("yyyy-MM-dd-HH-mm-ss-SSS", Locale.US)
                .format(System.currentTimeMillis())
        }.$ext"
        val targetFile = pickedDir.createFile(mime, fileName) ?: return null
        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            context.contentResolver.openOutputStream(targetFile.uri)?.use { output ->
                input.copyTo(output)
            }
        }
        targetFile.uri
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

private fun getPickedFolderDisplayName(context: Context, treeUri: Uri): String {
    return DocumentFile.fromTreeUri(context, treeUri)?.name ?: "Selected Folder"
}

@OptIn(ExperimentalCamera2Interop::class)
@SuppressLint("MissingPermission", "RestrictedApi")
@Composable
fun CameraScreen(
    onRegisterVolumeShutter: ((Int) -> Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val hostView = LocalView.current
    val haptics = LocalHapticFeedback.current
    val prefs = remember(context) { cameraPrefs(context) }

    var rememberLastUsed by remember { mutableStateOf(loadRememberLastUsed(context)) }

    var mode by remember {
        mutableStateOf(
            if (loadRememberLastUsed(context)) {
                val saved = prefs.getString(KEY_LAST_MODE, null)
                CameraMode.entries.firstOrNull { it.name == saved } ?: CameraMode.PHOTO
            } else {
                CameraMode.PHOTO
            }
        )
    }

    var useBackCamera by remember {
        mutableStateOf(
            if (loadRememberLastUsed(context)) {
                prefs.getBoolean(KEY_LAST_BACK_CAMERA, true)
            } else {
                true
            }
        )
    }

    var dialRotation by remember { mutableFloatStateOf(0f) }
    val animatedDialAngle by animateFloatAsState(
        targetValue = dialRotation,
        animationSpec = ExpressiveSpringBouncy,
        label = "lensDialAngle"
    )

    var flashMode by remember {
        mutableIntStateOf(
            if (loadRememberLastUsed(context)) {
                prefs.getInt(KEY_LAST_FLASH, ImageCapture.FLASH_MODE_AUTO)
            } else {
                ImageCapture.FLASH_MODE_AUTO
            }
        )
    }
    var camera by remember { mutableStateOf<Camera?>(null) }

    var activeTopTab by remember { mutableStateOf(TopSheetTab.NONE) }
    var showProControls by remember { mutableStateOf(false) }
    var isViewingSettings by remember { mutableStateOf(false) }

    var showFramingGrid by remember {
        mutableStateOf(prefs.getBoolean(KEY_SHOW_GRID, false))
    }
    var showHorizonLine by remember {
        mutableStateOf(prefs.getBoolean(KEY_SHOW_HORIZON, false))
    }
    var showFocusIndicator by remember {
        mutableStateOf(prefs.getBoolean(KEY_SHOW_FOCUS, true))
    }
    var keepScreenOnEnabled by remember {
        mutableStateOf(prefs.getBoolean(KEY_KEEP_SCREEN_ON, true))
    }
    var mirrorSelfies by remember {
        mutableStateOf(prefs.getBoolean(KEY_MIRROR_SELFIE, true))
    }
    var videoStabilizationEnabled by remember {
        mutableStateOf(prefs.getBoolean(KEY_VIDEO_STABILIZATION, true))
    }
    var videoTargetFps by remember {
        mutableIntStateOf(prefs.getInt(KEY_VIDEO_TARGET_FPS, 0))
    }
    var saveLocationExif by remember {
        mutableStateOf(prefs.getBoolean(KEY_SAVE_LOCATION_EXIF, false))
    }
    var aspectRatio by remember { mutableStateOf(loadSavedAspectRatio(context)) }
    var defaultSaveFolder by remember {
        mutableStateOf(
            prefs.getString(KEY_SAVE_FOLDER, Environment.DIRECTORY_DCIM + "/Camera")
                ?: (Environment.DIRECTORY_DCIM + "/Camera")
        )
    }
    var customSaveTreeUri by remember {
        mutableStateOf(
            prefs.getString(KEY_CUSTOM_SAVE_URI, null)?.let { Uri.parse(it) }
        )
    }

    LaunchedEffect(
        showFramingGrid,
        showHorizonLine,
        showFocusIndicator,
        keepScreenOnEnabled,
        mirrorSelfies,
        videoStabilizationEnabled,
        videoTargetFps,
        saveLocationExif,
        defaultSaveFolder,
        customSaveTreeUri
    ) {
        prefs.edit()
            .putBoolean(KEY_SHOW_GRID, showFramingGrid)
            .putBoolean(KEY_SHOW_HORIZON, showHorizonLine)
            .putBoolean(KEY_SHOW_FOCUS, showFocusIndicator)
            .putBoolean(KEY_KEEP_SCREEN_ON, keepScreenOnEnabled)
            .putBoolean(KEY_MIRROR_SELFIE, mirrorSelfies)
            .putBoolean(KEY_VIDEO_STABILIZATION, videoStabilizationEnabled)
            .putInt(KEY_VIDEO_TARGET_FPS, videoTargetFps)
            .putBoolean(KEY_SAVE_LOCATION_EXIF, saveLocationExif)
            .putString(KEY_SAVE_FOLDER, defaultSaveFolder)
            .putString(KEY_CUSTOM_SAVE_URI, customSaveTreeUri?.toString())
            .apply()
    }

    var hasLocationPermission by remember {
        mutableStateOf(hasAnyLocationPermission(context))
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasLocationPermission = granted
        saveLocationExif = granted
        if (!granted) {
            Toast.makeText(
                context,
                "Location permission not granted — check Manifest & App Info",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    var storageSummary by remember { mutableStateOf(readDeviceStorageSummary(context)) }
    LaunchedEffect(isViewingSettings) {
        if (isViewingSettings) {
            hasLocationPermission = hasAnyLocationPermission(context)
            storageSummary = readDeviceStorageSummary(context)
        }
    }

    DisposableEffect(keepScreenOnEnabled, hostView) {
        val previous = hostView.keepScreenOn
        hostView.keepScreenOn = keepScreenOnEnabled
        onDispose {
            hostView.keepScreenOn = previous
        }
    }

    var timerSeconds by remember {
        mutableIntStateOf(
            if (loadRememberLastUsed(context)) prefs.getInt(KEY_LAST_TIMER, 0) else 0
        )
    }
    var countdownLeft by remember { mutableIntStateOf(0) }
    var burstRemaining by remember { mutableIntStateOf(0) }
    var frontScreenFlashActive by remember { mutableStateOf(false) }

    var proIso by remember {
        mutableIntStateOf(
            if (loadRememberLastUsed(context)) prefs.getInt(KEY_LAST_PRO_ISO, 0) else 0
        )
    }
    var proShutterMs by remember {
        mutableFloatStateOf(
            if (loadRememberLastUsed(context)) prefs.getFloat(KEY_LAST_PRO_SHUTTER, 0f) else 0f
        )
    }
    var proWhiteBalance by remember {
        mutableStateOf(
            if (loadRememberLastUsed(context)) {
                val wbName = prefs.getString(KEY_LAST_PRO_WB, null)
                WhiteBalancePreset.entries.firstOrNull { it.name == wbName }
                    ?: WhiteBalancePreset.AUTO
            } else {
                WhiteBalancePreset.AUTO
            }
        )
    }
    var proFocusDiopters by remember {
        mutableFloatStateOf(
            if (loadRememberLastUsed(context)) {
                prefs.getFloat(KEY_LAST_PRO_FOCUS_DIOPTERS, 0f)
            } else {
                0f
            }
        )
    }
    var apertureLabel by remember { mutableStateOf("f/1.8") }

    val savedInitialZoom = remember(context) {
        if (loadRememberLastUsed(context) && prefs.contains(KEY_LAST_ZOOM)) {
            prefs.getFloat(KEY_LAST_ZOOM, 1f)
        } else {
            null
        }
    }
    var pendingZoomRestore by remember { mutableStateOf(savedInitialZoom) }

    var zoomRatio by remember { mutableFloatStateOf(savedInitialZoom ?: 1f) }
    var minZoom by remember { mutableFloatStateOf(1f) }
    var maxZoom by remember { mutableFloatStateOf(1f) }

    val savedInitialExposure = remember(context) {
        if (loadRememberLastUsed(context) && prefs.contains(KEY_LAST_EXPOSURE)) {
            prefs.getInt(KEY_LAST_EXPOSURE, 0)
        } else {
            null
        }
    }
    var pendingExposureRestore by remember { mutableStateOf(savedInitialExposure) }

    var exposureIndex by remember { mutableIntStateOf(savedInitialExposure ?: 0) }
    var minExposure by remember { mutableIntStateOf(0) }
    var maxExposure by remember { mutableIntStateOf(0) }

    var focusPoint by remember { mutableStateOf<Offset?>(null) }
    var isAeAfLocked by remember { mutableStateOf(false) }
    var bokehSupported by remember { mutableStateOf(false) }
    var nightSupported by remember { mutableStateOf(false) }
    var supportedVideoFpsOptions by remember { mutableStateOf(listOf(0, 30)) }

    var selectedVideoQuality by remember {
        mutableStateOf(
            if (loadRememberLastUsed(context)) {
                val savedQ = prefs.getString(KEY_LAST_VIDEO_QUALITY, null)
                VideoQualityOption.entries.firstOrNull { it.name == savedQ }
                    ?: VideoQualityOption.HD
            } else {
                VideoQualityOption.HD
            }
        )
    }
    var supportedVideoQualities by remember {
        mutableStateOf(listOf(VideoQualityOption.SD, VideoQualityOption.HD))
    }

    fun persistSessionIfEnabled() {
        if (rememberLastUsed) {
            saveLastSessionState(
                context = context,
                mode = mode,
                timerSeconds = timerSeconds,
                flashMode = flashMode,
                exposureIndex = exposureIndex,
                proIso = proIso,
                proShutterMs = proShutterMs,
                proWhiteBalance = proWhiteBalance,
                proFocusDiopters = proFocusDiopters,
                videoQuality = selectedVideoQuality,
                useBackCamera = useBackCamera,
                zoomRatio = zoomRatio
            )
        }
    }

    LaunchedEffect(
        rememberLastUsed,
        mode,
        timerSeconds,
        flashMode,
        exposureIndex,
        proIso,
        proShutterMs,
        proWhiteBalance,
        proFocusDiopters,
        selectedVideoQuality,
        useBackCamera,
        zoomRatio
    ) {
        if (rememberLastUsed) {
            persistSessionIfEnabled()
        }
    }

    fun buildRecorderForQuality(option: VideoQualityOption): Recorder {
        val fallbackSelector = QualitySelector.fromOrderedList(
            listOf(option.quality, Quality.HD, Quality.SD),
            androidx.camera.video.FallbackStrategy.lowerQualityOrHigherThan(Quality.SD)
        )
        return Recorder.Builder()
            .setQualitySelector(fallbackSelector)
            .build()
    }

    fun buildVideoCaptureForRecorder(rec: Recorder): VideoCapture<Recorder> {
        val builder = VideoCapture.Builder(rec)
            .setResolutionSelector(buildResolutionSelector(aspectRatio))
            .setVideoStabilizationEnabled(videoStabilizationEnabled)
        if (videoTargetFps > 0) {
            val extender = Camera2Interop.Extender(builder)
            extender.setCaptureRequestOption(
                CaptureRequest.CONTROL_AE_TARGET_FPS_RANGE,
                Range(videoTargetFps, videoTargetFps)
            )
        }
        return builder.build()
    }

    var recorder by remember { mutableStateOf(buildRecorderForQuality(selectedVideoQuality)) }
    var videoCapture by remember { mutableStateOf(buildVideoCaptureForRecorder(recorder)) }
    var activeRecording by remember { mutableStateOf<Recording?>(null) }
    var isRecording by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableLongStateOf(0L) }

    fun unlockAeAf() {
        isAeAfLocked = false
        focusPoint = null
        try {
            camera?.cameraControl?.cancelFocusAndMetering()
        } catch (_: Exception) {
        }
    }

    fun stopActiveRecordingSafely() {
        try {
            activeRecording?.stop()
        } catch (_: Exception) {
        }
        activeRecording = null
        isRecording = false
    }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordingSeconds = 0L
            while (isRecording) {
                delay(1000L)
                recordingSeconds += 1L
            }
        } else {
            recordingSeconds = 0L
        }
    }

    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }
    var recordVideoAudio by remember {
        mutableStateOf(prefs.getBoolean(KEY_RECORD_AUDIO, hasAudioPermission))
    }
    LaunchedEffect(recordVideoAudio) {
        prefs.edit().putBoolean(KEY_RECORD_AUDIO, recordVideoAudio).apply()
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasAudioPermission = granted
        recordVideoAudio = granted
    }

    val sessionCaptures = remember { mutableStateListOf<SessionCaptureItem>() }
    var lastPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var lastPhotoThumb by remember { mutableStateOf<Bitmap?>(null) }
    var fullPhotoBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isViewingPhoto by remember { mutableStateOf(false) }
    var isViewingVideo by remember { mutableStateOf(false) }
    var isPlayingVideo by remember { mutableStateOf(false) }
    var videoPositionMs by remember { mutableLongStateOf(0L) }
    var videoDurationMs by remember { mutableLongStateOf(0L) }
    var isScrubbingVideo by remember { mutableStateOf(false) }
    var viewerZoomScale by remember { mutableFloatStateOf(1f) }
    var viewerPanOffset by remember { mutableStateOf(Offset.Zero) }
    var showMediaInfoDialog by remember { mutableStateOf(false) }
    var showLocationDialog by remember { mutableStateOf(false) }
    var pendingDeleteUri by remember { mutableStateOf<Uri?>(null) }
    var shutterPressed by remember { mutableStateOf(false) }

    var exoPlayer by remember { mutableStateOf<ExoPlayer?>(null) }

    fun resetViewerTransform() {
        viewerZoomScale = 1f
        viewerPanOffset = Offset.Zero
    }

    LaunchedEffect(exoPlayer, isViewingVideo, isPlayingVideo, isScrubbingVideo) {
        val player = exoPlayer
        if (isViewingVideo && player != null) {
            while (isViewingVideo) {
                if (!isScrubbingVideo) {
                    videoPositionMs = player.currentPosition.coerceAtLeast(0L)
                    val dur = player.duration
                    if (dur > 0L) {
                        videoDurationMs = dur
                    }
                }
                delay(200L)
            }
        }
    }

    fun recordSessionCapture(uri: Uri, thumb: Bitmap?, isVideo: Boolean) {
        lastPhotoUri = uri
        lastPhotoThumb = thumb
        sessionCaptures.removeAll { it.uri == uri }
        sessionCaptures.add(0, SessionCaptureItem(uri = uri, thumb = thumb, isVideo = isVideo))
        if (sessionCaptures.size > 20) {
            sessionCaptures.removeAt(sessionCaptures.lastIndex)
        }
    }

    fun removeSessionCapture(uri: Uri) {
        sessionCaptures.removeAll { it.uri == uri }
        val next = sessionCaptures.firstOrNull()
        lastPhotoUri = next?.uri
        lastPhotoThumb = next?.thumb
    }

    fun closeMediaViewer() {
        try {
            exoPlayer?.release()
        } catch (_: Exception) {
        }
        exoPlayer = null
        showMediaInfoDialog = false
        isPlayingVideo = false
        isViewingVideo = false
        isViewingPhoto = false
        videoPositionMs = 0L
        videoDurationMs = 0L
        isScrubbingVideo = false
        resetViewerTransform()
        fullPhotoBitmap = null
    }

    fun openCapturedMedia(uri: Uri) {
        closeMediaViewer()
        lastPhotoUri = uri
        if (isVideoUri(context, uri)) {
            fullPhotoBitmap = loadVideoFrameBitmap(context, uri)
            try {
                val player = ExoPlayer.Builder(context).build().apply {
                    setMediaItem(MediaItem.fromUri(uri))
                    prepare()
                    playWhenReady = false
                    addListener(object : Player.Listener {
                        override fun onIsPlayingChanged(playing: Boolean) {
                            isPlayingVideo = playing
                        }

                        override fun onPlaybackStateChanged(playbackState: Int) {
                            if (duration > 0L) {
                                videoDurationMs = duration
                            }
                            if (playbackState == Player.STATE_ENDED) {
                                seekTo(0L)
                                videoPositionMs = 0L
                                playWhenReady = false
                                isPlayingVideo = false
                            }
                        }
                    })
                }
                videoPositionMs = 0L
                videoDurationMs = player.duration.coerceAtLeast(0L)
                exoPlayer = player
                isViewingVideo = true
                isViewingPhoto = true
            } catch (_: Exception) {
                Toast.makeText(context, "Unable to open video player", Toast.LENGTH_SHORT).show()
            }
        } else {
            fullPhotoBitmap = loadBitmapFromUri(context, uri, sampleSize = 1)
            isViewingVideo = false
            isViewingPhoto = true
        }
    }

    fun stepSessionCapture(delta: Int) {
        if (sessionCaptures.size <= 1) return
        val currentIdx = sessionCaptures.indexOfFirst { it.uri == lastPhotoUri }
        if (currentIdx < 0) return
        val nextIdx = (currentIdx + delta).coerceIn(0, sessionCaptures.lastIndex)
        if (nextIdx != currentIdx) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            openCapturedMedia(sessionCaptures[nextIdx].uri)
        }
    }

    BackHandler(
        enabled = showMediaInfoDialog ||
                showLocationDialog ||
                isViewingPhoto ||
                isViewingSettings ||
                activeTopTab != TopSheetTab.NONE ||
                showProControls
    ) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        when {
            showMediaInfoDialog -> showMediaInfoDialog = false
            showLocationDialog -> showLocationDialog = false
            isViewingPhoto -> closeMediaViewer()
            isViewingSettings -> isViewingSettings = false
            activeTopTab != TopSheetTab.NONE -> activeTopTab = TopSheetTab.NONE
            showProControls -> showProControls = false
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP || event == Lifecycle.Event.ON_PAUSE) {
                persistSessionIfEnabled()
                countdownLeft = 0
                burstRemaining = 0
                frontScreenFlashActive = false
                if (isRecording) {
                    stopActiveRecordingSafely()
                }
                try {
                    if (exoPlayer?.isPlaying == true) {
                        exoPlayer?.pause()
                    }
                } catch (_: Exception) {
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            stopActiveRecordingSafely()
            try {
                exoPlayer?.release()
            } catch (_: Exception) {
            }
            exoPlayer = null
        }
    }

    fun shareCurrentCapture() {
        val uri = lastPhotoUri ?: return
        val isVideo = isVideoUri(context, uri)
        val mime = context.contentResolver.getType(uri)
            ?: if (isVideo) "video/mp4" else "image/jpeg"
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            context.startActivity(Intent.createChooser(shareIntent, "Share capture"))
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to share capture", Toast.LENGTH_SHORT).show()
        }
    }

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        val sourceUri = lastPhotoUri
        if (treeUri != null && sourceUri != null) {
            val saved = copyPhotoToPickedFolder(context, sourceUri, treeUri) != null
            Toast.makeText(
                context,
                if (saved) "Saved to selected folder" else "Could not save to selected folder",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val saveFolderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        if (treeUri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    treeUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or
                            Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            customSaveTreeUri = treeUri
            val folderName = getPickedFolderDisplayName(context, treeUri)
            Toast.makeText(
                context,
                "Save folder set to $folderName",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val deletePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uriToDelete = pendingDeleteUri
            if (uriToDelete != null) {
                try {
                    context.contentResolver.delete(uriToDelete, null, null)
                } catch (_: Exception) {
                }
                removeSessionCapture(uriToDelete)
            }
            if (sessionCaptures.isEmpty()) {
                closeMediaViewer()
            } else {
                lastPhotoUri?.let { openCapturedMedia(it) }
            }
            Toast.makeText(context, "Deleted", Toast.LENGTH_SHORT).show()
        }
        pendingDeleteUri = null
    }

    fun deleteCurrentPhoto() {
        val uri = lastPhotoUri ?: return
        try {
            val deleted = context.contentResolver.delete(uri, null, null)
            if (deleted > 0) {
                removeSessionCapture(uri)
                if (sessionCaptures.isEmpty()) {
                    closeMediaViewer()
                } else {
                    lastPhotoUri?.let { openCapturedMedia(it) }
                }
                Toast.makeText(context, "Deleted", Toast.LENGTH_SHORT).show()
            }
        } catch (securityException: SecurityException) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                securityException is RecoverableSecurityException
            ) {
                pendingDeleteUri = uri
                val request = IntentSenderRequest.Builder(
                    securityException.userAction.actionIntent.intentSender
                ).build()
                deletePermissionLauncher.launch(request)
            } else {
                Toast.makeText(context, "Unable to delete media", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun openGalleryApp() {
        val uri = lastPhotoUri
        val intent = if (uri != null) {
            val mimeType = context.contentResolver.getType(uri) ?: "image/*"
            Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else {
            Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, "image/*")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                val fallbackIntent = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_APP_GALLERY)
                }
                context.startActivity(fallbackIntent)
            } catch (_: Exception) {
                Toast.makeText(context, "No gallery app found", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    fun toggleTopTab(tab: TopSheetTab) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        activeTopTab = if (activeTopTab == tab) TopSheetTab.NONE else tab
    }

    fun applyZoomLevel(targetZoom: Float, triggerHaptic: Boolean = false) {
        if (maxZoom > minZoom) {
            val clamped = targetZoom.coerceIn(minZoom, maxZoom)
            if (triggerHaptic && abs(clamped - zoomRatio) >= 0.05f) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            zoomRatio = clamped
            try {
                camera?.cameraControl?.setZoomRatio(clamped)
            } catch (_: Exception) {
            }
        }
    }

    fun applyExposureLevel(nextIdx: Int, triggerHaptic: Boolean = false) {
        if (maxExposure > minExposure) {
            val clamped = nextIdx.coerceIn(minExposure, maxExposure)
            if (triggerHaptic && clamped != exposureIndex) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            exposureIndex = clamped
            try {
                camera?.cameraControl?.setExposureCompensationIndex(clamped)
            } catch (_: Exception) {
            }
        }
    }

    fun buildImageCapture(): ImageCapture {
        val builder = ImageCapture.Builder()
            .setResolutionSelector(buildResolutionSelector(aspectRatio))
            .setFlashMode(flashMode)
        if (mode == CameraMode.PRO) {
            val extender = Camera2Interop.Extender(builder)
            if (proIso > 0 || proShutterMs > 0f) {
                extender.setCaptureRequestOption(
                    CaptureRequest.CONTROL_AE_MODE,
                    CaptureRequest.CONTROL_AE_MODE_OFF
                )
                if (proIso > 0) {
                    extender.setCaptureRequestOption(CaptureRequest.SENSOR_SENSITIVITY, proIso)
                }
                if (proShutterMs > 0f) {
                    val nanos = (proShutterMs * 1_000_000f).toLong()
                    extender.setCaptureRequestOption(CaptureRequest.SENSOR_EXPOSURE_TIME, nanos)
                }
            }
            proWhiteBalance.awbMode?.let { awb ->
                extender.setCaptureRequestOption(CaptureRequest.CONTROL_AWB_MODE, awb)
            }
            if (proFocusDiopters > 0f) {
                extender.setCaptureRequestOption(
                    CaptureRequest.CONTROL_AF_MODE,
                    CaptureRequest.CONTROL_AF_MODE_OFF
                )
                extender.setCaptureRequestOption(
                    CaptureRequest.LENS_FOCUS_DISTANCE,
                    proFocusDiopters
                )
            }
        }
        return builder.build()
    }

    var imageCapture by remember { mutableStateOf(buildImageCapture()) }

    fun finalizePhotoUri(uri: Uri, showToastMessage: String?) {
        if (saveLocationExif && hasLocationPermission) {
            writeExifGpsIfPossible(context, uri, getCurrentLocationForExif(context))
        }
        val fullBmp = loadBitmapFromUri(context, uri, sampleSize = 1)
        val processedBmp = if (fullBmp != null) {
            mirrorBitmapHorizontallyIfNeeded(
                context = context,
                uri = uri,
                bitmap = fullBmp,
                shouldMirror = mirrorSelfies,
                isFrontCamera = !useBackCamera
            )
        } else {
            null
        }
        val thumbBmp = processedBmp?.let { src ->
            val targetW = (src.width / 4).coerceAtLeast(1)
            val targetH = (src.height / 4).coerceAtLeast(1)
            try {
                Bitmap.createScaledBitmap(src, targetW, targetH, true)
            } catch (_: Exception) {
                src
            }
        } ?: loadBitmapFromUri(context, uri, sampleSize = 4)

        recordSessionCapture(uri = uri, thumb = thumbBmp, isVideo = false)
        if (showToastMessage != null) {
            Toast.makeText(context, showToastMessage, Toast.LENGTH_SHORT).show()
        }
    }

    fun takePhotoNow(showToastMessage: String? = null, onDone: (() -> Unit)? = null) {
        val useScreenFlash = !useBackCamera && flashMode == ImageCapture.FLASH_MODE_ON
        if (useScreenFlash) {
            frontScreenFlashActive = true
        }

        val pickedTree = customSaveTreeUri
        if (pickedTree != null) {
            val tempFile = try {
                File.createTempFile("capture_", ".jpg", context.cacheDir)
            } catch (_: Exception) {
                frontScreenFlashActive = false
                Toast.makeText(context, "Unable to prepare capture file", Toast.LENGTH_SHORT).show()
                onDone?.invoke()
                return
            }
            val tempOptions = ImageCapture.OutputFileOptions.Builder(tempFile).build()
            imageCapture.takePicture(
                tempOptions,
                ContextCompat.getMainExecutor(context),
                object : ImageCapture.OnImageSavedCallback {
                    override fun onError(exc: ImageCaptureException) {
                        frontScreenFlashActive = false
                        tempFile.delete()
                        Toast.makeText(
                            context,
                            "Capture failed: ${exc.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                        onDone?.invoke()
                    }

                    override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                        val savedUri = copyPhotoToPickedFolder(
                            context,
                            Uri.fromFile(tempFile),
                            pickedTree
                        )
                        tempFile.delete()
                        if (savedUri != null) {
                            finalizePhotoUri(
                                savedUri,
                                showToastMessage
                                    ?: "Saved to ${getPickedFolderDisplayName(context, pickedTree)}"
                            )
                        } else {
                            Toast.makeText(
                                context,
                                "Could not save to selected folder",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        if (useScreenFlash) {
                            hostView.postDelayed({ frontScreenFlashActive = false }, 220L)
                        }
                        onDone?.invoke()
                    }
                }
            )
            return
        }

        val name = SimpleDateFormat("yyyy-MM-dd-HH-mm-ss-SSS", Locale.US)
            .format(System.currentTimeMillis())

        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, "IMG_$name")
            put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, defaultSaveFolder)
            }
        }

        val outputOptions = ImageCapture.OutputFileOptions.Builder(
            context.contentResolver,
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            contentValues
        ).build()

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onError(exc: ImageCaptureException) {
                    frontScreenFlashActive = false
                    Toast.makeText(
                        context,
                        "Capture failed: ${exc.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                    onDone?.invoke()
                }

                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    val uri = output.savedUri
                    if (uri != null) {
                        finalizePhotoUri(
                            uri,
                            showToastMessage ?: "Saved to $defaultSaveFolder"
                        )
                    }
                    if (useScreenFlash) {
                        hostView.postDelayed({ frontScreenFlashActive = false }, 220L)
                    }
                    onDone?.invoke()
                }
            }
        )
    }

    fun triggerPhotoCapture() {
        if (countdownLeft > 0 || burstRemaining > 0) return
        if (timerSeconds > 0 && mode != CameraMode.VIDEO) {
            countdownLeft = timerSeconds
        } else {
            takePhotoNow()
        }
    }

    fun triggerBurstCapture() {
        if (countdownLeft > 0 || burstRemaining > 0 || mode != CameraMode.PHOTO) return
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        burstRemaining = 3
        Toast.makeText(context, "Burst: 3 shots", Toast.LENGTH_SHORT).show()

        fun captureNext(left: Int) {
            if (left <= 0) {
                burstRemaining = 0
                return
            }
            burstRemaining = left
            takePhotoNow(
                showToastMessage = if (left == 1) "Burst saved" else null
            ) {
                if (left > 1) {
                    hostView.postDelayed({ captureNext(left - 1) }, 220L)
                } else {
                    burstRemaining = 0
                }
            }
        }

        captureNext(3)
    }

    LaunchedEffect(shutterPressed) {
        if (shutterPressed) {
            delay(130L)
            shutterPressed = false
        }
    }

    LaunchedEffect(countdownLeft) {
        if (countdownLeft > 0) {
            delay(1000L)
            if (countdownLeft == 1) {
                countdownLeft = 0
                takePhotoNow()
            } else {
                countdownLeft -= 1
            }
        }
    }

    LaunchedEffect(flashMode) {
        imageCapture.flashMode = flashMode
    }

    LaunchedEffect(mode) {
        activeTopTab = TopSheetTab.NONE
        unlockAeAf()
        if (mode != CameraMode.PRO) {
            showProControls = false
        }
        if (mode == CameraMode.VIDEO && recordVideoAudio && !hasAudioPermission) {
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
        if (mode != CameraMode.VIDEO && isRecording) {
            stopActiveRecordingSafely()
        }
    }

    LaunchedEffect(focusPoint, isAeAfLocked) {
        if (focusPoint != null && !isAeAfLocked) {
            delay(900L)
            focusPoint = null
        }
    }

    LaunchedEffect(
        mode,
        useBackCamera,
        aspectRatio,
        selectedVideoQuality,
        videoStabilizationEnabled,
        videoTargetFps,
        proIso,
        proShutterMs,
        proWhiteBalance,
        proFocusDiopters
    ) {
        val nextRecorder = buildRecorderForQuality(selectedVideoQuality)
        recorder = nextRecorder
        val nextVideoCapture = buildVideoCaptureForRecorder(nextRecorder)
        videoCapture = nextVideoCapture

        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()
                val baseSelector = if (useBackCamera) {
                    CameraSelector.DEFAULT_BACK_CAMERA
                } else {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                }

                imageCapture = buildImageCapture()
                val preview = Preview.Builder()
                    .setResolutionSelector(buildResolutionSelector(aspectRatio))
                    .build()
                    .also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }

                fun readCameraSpecs(bound: Camera) {
                    val deviceQualities = try {
                        QualitySelector.getSupportedQualities(bound.cameraInfo)
                    } catch (_: Exception) {
                        emptyList()
                    }
                    val availableOptions = VideoQualityOption.entries.filter { opt ->
                        deviceQualities.contains(opt.quality)
                    }
                    if (availableOptions.isNotEmpty()) {
                        supportedVideoQualities = availableOptions
                        if (!availableOptions.contains(selectedVideoQuality)) {
                            selectedVideoQuality = if (availableOptions.contains(VideoQualityOption.HD)) {
                                VideoQualityOption.HD
                            } else {
                                availableOptions.first()
                            }
                        }
                    } else {
                        supportedVideoQualities = listOf(VideoQualityOption.SD, VideoQualityOption.HD)
                    }

                    try {
                        val ranges = Camera2CameraInfo.from(bound.cameraInfo)
                            .getCameraCharacteristic(CameraCharacteristics.CONTROL_AE_AVAILABLE_TARGET_FPS_RANGES)
                        val fpsList = mutableListOf(0)
                        if (ranges != null) {
                            if (ranges.any { it.lower <= 30 && it.upper >= 30 }) fpsList.add(30)
                            if (ranges.any { it.lower <= 60 && it.upper >= 60 }) fpsList.add(60)
                        }
                        if (fpsList.size == 1) fpsList.add(30)
                        supportedVideoFpsOptions = fpsList
                        if (videoTargetFps !in supportedVideoFpsOptions) {
                            videoTargetFps = 0
                        }
                    } catch (_: Exception) {
                        supportedVideoFpsOptions = listOf(0, 30)
                    }

                    val zs = bound.cameraInfo.zoomState.value
                    if (zs != null) {
                        minZoom = zs.minZoomRatio
                        maxZoom = zs.maxZoomRatio.coerceAtLeast(minZoom)
                        val targetZoom = pendingZoomRestore
                        pendingZoomRestore = null
                        if (targetZoom != null && maxZoom > minZoom) {
                            val clampedZoom = targetZoom.coerceIn(minZoom, maxZoom)
                            zoomRatio = clampedZoom
                            try {
                                bound.cameraControl.setZoomRatio(clampedZoom)
                            } catch (_: Exception) {
                            }
                        } else {
                            zoomRatio = zs.zoomRatio.coerceIn(minZoom, maxZoom)
                        }
                    } else {
                        minZoom = 1f
                        maxZoom = 1f
                        zoomRatio = 1f
                        pendingZoomRestore = null
                    }

                    val expState = bound.cameraInfo.exposureState
                    minExposure = expState.exposureCompensationRange.lower
                    maxExposure = expState.exposureCompensationRange.upper
                    val targetExposure = pendingExposureRestore
                    pendingExposureRestore = null
                    if (targetExposure != null && maxExposure > minExposure) {
                        val clampedExp = targetExposure.coerceIn(minExposure, maxExposure)
                        exposureIndex = clampedExp
                        try {
                            bound.cameraControl.setExposureCompensationIndex(clampedExp)
                        } catch (_: Exception) {
                        }
                    } else {
                        exposureIndex = expState.exposureCompensationIndex.coerceIn(minExposure, maxExposure)
                    }

                    try {
                        val apertures = Camera2CameraInfo.from(bound.cameraInfo)
                            .getCameraCharacteristic(CameraCharacteristics.LENS_INFO_AVAILABLE_APERTURES)
                        val firstAperture = apertures?.firstOrNull()
                        apertureLabel = if (firstAperture != null) {
                            String.format(Locale.US, "f/%.1f", firstAperture)
                        } else {
                            "f/1.8"
                        }
                    } catch (_: Exception) {
                        apertureLabel = "f/1.8"
                    }
                }

                cameraProvider.unbindAll()
                bokehSupported = false
                nightSupported = false
                unlockAeAf()

                if (mode == CameraMode.PORTRAIT) {
                    val extFuture = ExtensionsManager.getInstanceAsync(context, cameraProvider)
                    extFuture.addListener({
                        try {
                            val extManager = extFuture.get()
                            val supportsBokeh = extManager.isExtensionAvailable(
                                baseSelector,
                                ExtensionMode.BOKEH
                            )
                            bokehSupported = supportsBokeh
                            val finalSelector = if (supportsBokeh) {
                                extManager.getExtensionEnabledCameraSelector(
                                    baseSelector,
                                    ExtensionMode.BOKEH
                                )
                            } else {
                                baseSelector
                            }

                            cameraProvider.unbindAll()
                            val boundCamera = cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                finalSelector,
                                preview,
                                imageCapture
                            ).also { cam ->
                                if (!supportsBokeh && pendingZoomRestore == null) {
                                    val portraitZoom = 1.5f.coerceIn(
                                        cam.cameraInfo.zoomState.value?.minZoomRatio ?: 1f,
                                        cam.cameraInfo.zoomState.value?.maxZoomRatio ?: 1.5f
                                    )
                                    cam.cameraControl.setZoomRatio(portraitZoom)
                                }
                            }
                            camera = boundCamera
                            readCameraSpecs(boundCamera)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }, ContextCompat.getMainExecutor(context))
                    return@addListener
                }

                if (mode == CameraMode.NIGHT) {
                    val extFuture = ExtensionsManager.getInstanceAsync(context, cameraProvider)
                    extFuture.addListener({
                        try {
                            val extManager = extFuture.get()
                            val supportsNight = extManager.isExtensionAvailable(
                                baseSelector,
                                ExtensionMode.NIGHT
                            )
                            nightSupported = supportsNight
                            val finalSelector = if (supportsNight) {
                                extManager.getExtensionEnabledCameraSelector(
                                    baseSelector,
                                    ExtensionMode.NIGHT
                                )
                            } else {
                                baseSelector
                            }

                            cameraProvider.unbindAll()
                            val boundCamera = cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                finalSelector,
                                preview,
                                imageCapture
                            )
                            camera = boundCamera
                            readCameraSpecs(boundCamera)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }, ContextCompat.getMainExecutor(context))
                    return@addListener
                }

                val boundCamera = if (mode == CameraMode.VIDEO) {
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        baseSelector,
                        preview,
                        nextVideoCapture
                    )
                } else {
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        baseSelector,
                        preview,
                        imageCapture
                    )
                }

                camera = boundCamera
                readCameraSpecs(boundCamera)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }, ContextCompat.getMainExecutor(context))
    }

    fun toggleVideoRecording() {
        if (isRecording) {
            stopActiveRecordingSafely()
            return
        }

        val activeRecorder = recorder
        val pickedTree = customSaveTreeUri
        if (pickedTree != null) {
            val tempFile = try {
                File.createTempFile("record_", ".mp4", context.cacheDir)
            } catch (_: Exception) {
                Toast.makeText(context, "Unable to prepare recording file", Toast.LENGTH_SHORT).show()
                return
            }
            val fileOutput = androidx.camera.video.FileOutputOptions.Builder(tempFile).build()
            val pending = activeRecorder.prepareRecording(context, fileOutput).let { rec ->
                if (recordVideoAudio && hasAudioPermission) rec.withAudioEnabled() else rec
            }
            activeRecording = pending.start(ContextCompat.getMainExecutor(context)) { event ->
                when (event) {
                    is VideoRecordEvent.Start -> isRecording = true
                    is VideoRecordEvent.Finalize -> {
                        isRecording = false
                        activeRecording = null
                        if (!event.hasError() && tempFile.exists()) {
                            val copiedUri = copyPhotoToPickedFolder(
                                context,
                                Uri.fromFile(tempFile),
                                pickedTree
                            )
                            if (copiedUri != null) {
                                val thumb = loadVideoFrameBitmap(context, copiedUri)
                                recordSessionCapture(uri = copiedUri, thumb = thumb, isVideo = true)
                                Toast.makeText(
                                    context,
                                    "Saved video to ${getPickedFolderDisplayName(context, pickedTree)}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                Toast.makeText(
                                    context,
                                    "Could not save video to selected folder",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        } else {
                            Toast.makeText(
                                context,
                                "Video error: ${event.error}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        tempFile.delete()
                    }
                }
            }
            return
        }

        val name = SimpleDateFormat("yyyy-MM-dd-HH-mm-ss-SSS", Locale.US)
            .format(System.currentTimeMillis())

        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, "VID_$name")
            put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Video.Media.RELATIVE_PATH, defaultSaveFolder)
            }
        }

        val mediaStoreOutput = MediaStoreOutputOptions.Builder(
            context.contentResolver,
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        ).setContentValues(contentValues).build()

        val pending = activeRecorder.prepareRecording(context, mediaStoreOutput).let { rec ->
            if (recordVideoAudio && hasAudioPermission) rec.withAudioEnabled() else rec
        }

        activeRecording = pending.start(ContextCompat.getMainExecutor(context)) { event ->
            when (event) {
                is VideoRecordEvent.Start -> isRecording = true
                is VideoRecordEvent.Finalize -> {
                    isRecording = false
                    activeRecording = null
                    if (!event.hasError()) {
                        val savedUri = event.outputResults.outputUri
                        if (savedUri != Uri.EMPTY) {
                            val thumb = loadVideoFrameBitmap(context, savedUri)
                            recordSessionCapture(uri = savedUri, thumb = thumb, isVideo = true)
                        }
                        Toast.makeText(
                            context,
                            "Saved video to $defaultSaveFolder",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Toast.makeText(
                            context,
                            "Video error: ${event.error}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    LaunchedEffect(
        isViewingSettings,
        isViewingPhoto,
        mode,
        isRecording,
        countdownLeft,
        burstRemaining
    ) {
        onRegisterVolumeShutter { _ ->
            if (isViewingSettings || isViewingPhoto) return@onRegisterVolumeShutter false
            shutterPressed = true
            if (mode == CameraMode.VIDEO) {
                toggleVideoRecording()
                true
            } else if (countdownLeft == 0 && burstRemaining == 0) {
                triggerPhotoCapture()
                true
            } else {
                false
            }
        }
    }

    val shutterCornerRadius by animateFloatAsState(
        targetValue = if (mode == CameraMode.VIDEO && isRecording) 26f else 46f,
        animationSpec = ExpressiveSpringBouncy,
        label = "shutterRadius"
    )
    val shutterScale by animateFloatAsState(
        targetValue = when {
            shutterPressed -> 0.88f
            mode == CameraMode.VIDEO && isRecording -> 1.06f
            else -> 1f
        },
        animationSpec = ExpressiveSpringBouncy,
        label = "shutterScale"
    )
    val shutterBg by animateColorAsState(
        targetValue = when {
            mode == CameraMode.VIDEO && isRecording -> Color(0xFFEA4335)
            mode == CameraMode.VIDEO -> MaterialTheme.colorScheme.tertiaryContainer
            else -> MaterialTheme.colorScheme.primaryContainer
        },
        animationSpec = tween(durationMillis = 220),
        label = "shutterBg"
    )
    val shutterInnerColor by animateColorAsState(
        targetValue = when {
            mode == CameraMode.VIDEO && isRecording -> Color.White
            mode == CameraMode.VIDEO -> Color(0xFFEA4335)
            else -> MaterialTheme.colorScheme.primary
        },
        animationSpec = tween(durationMillis = 220),
        label = "shutterInner"
    )
    val focusRingScale by animateFloatAsState(
        targetValue = if (focusPoint != null) 1f else 1.35f,
        animationSpec = ExpressiveSpringBouncy,
        label = "focusRingScale"
    )

    val activeRatioFloat = aspectRatio.ratioFloat

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        val viewfinderModifier = if (activeRatioFloat != null) {
            Modifier
                .fillMaxWidth()
                .aspectRatio(activeRatioFloat)
        } else {
            Modifier.fillMaxSize()
        }

        Box(modifier = viewfinderModifier) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { previewView }
            )

            if (showFramingGrid || showHorizonLine) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 1.dp.toPx()
                    if (showFramingGrid) {
                        val lineColor = Color.White.copy(alpha = 0.28f)
                        val thirdW = size.width / 3f
                        val thirdH = size.height / 3f

                        drawLine(
                            color = lineColor,
                            start = Offset(thirdW, 0f),
                            end = Offset(thirdW, size.height),
                            strokeWidth = strokeWidth
                        )
                        drawLine(
                            color = lineColor,
                            start = Offset(thirdW * 2f, 0f),
                            end = Offset(thirdW * 2f, size.height),
                            strokeWidth = strokeWidth
                        )
                        drawLine(
                            color = lineColor,
                            start = Offset(0f, thirdH),
                            end = Offset(size.width, thirdH),
                            strokeWidth = strokeWidth
                        )
                        drawLine(
                            color = lineColor,
                            start = Offset(0f, thirdH * 2f),
                            end = Offset(size.width, thirdH * 2f),
                            strokeWidth = strokeWidth
                        )
                    }

                    if (showHorizonLine) {
                        val centerY = size.height / 2f
                        val insetX = size.width * 0.14f
                        val horizonColor = Color(0xFFA8C7FA).copy(alpha = 0.65f)
                        drawLine(
                            color = horizonColor,
                            start = Offset(insetX, centerY),
                            end = Offset(size.width - insetX, centerY),
                            strokeWidth = 1.5.dp.toPx()
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(camera) {
                        detectTapGestures(
                            onTap = { offset ->
                                activeTopTab = TopSheetTab.NONE
                                focusPoint = offset
                                isAeAfLocked = true
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val factory = previewView.meteringPointFactory
                                val point = factory.createPoint(offset.x, offset.y)
                                val action = FocusMeteringAction.Builder(
                                    point,
                                    FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE
                                ).setAutoCancelDuration(5L, TimeUnit.SECONDS).build()
                                camera?.cameraControl?.startFocusAndMetering(action)
                            },
                            onDoubleTap = {
                                if (maxZoom > minZoom) {
                                    applyZoomLevel(1f, triggerHaptic = true)
                                    Toast.makeText(
                                        context,
                                        "Zoom reset to ${String.format(Locale.US, "%.1fx", zoomRatio)}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        )
                    }
                    .pointerInput(camera, minZoom, maxZoom) {
                        detectTransformGestures(panZoomLock = false) { _, _, zoomChange, _ ->
                            if (maxZoom > minZoom && zoomChange != 1f) {
                                val boostedFactor = 1f + ((zoomChange - 1f) * 1.45f)
                                val currentZoom = camera?.cameraInfo?.zoomState?.value?.zoomRatio ?: zoomRatio
                                val nextZoom = (currentZoom * boostedFactor).coerceIn(minZoom, maxZoom)
                                applyZoomLevel(nextZoom, triggerHaptic = false)
                            }
                        }
                    }
            )

            if (showFocusIndicator) {
                focusPoint?.let { tap ->
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (tap.x - 36.dp.toPx()).roundToInt(),
                                    y = (tap.y - 36.dp.toPx()).roundToInt()
                                )
                            }
                            .scale(focusRingScale)
                            .size(72.dp)
                            .border(
                                width = 2.5.dp,
                                color = if (isAeAfLocked) {
                                    MaterialTheme.colorScheme.tertiary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                shape = CircleShape
                            )
                    )
                }
            }
        }

        if (frontScreenFlashActive) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = 0.9f))
            )
        }

        AnimatedVisibility(
            visible = countdownLeft > 0,
            modifier = Modifier.align(Alignment.Center),
            enter = scaleIn(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) + fadeIn(),
            exit = scaleOut(animationSpec = tween(160)) + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(36.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f))
                    .padding(horizontal = 36.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "$countdownLeft",
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                FilledTonalButton(
                    modifier = Modifier.padding(top = 8.dp),
                    onClick = { countdownLeft = 0 }
                ) {
                    Text("Cancel")
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(32.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
                tonalElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (mode != CameraMode.VIDEO) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(22.dp))
                                .clickable { toggleTopTab(TopSheetTab.FLASH) }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = when (flashMode) {
                                    ImageCapture.FLASH_MODE_ON -> Icons.Rounded.FlashOn
                                    ImageCapture.FLASH_MODE_OFF -> Icons.Rounded.FlashOff
                                    else -> Icons.Rounded.FlashAuto
                                },
                                contentDescription = "Flash options",
                                tint = if (activeTopTab == TopSheetTab.FLASH || flashMode == ImageCapture.FLASH_MODE_ON) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = when (flashMode) {
                                    ImageCapture.FLASH_MODE_ON -> "On"
                                    ImageCapture.FLASH_MODE_OFF -> "Off"
                                    else -> "Auto"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = if (isRecording) Color(0xFFEA4335) else MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = if (isRecording) "REC" else "VIDEO",
                                    color = if (isRecording) Color.White else MaterialTheme.colorScheme.onSecondaryContainer,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                            if (isRecording) {
                                Text(
                                    text = formatRecordingDuration(recordingSeconds),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    if (mode != CameraMode.VIDEO) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(22.dp))
                                .clickable { toggleTopTab(TopSheetTab.TIMER) }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = "Timer options",
                                tint = if (activeTopTab == TopSheetTab.TIMER || timerSeconds > 0) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (timerSeconds == 0) "Off" else "${timerSeconds}s",
                                color = if (timerSeconds > 0) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }
                    }

                    if (mode == CameraMode.PRO) {
                        IconButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showProControls = !showProControls
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = if (showProControls) "Minimize Pro controls" else "Open Pro controls",
                                tint = if (showProControls) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { toggleTopTab(TopSheetTab.ZOOM) }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ZoomIn,
                            contentDescription = "Zoom bar",
                            tint = if (activeTopTab == TopSheetTab.ZOOM) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (mode == CameraMode.PORTRAIT && !bokehSupported) {
                                "1.5x"
                            } else {
                                String.format(Locale.US, "%.1fx", zoomRatio)
                            },
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }
            }

            if (mode == CameraMode.NIGHT && !nightSupported) {
                Surface(
                    modifier = Modifier.padding(top = 8.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.88f)
                ) {
                    Text(
                        text = "Night extension unavailable on this lens — using standard low-light capture",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedVisibility(
                    visible = isAeAfLocked,
                    enter = fadeIn(tween(140)) + scaleIn(ExpressiveSpringBouncy),
                    exit = fadeOut(tween(120)) + scaleOut(tween(120))
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.94f),
                        tonalElevation = 4.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    unlockAeAf()
                                },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "AE/AF Locked",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Icon(
                                    imageVector = Icons.Rounded.LockOpen,
                                    contentDescription = "Unlock AE/AF",
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            if (maxExposure > minExposure) {
                                Row(
                                    modifier = Modifier.width(168.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (exposureIndex > 0) "+$exposureIndex" else "$exposureIndex",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                    Slider(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(24.dp),
                                        value = exposureIndex.toFloat(),
                                        onValueChange = { v ->
                                            applyExposureLevel(v.roundToInt(), triggerHaptic = true)
                                        },
                                        valueRange = minExposure.toFloat()..maxExposure.toFloat(),
                                        colors = SliderDefaults.colors(
                                            thumbColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                            activeTrackColor = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                    val settingsInteraction = remember { MutableInteractionSource() }
                    Surface(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .indication(
                                interactionSource = settingsInteraction,
                                indication = ripple(
                                    bounded = true,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            .clickable(
                                interactionSource = settingsInteraction,
                                indication = null
                            ) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                activeTopTab = TopSheetTab.NONE
                                isViewingSettings = true
                            },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
                        tonalElevation = 4.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Open settings",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = activeTopTab != TopSheetTab.NONE &&
                        !(activeTopTab != TopSheetTab.ZOOM && mode == CameraMode.VIDEO),
                enter = fadeIn(tween(150)) +
                        slideInVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            initialOffsetY = { -it / 2 }
                        ) +
                        scaleIn(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            initialScale = 0.94f
                        ),
                exit = fadeOut(tween(140)) +
                        slideOutVertically(animationSpec = tween(150), targetOffsetY = { -it / 2 }) +
                        scaleOut(animationSpec = tween(140), targetScale = 0.95f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    contentAlignment = if (activeTopTab == TopSheetTab.ZOOM) {
                        Alignment.CenterEnd
                    } else {
                        Alignment.Center
                    }
                ) {
                    Surface(
                        modifier = if (activeTopTab == TopSheetTab.ZOOM) {
                            Modifier.widthIn(min = 180.dp, max = 264.dp)
                        } else {
                            Modifier.fillMaxWidth()
                        },
                        shape = RoundedCornerShape(if (activeTopTab == TopSheetTab.ZOOM) 24.dp else 32.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
                        tonalElevation = 4.dp
                    ) {
                        when (activeTopTab) {
                            TopSheetTab.FLASH -> {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(6.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    val options = listOf(
                                        ImageCapture.FLASH_MODE_AUTO to "Auto",
                                        ImageCapture.FLASH_MODE_ON to "On",
                                        ImageCapture.FLASH_MODE_OFF to "Off"
                                    )
                                    options.forEach { (modeValue, label) ->
                                        val selected = flashMode == modeValue
                                        val itemScale by animateFloatAsState(
                                            targetValue = if (selected) 1.04f else 1f,
                                            animationSpec = ExpressiveSpringBouncy,
                                            label = "flashScale"
                                        )
                                        Box(
                                            modifier = Modifier
                                                .scale(itemScale)
                                                .clip(RoundedCornerShape(22.dp))
                                                .background(
                                                    if (selected) MaterialTheme.colorScheme.primaryContainer
                                                    else Color.Transparent
                                                )
                                                .clickable {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    flashMode = modeValue
                                                    activeTopTab = TopSheetTab.NONE
                                                }
                                                .padding(horizontal = 20.dp, vertical = 8.dp)
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (selected) {
                                                    MaterialTheme.colorScheme.onPrimaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.onSurface
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            TopSheetTab.TIMER -> {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(6.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    val timerOptions = listOf(0 to "Off", 3 to "3s", 5 to "5s", 10 to "10s")
                                    timerOptions.forEach { (seconds, label) ->
                                        val selected = timerSeconds == seconds
                                        val itemScale by animateFloatAsState(
                                            targetValue = if (selected) 1.04f else 1f,
                                            animationSpec = ExpressiveSpringBouncy,
                                            label = "timerScale"
                                        )
                                        Box(
                                            modifier = Modifier
                                                .scale(itemScale)
                                                .clip(RoundedCornerShape(22.dp))
                                                .background(
                                                    if (selected) MaterialTheme.colorScheme.primaryContainer
                                                    else Color.Transparent
                                                )
                                                .clickable {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    timerSeconds = seconds
                                                    activeTopTab = TopSheetTab.NONE
                                                }
                                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (selected) {
                                                    MaterialTheme.colorScheme.onPrimaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.onSurface
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            TopSheetTab.ZOOM -> {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.secondaryContainer
                                        ) {
                                            Text(
                                                text = String.format(Locale.US, "%.1fx", zoomRatio),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        if (maxZoom > minZoom) {
                                            Slider(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(28.dp),
                                                value = zoomRatio.coerceIn(minZoom, maxZoom),
                                                onValueChange = { nextVal ->
                                                    applyZoomLevel(nextVal, triggerHaptic = true)
                                                },
                                                valueRange = minZoom..maxZoom,
                                                colors = SliderDefaults.colors(
                                                    thumbColor = MaterialTheme.colorScheme.primary,
                                                    activeTrackColor = MaterialTheme.colorScheme.primary
                                                )
                                            )
                                        } else {
                                            Text(
                                                text = "Fixed zoom",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                                            )
                                        }
                                    }

                                    if (maxZoom > minZoom) {
                                        val supportedPresets = listOf(0.6f, 1f, 2f).filter { preset ->
                                            preset in minZoom..maxZoom
                                        }
                                        if (supportedPresets.isNotEmpty()) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                supportedPresets.forEach { preset ->
                                                    val isPresetActive = abs(zoomRatio - preset) < 0.08f
                                                    val presetLabel = if (preset == 1f) {
                                                        "1x"
                                                    } else {
                                                        String.format(Locale.US, "%.1fx", preset)
                                                    }
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(RoundedCornerShape(18.dp))
                                                            .background(
                                                                if (isPresetActive) {
                                                                    MaterialTheme.colorScheme.primaryContainer
                                                                } else {
                                                                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
                                                                }
                                                            )
                                                            .clickable {
                                                                applyZoomLevel(preset, triggerHaptic = true)
                                                            }
                                                            .padding(vertical = 5.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = presetLabel,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = if (isPresetActive) FontWeight.Bold else FontWeight.Medium,
                                                            color = if (isPresetActive) {
                                                                MaterialTheme.colorScheme.onPrimaryContainer
                                                            } else {
                                                                MaterialTheme.colorScheme.onSecondaryContainer
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            TopSheetTab.NONE -> Unit
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(
                visible = mode == CameraMode.PRO && showProControls,
                enter = slideInVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    initialOffsetY = { it / 2 }
                ) + scaleIn(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    initialScale = 0.94f
                ) + fadeIn(),
                exit = slideOutVertically(animationSpec = tween(160), targetOffsetY = { it / 2 }) +
                        scaleOut(animationSpec = tween(150), targetScale = 0.95f) +
                        fadeOut()
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(30.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    tonalElevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Pro Controls · $apertureLabel",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(
                                modifier = Modifier.size(32.dp),
                                onClick = { showProControls = false }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Minimize Pro controls",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        if (maxExposure > minExposure) {
                            Text(
                                text = "Exposure: ${if (exposureIndex > 0) "+$exposureIndex" else "$exposureIndex"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Slider(
                                value = exposureIndex.toFloat(),
                                onValueChange = { newVal ->
                                    applyExposureLevel(newVal.roundToInt(), triggerHaptic = true)
                                },
                                valueRange = minExposure.toFloat()..maxExposure.toFloat(),
                                colors = SliderDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.primary,
                                    activeTrackColor = MaterialTheme.colorScheme.primary
                                )
                            )
                        }

                        Text(
                            text = if (proIso == 0) "ISO: Auto" else "ISO: $proIso",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Slider(
                            value = proIso.toFloat(),
                            onValueChange = { value ->
                                val nextIso = ((value / 100f).roundToInt() * 100).coerceIn(0, 3200)
                                if (nextIso != proIso) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                proIso = nextIso
                            },
                            valueRange = 0f..3200f,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.secondary,
                                activeTrackColor = MaterialTheme.colorScheme.secondary
                            )
                        )

                        Text(
                            text = if (proShutterMs == 0f) {
                                "Shutter: Auto"
                            } else {
                                "Shutter: ${String.format(Locale.US, "%.0f", proShutterMs)} ms"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Slider(
                            value = proShutterMs,
                            onValueChange = { value ->
                                proShutterMs = if (value < 2f) 0f else value
                            },
                            valueRange = 0f..66f,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.tertiary,
                                activeTrackColor = MaterialTheme.colorScheme.tertiary
                            )
                        )

                        Text(
                            text = if (proFocusDiopters <= 0.02f) {
                                "Focus: Auto"
                            } else {
                                "Focus: ${String.format(Locale.US, "%.1f", proFocusDiopters)} diopters"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Slider(
                            value = proFocusDiopters,
                            onValueChange = { value ->
                                proFocusDiopters = if (value < 0.05f) 0f else value
                            },
                            valueRange = 0f..10f,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )

                        Text(
                            text = "White balance: ${proWhiteBalance.label}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            WhiteBalancePreset.entries.forEach { wb ->
                                val selected = proWhiteBalance == wb
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.primaryContainer
                                            else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f)
                                        )
                                        .clickable {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            proWhiteBalance = wb
                                        }
                                        .padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = wb.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (mode == CameraMode.PHOTO) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
                        tonalElevation = 4.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .clickable(enabled = countdownLeft == 0 && burstRemaining == 0) {
                                    triggerBurstCapture()
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = "Burst mode",
                                tint = if (burstRemaining > 0) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (burstRemaining > 0) "Burst $burstRemaining" else "Burst ×3",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(32.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.84f),
                tonalElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CameraMode.entries.forEach { item ->
                        val selected = mode == item
                        val pillScale by animateFloatAsState(
                            targetValue = if (selected) 1.03f else 0.98f,
                            animationSpec = ExpressiveSpringBouncy,
                            label = "modePillScale"
                        )
                        val pillBg by animateColorAsState(
                            targetValue = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                Color.Transparent
                            },
                            animationSpec = tween(durationMillis = 180),
                            label = "modePill"
                        )
                        val pillText by animateColorAsState(
                            targetValue = if (selected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                            },
                            animationSpec = tween(durationMillis = 180),
                            label = "modeText"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .scale(pillScale)
                                .clip(RoundedCornerShape(26.dp))
                                .background(pillBg)
                                .clickable {
                                    if (mode != item) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        mode = item
                                    }
                                }
                                .padding(horizontal = 6.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item.label,
                                color = pillText,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(36.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f),
                tonalElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val thumbScale by animateFloatAsState(
                        targetValue = if (lastPhotoThumb != null) 1f else 0.94f,
                        animationSpec = ExpressiveSpringBouncy,
                        label = "thumbScale"
                    )
                    Box(
                        modifier = Modifier
                            .scale(thumbScale)
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
                            .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.8f), CircleShape)
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val uri = lastPhotoUri
                                if (uri != null) {
                                    openCapturedMedia(uri)
                                } else {
                                    closeMediaViewer()
                                    isViewingPhoto = true
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        val thumb = lastPhotoThumb
                        if (thumb != null) {
                            Image(
                                bitmap = thumb.asImageBitmap(),
                                contentDescription = "Open last capture",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .scale(shutterScale)
                            .size(86.dp)
                            .clip(RoundedCornerShape(shutterCornerRadius.dp))
                            .background(shutterBg)
                            .border(3.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(shutterCornerRadius.dp))
                            .clickable(enabled = countdownLeft == 0 && burstRemaining == 0) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                shutterPressed = true
                                if (mode == CameraMode.VIDEO) {
                                    toggleVideoRecording()
                                } else {
                                    triggerPhotoCapture()
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (mode == CameraMode.VIDEO && isRecording) 30.dp else 64.dp)
                                .clip(RoundedCornerShape(if (mode == CameraMode.VIDEO && isRecording) 10.dp else 32.dp))
                                .background(shutterInnerColor)
                        )
                    }

                    val switchScale by animateFloatAsState(
                        targetValue = if (isRecording) 0.92f else 1f,
                        animationSpec = ExpressiveSpringSnappy,
                        label = "switchScale"
                    )
                    Box(
                        modifier = Modifier
                            .scale(switchScale)
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .border(2.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), CircleShape)
                            .clickable(enabled = !isRecording) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                dialRotation += 180f
                                useBackCamera = !useBackCamera
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Cameraswitch,
                            contentDescription = "Switch front or back camera",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier
                                .size(26.dp)
                                .rotate(animatedDialAngle)
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = isViewingSettings,
            enter = slideInVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                initialOffsetY = { it / 6 }
            ) + fadeIn(tween(180)),
            exit = slideOutVertically(animationSpec = tween(160), targetOffsetY = { it / 6 }) +
                    fadeOut(tween(150))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    FilledTonalButton(
                        shape = RoundedCornerShape(28.dp),
                        onClick = { isViewingSettings = false }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Close",
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tonalElevation = 4.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Viewfinder & Display",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Aspect ratio (${aspectRatio.label})",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CameraAspectRatio.entries.forEach { ratioOption ->
                                    val selected = aspectRatio == ratioOption
                                    if (selected) {
                                        Button(
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(20.dp),
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                aspectRatio = ratioOption
                                                saveAspectRatioPref(context, ratioOption)
                                                Toast.makeText(
                                                    context,
                                                    "Aspect ratio: ${ratioOption.label}",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        ) {
                                            Text(ratioOption.label, maxLines = 1)
                                        }
                                    } else {
                                        FilledTonalButton(
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(20.dp),
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                aspectRatio = ratioOption
                                                saveAspectRatioPref(context, ratioOption)
                                                Toast.makeText(
                                                    context,
                                                    "Aspect ratio: ${ratioOption.label}",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        ) {
                                            Text(ratioOption.label, maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider()

                        SettingsToggleRow(
                            title = "Remember last used settings",
                            subtitle = "Restore last mode, timer, flash, exposure, and Pro values on launch",
                            checked = rememberLastUsed,
                            onCheckedChange = { enabled ->
                                rememberLastUsed = enabled
                                saveRememberLastUsedPref(context, enabled)
                                if (enabled) {
                                    persistSessionIfEnabled()
                                } else {
                                    clearLastSessionState(context)
                                }
                            }
                        )

                        HorizontalDivider()

                        SettingsToggleRow(
                            title = "Mirror front selfies",
                            subtitle = "Flip front-camera photos horizontally",
                            checked = mirrorSelfies,
                            onCheckedChange = { mirrorSelfies = it }
                        )

                        HorizontalDivider()

                        SettingsToggleRow(
                            title = "Save location in photos",
                            subtitle = if (hasLocationPermission) {
                                "Attach GPS coordinates to photo EXIF metadata"
                            } else {
                                "Requires location permission in Manifest & App Info"
                            },
                            checked = saveLocationExif && hasLocationPermission,
                            onCheckedChange = { checked ->
                                if (checked) {
                                    if (hasLocationPermission) {
                                        saveLocationExif = true
                                    } else {
                                        locationPermissionLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    }
                                } else {
                                    saveLocationExif = false
                                }
                            }
                        )

                        if (!hasLocationPermission) {
                            FilledTonalButton(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                onClick = { openAppSettingsPage(context) }
                            ) {
                                Text("Open App Permission Settings")
                            }
                        }

                        HorizontalDivider()

                        SettingsToggleRow(
                            title = "Framing grid",
                            subtitle = "Show 3×3 alignment lines on preview",
                            checked = showFramingGrid,
                            onCheckedChange = { showFramingGrid = it }
                        )

                        HorizontalDivider()

                        SettingsToggleRow(
                            title = "Level / Horizon line",
                            subtitle = "Show center level guide on preview",
                            checked = showHorizonLine,
                            onCheckedChange = { showHorizonLine = it }
                        )

                        HorizontalDivider()

                        SettingsToggleRow(
                            title = "Tap-to-focus & AE/AF lock",
                            subtitle = "Lock focus and exposure when tapping preview",
                            checked = showFocusIndicator,
                            onCheckedChange = { showFocusIndicator = it }
                        )

                        HorizontalDivider()

                        SettingsToggleRow(
                            title = "Keep screen awake",
                            subtitle = "Prevent display sleep while camera is open",
                            checked = keepScreenOnEnabled,
                            onCheckedChange = { keepScreenOnEnabled = it }
                        )
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tonalElevation = 4.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Capture & Storage",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Video quality (${selectedVideoQuality.label})",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                supportedVideoQualities.forEach { qualityOpt ->
                                    val selected = selectedVideoQuality == qualityOpt
                                    val shortLabel = when (qualityOpt) {
                                        VideoQualityOption.SD -> "SD"
                                        VideoQualityOption.HD -> "HD"
                                        VideoQualityOption.FHD -> "FHD"
                                    }
                                    if (selected) {
                                        Button(
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(20.dp),
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                selectedVideoQuality = qualityOpt
                                            }
                                        ) {
                                            Text(shortLabel, maxLines = 1)
                                        }
                                    } else {
                                        FilledTonalButton(
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(20.dp),
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                selectedVideoQuality = qualityOpt
                                            }
                                        ) {
                                            Text(shortLabel, maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider()

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            val fpsLabel = if (videoTargetFps == 0) "Auto" else "$videoTargetFps FPS"
                            Text(
                                text = "Video frame rate ($fpsLabel)",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                supportedVideoFpsOptions.forEach { fpsOption ->
                                    val selected = videoTargetFps == fpsOption
                                    val label = if (fpsOption == 0) "Auto" else "${fpsOption}fps"
                                    if (selected) {
                                        Button(
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(20.dp),
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                videoTargetFps = fpsOption
                                            }
                                        ) {
                                            Text(label, maxLines = 1)
                                        }
                                    } else {
                                        FilledTonalButton(
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(20.dp),
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                videoTargetFps = fpsOption
                                            }
                                        ) {
                                            Text(label, maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider()

                        SettingsToggleRow(
                            title = "Video stabilization",
                            subtitle = "Reduce camera shake during video recording",
                            checked = videoStabilizationEnabled,
                            onCheckedChange = { videoStabilizationEnabled = it }
                        )

                        HorizontalDivider()

                        SettingsToggleRow(
                            title = "Record audio in Video mode",
                            subtitle = if (hasAudioPermission) {
                                "Microphone enabled"
                            } else {
                                "Requires microphone permission"
                            },
                            checked = recordVideoAudio && hasAudioPermission,
                            onCheckedChange = { checked ->
                                if (checked) {
                                    if (hasAudioPermission) {
                                        recordVideoAudio = true
                                    } else {
                                        audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                } else {
                                    recordVideoAudio = false
                                }
                            }
                        )

                        HorizontalDivider()

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            val activeSaveLabel = customSaveTreeUri?.let {
                                "Custom: ${getPickedFolderDisplayName(context, it)}"
                            } ?: defaultSaveFolder
                            Text(
                                text = "Save folder ($activeSaveLabel)",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            val folderChoices = listOf(
                                (Environment.DIRECTORY_DCIM + "/Camera") to "DCIM/Camera",
                                (Environment.DIRECTORY_PICTURES + "/MaterialCamera") to "Pictures/MaterialCamera"
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                folderChoices.forEach { (path, label) ->
                                    val selected = customSaveTreeUri == null && defaultSaveFolder == path
                                    if (selected) {
                                        Button(
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(20.dp),
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                customSaveTreeUri = null
                                                defaultSaveFolder = path
                                            }
                                        ) {
                                            Text(label, maxLines = 1)
                                        }
                                    } else {
                                        FilledTonalButton(
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(20.dp),
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                customSaveTreeUri = null
                                                defaultSaveFolder = path
                                            }
                                        ) {
                                            Text(label, maxLines = 1)
                                        }
                                    }
                                }
                            }

                            FilledTonalButton(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                onClick = { saveFolderPickerLauncher.launch(customSaveTreeUri) }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FolderOpen,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (customSaveTreeUri != null) {
                                        "Change Selected Folder"
                                    } else {
                                        "Select Folder"
                                    },
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                            }
                        }

                        HorizontalDivider()

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Default camera app",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Android requires changing the default camera in system settings",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                            )
                            FilledTonalButton(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    openDefaultAppsSettings(context)
                                }
                            ) {
                                Text("Open Default Apps Settings")
                            }
                        }

                        HorizontalDivider()

                        FilledTonalButton(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                mode = CameraMode.PHOTO
                                flashMode = ImageCapture.FLASH_MODE_AUTO
                                timerSeconds = 0
                                exposureIndex = 0
                                proIso = 0
                                proShutterMs = 0f
                                proWhiteBalance = WhiteBalancePreset.AUTO
                                proFocusDiopters = 0f
                                aspectRatio = CameraAspectRatio.RATIO_4_3
                                saveAspectRatioPref(context, CameraAspectRatio.RATIO_4_3)
                                selectedVideoQuality = VideoQualityOption.HD
                                videoStabilizationEnabled = true
                                videoTargetFps = 0
                                saveLocationExif = false
                                showFramingGrid = false
                                showHorizonLine = false
                                showFocusIndicator = true
                                keepScreenOnEnabled = true
                                mirrorSelfies = true
                                customSaveTreeUri = null
                                unlockAeAf()
                                zoomRatio = minZoom.coerceAtLeast(1f)
                                try {
                                    camera?.cameraControl?.setZoomRatio(zoomRatio)
                                    camera?.cameraControl?.setExposureCompensationIndex(0)
                                } catch (_: Exception) {
                                }
                                defaultSaveFolder = Environment.DIRECTORY_DCIM + "/Camera"
                                clearLastSessionState(context)
                                Toast.makeText(
                                    context,
                                    "Reset camera defaults",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RestartAlt,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Reset Camera Defaults",
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tonalElevation = 4.dp
                ) {
                    val activeFolderText = customSaveTreeUri?.let {
                        getPickedFolderDisplayName(context, it)
                    } ?: defaultSaveFolder
                    val usedPct = (storageSummary.usedFraction * 100f).roundToInt()

                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Storage,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Device Storage",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "$usedPct% used",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                            )
                        }

                        LinearProgressIndicator(
                            progress = { storageSummary.usedFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(99.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            strokeCap = StrokeCap.Round
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Used: ${formatGigabytes(storageSummary.usedBytes)}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Free: ${formatGigabytes(storageSummary.freeBytes)}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Text(
                            text = "Total ${formatGigabytes(storageSummary.totalBytes)} · Saving to $activeFolderText",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = isViewingPhoto,
            enter = scaleIn(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                initialScale = 0.92f
            ) + fadeIn(tween(180)),
            exit = scaleOut(animationSpec = tween(160), targetScale = 0.94f) + fadeOut(tween(160))
        ) {
            val currentUri = lastPhotoUri
            val hasCapture = currentUri != null
            var swipeAccumulatedX by remember(currentUri) { mutableFloatStateOf(0f) }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface)
                    .pointerInput(currentUri, isViewingVideo, viewerZoomScale, sessionCaptures.size) {
                        if (!isViewingVideo && viewerZoomScale <= 1.02f && sessionCaptures.size > 1) {
                            detectHorizontalDragGestures(
                                onDragStart = { swipeAccumulatedX = 0f },
                                onHorizontalDrag = { _, dragAmount ->
                                    swipeAccumulatedX += dragAmount
                                },
                                onDragEnd = {
                                    if (swipeAccumulatedX < -90f) {
                                        stepSessionCapture(1)
                                    } else if (swipeAccumulatedX > 90f) {
                                        stepSessionCapture(-1)
                                    }
                                    swipeAccumulatedX = 0f
                                }
                            )
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                val activePlayer = exoPlayer
                if (hasCapture) {
                    if (isViewingVideo && activePlayer != null) {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { ctx ->
                                PlayerView(ctx).apply {
                                    player = activePlayer
                                    useController = false
                                }
                            },
                            update = { playerView ->
                                playerView.player = activePlayer
                            }
                        )
                    } else {
                        fullPhotoBitmap?.let { bitmap ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .pointerInput(currentUri, viewerZoomScale) {
                                        detectTapGestures(
                                            onDoubleTap = {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                if (viewerZoomScale > 1.05f) {
                                                    resetViewerTransform()
                                                } else {
                                                    viewerZoomScale = 2.5f
                                                    viewerPanOffset = Offset.Zero
                                                }
                                            }
                                        )
                                    }
                                    .pointerInput(currentUri) {
                                        detectTransformGestures { _, pan, zoom, _ ->
                                            val nextScale = (viewerZoomScale * zoom).coerceIn(1f, 4f)
                                            viewerZoomScale = nextScale
                                            if (nextScale <= 1.01f) {
                                                viewerPanOffset = Offset.Zero
                                            } else {
                                                val maxPanX = size.width * (nextScale - 1f) * 0.5f
                                                val maxPanY = size.height * (nextScale - 1f) * 0.5f
                                                viewerPanOffset = Offset(
                                                    x = (viewerPanOffset.x + pan.x).coerceIn(-maxPanX, maxPanX),
                                                    y = (viewerPanOffset.y + pan.y).coerceIn(-maxPanY, maxPanY)
                                                )
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = "Full capture preview",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer {
                                            scaleX = viewerZoomScale
                                            scaleY = viewerZoomScale
                                            translationX = viewerPanOffset.x
                                            translationY = viewerPanOffset.y
                                        },
                                    contentScale = ContentScale.Fit
                                )
                            }
                        }
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.padding(horizontal = 24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = "No recent captures",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Button(
                            shape = RoundedCornerShape(28.dp),
                            onClick = { openGalleryApp() }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoLibrary,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Open Gallery",
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalButton(
                        shape = RoundedCornerShape(28.dp),
                        onClick = { closeMediaViewer() }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Close",
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (hasCapture && !isViewingVideo && viewerZoomScale > 1.05f) {
                            FilledTonalButton(
                                shape = RoundedCornerShape(28.dp),
                                onClick = { resetViewerTransform() }
                            ) {
                                Text(
                                    text = "${String.format(Locale.US, "%.1f", viewerZoomScale)}x · Reset"
                                )
                            }
                        }

                        if (hasCapture) {
                            FilledTonalButton(
                                shape = RoundedCornerShape(28.dp),
                                onClick = { showMediaInfoDialog = true }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = "Media info",
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Info",
                                    modifier = Modifier.padding(start = 6.dp)
                                )
                            }
                        }

                        if (hasCapture && isViewingVideo && activePlayer != null) {
                            val playInteraction = remember { MutableInteractionSource() }
                            val playPillScale by animateFloatAsState(
                                targetValue = if (isPlayingVideo) 0.96f else 1.03f,
                                animationSpec = ExpressiveSpringBouncy,
                                label = "playPillScale"
                            )
                            Surface(
                                modifier = Modifier
                                    .scale(playPillScale)
                                    .clip(CircleShape)
                                    .indication(
                                        interactionSource = playInteraction,
                                        indication = ripple(
                                            bounded = true,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    )
                                    .clickable(
                                        interactionSource = playInteraction,
                                        indication = null
                                    ) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        if (activePlayer.isPlaying) {
                                            activePlayer.pause()
                                        } else {
                                            activePlayer.play()
                                        }
                                    },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AnimatedContent(
                                        targetState = isPlayingVideo,
                                        transitionSpec = {
                                            (scaleIn(ExpressiveSpringBouncy) + fadeIn(tween(150))) togetherWith
                                                    (scaleOut(tween(120)) + fadeOut(tween(120)))
                                        },
                                        label = "playIconSwap"
                                    ) { playing ->
                                        Icon(
                                            imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = if (playing) "Pause video" else "Play video",
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Text(
                                        text = if (isPlayingVideo) "Pause" else "Play",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.padding(start = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (hasCapture) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (isViewingVideo && activePlayer != null && videoDurationMs > 0L) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.92f),
                                tonalElevation = 4.dp
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Slider(
                                        value = videoPositionMs
                                            .coerceIn(0L, videoDurationMs)
                                            .toFloat(),
                                        onValueChange = { nextMs ->
                                            isScrubbingVideo = true
                                            videoPositionMs = nextMs.toLong()
                                        },
                                        onValueChangeFinished = {
                                            activePlayer.seekTo(videoPositionMs)
                                            isScrubbingVideo = false
                                        },
                                        valueRange = 0f..videoDurationMs.toFloat(),
                                        colors = SliderDefaults.colors(
                                            thumbColor = MaterialTheme.colorScheme.primary,
                                            activeTrackColor = MaterialTheme.colorScheme.primary
                                        )
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = formatMediaDurationMs(videoPositionMs),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = formatMediaDurationMs(videoDurationMs),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                                        )
                                    }
                                }
                            }
                        }

                        if (sessionCaptures.size > 1) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.9f),
                                tonalElevation = 4.dp
                            ) {
                                LazyRow(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    itemsIndexed(sessionCaptures, key = { _, item -> item.uri.toString() }) { _, item ->
                                        val isSelected = item.uri == currentUri
                                        Box(
                                            modifier = Modifier
                                                .size(52.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                                .border(
                                                    width = if (isSelected) 2.5.dp else 1.dp,
                                                    color = if (isSelected) {
                                                        MaterialTheme.colorScheme.primary
                                                    } else {
                                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                                    },
                                                    shape = RoundedCornerShape(14.dp)
                                                )
                                                .clickable {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    openCapturedMedia(item.uri)
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            item.thumb?.let { bmp ->
                                                Image(
                                                    bitmap = bmp.asImageBitmap(),
                                                    contentDescription = null,
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentScale = ContentScale.Crop
                                                )
                                            }
                                            if (item.isVideo) {
                                                Icon(
                                                    imageVector = Icons.Rounded.PlayArrow,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier
                                                        .size(20.dp)
                                                        .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(36.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f),
                            tonalElevation = 8.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val locInteraction = remember { MutableInteractionSource() }
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(24.dp))
                                        .indication(
                                            interactionSource = locInteraction,
                                            indication = ripple(
                                                bounded = true,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        )
                                        .clickable(
                                            interactionSource = locInteraction,
                                            indication = null
                                        ) {
                                            showLocationDialog = true
                                        },
                                    shape = RoundedCornerShape(24.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.DriveFileMove,
                                            contentDescription = "Change location",
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Text(
                                            text = "Location",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            maxLines = 1,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                }

                                val shareInteraction = remember { MutableInteractionSource() }
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(24.dp))
                                        .indication(
                                            interactionSource = shareInteraction,
                                            indication = ripple(
                                                bounded = true,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        )
                                        .clickable(
                                            interactionSource = shareInteraction,
                                            indication = null
                                        ) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            shareCurrentCapture()
                                        },
                                    shape = RoundedCornerShape(24.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Share,
                                            contentDescription = "Share capture",
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Text(
                                            text = "Share",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            maxLines = 1,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                }

                                val galInteraction = remember { MutableInteractionSource() }
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(24.dp))
                                        .indication(
                                            interactionSource = galInteraction,
                                            indication = ripple(
                                                bounded = true,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        )
                                        .clickable(
                                            interactionSource = galInteraction,
                                            indication = null
                                        ) {
                                            openGalleryApp()
                                        },
                                    shape = RoundedCornerShape(24.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PhotoLibrary,
                                            contentDescription = "Open in gallery",
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Text(
                                            text = "Gallery",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            maxLines = 1,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                }

                                val delInteraction = remember { MutableInteractionSource() }
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(24.dp))
                                        .indication(
                                            interactionSource = delInteraction,
                                            indication = ripple(
                                                bounded = true,
                                                color = MaterialTheme.colorScheme.onErrorContainer
                                            )
                                        )
                                        .clickable(
                                            interactionSource = delInteraction,
                                            indication = null
                                        ) {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            deleteCurrentPhoto()
                                        },
                                    shape = RoundedCornerShape(24.dp),
                                    color = MaterialTheme.colorScheme.errorContainer
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Delete",
                                            tint = MaterialTheme.colorScheme.onErrorContainer,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Text(
                                            text = "Delete",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            maxLines = 1,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showMediaInfoDialog) {
            val infoUri = lastPhotoUri
            if (infoUri != null) {
                val info = remember(infoUri) { inspectMediaInfo(context, infoUri) }
                AlertDialog(
                    onDismissRequest = { showMediaInfoDialog = false },
                    shape = RoundedCornerShape(28.dp),
                    title = {
                        Text(
                            text = "Capture Details",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("File: ${info.title}", style = MaterialTheme.typography.bodyMedium)
                            Text("Dimensions: ${info.dimensions}", style = MaterialTheme.typography.bodyMedium)
                            Text("Size: ${info.fileSize}", style = MaterialTheme.typography.bodyMedium)
                            Text("Date: ${info.dateTaken}", style = MaterialTheme.typography.bodyMedium)
                            if (info.extra.isNotEmpty()) {
                                Text(info.extra, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showMediaInfoDialog = false }) {
                            Text("Done")
                        }
                    }
                )
            }
        }

        if (showLocationDialog) {
            val destinations = listOf(
                (Environment.DIRECTORY_DCIM + "/Camera") to "Default Camera (DCIM/Camera)",
                (Environment.DIRECTORY_PICTURES + "/MaterialCamera") to "Pictures/MaterialCamera",
                (Environment.DIRECTORY_DOWNLOADS + "/MaterialCamera") to "Downloads/MaterialCamera"
            )
            AlertDialog(
                onDismissRequest = { showLocationDialog = false },
                shape = RoundedCornerShape(28.dp),
                title = {
                    Text(
                        text = "Change Location",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            onClick = {
                                showLocationDialog = false
                                folderPickerLauncher.launch(null)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FolderOpen,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Select from Files",
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))

                        destinations.forEach { (relPath, label) ->
                            FilledTonalButton(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                onClick = {
                                    val uri = lastPhotoUri
                                    if (uri != null && movePhotoToRelativePath(context, uri, relPath)) {
                                        Toast.makeText(
                                            context,
                                            "Moved to $relPath",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "Could not move on this device",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                    showLocationDialog = false
                                }
                            ) {
                                Text(label)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showLocationDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
