package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.features.screens.*
import com.example.features.viewmodel.FitnessViewModel
import com.example.presentation.*
import com.example.ui.theme.TrackFitTheme

class MainActivity : ComponentActivity() {
    private val viewModel: FitnessViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TrackFitTheme {
                val isLoggedIn = viewModel.isLoggedIn.collectAsState().value
                var showConfettiState by remember { mutableStateOf(false) }
                val currentPlan = viewModel.currentPlan.collectAsState().value
                val upgradeFeature = viewModel.showUpgradeDialogForFeature
                val windowSizeClass = rememberWindowSizeClass()

                val navController = rememberNavController()

                Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                    if (!isLoggedIn) {
                        LoginScreen(
                            viewModel = viewModel,
                            onLoginSuccess = {
                                // Since state is reactive, isLoggedIn will become true, but we can do extra setup here if needed
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        // Core NavHost
                        NavHost(
                            navController = navController,
                            startDestination = "main_scaffold",
                            modifier = Modifier.fillMaxSize()
                        ) {
                        composable("main_scaffold") {
                            var selectedTab by remember { mutableStateOf(0) }
                            val navigationItems = listOf(
                                NavigationItem("Início", Icons.Default.Home, Icons.Default.Home, "home"),
                                NavigationItem("Gravar", Icons.Default.PlayArrow, Icons.Default.PlayArrow, "record"),
                                NavigationItem("Explorar", Icons.Default.Explore, Icons.Default.Explore, "explore"),
                                NavigationItem("Perfil", Icons.Default.Person, Icons.Default.Person, "profile")
                            )

                            val tabTitle = when (selectedTab) {
                                0 -> "TrackFit Pro"
                                1 -> "Gravar Exercício"
                                2 -> "Explorar Comunidade"
                                else -> "Perfil Atleta"
                            }

                            ResponsiveScaffold(
                                windowSizeClass = windowSizeClass,
                                title = tabTitle,
                                navigationItems = navigationItems,
                                selectedItemIndex = selectedTab,
                                onItemSelected = { selectedTab = it },
                                topBarActions = {
                                    // Subscription quick pill in TopAppBar
                                    Box(
                                        modifier = Modifier
                                            .padding(end = 12.dp)
                                            .background(Color(currentPlan.badgeColorHex), RoundedCornerShape(12.dp))
                                            .clickable {
                                                // Trigger subscription paywall
                                                viewModel.checkFeatureAccess(com.example.domain.Feature.CLOUD_SYNC)
                                            }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = currentPlan.name,
                                            color = if (currentPlan == com.example.domain.PlanType.ELITE) Color.Black else Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            ) { innerPadding ->
                                when (selectedTab) {
                                    0 -> DashboardScreen(
                                        viewModel = viewModel,
                                        onActivityClick = { id ->
                                            navController.navigate("activity_detail/$id")
                                        },
                                        modifier = Modifier.padding(innerPadding)
                                    )
                                    1 -> RecordScreen(
                                        viewModel = viewModel,
                                        modifier = Modifier.padding(innerPadding)
                                    )
                                    2 -> ExplorarScreen(
                                        viewModel = viewModel,
                                        modifier = Modifier.padding(innerPadding)
                                    )
                                    3 -> PerfilScreen(
                                        viewModel = viewModel,
                                        modifier = Modifier.padding(innerPadding)
                                    )
                                }
                            }
                        }

                        composable(
                            route = "activity_detail/{activityId}",
                            arguments = listOf(navArgument("activityId") { type = NavType.LongType })
                        ) { backStackEntry ->
                            val activityId = backStackEntry.arguments?.getLong("activityId") ?: 0L
                            ActivityDetailScreen(
                                activityId = activityId,
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                    }

                    // Global Paywall Dialog overlay
                    upgradeFeature?.let { feature ->
                        val hotmartProUrl = viewModel.hotmartProUrl.collectAsState().value
                        val hotmartEliteUrl = viewModel.hotmartEliteUrl.collectAsState().value
                        UpgradePaywallDialog(
                            feature = feature,
                            currentPlan = currentPlan,
                            hotmartProUrl = hotmartProUrl,
                            hotmartEliteUrl = hotmartEliteUrl,
                            onVerifyHotmart = { txCode, email, plan, onSuccess, onError ->
                                viewModel.validateHotmartTransaction(
                                    transactionCode = txCode,
                                    email = email,
                                    plan = plan,
                                    onSuccess = onSuccess,
                                    onError = onError
                                )
                            },
                            onDismiss = { viewModel.dismissUpgradeDialog() },
                            onUpgradeSuccess = { purchasedPlan ->
                                viewModel.dismissUpgradeDialog()
                                viewModel.selectPlan(purchasedPlan)
                                showConfettiState = true
                                Toast.makeText(
                                    this@MainActivity,
                                    "Bem-vindo ao ${purchasedPlan.name}! Todas as funcionalidades desbloqueadas!",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        )
                    }

                    // Celebrating Success Confetti explosion overlay
                    if (showConfettiState) {
                        ConfettiEffect(
                            modifier = Modifier.fillMaxSize(),
                            onFinished = { showConfettiState = false }
                        )

                        // Visual Toast banner celebrating the subscription
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp)
                                .background(Color.Black.copy(alpha = 0.85f), RoundedCornerShape(16.dp))
                                .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = "Sucesso",
                                    tint = Color(0xFFFFD700),
                                    modifier = Modifier.size(54.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "PARABÉNS!",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Sua Assinatura foi ativada com sucesso!",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = { showConfettiState = false },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Text("Começar Treino")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
