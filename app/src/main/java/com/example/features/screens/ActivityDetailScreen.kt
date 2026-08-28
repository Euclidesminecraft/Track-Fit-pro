package com.example.features.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ActivityEntity
import com.example.domain.Feature
import com.example.features.viewmodel.FitnessViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ActivityDetailScreen(
    activityId: Long,
    viewModel: FitnessViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activities = viewModel.activitiesState.value
    val activity = remember(activities, activityId) {
        activities.find { it.id == activityId }
    }
    val currentPlan = viewModel.currentPlan.collectAsState().value

    if (activity == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Atividade não encontrada.", color = Color.Gray)
        }
        return
    }

    // Parse coordinates if available
    val routePoints = remember(activity.routePointsJson) {
        if (activity.routePointsJson.isBlank()) emptyList()
        else {
            try {
                activity.routePointsJson.split(";").map {
                    val parts = it.split(",")
                    Pair(parts[0].toDouble(), parts[1].toDouble())
                }
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    val dateString = remember(activity.timestamp) {
        try {
            val sdf = SimpleDateFormat("dd MMMM, yyyy - HH:mm", Locale.getDefault())
            sdf.format(Date(activity.timestamp))
        } catch (e: Exception) {
            "Concluído"
        }
    }

    val hasProAccess = remember(currentPlan) {
        com.example.domain.FeatureGate.isAvailable(Feature.ADVANCED_ANALYTICS, currentPlan)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Navigation Back & Delete Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color.White)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Export button
                    IconButton(onClick = { viewModel.checkFeatureAccess(Feature.EXPORT_GPX) }) {
                        Icon(imageVector = Icons.Default.Download, contentDescription = "Exportar GPX", tint = Color.White)
                    }

                    // Delete button
                    IconButton(
                        onClick = {
                            viewModel.deleteActivity(activity.id)
                            onBack()
                        },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = Color(0xFFF44336).copy(alpha = 0.15f))
                    ) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Eliminar", tint = Color(0xFFF44336))
                    }
                }
            }
        }

        // Title and Date Header
        item {
            Column {
                Text(
                    text = activity.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "${activity.type} • $dateString",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }
        }

        // Map Section
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, Color(0xFF404040), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (routePoints.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Nenhum dado de rota gravado.", color = Color.Gray)
                        }
                    } else {
                        Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                            val w = size.width
                            val h = size.height

                            val minLat = routePoints.minOf { it.first }
                            val maxLat = routePoints.maxOf { it.first }
                            val minLng = routePoints.minOf { it.second }
                            val maxLng = routePoints.maxOf { it.second }

                            val latRange = (maxLat - minLat).coerceAtLeast(0.0001)
                            val lngRange = (maxLng - minLng).coerceAtLeast(0.0001)

                            val path = Path()
                            routePoints.forEachIndexed { idx, point ->
                                val x = ((point.second - minLng) / lngRange * w).toFloat()
                                val y = (h - ((point.first - minLat) / latRange * h)).toFloat()

                                if (idx == 0) {
                                    path.moveTo(x, y)
                                } else {
                                    path.lineTo(x, y)
                                }
                            }

                            // Draw radar lines
                            drawCircle(color = Color(0xFF333333), radius = w / 4, center = Offset(w/2, h/2), style = Stroke(width = 1f))

                            // Draw Path
                            drawPath(path = path, color = Color(0xFFFC5200), style = Stroke(width = 6f))

                            // Draw Start
                            val startX = ((routePoints.first().second - minLng) / lngRange * w).toFloat()
                            val startY = (h - ((routePoints.first().first - minLat) / latRange * h)).toFloat()
                            drawCircle(color = Color(0xFF4CAF50), radius = 10f, center = Offset(startX, startY))

                            // Draw End
                            val lastX = ((routePoints.last().second - minLng) / lngRange * w).toFloat()
                            val lastY = (h - ((routePoints.last().first - minLat) / latRange * h)).toFloat()
                            drawCircle(color = Color(0xFF0066CC), radius = 10f, center = Offset(lastX, lastY))
                        }
                    }
                }
            }
        }

        // Metrics Grid
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Resumo do Exercício",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        MetricBlock(modifier = Modifier.weight(1f), title = "Distância", value = String.format("%.2f km", activity.distanceMeters / 1000.0))
                        MetricBlock(modifier = Modifier.weight(1f), title = "Tempo", value = formatMilliseconds(activity.durationMs))
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = Color(0xFF404040))
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        MetricBlock(modifier = Modifier.weight(1f), title = "Velocidade Média", value = String.format("%.1f km/h", activity.avgSpeedKmh))
                        MetricBlock(modifier = Modifier.weight(1f), title = "Elevação acumulada", value = String.format("%.0f m", activity.elevationGainMeters))
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = Color(0xFF404040))
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        MetricBlock(modifier = Modifier.weight(1f), title = "Calorias estimadas", value = "${activity.calories} kcal")
                        MetricBlock(modifier = Modifier.weight(1f), title = "Cadência média", value = "${activity.cadenceAvg} rpm")
                    }
                }
            }
        }

        // Heart Rate Zones (PRO Feature blocking)
        item {
            Column {
                Text(
                    text = "Análise de Zonas de Cardio",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Veja a repartição do esforço cardíaco do seu treino.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Box(modifier = Modifier.fillMaxWidth()) {
                    // Card body
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (!hasProAccess) Modifier.blur(8.dp) else Modifier),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Média de Batimentos: ${activity.avgHeartRate} bpm",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            // Heart Rate Zone Horizontal Bars
                            CardioZoneBar(zoneName = "Zona 1 - Recuperação (<120 bpm)", percentage = 0.15f, color = Color(0xFF4CAF50), minutesStr = "6 min")
                            CardioZoneBar(zoneName = "Zona 2 - Aeróbica (120-140 bpm)", percentage = 0.45f, color = Color(0xFF0066CC), minutesStr = "20 min")
                            CardioZoneBar(zoneName = "Zona 3 - Limiar (140-160 bpm)", percentage = 0.30f, color = Color(0xFFFF9800), minutesStr = "13 min")
                            CardioZoneBar(zoneName = "Zona 4 - Anaeróbica (>160 bpm)", percentage = 0.10f, color = Color(0xFFF44336), minutesStr = "4 min")
                        }
                    }

                    // Lock overlay
                    if (!hasProAccess) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(Color.Black.copy(alpha = 0.4f))
                                .clickable { viewModel.checkFeatureAccess(Feature.ADVANCED_ANALYTICS) },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .background(Color(0xFF2D2D2D), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFFFFD700), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Desbloquear Zonas de Cardio no PRO", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // Splits / Kilometer Intervals Section
        item {
            Text(
                text = "Parciais por Km (Splits)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // Calculate and list splits
        val totalKm = (activity.distanceMeters / 1000.0).coerceAtLeast(1.0).toInt()
        val splitList = List(totalKm) { index ->
            // Simulate slight pace variation for each split
            val basePace = (activity.durationMs / 60000.0) / (activity.distanceMeters / 1000.0)
            val variation = when (index % 3) {
                0 -> -0.15
                1 -> 0.10
                else -> 0.05
            }
            val splitPace = (basePace + variation).coerceAtLeast(3.0)
            val min = splitPace.toInt()
            val sec = ((splitPace - min) * 60).toInt()
            Pair(index + 1, String.format("%d:%02d", min, sec))
        }

        itemsIndexed(splitList) { index, split ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2D2D2D)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${split.first}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Kilómetro ${split.first}", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }

                    Text(
                        text = "${split.second} / km",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
fun MetricBlock(
    modifier: Modifier = Modifier,
    title: String,
    value: String
) {
    Column(modifier = modifier) {
        Text(title, fontSize = 11.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

@Composable
fun CardioZoneBar(
    zoneName: String,
    percentage: Float,
    color: Color,
    minutesStr: String
) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(zoneName, fontSize = 11.sp, color = Color.LightGray)
            Text(minutesStr, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(Color(0xFF1E1E1E))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(percentage)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}
