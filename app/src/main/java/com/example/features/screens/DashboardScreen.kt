package com.example.features.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ActivityEntity
import com.example.features.viewmodel.FitnessViewModel
import java.text.SimpleDateFormat
import java.util.*

// Match the beautiful renders' custom colors
private val RingGreen = Color(0xFFD4FF13) // Steps green/lime
private val RingRed = Color(0xFFFC5200)   // Active time orange/red
private val RingYellow = Color(0xFFFFD700) // Calories yellow

@Composable
fun DashboardScreen(
    viewModel: FitnessViewModel,
    onActivityClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val activities = viewModel.activitiesState.value
    val profile = viewModel.profileState.value

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0C0C0C)) // Pitch black background
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        // 1. Welcome Header (Custom Profile with Avatar and Logout)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Profile Avatar with Glowing Border
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .border(2.dp, RingGreen, CircleShape)
                            .padding(3.dp)
                            .background(Color(0xFF262626), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (profile?.displayName ?: "A").take(2).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(14.dp))
                    
                    Column {
                        Text(
                            text = "Olá, ${profile?.displayName ?: "Atleta"}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "Bem-vindo de volta!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Reset Button
                    IconButton(
                        onClick = { viewModel.factoryReset() },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = Color(0xFF1E1E1E)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Resetar Dados",
                            tint = Color.LightGray
                        )
                    }
                    
                    // Logout Shortcut Button
                    IconButton(
                        onClick = { viewModel.logout() },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = Color(0xFF1E1E1E)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "Sair",
                            tint = RingRed
                        )
                    }
                }
            }
        }

        // 2. DAILY CHALLENGES CARD (As seen on Left Image)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(0.65f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Challenge Badge
                        Box(
                            modifier = Modifier
                                .background(RingGreen.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "DESAFIOS DIÁRIOS",
                                color = RingGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                        
                        Text(
                            text = "Treino de Halteres de 20 Minutos",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        
                        Text(
                            text = "Fortaleça o core e membros superiores hoje.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { /* Start challenge action */ },
                                colors = ButtonDefaults.buttonColors(containerColor = RingGreen, contentColor = Color.Black),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("Participar", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            
                            OutlinedButton(
                                onClick = { /* Skip */ },
                                shape = RoundedCornerShape(12.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.Gray.copy(alpha = 0.5f)),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier.height(36.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                            ) {
                                Text("Pular", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Stylized Dumbbell Vector decoration on the right side of the card
                    Canvas(
                        modifier = Modifier
                            .size(100.dp)
                            .align(Alignment.CenterEnd)
                    ) {
                        // Drawing ambient background glow
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(RingGreen.copy(alpha = 0.12f), Color.Transparent),
                                center = Offset(size.width * 0.5f, size.height * 0.5f),
                                radius = size.width * 0.5f
                            )
                        )
                        // Simple elegant dumbbell lines
                        val cx = size.width * 0.5f
                        val cy = size.height * 0.5f
                        val length = size.width * 0.6f
                        
                        // Handle bar
                        drawLine(
                            color = Color.Gray,
                            start = Offset(cx - length / 2, cy - length / 4),
                            end = Offset(cx + length / 2, cy + length / 4),
                            strokeWidth = 8f,
                            cap = StrokeCap.Round
                        )
                        // Left Weight Plates
                        drawCircle(
                            color = RingGreen,
                            radius = 16f,
                            center = Offset(cx - length / 2, cy - length / 4)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 24f,
                            center = Offset(cx - length / 2 - 10f, cy - length / 4 - 5f),
                            style = Stroke(width = 6f)
                        )
                        // Right Weight Plates
                        drawCircle(
                            color = RingGreen,
                            radius = 16f,
                            center = Offset(cx + length / 2, cy + length / 4)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 24f,
                            center = Offset(cx + length / 2 + 10f, cy + length / 4 + 5f),
                            style = Stroke(width = 6f)
                        )
                    }
                }
            }
        }

        // 3. LAST UPDATE: THREE STATS RINGS (As seen on Left Image)
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "ÚLTIMA ATUALIZAÇÃO",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Steps ring
                    StatRingItem(
                        progress = 0.68f,
                        value = "1.365",
                        unit = "Passos",
                        color = RingGreen,
                        modifier = Modifier.weight(1f)
                    )
                    
                    // Active Minutes ring
                    StatRingItem(
                        progress = 0.45f,
                        value = "20m",
                        unit = "Ativo",
                        color = RingRed,
                        modifier = Modifier.weight(1f)
                    )
                    
                    // Calories ring
                    StatRingItem(
                        progress = 0.82f,
                        value = "2.357",
                        unit = "Kcal",
                        color = RingYellow,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 4. DAILY ACTIVITY: WEEKLY BAR CHART (As seen on Left Image)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "ATIVIDADE DIÁRIA",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Meta Média: 98 Calo.",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        
                        // Small stats summary bubble
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF262626), RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Semana",
                                color = Color.LightGray,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Weekly column bar chart (Thursday/Friday highlighted like in the render)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        val weeklyStats = listOf(
                            BarData("DOM", 0.4f, false),
                            BarData("SEG", 0.65f, false),
                            BarData("TER", 0.5f, false),
                            BarData("QUA", 0.8f, false),
                            BarData("QUI", 0.95f, true), // QUI (Thursday) highlighted beautifully like the image!
                            BarData("SEX", 0.7f, false),
                            BarData("SÁB", 0.35f, false)
                        )

                        weeklyStats.forEach { bar ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(12.dp)
                                        .height(95.dp * bar.ratio)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            if (bar.highlighted) {
                                                Brush.verticalGradient(
                                                    colors = listOf(RingGreen, RingGreen.copy(alpha = 0.6f))
                                                )
                                            } else {
                                                Brush.verticalGradient(
                                                    colors = listOf(Color.White.copy(alpha = 0.15f), Color.White.copy(alpha = 0.05f))
                                                )
                                            }
                                        )
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = bar.day,
                                    fontSize = 10.sp,
                                    color = if (bar.highlighted) RingGreen else Color.Gray,
                                    fontWeight = if (bar.highlighted) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. RECENT ACTIVITIES LIST HEADER
        item {
            Text(
                text = "MINHAS ATIVIDADES REGISTRADAS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                letterSpacing = 0.8.sp,
                modifier = Modifier.padding(top = 10.dp)
            )
        }

        // 6. RECENT ACTIVITIES LIST OR EMPTY STATE (Room integration)
        if (activities.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsRun,
                        contentDescription = "Sem atividades",
                        tint = Color.Gray,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Ainda sem registros de treinos.",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Vá na aba 'Gravar' para salvar seu primeiro treino!",
                        fontSize = 11.sp,
                        color = RingGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else {
            items(activities) { activity ->
                ActivityCard(
                    activity = activity,
                    onClick = { onActivityClick(activity.id) }
                )
            }
        }
    }
}

data class BarData(val day: String, val ratio: Float, val highlighted: Boolean)

@Composable
fun StatRingItem(
    progress: Float,
    value: String,
    unit: String,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 80.dp
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(size),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                val strokeWidth = 14f
                // Track
                drawCircle(
                    color = color.copy(alpha = 0.1f),
                    style = Stroke(width = strokeWidth)
                )
                // Fill Ring
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = progress * 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
            
            // Inside text
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = value,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
                Text(
                    text = unit,
                    fontSize = 9.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun ActivityCard(
    activity: ActivityEntity,
    onClick: () -> Unit
) {
    val dateString = try {
        val sdf = SimpleDateFormat("dd MMM, yyyy - HH:mm", Locale.getDefault())
        sdf.format(Date(activity.timestamp))
    } catch (e: Exception) {
        "Hoje"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(1.dp, Color.White.copy(alpha = 0.03f), RoundedCornerShape(18.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        color = when (activity.type) {
                            "BIKE", "MTB" -> Color(0xFFFC5200).copy(alpha = 0.12f)
                            "SWIM" -> Color(0xFF0066CC).copy(alpha = 0.12f)
                            else -> RingGreen.copy(alpha = 0.12f)
                        },
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (activity.type) {
                        "BIKE", "MTB" -> Icons.Default.DirectionsBike
                        "SWIM" -> Icons.Default.Pool
                        "WALK" -> Icons.Default.DirectionsWalk
                        else -> Icons.Default.DirectionsRun
                    },
                    contentDescription = activity.type,
                    tint = when (activity.type) {
                        "BIKE", "MTB" -> Color(0xFFFC5200)
                        "SWIM" -> Color(0xFF0066CC)
                        else -> RingGreen
                    },
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = activity.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = dateString,
                    fontSize = 11.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column {
                        Text("Distância", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Text(
                            text = String.format("%.2f km", activity.distanceMeters / 1000.0),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Column {
                        Text("Tempo", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Text(
                            text = formatMilliseconds(activity.durationMs),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Ver Detalhes",
                tint = Color.Gray,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

fun formatMilliseconds(ms: Long): String {
    val sec = (ms / 1000) % 60
    val min = (ms / 60000) % 60
    val hours = (ms / 3600000)
    return if (hours > 0) {
        String.format("%02d:%02d:%02d", hours, min, sec)
    } else {
        String.format("%02d:%02d", min, sec)
    }
}
