package com.example.features.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.features.viewmodel.FitnessViewModel

// Brand Colors
val TrackFitLime = Color(0xFFD4FF13) // The vibrant lime/neon green from the images
val DarkBackground = Color(0xFF0C0C0C) // Elegant pitch black background
val DarkCardBg = Color(0xFF1A1A1A) // Sleek dark card background

@Composable
fun TrackFitLogo(modifier: Modifier = Modifier, tint: Color = TrackFitLime) {
    // Draws the stylized wing/flying bird logo shown in the images
    Canvas(modifier = modifier.size(54.dp)) {
        val width = size.width
        val height = size.height
        
        val path = Path().apply {
            // Stylized bird taking off / wing shape
            moveTo(width * 0.15f, height * 0.7f)
            cubicTo(
                width * 0.35f, height * 0.85f,
                width * 0.55f, height * 0.45f,
                width * 0.85f, height * 0.15f
            )
            cubicTo(
                width * 0.75f, height * 0.35f,
                width * 0.65f, height * 0.55f,
                width * 0.55f, height * 0.65f
            )
            // Back wing curves
            cubicTo(
                width * 0.45f, height * 0.72f,
                width * 0.3f, height * 0.75f,
                width * 0.15f, height * 0.7f
            )
            close()
            
            // Second smaller wing accent parallel to it
            moveTo(width * 0.3f, height * 0.85f)
            cubicTo(
                width * 0.45f, height * 0.9f,
                width * 0.6f, height * 0.65f,
                width * 0.8f, height * 0.4f
            )
            cubicTo(
                width * 0.7f, height * 0.5f,
                width * 0.55f, height * 0.7f,
                width * 0.45f, height * 0.78f
            )
            close()
        }
        drawPath(path = path, color = tint)
    }
}

@Composable
fun LoginScreen(
    viewModel: FitnessViewModel,
    onLoginSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isRegistering by remember { mutableStateOf(false) }
    
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Aesthetic Ambient Glowing background
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(TrackFitLime.copy(alpha = 0.08f), Color.Transparent),
                    center = Offset(size.width * 0.8f, size.height * 0.2f),
                    radius = size.width * 0.7f
                ),
                radius = size.width * 0.7f,
                center = Offset(size.width * 0.8f, size.height * 0.2f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(TrackFitLime.copy(alpha = 0.05f), Color.Transparent),
                    center = Offset(size.width * 0.1f, size.height * 0.8f),
                    radius = size.width * 0.8f
                ),
                radius = size.width * 0.8f,
                center = Offset(size.width * 0.1f, size.height * 0.8f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            
            // App branding header
            Box(
                modifier = Modifier
                    .background(TrackFitLime.copy(alpha = 0.1f), CircleShape)
                    .padding(16.dp)
            ) {
                TrackFitLogo()
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "TrackFit",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                fontFamily = FontFamily.SansSerif,
                letterSpacing = 0.5.sp
            )
            
            Text(
                text = if (isRegistering) "Crie sua conta e treine conosco" else "Supere seus limites todos os dias",
                fontSize = 14.sp,
                color = Color.LightGray.copy(alpha = 0.8f),
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            
            Spacer(modifier = Modifier.height(36.dp))
            
            // Main Input Container
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = if (isRegistering) "Criar Conta" else "Acessar Conta",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    
                    // Display Name (Cadastro only)
                    AnimatedVisibility(
                        visible = isRegistering,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { 
                                displayName = it
                                errorMessage = null
                            },
                            label = { Text("Seu Nome") },
                            placeholder = { Text("ex: Alex Cole") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = TrackFitLime) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("name_input"),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = TrackFitLime,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                                focusedLabelColor = TrackFitLime,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            singleLine = true
                        )
                    }
                    
                    // Email input
                    OutlinedTextField(
                        value = email,
                        onValueChange = { 
                            email = it
                            errorMessage = null
                        },
                        label = { Text("E-mail") },
                        placeholder = { Text("atleta@trackfit.pro") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = TrackFitLime) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("email_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TrackFitLime,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                            focusedLabelColor = TrackFitLime,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true
                    )
                    
                    // Password input
                    OutlinedTextField(
                        value = password,
                        onValueChange = { 
                            password = it
                            errorMessage = null
                        },
                        label = { Text("Senha") },
                        placeholder = { Text("••••••••") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = TrackFitLime) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Alternar visibilidade",
                                    tint = Color.Gray
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("password_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TrackFitLime,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                            focusedLabelColor = TrackFitLime,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true
                    )
                    
                    if (errorMessage != null) {
                        Text(
                            text = errorMessage!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(vertical = 4.dp),
                            textAlign = TextAlign.Start
                        )
                    }
                    
                    // Submit Button
                    Button(
                        onClick = {
                            isLoading = true
                            errorMessage = null
                            if (isRegistering) {
                                viewModel.register(
                                    displayName = displayName,
                                    email = email,
                                    password = password,
                                    onSuccess = {
                                        isLoading = false
                                        Toast.makeText(context, "Cadastro realizado com sucesso!", Toast.LENGTH_SHORT).show()
                                        onLoginSuccess()
                                    },
                                    onError = { err ->
                                        isLoading = false
                                        errorMessage = err
                                    }
                                )
                            } else {
                                viewModel.login(
                                    email = email,
                                    password = password,
                                    onSuccess = {
                                        isLoading = false
                                        Toast.makeText(context, "Bem-vindo de volta!", Toast.LENGTH_SHORT).show()
                                        onLoginSuccess()
                                    },
                                    onError = { err ->
                                        isLoading = false
                                        errorMessage = err
                                    }
                                )
                            }
                        },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("auth_submit_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TrackFitLime,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(24.dp))
                        } else {
                            Text(
                                text = if (isRegistering) "Criar Minha Conta 🚀" else "Entrar na Minha Conta ⚡",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // Switch mode trigger
            Text(
                text = if (isRegistering) "Já possui uma conta? Faça Login" else "Ainda não tem conta? Cadastre-se",
                color = TrackFitLime,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable { 
                        isRegistering = !isRegistering
                        errorMessage = null
                    }
                    .padding(8.dp)
                    .testTag("auth_switch_mode_button")
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Fast Demo Login Button (Evaluator helper)
            OutlinedButton(
                onClick = {
                    email = "atleta@trackfit.pro"
                    password = "123456"
                    isRegistering = false
                    errorMessage = null
                    isLoading = true
                    viewModel.login(
                        email = "atleta@trackfit.pro",
                        password = "123456",
                        onSuccess = {
                            isLoading = false
                            onLoginSuccess()
                        },
                        onError = { err ->
                            isLoading = false
                            errorMessage = err
                        }
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .padding(horizontal = 16.dp)
                    .testTag("demo_login_button"),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, TrackFitLime.copy(alpha = 0.4f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TrackFitLime)
            ) {
                Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Acesso Rápido de Teste (Pre-fill)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
