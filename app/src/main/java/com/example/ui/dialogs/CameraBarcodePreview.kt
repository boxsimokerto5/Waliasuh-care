package com.example.ui.dialogs

import android.os.SystemClock
import android.util.Size
import android.view.MotionEvent
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.util.i18n.LocalAppStrings
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

internal fun extractBarcodePayload(rawValue: String): String {
    val trimmed = rawValue.trim()
    if (trimmed.isEmpty()) return ""

    val lines = trimmed.lines().map { it.trim() }.filter { it.isNotEmpty() }
    for (line in lines) {
        val lower = line.lowercase()
        if (lower.startsWith("nik:") || lower.startsWith("nik=")) {
            val value = line.substring(4).trim()
            if (value.isNotEmpty()) return value
        }
        if (lower.startsWith("nis:") || lower.startsWith("nis=")) {
            val value = line.substring(4).trim()
            if (value.isNotEmpty()) return value
        }
    }
    return trimmed
}

internal fun buildFastStudentCardScannerOptions(): BarcodeScannerOptions =
    BarcodeScannerOptions.Builder()
        .setBarcodeFormats(
            Barcode.FORMAT_QR_CODE,
            Barcode.FORMAT_CODE_128,
            Barcode.FORMAT_CODE_39,
            Barcode.FORMAT_EAN_13,
            Barcode.FORMAT_EAN_8,
            Barcode.FORMAT_UPC_A
        )
        .build()

@Composable
fun CameraBarcodePreview(
    isFlashOn: Boolean,
    onBarcodeDetected: (String) -> Unit,
    onFlashAvailabilityChanged: (Boolean) -> Unit,
    onCameraError: (String) -> Unit,
    continuousScan: Boolean = false,
    usePerformancePreview: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentIsEn by rememberUpdatedState(LocalAppStrings.current.isEnglish)

    val currentOnBarcodeDetected by rememberUpdatedState(onBarcodeDetected)
    val currentOnFlashAvailabilityChanged by rememberUpdatedState(onFlashAvailabilityChanged)
    val currentOnCameraError by rememberUpdatedState(onCameraError)

    val previewView = remember(context, usePerformancePreview) {
        PreviewView(context).apply {
            // PERFORMANCE (SurfaceView) gives lower latency on full-screen scanners;
            // COMPATIBLE (TextureView) clips cleanly inside rounded corners & ModalBottomSheet.
            implementationMode = if (usePerformancePreview) {
                PreviewView.ImplementationMode.PERFORMANCE
            } else {
                PreviewView.ImplementationMode.COMPATIBLE
            }
            scaleType = PreviewView.ScaleType.FILL_CENTER
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
    }

    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    val hasTriggeredScan = remember { AtomicBoolean(false) }
    val continuousGuard = remember { ContinuousScanGuard() }

    LaunchedEffect(isFlashOn, boundCamera) {
        val camera = boundCamera ?: return@LaunchedEffect
        if (camera.cameraInfo.hasFlashUnit()) {
            try {
                camera.cameraControl.enableTorch(isFlashOn)
            } catch (_: Exception) {
            }
        }
    }

    DisposableEffect(previewView, boundCamera) {
        val camera = boundCamera
        if (camera != null) {
            // Trigger initial center focus for dimly-lit rooms / mosques
            runCatching {
                val centerPoint = previewView.meteringPointFactory.createPoint(0.5f, 0.5f)
                val initialAction = FocusMeteringAction.Builder(centerPoint, FocusMeteringAction.FLAG_AF)
                    .setAutoCancelDuration(3, TimeUnit.SECONDS)
                    .build()
                camera.cameraControl.startFocusAndMetering(initialAction)
            }
            previewView.setOnTouchListener { v, event ->
                if (event.action == MotionEvent.ACTION_UP) {
                    runCatching {
                        val point = previewView.meteringPointFactory.createPoint(event.x, event.y)
                        val action = FocusMeteringAction.Builder(
                            point,
                            FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE
                        )
                            .setAutoCancelDuration(3, TimeUnit.SECONDS)
                            .build()
                        camera.cameraControl.startFocusAndMetering(action)
                    }
                    v.performClick()
                }
                true
            }
        }
        onDispose {
            previewView.setOnTouchListener(null)
        }
    }

    DisposableEffect(lifecycleOwner, previewView) {
        var isDisposed = false
        var cameraProvider: ProcessCameraProvider? = null
        var imageAnalysis: ImageAnalysis? = null

        val analysisExecutor = Executors.newSingleThreadExecutor()
        val barcodeScanner = BarcodeScanning.getClient(buildFastStudentCardScannerOptions())
        val mainExecutor = ContextCompat.getMainExecutor(context)

        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener(
            {
                if (isDisposed) return@addListener
                try {
                    val provider = cameraProviderFuture.get()
                    if (isDisposed) return@addListener
                    cameraProvider = provider

                    val cameraSelector = when {
                        provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) -> CameraSelector.DEFAULT_BACK_CAMERA
                        provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) -> CameraSelector.DEFAULT_FRONT_CAMERA
                        else -> {
                            currentOnCameraError(
                                if (currentIsEn) "Device camera is not available." else "Kamera perangkat tidak tersedia."
                            )
                            return@addListener
                        }
                    }

                    val preview = Preview.Builder()
                        .build()
                        .also { it.surfaceProvider = previewView.surfaceProvider }

                    val analysisResolution = ResolutionSelector.Builder()
                        .setAspectRatioStrategy(AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY)
                        .setResolutionStrategy(
                            ResolutionStrategy(
                                Size(960, 720),
                                ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                            )
                        )
                        .build()

                    val analysis = ImageAnalysis.Builder()
                        .setResolutionSelector(analysisResolution)
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                        .also { useCase ->
                            useCase.setAnalyzer(analysisExecutor) { imageProxy ->
                                processBarcodeFrame(
                                    imageProxy = imageProxy,
                                    barcodeScanner = barcodeScanner,
                                    hasTriggeredScan = hasTriggeredScan,
                                    continuousScan = continuousScan,
                                    continuousGuard = continuousGuard,
                                    onDetected = { code ->
                                        mainExecutor.execute {
                                            if (!isDisposed) {
                                                currentOnBarcodeDetected(code)
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    imageAnalysis = analysis

                    provider.unbindAll()
                    val camera = provider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        analysis
                    )
                    boundCamera = camera
                    currentOnFlashAvailabilityChanged(camera.cameraInfo.hasFlashUnit())
                } catch (_: Exception) {
                    if (!isDisposed) {
                        currentOnFlashAvailabilityChanged(false)
                        currentOnCameraError(
                            if (currentIsEn) {
                                "Camera cannot be accessed. Use manual NIK input or quick pick."
                            } else {
                                "Kamera tidak dapat diakses. Gunakan input NIK atau pilih cepat."
                            }
                        )
                    }
                }
            },
            mainExecutor
        )

        onDispose {
            isDisposed = true
            try {
                boundCamera?.cameraControl?.enableTorch(false)
            } catch (_: Exception) {
            }
            boundCamera = null
            try {
                imageAnalysis?.clearAnalyzer()
            } catch (_: Exception) {
            }
            try {
                cameraProvider?.unbindAll()
            } catch (_: Exception) {
            }
            try {
                barcodeScanner.close()
            } catch (_: Exception) {
            }
            analysisExecutor.shutdown()
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}

private class ContinuousScanGuard {
    private val lock = Any()
    private var lastCode: String = ""
    private var lastCodeAtMs: Long = 0L
    private var lastAnyAtMs: Long = 0L

    fun shouldAccept(code: String, nowMs: Long = SystemClock.elapsedRealtime()): Boolean {
        synchronized(lock) {
            if (lastAnyAtMs > 0L && (nowMs - lastAnyAtMs) < 280L) {
                return false
            }
            if (code == lastCode && lastCodeAtMs > 0L && (nowMs - lastCodeAtMs) < 2000L) {
                return false
            }
            lastCode = code
            lastCodeAtMs = nowMs
            lastAnyAtMs = nowMs
            return true
        }
    }
}

@OptIn(ExperimentalGetImage::class)
private fun processBarcodeFrame(
    imageProxy: ImageProxy,
    barcodeScanner: BarcodeScanner,
    hasTriggeredScan: AtomicBoolean,
    continuousScan: Boolean,
    continuousGuard: ContinuousScanGuard,
    onDetected: (String) -> Unit
) {
    if (!continuousScan && hasTriggeredScan.get()) {
        imageProxy.close()
        return
    }
    val mediaImage = imageProxy.image
    if (mediaImage == null) {
        imageProxy.close()
        return
    }

    val inputImage = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
    barcodeScanner.process(inputImage)
        .addOnSuccessListener { barcodes ->
            val rawCode = barcodes.firstNotNullOfOrNull { barcode ->
                (barcode.rawValue ?: barcode.displayValue)?.takeIf { it.isNotBlank() }
            }
            if (rawCode != null) {
                val extracted = extractBarcodePayload(rawCode)
                if (extracted.isNotBlank()) {
                    val accepted = if (continuousScan) {
                        continuousGuard.shouldAccept(extracted)
                    } else {
                        hasTriggeredScan.compareAndSet(false, true)
                    }
                    if (accepted) {
                        onDetected(extracted)
                    }
                }
            }
        }
        .addOnCompleteListener {
            imageProxy.close()
        }
}
