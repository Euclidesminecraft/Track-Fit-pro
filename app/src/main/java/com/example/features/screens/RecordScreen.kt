package com.example.features.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.Feature
import com.example.features.viewmodel.FitnessViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.delay
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.ui.platform.LocalContext
@OptIn(ExperimentalAnimationApi::class)
@Composable
fun RecordScreen(
    viewModel: FitnessViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isRecording = viewModel.isRecording
    val durationMs = viewModel.recordingDurationMs
    val distanceM = viewModel.recordingDistanceMeters
    val elevationM = viewModel.recordingElevationMeters
    val selectedSport = viewModel.selectedActivityType
    val routePoints = viewModel.recordedRoutePoints
    val currentPlan = viewModel.currentPlan.collectAsState().value

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true || permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            viewModel.startRecording(selectedSport)
        }
    }
    // Animation for pulse indicator on Bluetooth Heart Rate
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    var showActivityNameDialog by remember { mutableStateOf(false) }
    var activityTitleInput by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Activity Type Selector Row (Enabled only when NOT recording)
        if (!isRecording) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val sports = listOf("RUN", "BIKE", "WALK", "TRAIL", "SWIM")
                sports.forEach { sport ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selectedSport == sport) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                else MaterialTheme.colorScheme.surface
                            )
                            .border(
                                width = 1.dp,
                                color = if (selectedSport == sport) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { viewModel.selectedActivityType = sport }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = when (sport) {
                                    "BIKE" -> Icons.Default.DirectionsBike
                                    "SWIM" -> Icons.Default.Pool
                                    "WALK" -> Icons.Default.DirectionsWalk
                                    "TRAIL" -> Icons.Default.Terrain
                                    else -> Icons.Default.DirectionsRun
                                },
                                contentDescription = sport,
                                tint = if (selectedSport == sport) MaterialTheme.colorScheme.primary else Color.Gray,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = sport,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedSport == sport) MaterialTheme.colorScheme.primary else Color.Gray
                            )
                        }
                    }
                }
            }
        }

        // Live Route Map Canvas
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFF404040), RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (routePoints.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = "GPS",
                            tint = Color.Gray,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Aguardando sinal de satélite...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                        Text(
                            text = "Seu trajeto será desenhado aqui em tempo real",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.DarkGray
                        )
                    }
                } else {
                    // Draw vector route path
                    Canvas(modifier = Modifier.fillMaxSize().padding(32.dp)) {
                        val w = size.width
                        val h = size.height

                        // Find bounds of route coordinates to fit drawing
                        val minLat = routePoints.minOf { it.first }
                        val maxLat = routePoints.maxOf { it.first }
                        val minLng = routePoints.minOf { it.second }
                        val maxLng = routePoints.maxOf { it.second }

                        val latRange = (maxLat - minLat).coerceAtLeast(0.0001)
                        val lngRange = (maxLng - minLng).coerceAtLeast(0.0001)

                        val path = Path()
                        routePoints.forEachIndexed { idx, point ->
                            // Scale coordinates into canvas width/height
                            val x = ((point.second - minLng) / lngRange * w).toFloat()
                            val y = (h - ((point.first - minLat) / latRange * h)).toFloat() // invert Y for standard screen coordinates

                            if (idx == 0) {
                                path.moveTo(x, y)
                            } else {
                                path.lineTo(x, y)
                            }
                        }

                        // Draw background radar lines
                        drawCircle(
                            color = Color(0xFF333333),
                            radius = w / 3,
                            center = Offset(w / 2, h / 2),
                            style = Stroke(width = 1f)
                        )
                        drawCircle(
                            color = Color(0xFF333333),
                            radius = w / 1.5f,
                            center = Offset(w / 2, h / 2),
                            style = Stroke(width = 1f)
                        )

                        // Draw Path
                        drawPath(
                            path = path,
                            color = Color(0xFFFC5200), // Orange path
                            style = Stroke(width = 8f)
                        )

                        // Draw Start point
                        if (routePoints.isNotEmpty()) {
                            val startX = ((routePoints.first().second - minLng) / lngRange * w).toFloat()
                            val startY = (h - ((routePoints.first().first - minLat) / latRange * h)).toFloat()
                            drawCircle(
                                color = Color(0xFF4CAF50), // Green dot
                                radius = 12f,
                                center = Offset(startX, startY)
                            )
                        }

                        // Draw Current point
                        val lastX = ((routePoints.last().second - minLng) / lngRange * w).toFloat()
                        val lastY = (h - ((routePoints.last().first - minLat) / latRange * h)).toFloat()
                        drawCircle(
                            color = Color(0xFF0066CC), // Blue current dot
                            radius = 16f,
                            center = Offset(lastX, lastY)
                        )
                        drawCircle(
                            color = Color(0xFF0066CC).copy(alpha = 0.3f),
                            radius = 32f,
                            center = Offset(lastX, lastY)
                        )
                    }

                    // Glassmorphic status panel
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.6f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(Color(0xFF4CAF50), CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "GPS Ativo (Excelente)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Big Live Numbers Display
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Large Timer
                Text(
                    text = formatMs(durationMs),
                    fontSize = 48.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "TEMPO DECORRIDO",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = String.format("%.2f", distanceM / 1000.0),
                            fontSize = 28.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text("DISTÂNCIA (KM)", fontSize = 11.sp, color = Color.Gray)
                    }

                    Divider(
                        modifier = Modifier
                            .height(40.dp)
                            .width(1.dp),
                        color = Color(0xFF404040)
                    )

                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        val paceMinPerKm = if (distanceM > 0) {
                            (durationMs / 60000.0) / (distanceM / 1000.0)
                        } else 0.0

                        val minPart = paceMinPerKm.toInt()
                        val secPart = ((paceMinPerKm - minPart) * 60).toInt()

                        Text(
                            text = String.format("%02d:%02d", minPart, secPart),
                            fontSize = 28.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text("RITMO (MIN/KM)", fontSize = 11.sp, color = Color.Gray)
                    }

                    Divider(
                        modifier = Modifier
                            .height(40.dp)
                            .width(1.dp),
                        color = Color(0xFF404040)
                    )

                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = String.format("%.0f", elevationM),
                            fontSize = 28.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text("GANHO ALT (M)", fontSize = 11.sp, color = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // [PRO FEATURE] Cardio / Wearables live feed
                val hasProAccess = com.example.domain.FeatureGate.isAvailable(Feature.HEART_RATE_BLUETOOTH, currentPlan)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (hasProAccess) Color(0xFF2D2D2D) else Color(0xFF2D2D2D).copy(alpha = 0.5f))
                        .border(
                            width = 1.dp,
                            color = if (hasProAccess) Color(0xFF404040) else Color(0xFF757575).copy(alpha = 0.3f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            if (!hasProAccess) {
                                viewModel.checkFeatureAccess(Feature.HEART_RATE_BLUETOOTH)
                            }
                        }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Frequência Cardíaca",
                        tint = if (hasProAccess) Color(0xFFF44336) else Color(0xFF757575),
                        modifier = Modifier
                            .size(24.dp)
                            .then(if (hasProAccess && isRecording) Modifier.scale(pulseScale) else Modifier)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (hasProAccess) "Wearable Pareado" else "Integrar Monitor Cardíaco",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (hasProAccess) Color.White else Color(0xFF757575)
                        )
                        Text(
                            text = if (hasProAccess) "Frequência: ${viewModel.liveHeartRate} bpm | Cadência: ${viewModel.liveCadence} rpm" 
                                   else "Requer plano PRO para conectar sensores bluetooth",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }

                    if (!hasProAccess) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Bloqueado",
                            tint = Color(0xFFFFD700),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Big Record Control buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!isRecording) {
                // START Button
                Button(
                    onClick = {
                        val hasFineLocation = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                        val hasCoarseLocation = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                        if (hasFineLocation || hasCoarseLocation) {
                            viewModel.startRecording(selectedSport)
                        } else {
                            locationPermissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                        }
                    },
                    modifier = Modifier
                        .size(90.dp)
                        .testTag("start_record_button"),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Começar",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }
            } else {
                // PAUSE/STOP Row
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    // STOP & SAVE Button
                    Button(
                        onClick = {
                            activityTitleInput = "Atividade de $selectedSport"
                            showActivityNameDialog = true
                        },
                        modifier = Modifier.size(80.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Stop,
                            contentDescription = "Terminar",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    // DISCARD Button
                    Button(
                        onClick = { viewModel.discardRecording() },
                        modifier = Modifier.size(80.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF757575))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Descartar",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        }
    }

    // Save Activity Dialog
    if (showActivityNameDialog) {
        AlertDialog(
            onDismissRequest = { showActivityNameDialog = false },
            title = { Text("Guardar Atividade", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Deixe um título memorável para este treino:", color = Color.Gray, modifier = Modifier.padding(bottom = 8.dp))
                    OutlinedTextField(
                        value = activityTitleInput,
                        onValueChange = { activityTitleInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.Gray,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.stopAndSaveRecording(activityTitleInput)
                        showActivityNameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Salvar Atividade")
                }
            },
            dismissButton = {
                TextButton(onClick = { showActivityNameDialog = false }) {
                    Text("Voltar", color = Color.Gray)
                }
            },
            containerColor = Color(0xFF2D2D2D)
        )
    }
}

fun formatMs(ms: Long): String {
    val sec = (ms / 1000) % 60
    val min = (ms / 60000) % 60
    val hours = (ms / 3600000)
    return String.format("%02d:%02d:%02d", hours, min, sec)
}
