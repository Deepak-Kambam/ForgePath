package com.example.forgepath.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import com.example.forgepath.ui.components.*
import com.example.forgepath.ui.theme.*
import com.example.forgepath.ui.viewmodel.*
import androidx.lifecycle.viewmodel.compose.viewModel
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.viewinterop.AndroidView
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.forgepath.utils.ImageUtils
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@Composable
fun ScanPhysicsScreen(
    onScanSuccess: (String, Int, Int) -> Unit,
    viewModel: ForgeViewModel = viewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var difficulty by remember { mutableIntStateOf(1) }
    var questionCount by remember { mutableFloatStateOf(5f) }
    var scanStatus by remember { mutableStateOf("IDLE") } // IDLE, SCANNING, CONFIG
    var extractedImageBase64 by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()
    
    val uiState by viewModel.uiState.collectAsState()
    
    // CameraX variables
    val cameraExecutor: ExecutorService = remember { Executors.newSingleThreadExecutor() }
    val imageCapture = remember { ImageCapture.Builder().build() }
    val preview = remember { Preview.Builder().build() }
    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

    LaunchedEffect(uiState) {
        if (uiState is ForgeUiState.Success) {
            val mission = (uiState as ForgeUiState.Success).mission
            onScanSuccess(mission.topic, mission.difficulty, mission.questions.size)
        }
    }
    
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            scanStatus = "SCANNING"
        } else {
            Toast.makeText(context, "Camera permission is required for scanning.", Toast.LENGTH_SHORT).show()
            scanStatus = "IDLE"
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val base64 = ImageUtils.uriToBase64(context, uri)
            if (base64 != null) {
                extractedImageBase64 = base64
                scanStatus = "CONFIG"
                Toast.makeText(context, "Image Loaded Successfully", Toast.LENGTH_SHORT).show()
            }
        }
    }

    TactileBackground {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ForgeTopBar(title = "SCAN→PATHWAY", onBackClick = { 
                if (scanStatus == "CONFIG") scanStatus = "SCANNING" else scanStatus = "IDLE" 
            })
            
            Spacer(modifier = Modifier.height(16.dp))

            if (uiState is ForgeUiState.Generating) {
                 Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                     CircularProgressIndicator(color = PrimaryOrange)
                     Spacer(Modifier.height(16.dp))
                     Text("Gemini Multimodal Forge active...", style = Typography.bodyLarge, color = PrimaryOrange)
                     Text("Analyzing image & constructing assessment", style = Typography.labelSmall, color = TextMuted)
                 }
            } else if (scanStatus != "CONFIG") {
                // Camera Viewport / Scanning UI
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .height(400.dp)
                        .clip(RoundedCornerShape(36.dp))
                        .background(DeepBlack)
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(36.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (scanStatus == "SCANNING") {
                        AndroidView(
                            factory = { ctx ->
                                val previewView = PreviewView(ctx)
                                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                                cameraProviderFuture.addListener({
                                    val cameraProvider = cameraProviderFuture.get()
                                    preview.setSurfaceProvider(previewView.surfaceProvider)
                                    try {
                                        cameraProvider.unbindAll()
                                        cameraProvider.bindToLifecycle(
                                            lifecycleOwner,
                                            cameraSelector,
                                            preview,
                                            imageCapture
                                        )
                                    } catch (e: Exception) {
                                        Log.e("CameraX", "Use case binding failed", e)
                                    }
                                }, ContextCompat.getMainExecutor(ctx))
                                previewView
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                        
                        // Scanning overlay line
                        val infiniteTransition = rememberInfiniteTransition(label = "scan")
                        val scanPos by infiniteTransition.animateFloat(
                            initialValue = 0f, targetValue = 1f,
                            animationSpec = infiniteRepeatable(tween(2500, easing = LinearOutSlowInEasing)),
                            label = "line"
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp)
                                .align(Alignment.TopCenter)
                                .offset(y = (scanPos * 400).dp)
                                .background(Brush.horizontalGradient(listOf(Color.Transparent, PrimaryOrange, Color.Transparent)))
                                .shadow(12.dp, spotColor = PrimaryOrange)
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "AI Visual Intelligence Engine",
                                color = Color.White.copy(alpha = 0.7f),
                                style = Typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Point at any note or diagram",
                                color = Color.White.copy(alpha = 0.4f),
                                style = Typography.labelSmall
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(0.9f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PrimaryClayButton(
                        text = if (scanStatus == "SCANNING") "CAPTURE" else "OPEN CAMERA",
                        onClick = {
                            if (scanStatus == "SCANNING") {
                                // Capture photo
                                imageCapture.takePicture(
                                    cameraExecutor,
                                    object : ImageCapture.OnImageCapturedCallback() {
                                        override fun onCaptureSuccess(image: ImageProxy) {
                                            val bitmap = imageProxyToBitmap(image)
                                            extractedImageBase64 = ImageUtils.bitmapToBase64(bitmap)
                                            image.close()
                                            scanStatus = "CONFIG"
                                        }
                                        override fun onError(exception: ImageCaptureException) {
                                            Log.e("CameraX", "Capture failed", exception)
                                        }
                                    }
                                )
                            } else {
                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                    scanStatus = "SCANNING"
                                } else {
                                    permissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            }
                        },
                        color = PrimaryOrange,
                        modifier = Modifier.weight(1f)
                    )
                    PrimaryClayButton(
                        text = "GALLERY",
                        onClick = {
                            imagePickerLauncher.launch("image/*")
                        },
                        color = SecondaryAmber,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else if (scanStatus == "CONFIG") {
                // Configuration View
                ClayPanel(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    shape = RoundedCornerShape(32.dp),
                    backgroundColor = SurfaceWhite,
                    elevation = 0.dp
                ) {
                    Column(modifier = Modifier.padding(28.dp)) {
                        Text(
                            "FORGE MISSION", 
                            style = Typography.titleLarge, 
                            color = PrimaryOrange,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            "Multimodal Intelligence Active",
                            style = Typography.labelSmall,
                            color = TextMuted
                        )
                        Spacer(Modifier.height(28.dp))
                        
                        Text("Target Difficulty", style = Typography.labelMedium, fontWeight = FontWeight.SemiBold, color = TextDark.copy(alpha = 0.6f))
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Easy", "Med", "Hard").forEachIndexed { index, label ->
                                PrimaryClayButton(
                                    text = label,
                                    onClick = { difficulty = index },
                                    color = if (difficulty == index) PrimaryOrange else SurfaceWhite,
                                    textColor = if (difficulty == index) Color.White else TextDark,
                                    modifier = Modifier.weight(1f),
                                    fontSize = 14
                                )
                            }
                        }
                        
                        Spacer(Modifier.height(20.dp))
                        
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Complexity Factor", style = Typography.labelMedium, fontWeight = FontWeight.SemiBold, color = TextDark.copy(alpha = 0.6f))
                            Text("${questionCount.toInt()}", style = Typography.labelMedium, fontWeight = FontWeight.Bold, color = PrimaryOrange)
                        }
                        Slider(
                            value = questionCount,
                            onValueChange = { questionCount = it },
                            valueRange = 1f..13f,
                            steps = 11,
                            colors = SliderDefaults.colors(
                                thumbColor = PrimaryOrange,
                                activeTrackColor = PrimaryOrange,
                                inactiveTrackColor = PrimaryOrange.copy(alpha = 0.1f)
                            )
                        )
                        
                        Spacer(Modifier.height(36.dp))
                        
                        PrimaryClayButton(
                            text = "START AI FORGE",
                            onClick = {
                                viewModel.generateMission(null, extractedImageBase64, "Physics", difficulty, questionCount.toInt())
                            },
                            color = SecondaryAmber,
                            modifier = Modifier.fillMaxWidth()
                        )
                        
                        Spacer(Modifier.height(12.dp))
                        
                        PrimaryClayButton(
                            text = "RE-CAPTURE",
                            onClick = { scanStatus = "SCANNING" },
                            color = Color.Transparent,
                            textColor = TextMuted,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

private fun imageProxyToBitmap(image: ImageProxy): Bitmap {
    val buffer = image.planes[0].buffer
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)
    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    val matrix = Matrix()
    matrix.postRotate(image.imageInfo.rotationDegrees.toFloat())
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
}
