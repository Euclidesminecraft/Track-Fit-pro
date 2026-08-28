package com.example.presentation

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.Feature
import com.example.domain.PlanType
import kotlinx.coroutines.delay
import kotlin.random.Random
import android.content.Intent
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebResourceRequest
import android.widget.Toast
import androidx.compose.ui.viewinterop.AndroidView

// Represents a single confetti piece
data class ConfettiPiece(
    val x: Float,
    var y: Float,
    val size: Float,
    val color: Color,
    val speed: Float,
    val rotation: Float,
    val rotationSpeed: Float
)

@Composable
fun ConfettiEffect(modifier: Modifier = Modifier, onFinished: () -> Unit) {
    val particles = remember {
        List(80) {
            ConfettiPiece(
                x = Random.nextFloat(),
                y = -50f,
                size = Random.nextFloat() * 15f + 8f,
                color = listOf(
                    Color(0xFFFC5200), // Strava orange
                    Color(0xFFFFD700), // Gold
                    Color(0xFF0066CC), // Blue
                    Color(0xFF4CAF50), // Green
                    Color(0xFFE04A00),
                    Color(0xFF9C27B0)  // Purple
                ).random(),
                speed = Random.nextFloat() * 8f + 4f,
                rotation = Random.nextFloat() * 360f,
                rotationSpeed = Random.nextFloat() * 4f - 2f
            )
        }
    }

    var tick by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        val duration = 3000L
        val interval = 16L
        val steps = duration / interval
        for (i in 0 until steps) {
            delay(interval)
            particles.forEach { p ->
                p.y += p.speed
            }
            tick++
        }
        onFinished()
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        particles.forEach { p ->
            val screenX = p.x * w
            if (p.y < h) {
                rotate(p.rotation + tick * p.rotationSpeed, pivot = Offset(screenX, p.y)) {
                    drawRect(
                        color = p.color,
                        topLeft = Offset(screenX - p.size / 2, p.y - p.size / 2),
                        size = androidx.compose.ui.geometry.Size(p.size, p.size)
                    )
                }
            }
        }
    }
}

@Composable
fun UpgradePaywallDialog(
    feature: Feature,
    currentPlan: PlanType,
    hotmartProUrl: String = "https://pay.hotmart.com/B106612341L",
    hotmartEliteUrl: String = "https://pay.hotmart.com/B106612341L",
    onVerifyHotmart: (txCode: String, email: String, plan: PlanType, onSuccess: () -> Unit, onError: (String) -> Unit) -> Unit = { _, _, _, s, _ -> s() },
    onDismiss: () -> Unit,
    onUpgradeSuccess: (PlanType) -> Unit
) {
    val scrollState = rememberScrollState()
    var selectedPlanToBuy by remember { mutableStateOf(PlanType.PRO) }
    var billingCycleMonthly by remember { mutableStateOf(false) } // false = annual (33% discount)
    var showHotmartCheckout by remember { mutableStateOf(false) }

    if (showHotmartCheckout) {
        val checkoutUrl = if (selectedPlanToBuy == PlanType.PRO) hotmartProUrl else hotmartEliteUrl
        HotmartCheckoutDialog(
            plan = selectedPlanToBuy,
            checkoutUrl = checkoutUrl,
            onDismiss = { showHotmartCheckout = false },
            onVerify = { txId, email, onSuccess, onError ->
                onVerifyHotmart(txId, email, selectedPlanToBuy, onSuccess, onError)
            },
            onSuccess = {
                showHotmartCheckout = false
                onUpgradeSuccess(selectedPlanToBuy)
            }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.85f)
                .clip(RoundedCornerShape(24.dp))
                .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
            color = Color(0xFF1E1E1E) // Dark slate background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFF2D2D2D), CircleShape)
                            .clip(CircleShape)
                            .clickable { onDismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fechar",
                            tint = Color.White
                        )
                    }

                    Badge(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White,
                        modifier = Modifier.padding(end = 4.dp)
                    ) {
                        Text(
                            text = "POUPA 33% NO ANUAL",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Feature Anim Header
                Icon(
                    imageVector = when (feature) {
                        Feature.AI_COACH -> Icons.Default.Psychology
                        Feature.ADVANCED_ANALYTICS -> Icons.Default.Analytics
                        Feature.HEART_RATE_BLUETOOTH -> Icons.Default.BluetoothConnected
                        Feature.SEGMENTS -> Icons.Default.Explore
                        Feature.LEADERBOARDS -> Icons.Default.Leaderboard
                        Feature.CUSTOM_WORKOUTS -> Icons.Default.FitnessCenter
                        else -> Icons.Default.Lock
                    },
                    contentDescription = "Feature Lock",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(64.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Desbloqueia ${feature.displayName}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.SpacerHeight())

                Text(
                    text = feature.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFB3B3B3),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // FREE vs PRO vs ELITE Table Checklist
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF2D2D2D), RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Comparação de Benefícios",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Divider(color = Color(0xFF404040))

                    val benefits = listOf(
                        Triple("Gravação GPS", true, true),
                        Triple("Histórico ilimitado", false, true),
                        Triple("Feed Social Completo", false, true),
                        Triple("Segmentos e Rankings", false, true),
                        Triple("Análises avançadas de Cardio", false, true),
                        Triple("Treinador IA Customizado", false, false),
                        Triple("Análise de Biomecânica", false, false)
                    )

                    benefits.forEach { (name, freeOk, proOk) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFE0E0E0),
                                modifier = Modifier.weight(1.5f)
                            )
                            // Free status
                            Box(modifier = Modifier.weight(0.5f), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (freeOk) Icons.Default.Check else Icons.Default.Close,
                                    contentDescription = null,
                                    tint = if (freeOk) Color(0xFF4CAF50) else Color(0xFFF44336),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            // Pro status
                            Box(modifier = Modifier.weight(0.5f), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (proOk) Icons.Default.Check else Icons.Default.Close,
                                    contentDescription = null,
                                    tint = if (proOk) Color(0xFF4CAF50) else Color(0xFFF44336),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            // Elite status (always yes)
                            Box(modifier = Modifier.weight(0.5f), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color(0xFFFFD700),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Divider(color = Color(0xFF404040).copy(alpha = 0.5f))
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Billing toggles
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF2D2D2D))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (billingCycleMonthly) MaterialTheme.colorScheme.primary else Color.Transparent)
                            .clickable { billingCycleMonthly = true }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Mensal",
                            fontWeight = FontWeight.Bold,
                            color = if (billingCycleMonthly) Color.White else Color(0xFFB3B3B3)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (!billingCycleMonthly) MaterialTheme.colorScheme.primary else Color.Transparent)
                            .clickable { billingCycleMonthly = false }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Anual",
                                fontWeight = FontWeight.Bold,
                                color = if (!billingCycleMonthly) Color.White else Color(0xFFB3B3B3)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFFFD700), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text("-33%", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Plan selection cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // PRO plan card
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                width = if (selectedPlanToBuy == PlanType.PRO) 2.dp else 1.dp,
                                color = if (selectedPlanToBuy == PlanType.PRO) MaterialTheme.colorScheme.primary else Color(0xFF404040),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { selectedPlanToBuy = PlanType.PRO },
                        colors = CardDefaults.cardColors(
                            containerColor = if (selectedPlanToBuy == PlanType.PRO) Color(0xFF322621) else Color(0xFF2D2D2D)
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("PRO", fontWeight = FontWeight.Bold, color = Color(0xFFFC5200))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (billingCycleMonthly) "€4.99/m" else "€3.33/m",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 18.sp
                            )
                            Text(
                                text = if (billingCycleMonthly) "Cobrado mensal" else "Faturado €39.99/ano",
                                fontSize = 10.sp,
                                color = Color(0xFFB3B3B3),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // ELITE plan card
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                width = if (selectedPlanToBuy == PlanType.ELITE) 2.dp else 1.dp,
                                color = if (selectedPlanToBuy == PlanType.ELITE) Color(0xFFFFD700) else Color(0xFF404040),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { selectedPlanToBuy = PlanType.ELITE },
                        colors = CardDefaults.cardColors(
                            containerColor = if (selectedPlanToBuy == PlanType.ELITE) Color(0xFF333020) else Color(0xFF2D2D2D)
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("ELITE", fontWeight = FontWeight.Bold, color = Color(0xFFFFD700))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "€6.66/m",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 18.sp
                            )
                            Text(
                                text = "Faturado €79.99/ano",
                                fontSize = 10.sp,
                                color = Color(0xFFB3B3B3),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Big Purchase buttons (Hotmart + standard Play Store simulator)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Hotmart Payment Option
                    Button(
                        onClick = {
                            showHotmartCheckout = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("hotmart_checkout_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFE27226), // Premium Orange
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(20.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Assinar Agora 💳",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }

                    // Direct Simulation/Play Store option
                    OutlinedButton(
                        onClick = {
                            onUpgradeSuccess(selectedPlanToBuy)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("play_store_trial_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF404040)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.LightGray
                        )
                    ) {
                        Icon(Icons.Default.Shop, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.LightGray)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (selectedPlanToBuy == PlanType.PRO) "Simulador Play Store (Grátis)" else "Ativação Direta (Simulado)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Cancele quando quiser nas configurações da Play Store. Sem compromisso.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF888888),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// Extension to avoid adding custom sizing to layout modifier
@Composable
fun Modifier.SpacerHeight() = this.height(8.dp)

@Composable
fun HotmartCheckoutDialog(
    plan: PlanType,
    checkoutUrl: String,
    onDismiss: () -> Unit,
    onVerify: (transactionId: String, email: String, onSuccess: () -> Unit, onError: (String) -> Unit) -> Unit,
    onSuccess: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabTitles = listOf("Pagar no Site (Web)", "Validar Código (ID)")

    var transactionId by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    val context = androidx.compose.ui.platform.LocalContext.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.9f)
                .clip(RoundedCornerShape(24.dp))
                .border(2.dp, Color(0xFFFC5200).copy(alpha = 0.6f), RoundedCornerShape(24.dp)),
            color = Color(0xFF121212)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Top Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Seguro",
                            tint = Color(0xFFFC5200),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Pagamento Seguro",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFF2D2D2D), CircleShape)
                            .clip(CircleShape)
                            .clickable { onDismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fechar",
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Plan info pill
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1E1E1E), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Produto: TrackFit ${plan.name}",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Preço: ${plan.price}",
                                color = Color.LightGray,
                                fontSize = 12.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .background(Color(plan.badgeColorHex), RoundedCornerShape(6.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = plan.name,
                                color = if (plan == PlanType.ELITE) Color.Black else Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // M3 Tab Layout
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.Transparent,
                    contentColor = Color(0xFFFC5200),
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = Color(0xFFFC5200)
                        )
                    }
                ) {
                    tabTitles.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = {
                                Text(
                                    text = title,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedTab == index) Color(0xFFFC5200) else Color.Gray,
                                    fontSize = 13.sp
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Content panels based on selected tab
                Box(modifier = Modifier.weight(1f)) {
                    if (selectedTab == 0) {
                        // Web Checkout Tab
                        Column(modifier = Modifier.fillMaxSize()) {
                            Text(
                                text = "Conclua seu pagamento de forma segura:",
                                color = Color.LightGray,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        try {
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(checkoutUrl))
                                            context.startActivity(intent)
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Erro ao abrir navegador", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFC5200)),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Abrir Site 🌐", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = {
                                        selectedTab = 1
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D2D2D)),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Já Paguei (Validar)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Embedded WebView Card
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .border(1.dp, Color(0xFF333333), RoundedCornerShape(12.dp)),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
                            ) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    AndroidView(
                                        factory = { ctx ->
                                            WebView(ctx).apply {
                                                settings.apply {
                                                    javaScriptEnabled = true
                                                    domStorageEnabled = true
                                                    useWideViewPort = true
                                                    loadWithOverviewMode = true
                                                }
                                                webViewClient = object : WebViewClient() {
                                                    override fun shouldOverrideUrlLoading(
                                                        view: WebView?,
                                                        request: WebResourceRequest?
                                                    ): Boolean {
                                                        val urlStr = request?.url?.toString() ?: ""
                                                        if (urlStr.contains("checkout-success") || urlStr.contains("purchase-success") || urlStr.contains("status=approved") || urlStr.contains("obrigado") || urlStr.contains("thanks")) {
                                                            onSuccess()
                                                            return true
                                                        }
                                                        return false
                                                    }
                                                }
                                                loadUrl(checkoutUrl)
                                            }
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    } else {
                        // Validation Tab
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Insira os dados da sua compra para ativar seu plano:",
                                color = Color.LightGray,
                                fontSize = 13.sp,
                                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                            )

                            OutlinedTextField(
                                value = transactionId,
                                onValueChange = {
                                    transactionId = it
                                    errorMessage = null
                                },
                                label = { Text("Código de Transação (ID da Compra)") },
                                placeholder = { Text("ex: HP1234567890") },
                                leadingIcon = { Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = Color(0xFFFC5200)) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFFFC5200),
                                    unfocusedBorderColor = Color(0xFF404040),
                                    focusedLabelColor = Color(0xFFFC5200)
                                ),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = email,
                                onValueChange = {
                                    email = it
                                    errorMessage = null
                                },
                                label = { Text("E-mail da Compra (Opcional)") },
                                placeholder = { Text("seu-email@gmail.com") },
                                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = Color(0xFFFC5200)) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFFFC5200),
                                    unfocusedBorderColor = Color(0xFF404040),
                                    focusedLabelColor = Color(0xFFFC5200)
                                ),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Hint / Demo Helper
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF231D19), RoundedCornerShape(8.dp))
                                    .border(1.dp, Color(0xFF5C3317), RoundedCornerShape(8.dp))
                                    .padding(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.Top) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = "Ajuda",
                                        tint = Color(0xFFE27226),
                                        modifier = Modifier.size(16.dp).padding(top = 2.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "Modo de Demonstração / Sandbox",
                                            color = Color(0xFFE27226),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                        Text(
                                            text = "Para testar, insira qualquer código iniciando com 'HP' (ex: HP2026TESTE) e clique em Validar.",
                                            color = Color.LightGray,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            if (errorMessage != null) {
                                Text(
                                    text = errorMessage!!,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )
                            }

                            Button(
                                onClick = {
                                    isLoading = true
                                    errorMessage = null
                                    onVerify(transactionId, email, {
                                        isLoading = false
                                        successMessage = "Sucesso! Plano ativado."
                                        onSuccess()
                                    }, { err ->
                                        isLoading = false
                                        errorMessage = err
                                    })
                                },
                                enabled = !isLoading && transactionId.isNotBlank(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFC5200)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                                } else {
                                    Text("Validar e Ativar Plano 🚀", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
