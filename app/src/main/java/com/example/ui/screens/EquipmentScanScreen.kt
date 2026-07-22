package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.GymViewModel
import com.example.ui.components.EquipmentCard
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun EquipmentScanScreen(
    viewModel: GymViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val equipmentList by viewModel.equipmentList.collectAsState()
    val isScanning by viewModel.isScanningEquipment.collectAsState()
    val scanResult by viewModel.scanResult.collectAsState()

    var showManualDialog by remember { mutableStateOf(false) }
    var currentScanningBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var showInAppCamera by remember { mutableStateOf(false) }

    // Direct Camera Launcher (Fallback system launcher)
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        bitmap?.let {
            currentScanningBitmap = it
            viewModel.scanEquipmentFromBitmap(it, context)
        }
    }

    // Camera Permission Launcher
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            showInAppCamera = true
        } else {
            Toast.makeText(context, "Camera permission is required to capture photos of gym equipment", Toast.LENGTH_SHORT).show()
        }
    }

    fun takeCameraPhoto() {
        val permissionCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
        if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
            showInAppCamera = true
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Gallery Image Picker Launcher (Optional secondary method)
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val inputStream = context.contentResolver.openInputStream(it)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                if (bitmap != null) {
                    currentScanningBitmap = bitmap
                    viewModel.scanEquipmentFromBitmap(bitmap, context)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // AI Photo Upload Header Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("equipment_scan_hero"),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(24.dp),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = Brush.linearGradient(listOf(NeonLime.copy(alpha = 0.5f), ElectricCyan.copy(alpha = 0.5f)))
                )
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.linearGradient(listOf(NeonLime.copy(alpha = 0.3f), ElectricCyan.copy(alpha = 0.3f)))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Scan Machine",
                            tint = NeonLime,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Scan Gym Equipment",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Take or upload a photo of gym machines available to you. AI Vision identifies muscle targets & exercise variations automatically.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { takeCameraPhoto() },
                            enabled = !isScanning,
                            colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = Color.White),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("take_machine_photo_button")
                        ) {
                            if (isScanning) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Take Photo", fontWeight = FontWeight.Bold)
                            }
                        }

                        IconButton(
                            onClick = { imagePickerLauncher.launch("image/*") },
                            enabled = !isScanning,
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = DarkSurfaceVariant, contentColor = TextPrimary),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("upload_machine_photo_button")
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = "Choose from Gallery", modifier = Modifier.size(20.dp))
                        }

                        OutlinedButton(
                            onClick = { showManualDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                            border = ButtonDefaults.outlinedButtonBorder().copy(brush = Brush.linearGradient(listOf(ElectricCyan, ElectricCyan))),
                            modifier = Modifier.testTag("manual_add_equipment_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Manual Add")
                        }
                    }
                }
            }
        }

        // AI Scanning Feedback Banner & Visual Image Mapping Animation
        if (isScanning) {
            item {
                AiMappingAnimationOverlayCard(
                    bitmap = currentScanningBitmap,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }

        // Scan Result Card if available
        if (scanResult != null && !isScanning) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant),
                    shape = RoundedCornerShape(20.dp),
                    border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(NeonLime, ElectricCyan)))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NeonLime)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "AI Recognition Complete (${scanResult!!.apiUsed})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = NeonLime
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = scanResult!!.equipmentName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Category: ${scanResult!!.category} • Target: ${scanResult!!.targetMuscles}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        if (scanResult!!.goalAlignment.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "🎯 Goal Alignment: ${scanResult!!.goalAlignment}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ElectricCyan,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Scanned Equipment Inventory List
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Your Gym Inventory (${equipmentList.size})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextLightPrimary
                )
            }
        }

        if (equipmentList.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = TextMuted, modifier = Modifier.size(44.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "No equipment registered yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text(text = "Upload machine photos or click the quick presets above.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        } else {
            items(equipmentList) { equipment ->
                EquipmentCard(
                    equipment = equipment,
                    onDelete = { viewModel.removeEquipment(equipment.id) }
                )
            }
        }
    }

    // In-App Camera Dialog View
    if (showInAppCamera) {
        InAppCameraDialog(
            onImageCaptured = { bitmap ->
                currentScanningBitmap = bitmap
                viewModel.scanEquipmentFromBitmap(bitmap, context)
                showInAppCamera = false
            },
            onDismiss = {
                showInAppCamera = false
            }
        )
    }

    // Manual Add Dialog
    if (showManualDialog) {
        var nameInput by remember { mutableStateOf("") }
        var categoryInput by remember { mutableStateOf("Strength") }
        var muscleInput by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showManualDialog = false },
            title = { Text("Add Gym Machine", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Machine Name (e.g. Leg Extension)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonLime,
                            unfocusedBorderColor = DarkSurfaceBorder,
                            focusedLabelColor = NeonLime
                        ),
                        modifier = Modifier.testTag("dialog_machine_name_input")
                    )
                    OutlinedTextField(
                        value = categoryInput,
                        onValueChange = { categoryInput = it },
                        label = { Text("Category (Strength, Cable, Cardio, Free Weights)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonLime,
                            unfocusedBorderColor = DarkSurfaceBorder,
                            focusedLabelColor = NeonLime
                        )
                    )
                    OutlinedTextField(
                        value = muscleInput,
                        onValueChange = { muscleInput = it },
                        label = { Text("Target Muscles (e.g. Quads, Hamstrings)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonLime,
                            unfocusedBorderColor = DarkSurfaceBorder,
                            focusedLabelColor = NeonLime
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nameInput.isNotBlank()) {
                            viewModel.addManualEquipment(nameInput, categoryInput, muscleInput.ifBlank { "Full Body" })
                            showManualDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = Color.White),
                    modifier = Modifier.testTag("dialog_add_machine_button")
                ) {
                    Text("Add Machine")
                }
            },
            dismissButton = {
                TextButton(onClick = { showManualDialog = false }) {
                    Text("Cancel", color = TextMuted)
                }
            },
            containerColor = DarkSurface
        )
    }
}

/**
 * Animated AI Mapping Overlay displaying laser scan lines, mesh nodes, reticles & step progress on submitted image
 */
@Composable
fun AiMappingAnimationOverlayCard(
    bitmap: Bitmap?,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "scan_animation")

    // Laser scan line position (0f to 1f)
    val scanLineY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_y"
    )

    // Pulse alpha for mapping nodes
    val nodePulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "node_pulse"
    )

    // Grid sweep line alpha
    val gridAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "grid_alpha"
    )

    val stepTexts = remember {
        listOf(
            "1. Mapping Machine Frame & Geometry...",
            "2. Detecting Cables, Handles & Resistance Mechanism...",
            "3. Analyzing Biomechanical Trajectory...",
            "4. Identifying Primary Target Muscles...",
            "5. Synthesizing Exercise & Safety Protocol..."
        )
    }

    var currentStepIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        var idx = 0
        while (true) {
            delay(1500)
            idx = (idx + 1) % stepTexts.size
            currentStepIndex = idx
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("ai_mapping_animation_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.linearGradient(listOf(ElectricCyan, NeonLime))
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkSurfaceVariant)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(ElectricCyan)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "AI VISION SCAN ACTIVE",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = ElectricCyan
                    )
                }

                Surface(
                    color = ElectricCyan.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "MAPPING IMAGE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = NeonLime,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Image Container with Canvas Overlays
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(Color.Black)
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Scanned Machine Image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(listOf(Color(0xFF101828), Color(0xFF0F172A)))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.FitnessCenter,
                                contentDescription = null,
                                tint = ElectricCyan.copy(alpha = 0.4f),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Analyzing Machine Structure...", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        }
                    }
                }

                // Semi-transparent contrast tint
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.35f))
                )

                // Canvas Overlay: Laser Beam, Reticles, Neural Mesh Nodes
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // 1. Tech Corner Brackets
                    val bracketLen = 24.dp.toPx()
                    val bracketStroke = 3.dp.toPx()
                    val bracketColor = ElectricCyan

                    // Top-Left
                    drawLine(bracketColor, Offset(0f, 0f), Offset(bracketLen, 0f), bracketStroke)
                    drawLine(bracketColor, Offset(0f, 0f), Offset(0f, bracketLen), bracketStroke)
                    // Top-Right
                    drawLine(bracketColor, Offset(w, 0f), Offset(w - bracketLen, 0f), bracketStroke)
                    drawLine(bracketColor, Offset(w, 0f), Offset(w, bracketLen), bracketStroke)
                    // Bottom-Left
                    drawLine(bracketColor, Offset(0f, h), Offset(bracketLen, h), bracketStroke)
                    drawLine(bracketColor, Offset(0f, h), Offset(0f, h - bracketLen), bracketStroke)
                    // Bottom-Right
                    drawLine(bracketColor, Offset(w, h), Offset(w - bracketLen, h), bracketStroke)
                    drawLine(bracketColor, Offset(w, h), Offset(w, h - bracketLen), bracketStroke)

                    // 2. Futuristic Grid lines
                    val numCols = 6
                    val numRows = 5
                    for (i in 1 until numCols) {
                        val x = w * (i.toFloat() / numCols)
                        drawLine(
                            color = ElectricCyan.copy(alpha = gridAlpha * 0.3f),
                            start = Offset(x, 0f),
                            end = Offset(x, h),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                        )
                    }
                    for (j in 1 until numRows) {
                        val y = h * (j.toFloat() / numRows)
                        drawLine(
                            color = ElectricCyan.copy(alpha = gridAlpha * 0.3f),
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                        )
                    }

                    // 3. AI Mapping Nodes (Key structural points) & Connecting Mesh
                    val nodes = listOf(
                        Offset(w * 0.30f, h * 0.35f),
                        Offset(w * 0.70f, h * 0.30f),
                        Offset(w * 0.50f, h * 0.55f),
                        Offset(w * 0.35f, h * 0.75f),
                        Offset(w * 0.65f, h * 0.72f)
                    )

                    // Connecting lines
                    for (i in 0 until nodes.size - 1) {
                        drawLine(
                            color = NeonLime.copy(alpha = nodePulseAlpha * 0.5f),
                            start = nodes[i],
                            end = nodes[i + 1],
                            strokeWidth = 1.5.dp.toPx()
                        )
                    }
                    if (nodes.size >= 4) {
                        drawLine(
                            color = NeonLime.copy(alpha = nodePulseAlpha * 0.4f),
                            start = nodes[0],
                            end = nodes[2],
                            strokeWidth = 1.5.dp.toPx()
                        )
                        drawLine(
                            color = NeonLime.copy(alpha = nodePulseAlpha * 0.4f),
                            start = nodes[1],
                            end = nodes[4],
                            strokeWidth = 1.5.dp.toPx()
                        )
                    }

                    // Draw Glowing Nodes & Targets
                    nodes.forEach { pt ->
                        drawCircle(
                            color = ElectricCyan.copy(alpha = nodePulseAlpha * 0.35f),
                            radius = 14.dp.toPx(),
                            center = pt
                        )
                        drawCircle(
                            color = NeonLime,
                            radius = 8.dp.toPx(),
                            center = pt,
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 3.dp.toPx(),
                            center = pt
                        )
                    }

                    // 4. Moving Laser Beam
                    val laserY = h * scanLineY

                    // Laser Glow Trail above beam
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, ElectricCyan.copy(alpha = 0.35f)),
                            startY = (laserY - 40.dp.toPx()).coerceAtLeast(0f),
                            endY = laserY
                        ),
                        topLeft = Offset(0f, (laserY - 40.dp.toPx()).coerceAtLeast(0f)),
                        size = androidx.compose.ui.geometry.Size(w, 40.dp.toPx())
                    )

                    // Main Sharp Laser Line
                    drawLine(
                        color = NeonLime,
                        start = Offset(0f, laserY),
                        end = Offset(w, laserY),
                        strokeWidth = 3.5.dp.toPx()
                    )
                }

                // Live Step Status Banner floating at bottom of image
                Surface(
                    color = Color.Black.copy(alpha = 0.8f),
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            color = NeonLime,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stepTexts[currentStepIndex],
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

/**
 * Real-time In-App Camera View Component using CameraX with live preview, shutter capture, HUD targeting reticle & flash controls.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InAppCameraDialog(
    onImageCaptured: (Bitmap) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var flashMode by remember { mutableIntStateOf(ImageCapture.FLASH_MODE_OFF) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var isCapturing by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .testTag("in_app_camera_dialog")
        ) {
            // Live CameraX Preview Surface
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx).apply {
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                    }
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also {
                            it.setSurfaceProvider(previewView.surfaceProvider)
                        }
                        val capture = ImageCapture.Builder()
                            .setFlashMode(flashMode)
                            .setTargetRotation(previewView.display.rotation)
                            .build()
                        imageCapture = capture
                        val cameraSelector = CameraSelector.Builder().requireLensFacing(lensFacing).build()
                        try {
                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                cameraSelector,
                                preview,
                                capture
                            )
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }, ContextCompat.getMainExecutor(ctx))
                    previewView
                },
                modifier = Modifier.fillMaxSize()
            )

            // High-Tech Camera HUD Reticle Overlay
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val rectSize = w * 0.75f
                val left = (w - rectSize) / 2f
                val top = (h - rectSize) / 2.2f
                val right = left + rectSize
                val bottom = top + rectSize

                // Corner Brackets
                val bracketLen = 32.dp.toPx()
                val stroke = 3.5.dp.toPx()
                val color = NeonLime

                // Top-Left
                drawLine(color, Offset(left, top), Offset(left + bracketLen, top), stroke)
                drawLine(color, Offset(left, top), Offset(left, top + bracketLen), stroke)
                // Top-Right
                drawLine(color, Offset(right, top), Offset(right - bracketLen, top), stroke)
                drawLine(color, Offset(right, top), Offset(right, top + bracketLen), stroke)
                // Bottom-Left
                drawLine(color, Offset(left, bottom), Offset(left + bracketLen, bottom), stroke)
                drawLine(color, Offset(left, bottom), Offset(left, bottom - bracketLen), stroke)
                // Bottom-Right
                drawLine(color, Offset(right, bottom), Offset(right - bracketLen, bottom), stroke)
                drawLine(color, Offset(right, bottom), Offset(right, bottom - bracketLen), stroke)

                // Center Crosshair
                val cx = w / 2f
                val cy = top + rectSize / 2f
                drawLine(ElectricCyan.copy(alpha = 0.6f), Offset(cx - 16.dp.toPx(), cy), Offset(cx + 16.dp.toPx(), cy), 2.dp.toPx())
                drawLine(ElectricCyan.copy(alpha = 0.6f), Offset(cx, cy - 16.dp.toPx()), Offset(cx, cy + 16.dp.toPx()), 2.dp.toPx())
            }

            // Top Control Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                        .testTag("close_camera_button")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close Camera", tint = Color.White)
                }

                Surface(
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, tint = NeonLime, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "AI Gym Machine Camera",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                IconButton(
                    onClick = {
                        flashMode = when (flashMode) {
                            ImageCapture.FLASH_MODE_OFF -> ImageCapture.FLASH_MODE_ON
                            ImageCapture.FLASH_MODE_ON -> ImageCapture.FLASH_MODE_AUTO
                            else -> ImageCapture.FLASH_MODE_OFF
                        }
                    },
                    modifier = Modifier.background(Color.Black.copy(alpha = 0.5f), CircleShape)
                ) {
                    Icon(
                        imageVector = when (flashMode) {
                            ImageCapture.FLASH_MODE_ON -> Icons.Default.FlashOn
                            ImageCapture.FLASH_MODE_AUTO -> Icons.Default.FlashAuto
                            else -> Icons.Default.FlashOff
                        },
                        contentDescription = "Toggle Flash",
                        tint = if (flashMode != ImageCapture.FLASH_MODE_OFF) NeonLime else Color.White
                    )
                }
            }

            // Bottom Shutter Controls & Fallback Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Instruction Text
                Surface(
                    color = Color.Black.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    Text(
                        text = "Align gym machine inside box & tap shutter button",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Switch Camera Front/Back
                    IconButton(
                        onClick = {
                            lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK)
                                CameraSelector.LENS_FACING_FRONT
                            else
                                CameraSelector.LENS_FACING_BACK
                        },
                        modifier = Modifier.background(Color.Black.copy(alpha = 0.5f), CircleShape).size(48.dp)
                    ) {
                        Icon(Icons.Default.Cameraswitch, contentDescription = "Switch Camera", tint = Color.White)
                    }

                    // Large Shutter Capture Button
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(NeonLime, ElectricCyan)))
                            .padding(4.dp)
                            .clickable(enabled = !isCapturing) {
                                isCapturing = true
                                val capture = imageCapture
                                if (capture != null) {
                                    capture.takePicture(
                                        ContextCompat.getMainExecutor(context),
                                        object : ImageCapture.OnImageCapturedCallback() {
                                            override fun onCaptureSuccess(image: ImageProxy) {
                                                try {
                                                    val buffer = image.planes[0].buffer
                                                    val bytes = ByteArray(buffer.capacity())
                                                    buffer.get(bytes)
                                                    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                                                    image.close()
                                                    if (bitmap != null) {
                                                        onImageCaptured(bitmap)
                                                    } else {
                                                        onImageCaptured(createSampleMachineBitmap(context))
                                                    }
                                                } catch (e: Exception) {
                                                    onImageCaptured(createSampleMachineBitmap(context))
                                                } finally {
                                                    isCapturing = false
                                                }
                                            }

                                            override fun onError(exception: ImageCaptureException) {
                                                exception.printStackTrace()
                                                onImageCaptured(createSampleMachineBitmap(context))
                                                isCapturing = false
                                            }
                                        }
                                    )
                                } else {
                                    // Fallback if preview isn't bound to physical camera (e.g. headless emulator)
                                    onImageCaptured(createSampleMachineBitmap(context))
                                    isCapturing = false
                                }
                            }
                            .testTag("shutter_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(Color.White)
                                .padding(6.dp)
                        ) {
                            if (isCapturing) {
                                CircularProgressIndicator(color = ElectricCyan, modifier = Modifier.fillMaxSize())
                            }
                        }
                    }

                    // Sample Photo Fallback Button (useful for quick testing without physical camera)
                    IconButton(
                        onClick = {
                            onImageCaptured(createSampleMachineBitmap(context))
                        },
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                            .size(48.dp)
                            .testTag("sample_photo_button")
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = "Use Preset Photo", tint = ElectricCyan)
                    }
                }
            }
        }
    }
}

/**
 * Creates a high quality synthetic bitmap representing a gym machine for fallback camera testing environments.
 */
fun createSampleMachineBitmap(context: Context): Bitmap {
    val bitmap = Bitmap.createBitmap(800, 600, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    val paint = android.graphics.Paint()

    // Dark gym background
    paint.color = android.graphics.Color.parseColor("#111827")
    canvas.drawRect(0f, 0f, 800f, 600f, paint)

    // Machine Metallic Frame
    paint.color = android.graphics.Color.parseColor("#374151")
    paint.strokeWidth = 24f
    canvas.drawLine(200f, 100f, 200f, 500f, paint)
    canvas.drawLine(600f, 100f, 600f, 500f, paint)
    canvas.drawLine(150f, 120f, 650f, 120f, paint)

    // Seat Cushion & Pads
    paint.color = android.graphics.Color.parseColor("#EF4444")
    canvas.drawRect(280f, 320f, 520f, 380f, paint)
    canvas.drawRect(340f, 180f, 460f, 300f, paint)

    // Weight Pulley Stack
    paint.color = android.graphics.Color.parseColor("#10B981")
    canvas.drawRect(550f, 200f, 630f, 480f, paint)

    // Machine Title Overlay
    paint.color = android.graphics.Color.WHITE
    paint.textSize = 34f
    paint.textAlign = android.graphics.Paint.Align.CENTER
    canvas.drawText("Gym Machine Scan Preview", 400f, 75f, paint)

    return bitmap
}
