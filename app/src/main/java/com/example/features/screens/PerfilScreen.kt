package com.example.features.screens

import androidx.compose.animation.*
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.Feature
import com.example.domain.PlanType
import com.example.features.viewmodel.FitnessViewModel

// Local model for badges
data class BadgeItem(
    val name: String,
    val description: String,
    val icon: ImageVector,
    val color: Color,
    val completed: Boolean
)

@Composable
fun PerfilScreen(
    viewModel: FitnessViewModel,
    modifier: Modifier = Modifier
) {
    val profile = viewModel.profileState.value
    val currentPlan = viewModel.currentPlan.collectAsState().value
    var userQuestionInput by remember { mutableStateOf("Gere um plano de treinos de 10K focado em ganho de velocidade.") }

    val badges = remember(profile?.level) {
        listOf(
            BadgeItem("Primeiros 5K", "Completou corrida de 5km", Icons.Default.DirectionsRun, Color(0xFF4CAF50), true),
            BadgeItem("Everesting", "Atingiu 8848m de elevação", Icons.Default.Terrain, Color(0xFFFFD700), (profile?.totalElevationM ?: 0.0) >= 300.0),
            BadgeItem("Madrugador", "Treino realizado antes das 6h", Icons.Default.WbSunny, Color(0xFFFF9800), true),
            BadgeItem("Consistente", "Exercício por 7 dias seguidos", Icons.Default.CheckCircle, Color(0xFF0066CC), false)
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // 1. Profile Avatar Header
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = profile?.displayName ?: "Atleta TrackFit",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            // Premium Badge indicator
                            Box(
                                modifier = Modifier
                                    .background(Color(currentPlan.badgeColorHex), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = currentPlan.name,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (currentPlan == PlanType.ELITE) Color.Black else Color.White
                                )
                            }
                        }
                        Text(
                            text = profile?.bio ?: "Focado em superar limites todos os dias!",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }
            }
        }

        // 2. XP Gamification Level progress
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val level = profile?.level ?: 1
                    val xp = profile?.xp ?: 0
                    val nextLevelXp = (level * level) * 100
                    val progress = (xp.toFloat() / nextLevelXp.toFloat()).coerceIn(0f, 1f)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Nível $level",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = viewModel.getLevelTitle(level),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = progress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = Color(0xFF404040)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "$xp / $nextLevelXp XP para o próximo nível",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // 3. Badges achievement list
        item {
            Column {
                Text(
                    text = "Conquistas e Troféus",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(badges) { badge ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (badge.completed) Color(0xFF2D2D2D) else Color(0xFF2D2D2D).copy(alpha = 0.4f)
                            ),
                            modifier = Modifier
                                .width(120.dp)
                                .border(
                                    width = 1.dp,
                                    color = if (badge.completed) badge.color.copy(alpha = 0.5f) else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .background(
                                            if (badge.completed) badge.color.copy(alpha = 0.15f) else Color.Gray.copy(alpha = 0.1f),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (badge.completed) badge.icon else Icons.Default.Lock,
                                        contentDescription = badge.name,
                                        tint = if (badge.completed) badge.color else Color.Gray,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = badge.name,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (badge.completed) Color.White else Color.Gray,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = badge.description,
                                    fontSize = 9.sp,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. PLAN TESTING CONTROLLER (Extremely important for demonstrative testing)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2D2D2D)),
                modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🛠️ Simulador de Planos de Assinatura",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Altere o seu plano ativo abaixo para testar instantaneamente os bloqueios e os fluxos premium!",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.LightGray,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PlanType.values().forEach { plan ->
                            val isSelected = currentPlan == plan
                            Button(
                                onClick = { viewModel.selectPlan(plan) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("plan_selector_${plan.name.lowercase()}"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) Color(plan.badgeColorHex) else Color(0xFF1E1E1E),
                                    contentColor = if (isSelected && plan == PlanType.ELITE) Color.Black else Color.White
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                Text(plan.name, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        // 4b. HOTMART PRODUCER URL CONFIGURATION (Very useful for setting custom checkout links)
        item {
            var showConfigCard by remember { mutableStateOf(false) }
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                modifier = Modifier.border(1.dp, Color(0xFFFC5200).copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { showConfigCard = !showConfigCard },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🔗 ", fontSize = 18.sp)
                            Column {
                                Text(
                                    text = "Integração Checkout",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Configure os links de vendas para o seu produto",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            }
                        }
                        Icon(
                            imageVector = if (showConfigCard) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Expandir",
                            tint = Color(0xFFFC5200)
                        )
                    }

                    if (showConfigCard) {
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        val proUrlState = viewModel.hotmartProUrl.collectAsState()
                        val eliteUrlState = viewModel.hotmartEliteUrl.collectAsState()
                        
                        var proInput by remember { mutableStateOf(proUrlState.value) }
                        var eliteInput by remember { mutableStateOf(eliteUrlState.value) }

                        OutlinedTextField(
                            value = proInput,
                            onValueChange = { proInput = it },
                            label = { Text("URL de Checkout PRO", color = Color.Gray) },
                            placeholder = { Text("https://pay.seulink.com/...") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFFC5200),
                                unfocusedBorderColor = Color(0xFF404040),
                                focusedLabelColor = Color(0xFFFC5200),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = eliteInput,
                            onValueChange = { eliteInput = it },
                            label = { Text("URL de Checkout ELITE", color = Color.Gray) },
                            placeholder = { Text("https://pay.seulink.com/...") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFFC5200),
                                unfocusedBorderColor = Color(0xFF404040),
                                focusedLabelColor = Color(0xFFFC5200),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                viewModel.updateHotmartUrls(proInput, eliteInput)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFC5200)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Salvar Links de Checkout", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }

        // 4c. LOGOUT COMPONENT (Functional requirement)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                    .testTag("logout_card_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.logout() }
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "Sair",
                            tint = Color(0xFFFC5200),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "Sair da Conta",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Efetuar logout de ${profile?.email ?: "atleta@trackfit.pro"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Sair",
                        tint = Color.Gray
                    )
                }
            }
        }

        // 5. Standard Training Plans (PRO Feature)
        item {
            val isProLocked = !com.example.domain.FeatureGate.isAvailable(Feature.CUSTOM_WORKOUTS, currentPlan)
            Column {
                Text(
                    text = "Planos de Treino Dedicados",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Planos guiados profissionais para metas de distância específicas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (isProLocked) Modifier.blur(8.dp) else Modifier),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TrainingPlanCard(title = "Iniciação ao 5K", weeks = "4 semanas", days = "3 dias/semana")
                        TrainingPlanCard(title = "Ritmo Firme nos 10K", weeks = "8 semanas", days = "4 dias/semana")
                    }

                    if (isProLocked) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(Color.Black.copy(alpha = 0.4f))
                                .clickable { viewModel.checkFeatureAccess(Feature.CUSTOM_WORKOUTS) },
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
                                Text("Desbloquear Planos no PRO", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // 6. ELITE Tier AI Coach (Elite Feature)
        item {
            val isEliteLocked = !com.example.domain.FeatureGate.isAvailable(Feature.AI_COACH, currentPlan)
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Coach IA de Elite",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFD700) // Gold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFFFD700), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("ELITE", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
                Text(
                    text = "Conselhos adaptativos, planos sob demanda baseados no seu rendimento recente.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF2D2D2D))
                        .border(
                            width = 1.dp,
                            color = if (isEliteLocked) Color(0xFFFFD700).copy(alpha = 0.3f) else MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(16.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .then(if (isEliteLocked) Modifier.blur(8.dp) else Modifier)
                    ) {
                        OutlinedTextField(
                            value = userQuestionInput,
                            onValueChange = { userQuestionInput = it },
                            label = { Text("Peça uma sugestão ou plano adaptativo", color = Color.Gray) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = Color(0xFF404040),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            enabled = !isEliteLocked
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = { viewModel.askAiCoach(userQuestionInput) },
                            modifier = Modifier.fillMaxWidth().testTag("ask_ai_coach_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            enabled = !isEliteLocked && !viewModel.isAiCoachLoading
                        ) {
                            if (viewModel.isAiCoachLoading) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Psychology, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Consultar Treinador IA")
                                }
                            }
                        }

                        // Display Gemini Response
                        viewModel.aiCoachResponse?.let { response ->
                            Spacer(modifier = Modifier.height(16.dp))
                            Divider(color = Color(0xFF404040))
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF1E1E1E), RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "🤖 Sugestão do Treinador IA:",
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFFD700),
                                        fontSize = 13.sp,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                    Text(
                                        text = response,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                    }

                    if (isEliteLocked) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(Color.Black.copy(alpha = 0.5f))
                                .clickable { viewModel.checkFeatureAccess(Feature.AI_COACH) },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .background(Color(0xFFFFD700), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Liberar Coach IA no ELITE", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Black)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TrainingPlanCard(title: String, weeks: String, days: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                Text("Duração: $weeks | Frequência: $days", fontSize = 11.sp, color = Color.Gray)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
        }
    }
}
