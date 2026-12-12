package com.example.ui.screens

import android.net.Uri
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.model.AppLanguage
import com.example.model.AppStringsProvider
import com.example.ui.theme.BluePastelBg
import com.example.ui.theme.BluePastelBorder
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySecondary
import com.example.ui.theme.RiskHighRed
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextOnNavy
import com.example.ui.theme.TextOnNavyMuted
import java.io.File

private const val CAMERA_TAG = "CameraScannerScreen"

@Composable
fun CameraScannerScreen(
    language: AppLanguage,
    createOutputFile: () -> File,
    onImageConfirmed: (Uri) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val strings = remember(language) { AppStringsProvider.forLanguage(language) }

    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var isTorchEnabled by remember { mutableStateOf(false) }
    var hasFlashUnit by remember { mutableStateOf(false) }
    var isCapturing by remember { mutableStateOf(false) }
    var capturedUri by remember { mutableStateOf<Uri?>(null) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var bindTrigger by remember { mutableIntStateOf(0) }

    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    BackHandler {
        if (capturedUri != null) {
            capturedUri = null
        } else {
            onBack()
        }
    }

    LaunchedEffect(lensFacing, bindTrigger, capturedUri) {
        if (capturedUri != null) return@LaunchedEffect
        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener(
            {
                try {
                    val cameraProvider = providerFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }
                    val primarySelector = CameraSelector.Builder()
                        .requireLensFacing(lensFacing)
                        .build()
                    val resolvedSelector = when {
                        cameraProvider.hasCamera(primarySelector) -> primarySelector
                        cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) -> CameraSelector.DEFAULT_BACK_CAMERA
                        cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) -> CameraSelector.DEFAULT_FRONT_CAMERA
                        else -> throw IllegalStateException("No camera hardware was detected on this device.")
                    }

                    cameraProvider.unbindAll()
                    val camera = cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        resolvedSelector,
                        preview,
                        imageCapture
                    )
                    boundCamera = camera
                    hasFlashUnit = camera.cameraInfo.hasFlashUnit()
                    if (!hasFlashUnit) {
                        isTorchEnabled = false
                    } else {
                        camera.cameraControl.enableTorch(isTorchEnabled)
                    }
                    cameraError = null
                } catch (e: Exception) {
                    Log.e(CAMERA_TAG, "Failed to bind CameraX use cases", e)
                    cameraError = e.localizedMessage ?: "Unable to open the device camera."
                }
            },
            ContextCompat.getMainExecutor(context)
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                boundCamera?.cameraControl?.enableTorch(false)
                ProcessCameraProvider.getInstance(context).get().unbindAll()
            }
        }
    }

    fun captureCurrentFrame() {
        if (isCapturing || cameraError != null) return
        isCapturing = true
        val outputFile = createOutputFile()
        val outputOptions = ImageCapture.OutputFileOptions.Builder(outputFile).build()
        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    isCapturing = false
                    boundCamera?.cameraControl?.enableTorch(false)
                    isTorchEnabled = false
                    capturedUri = outputFileResults.savedUri ?: Uri.fromFile(outputFile)
                }

                override fun onError(exception: ImageCaptureException) {
                    Log.e(CAMERA_TAG, "Image capture failed", exception)
                    isCapturing = false
                    cameraError = exception.localizedMessage ?: "Could not capture image. Please try again."
                }
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NavyPrimary)
    ) {
        if (capturedUri != null) {
            // Post-capture review inside the scanner before launching Gemini AI fact-check
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(NavyPrimary)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        onClick = { capturedUri = null },
                        shape = CircleShape,
                        color = SurfaceWhite,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("camera_review_back_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to live camera",
                                tint = NavyPrimary
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.cameraGuideTitle,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextOnNavy
                        )
                        Text(
                            text = "Make sure the text is sharp — OCR will extract it for your review",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextOnNavyMuted
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 18.dp),
                    shape = RoundedCornerShape(28.dp),
                    color = NavySecondary,
                    border = BorderStroke(1.5.dp, BluePastelBorder.copy(alpha = 0.45f))
                ) {
                    AsyncImage(
                        model = capturedUri,
                        contentDescription = "Captured image preview ready for AI fact-check",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(28.dp))
                            .testTag("camera_captured_preview")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { capturedUri = null },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("camera_retake_button"),
                        shape = RoundedCornerShape(27.dp),
                        border = BorderStroke(1.5.dp, SurfaceWhite.copy(alpha = 0.8f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SurfaceWhite.copy(alpha = 0.12f),
                            contentColor = SurfaceWhite
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.retakePhoto,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }

                    Button(
                        onClick = {
                            capturedUri?.let { uri -> onImageConfirmed(uri) }
                        },
                        modifier = Modifier
                            .weight(1.35f)
                            .height(54.dp)
                            .testTag("camera_confirm_scan_button"),
                        shape = RoundedCornerShape(27.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SurfaceWhite,
                            contentColor = NavyPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.analyzeCapturedPhoto,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        } else {
            // Live CameraX viewfinder
            AndroidView(
                factory = { previewView },
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("camera_live_preview")
            )

            // Matcha-navy scanner framing reticle overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp, vertical = 128.dp),
                contentAlignment = Alignment.Center
            ) {
                ScannerCornerReticle(
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Top HUD bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = SurfaceWhite,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("camera_close_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Close camera scanner",
                            tint = NavyPrimary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = NavyPrimary.copy(alpha = 0.82f),
                    border = BorderStroke(1.dp, SurfaceWhite.copy(alpha = 0.25f))
                ) {
                    Text(
                        text = strings.cameraGuideTitle,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = SurfaceWhite,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (hasFlashUnit) {
                        Surface(
                            onClick = {
                                val next = !isTorchEnabled
                                isTorchEnabled = next
                                boundCamera?.cameraControl?.enableTorch(next)
                            },
                            shape = CircleShape,
                            color = if (isTorchEnabled) BluePastelBg else NavyPrimary.copy(alpha = 0.82f),
                            border = BorderStroke(1.dp, SurfaceWhite.copy(alpha = 0.28f)),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("camera_flash_toggle_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isTorchEnabled) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                                    contentDescription = if (isTorchEnabled) "Turn flash off" else "Turn flash on",
                                    tint = if (isTorchEnabled) NavyPrimary else SurfaceWhite,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = {
                            lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                                CameraSelector.LENS_FACING_FRONT
                            } else {
                                CameraSelector.LENS_FACING_BACK
                            }
                        },
                        shape = CircleShape,
                        color = NavyPrimary.copy(alpha = 0.82f),
                        border = BorderStroke(1.dp, SurfaceWhite.copy(alpha = 0.28f)),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("camera_flip_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Cameraswitch,
                                contentDescription = "Switch camera",
                                tint = SurfaceWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            // Camera initialization error fallback overlay
            if (cameraError != null) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 24.dp)
                        .testTag("camera_error_card"),
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceWhite,
                    shadowElevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = "Camera error",
                            tint = RiskHighRed,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "Camera unavailable",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = NavyPrimary
                        )
                        Text(
                            text = cameraError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = NavySecondary,
                            textAlign = TextAlign.Center
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = onBack,
                                shape = RoundedCornerShape(22.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Go Back")
                            }
                            Button(
                                onClick = {
                                    cameraError = null
                                    bindTrigger++
                                },
                                shape = RoundedCornerShape(22.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NavyPrimary,
                                    contentColor = SurfaceWhite
                                ),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Retry Camera")
                            }
                        }
                    }
                }
            }

            // Bottom floating deep-navy capture deck
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = NavyPrimary.copy(alpha = 0.84f),
                    border = BorderStroke(1.dp, SurfaceWhite.copy(alpha = 0.22f))
                ) {
                    Text(
                        text = strings.cameraGuideHint,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = SurfaceWhite,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                // Double-ring shutter button
                Surface(
                    onClick = { captureCurrentFrame() },
                    enabled = !isCapturing && cameraError == null,
                    shape = CircleShape,
                    color = SurfaceWhite.copy(alpha = 0.24f),
                    border = BorderStroke(3.dp, SurfaceWhite),
                    modifier = Modifier
                        .size(80.dp)
                        .testTag("camera_capture_button")
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = SurfaceWhite,
                            modifier = Modifier.size(62.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isCapturing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(26.dp),
                                        strokeWidth = 2.8.dp,
                                        color = NavyPrimary
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.PhotoCamera,
                                        contentDescription = strings.capturePhoto,
                                        tint = NavyPrimary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScannerCornerReticle(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val strokeWidth = 4.dp.toPx()
        val cornerLength = 34.dp.toPx()
        val color = Color.White.copy(alpha = 0.92f)
        val w = size.width
        val h = size.height

        // Top-left
        drawLine(color, Offset(0f, 0f), Offset(cornerLength, 0f), strokeWidth, StrokeCap.Round)
        drawLine(color, Offset(0f, 0f), Offset(0f, cornerLength), strokeWidth, StrokeCap.Round)

        // Top-right
        drawLine(color, Offset(w, 0f), Offset(w - cornerLength, 0f), strokeWidth, StrokeCap.Round)
        drawLine(color, Offset(w, 0f), Offset(w, cornerLength), strokeWidth, StrokeCap.Round)

        // Bottom-left
        drawLine(color, Offset(0f, h), Offset(cornerLength, h), strokeWidth, StrokeCap.Round)
        drawLine(color, Offset(0f, h), Offset(0f, h - cornerLength), strokeWidth, StrokeCap.Round)

        // Bottom-right
        drawLine(color, Offset(w, h), Offset(w - cornerLength, h), strokeWidth, StrokeCap.Round)
        drawLine(color, Offset(w, h), Offset(w, h - cornerLength), strokeWidth, StrokeCap.Round)
    }
}
