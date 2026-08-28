package com.example.features.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Comment
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.Feature
import com.example.domain.PlanType
import com.example.features.viewmodel.FeedItem
import com.example.features.viewmodel.FitnessViewModel

// Local domain model for route segments
data class SegmentItem(
    val id: String,
    val name: String,
    val distance: String,
    val elevation: String,
    val type: String, // "BIKE" or "RUN"
    val leaderboards: List<LeaderboardEntry>
)

data class LeaderboardEntry(
    val rank: Int,
    val name: String,
    val time: String,
    val speed: String,
    val planType: PlanType
)

// Workout plans models for Middle Image Layout
data class WorkoutPlan(
    val id: String,
    val title: String,
    val subtitle: String,
    val intensity: String,
    val duration: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val accentColor: Color,
    val exercises: List<String>
)

@Composable
fun ExplorarScreen(
    viewModel: FitnessViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTabState by remember { mutableStateOf(0) } // 0 = Feed, 1 = Planos de Treino (New), 2 = Segmentos
    val currentPlan = viewModel.currentPlan.collectAsState().value

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0C0C0C)) // Pitch black background
    ) {
        // Tab Headers
        TabRow(
            selectedTabIndex = selectedTabState,
            containerColor = Color(0xFF161616),
            contentColor = Color(0xFFD4FF13), // TrackFitLime
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabState]),
                    color = Color(0xFFD4FF13) // TrackFitLime
                )
            }
        ) {
            Tab(
                selected = selectedTabState == 0,
                onClick = { selectedTabState = 0 },
                text = { Text("Feed Social", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
            )
            Tab(
                selected = selectedTabState == 1,
                onClick = { selectedTabState = 1 },
                text = { Text("Treinos (Renders)", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
            )
            Tab(
                selected = selectedTabState == 2,
                onClick = { selectedTabState = 2 },
                text = { Text("Segmentos & PRs", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
            )
        }

        when (selectedTabState) {
            0 -> SocialFeedTab(viewModel)
            1 -> WorkoutPlansTab(viewModel)
            2 -> SegmentsTab(viewModel, currentPlan)
        }
    }
}

@Composable
fun SocialFeedTab(viewModel: FitnessViewModel) {
    val feedList = viewModel.socialFeed
    var postTextInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Quick Share Header
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.03f), RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFFD4FF13).copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFFD4FF13))
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    OutlinedTextField(
                        value = postTextInput,
                        onValueChange = { postTextInput = it },
                        placeholder = { Text("Partilhe seu ânimo com o mundo...", fontSize = 13.sp, color = Color.Gray) },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFD4FF13),
                            unfocusedBorderColor = Color(0xFF333333),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            val list = viewModel.activitiesState.value
                            if (list.isEmpty()) {
                                viewModel.checkFeatureAccess(Feature.SOCIAL_POST)
                            } else {
                                val success = viewModel.shareUserActivityToFeed(list.first(), postTextInput)
                                if (success) {
                                    postTextInput = ""
                                }
                            }
                        },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = Color(0xFFD4FF13))
                    ) {
                        Icon(imageVector = Icons.Default.Send, contentDescription = "Postar", tint = Color.Black, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Feed items list
        items(feedList, key = { it.id }) { item ->
            FeedCard(item, viewModel)
        }
    }
}

@Composable
fun FeedCard(item: FeedItem, viewModel: FitnessViewModel) {
    var newCommentText by remember { mutableStateOf("") }
    var showCommentBox by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.03f), RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Profile Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color(0xFF333333), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.userName.take(2).uppercase(),
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = item.userName,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        // Plan Badge
                        Box(
                            modifier = Modifier
                                .background(Color(item.planType.badgeColorHex), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = item.planType.name,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (item.planType == PlanType.ELITE) Color.Black else Color.White
                            )
                        }
                    }
                    Text(
                        text = item.userBio,
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Activity Info Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0C0C0C))
                    .padding(12.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(Color(0xFFD4FF13).copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (item.type) {
                                    "BIKE", "MTB" -> Icons.Default.DirectionsBike
                                    "SWIM" -> Icons.Default.Pool
                                    else -> Icons.Default.DirectionsRun
                                },
                                contentDescription = item.type,
                                tint = Color(0xFFD4FF13),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Distância", fontSize = 10.sp, color = Color.Gray)
                            Text(String.format("%.2f km", item.distanceKm), fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                        }
                        Column {
                            Text("Tempo", fontSize = 10.sp, color = Color.Gray)
                            Text("${item.durationMin} min", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                        }
                        Column {
                            Text("Elevação", fontSize = 10.sp, color = Color.Gray)
                            Text(String.format("%.0f m", item.elevationM), fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Interaction buttons row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Like Button
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { viewModel.likeSocialFeedItem(item) }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (item.likedByMe) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Curtir",
                        tint = if (item.likedByMe) Color(0xFFF44336) else Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${item.likesCount} Kudos",
                        fontSize = 12.sp,
                        color = if (item.likedByMe) Color(0xFFF44336) else Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Comment Toggle Button
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showCommentBox = !showCommentBox }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Comment,
                        contentDescription = "Comentar",
                        tint = Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${item.comments.size} Comentários",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Share Button (PRO block)
                IconButton(onClick = { viewModel.checkFeatureAccess(Feature.EXPORT_GPX) }) {
                    Icon(imageVector = Icons.Outlined.Share, contentDescription = "Partilhar", tint = Color.Gray, modifier = Modifier.size(18.dp))
                }
            }

            // Comments thread list
            if (item.comments.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = Color(0xFF333333))
                Spacer(modifier = Modifier.height(8.dp))
                
                item.comments.forEach { (user, comment) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "$user: ",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFD4FF13),
                            fontSize = 12.sp
                        )
                        Text(
                            text = comment,
                            color = Color(0xFFE0E0E0),
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Expand Comment input box
            if (showCommentBox) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newCommentText,
                        onValueChange = { newCommentText = it },
                        placeholder = { Text("Escreva um comentário...", fontSize = 11.sp, color = Color.Gray) },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFD4FF13),
                            unfocusedBorderColor = Color(0xFF333333),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val ok = viewModel.commentSocialFeedItem(item, newCommentText)
                            if (ok) {
                                newCommentText = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4FF13), contentColor = Color.Black)
                    ) {
                        Text("Enviar", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// WORKOUT PLANS TAB: 1:1 RECONSTRUCTION OF MIDDLE SCREEN IMAGE
// -------------------------------------------------------------
@Composable
fun WorkoutPlansTab(viewModel: FitnessViewModel) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedPlanForDetails by remember { mutableStateOf<WorkoutPlan?>(null) }

    val plans = remember {
        listOf(
            WorkoutPlan(
                id = "plan_1",
                title = "Corrida & Caminhada",
                subtitle = "Melhoria cardiovascular",
                intensity = "Média",
                duration = "4 semanas",
                icon = Icons.Default.DirectionsRun,
                accentColor = Color(0xFFD4FF13), // Lime Green
                exercises = listOf(
                    "Caminhada rápida para aquecimento - 5 min",
                    "Corrida em ritmo leve/moderado - 15 min",
                    "Sprints de 30 segundos (Intervalado) - 5x",
                    "Caminhada lenta para desaquecimento - 5 min"
                )
            ),
            WorkoutPlan(
                id = "plan_2",
                title = "Treino com Halteres",
                subtitle = "Fortalecimento muscular",
                intensity = "Alta",
                duration = "6 semanas",
                icon = Icons.Default.FitnessCenter,
                accentColor = Color(0xFFFF9800), // Orange
                exercises = listOf(
                    "Agachamento com halteres - 4 séries de 10 repetições",
                    "Supino reto com halteres - 4 séries de 12 repetições",
                    "Rosca direta com halteres - 3 séries de 12 repetições",
                    "Elevação lateral com halteres - 3 séries de 15 repetições"
                )
            ),
            WorkoutPlan(
                id = "plan_3",
                title = "Alongamento & Yoga",
                subtitle = "Flexibilidade & Relaxamento",
                intensity = "Baixa",
                duration = "Contínuo",
                icon = Icons.Default.SelfImprovement,
                accentColor = Color(0xFF00E5FF), // Cyan
                exercises = listOf(
                    "Alongamento de cadeia posterior - 2 min",
                    "Postura do Guerreiro (Yoga) - 1 min cada lado",
                    "Alongamento de flexores do quadril - 1.5 min por perna",
                    "Exercício de respiração diafragmática profunda - 5 min"
                )
            ),
            WorkoutPlan(
                id = "plan_4",
                title = "Natação guiada",
                subtitle = "Treino completo corpo todo",
                intensity = "Média",
                duration = "8 semanas",
                icon = Icons.Default.Pool,
                accentColor = Color(0xFF29B6F6), // Blue
                exercises = listOf(
                    "Aquecimento livre (Nado Crawl) - 200m",
                    "Trabalho de pernas com prancha - 100m",
                    "Nado peito focado em técnica - 150m",
                    "Intervalado de velocidade 50m - 4x com descanso de 30s"
                )
            ),
            WorkoutPlan(
                id = "plan_5",
                title = "Ciclismo de Elite",
                subtitle = "Resistência de alta performance",
                intensity = "Muito Alta",
                duration = "12 semanas",
                icon = Icons.Default.DirectionsBike,
                accentColor = Color(0xFFE91E63), // Pink
                exercises = listOf(
                    "Giro rápido cadência alta - 15 min",
                    "Subida simulada em marcha pesada - 3 séries de 8 min",
                    "Treino de cadência estável 90 RPM - 20 min",
                    "Recuperação ativa giro leve - 10 min"
                )
            ),
            WorkoutPlan(
                id = "plan_6",
                title = "Kick Boxing",
                subtitle = "Cárdio Intenso & Agilidade",
                intensity = "Alta",
                duration = "4 semanas",
                icon = Icons.Default.Bolt,
                accentColor = Color(0xFF9C27B0), // Purple
                exercises = listOf(
                    "Sombra (Socos e esquivas leves) - 3 min",
                    "Sequência de Jab + Direto + Chute circular - 5 séries de 2 min",
                    "Polichinelos alternados rápidos - 1 min",
                    "Cárdio saco de pancadas rápido - 3 min"
                )
            )
        )
    }

    val filteredPlans = remember(searchQuery) {
        plans.filter {
            it.title.contains(searchQuery, ignoreCase = true) || 
            it.subtitle.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Title & Description
        Text(
            text = "Explorar Planos de Treino",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = "Selecione e explore planos especializados criados por treinadores renomados da TrackFit.",
            fontSize = 12.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        // 2. Beautiful Search Field matching the middle image layout
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Buscar planos de treino...", color = Color.Gray, fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFFD4FF13)) },
            modifier = Modifier
                .fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color(0xFFD4FF13),
                unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                focusedContainerColor = Color(0xFF161616),
                unfocusedContainerColor = Color(0xFF161616)
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(4.dp))

        // 3. Grid of Workouts cards matching middle screenshot layout 2-columns
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filteredPlans) { plan ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(145.dp)
                        .clickable { selectedPlanForDetails = plan }
                        .border(1.dp, Color.White.copy(alpha = 0.03f), RoundedCornerShape(18.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Top Header Row with Icon and intensity dot
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(plan.accentColor.copy(alpha = 0.15f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = plan.icon,
                                    contentDescription = null,
                                    tint = plan.accentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            
                            // Intensity Indicator
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(plan.accentColor, CircleShape)
                            )
                        }

                        // Plan details
                        Column {
                            Text(
                                text = plan.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = plan.subtitle,
                                fontSize = 10.sp,
                                color = Color.Gray,
                                maxLines = 1
                            )
                        }

                        // Plan Meta row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = plan.duration,
                                fontSize = 9.sp,
                                color = plan.accentColor,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = plan.intensity,
                                fontSize = 9.sp,
                                color = Color.LightGray,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }

    // Modal Details overlay for selected Workout plan
    selectedPlanForDetails?.let { plan ->
        AlertDialog(
            onDismissRequest = { selectedPlanForDetails = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(plan.icon, contentDescription = null, tint = plan.accentColor, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(plan.title, fontWeight = FontWeight.Bold, color = Color.White)
                }
            },
            text = {
                Column {
                    Text(plan.subtitle, fontSize = 13.sp, color = plan.accentColor, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Duração: ${plan.duration} | Intensidade: ${plan.intensity}", fontSize = 11.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Exercícios recomendados nesta série:", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    
                    plan.exercises.forEach { workout ->
                        Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
                            Text("• ", color = plan.accentColor, fontWeight = FontWeight.Bold)
                            Text(workout, fontSize = 12.sp, color = Color.LightGray)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        Toast.makeText(context, "Série iniciada! Adicionado ao seu painel.", Toast.LENGTH_SHORT).show()
                        selectedPlanForDetails = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = plan.accentColor, contentColor = Color.Black)
                ) {
                    Text("Começar Série", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedPlanForDetails = null }) {
                    Text("Fechar", color = Color.Gray)
                }
            },
            containerColor = Color(0xFF1A1A1A)
        )
    }
}

// -------------------------------------------------------------
// SEGMENTS TAB (Automatic lock/unlock handling)
// -------------------------------------------------------------
@Composable
fun SegmentsTab(viewModel: FitnessViewModel, currentPlan: PlanType) {
    val isLocked = !viewModel.currentPlan.value.let { plan ->
        com.example.domain.FeatureGate.isAvailable(Feature.SEGMENTS, plan)
    }

    val mockSegments = remember {
        listOf(
            SegmentItem(
                id = "seg_1",
                name = "🔋 Subida Escarpada de Coimbra",
                distance = "1.4 km",
                elevation = "92m",
                type = "BIKE",
                leaderboards = listOf(
                    LeaderboardEntry(1, "Carlos Pereira", "2:45", "30.5 km/h", PlanType.PRO),
                    LeaderboardEntry(2, "Rodrigo M.", "3:12", "26.3 km/h", PlanType.PRO),
                    LeaderboardEntry(3, "Ana Silva", "3:40", "22.9 km/h", PlanType.ELITE)
                )
            ),
            SegmentItem(
                id = "seg_2",
                name = "🏃‍♂️ Sprint da Baixa de Coimbra",
                distance = "450m",
                elevation = "2m",
                type = "RUN",
                leaderboards = listOf(
                    LeaderboardEntry(1, "Tiago Santos", "1:15", "21.6 km/h", PlanType.PRO),
                    LeaderboardEntry(2, "Ana Silva", "1:22", "19.8 km/h", PlanType.ELITE),
                    LeaderboardEntry(3, "Sonia S.", "2:04", "13.1 km/h", PlanType.FREE)
                )
            ),
            SegmentItem(
                id = "seg_3",
                name = "🏔️ Vertical Escadaria Monumental",
                distance = "250m",
                elevation = "45m",
                type = "RUN",
                leaderboards = listOf(
                    LeaderboardEntry(1, "Ana Silva", "0:52", "17.3 km/h", PlanType.ELITE),
                    LeaderboardEntry(2, "Carlos Pereira", "1:04", "14.1 km/h", PlanType.PRO),
                    LeaderboardEntry(3, "Rodrigo M.", "1:15", "12.0 km/h", PlanType.PRO)
                )
            )
        )
    }

    var selectedSegmentToViewLeaderboard by remember { mutableStateOf<SegmentItem?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .then(if (isLocked) Modifier.blur(12.dp) else Modifier),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Segmentos Populares ao Redor",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Dispute os trechos mais desafiadores criados pela comunidade e conquiste a Coroa (KOM/QOM)!",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }

            items(mockSegments) { segment ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (!isLocked) {
                                selectedSegmentToViewLeaderboard = segment
                            } else {
                                viewModel.checkFeatureAccess(Feature.SEGMENTS)
                            }
                        }
                        .border(1.dp, Color.White.copy(alpha = 0.03f), RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color(0xFFD4FF13).copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (segment.type == "BIKE") Icons.Default.DirectionsBike else Icons.Default.DirectionsRun,
                                contentDescription = null,
                                tint = Color(0xFFD4FF13)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(segment.name, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                            Text(
                                "Distância: ${segment.distance} | Ganho Alt: ${segment.elevation}",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }

                        Icon(imageVector = Icons.Default.Leaderboard, contentDescription = "Ver Tabela", tint = Color.Gray)
                    }
                }
            }
        }

        // Overlay Lock Screen for FREE plan
        if (isLocked) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable { viewModel.checkFeatureAccess(Feature.SEGMENTS) },
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier.width(300.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = Color(0xFFFFD700),
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Segmentos Automáticos",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Assine o plano PRO para disputar percursos, obter recordes pessoais, coroas de KOM e subir nas classificações!",
                            fontSize = 12.sp,
                            color = Color.LightGray,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { viewModel.checkFeatureAccess(Feature.SEGMENTS) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4FF13), contentColor = Color.Black)
                        ) {
                            Text("Atualizar para PRO", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Modal Leaderboard Detail
    selectedSegmentToViewLeaderboard?.let { segment ->
        AlertDialog(
            onDismissRequest = { selectedSegmentToViewLeaderboard = null },
            title = {
                Column {
                    Text(segment.name, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("Tabela de Classificação Geral", fontSize = 11.sp, color = Color.Gray)
                }
            },
            text = {
                Column {
                    Spacer(modifier = Modifier.height(8.dp))
                    segment.leaderboards.forEach { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (entry.rank == 1) Color(0xFFFFD700).copy(alpha = 0.05f) else Color.Transparent,
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (entry.rank == 1) {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = "KOM",
                                    tint = Color(0xFFFFD700),
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Text(
                                    text = "#${entry.rank}",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    modifier = Modifier.width(18.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.name, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                                Text("Velocidade média: ${entry.speed}", fontSize = 10.sp, color = Color.Gray)
                            }

                            Text(
                                text = entry.time,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD4FF13),
                                fontSize = 14.sp
                            )
                        }
                        HorizontalDivider(color = Color(0xFF333333).copy(alpha = 0.5f))
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { selectedSegmentToViewLeaderboard = null },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4FF13), contentColor = Color.Black)
                ) {
                    Text("Fechar")
                }
            },
            containerColor = Color(0xFF1A1A1A)
        )
    }
}
