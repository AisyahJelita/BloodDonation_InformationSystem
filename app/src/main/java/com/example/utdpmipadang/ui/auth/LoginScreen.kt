package com.example.utdpmipadang.ui.auth

import android.util.Log
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.utdpmipadang.viewmodel.AuthViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onLoginSuccess: (UserRole) -> Unit,
    onNavigateToRegister: () -> Unit
) {

    val authViewModel: AuthViewModel = viewModel()
    val context = LocalContext.current

    val loginSuccess by authViewModel.loginSuccess
    val roleId by authViewModel.roleId
    val errorMessage by authViewModel.errorMessage
    val isLoading by authViewModel.isLoading

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var shake by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    var startAnimation by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        startAnimation = true
    }

    // ✅ NAVIGASI
    LaunchedEffect(loginSuccess) {
        if (loginSuccess) {

            val role = when (roleId) {
                1 -> UserRole.SUPER_ADMIN
                2 -> UserRole.PMI
                3 -> UserRole.RUMAH_SAKIT
                4 -> UserRole.PENDONOR
                else -> UserRole.PENDONOR
            }

            onLoginSuccess(role)

            authViewModel.resetLoginState()
        }
    }

    LaunchedEffect(loginSuccess) {
        Log.d("LOGIN_DEBUG", "LoginSuccess berubah: $loginSuccess")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F8F8))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(24.dp))

        // ===== HEADER =====
        AnimatedVisibility(
            visible = startAnimation,
            enter = fadeIn(animationSpec = tween(600)) +
                    slideInVertically(initialOffsetY = { -40 })
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {

                Icon(
                    imageVector = Icons.Default.WaterDrop,
                    contentDescription = "Logo",
                    tint = Color(0xFFC62828),
                    modifier = Modifier.size(64.dp)
                )

                Text(
                    "UTD PMI PADANG",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFC62828)
                )

                Text(
                    "Aplikasi Donor Darah",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        val offsetX by animateFloatAsState(
            targetValue = if (shake) 8f else 0f,
            animationSpec = tween(100)
        )

        AnimatedVisibility(
            visible = startAnimation,
            enter = fadeIn(animationSpec = tween(700)) +
                    scaleIn(
                        initialScale = 0.95f,
                        animationSpec = tween(700)
                    )
        ) {

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(x = offsetX.dp)
                    .padding(horizontal = 8.dp),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        "Masuk ke Akun",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        leadingIcon = {
                            Icon(Icons.Default.Email, null)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        leadingIcon = {
                            Icon(Icons.Default.Lock, null)
                        },
                        trailingIcon = {
                            IconButton(onClick = {
                                passwordVisible = !passwordVisible
                            }) {
                                Icon(
                                    imageVector = if (passwordVisible)
                                        Icons.Default.Visibility
                                    else
                                        Icons.Default.VisibilityOff,
                                    contentDescription = null
                                )
                            }
                        },
                        visualTransformation =
                            if (passwordVisible) VisualTransformation.None
                            else PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {

                            if (email.isBlank() || password.isBlank()) {

                                shake = true
                                scope.launch {
                                    delay(300)
                                    shake = false
                                }

                            } else {
                                authViewModel.login(context, email, password)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFC62828)
                        ),
                        shape = RoundedCornerShape(24.dp),
                        enabled = !isLoading
                    ) {

                        if (isLoading) {

                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp
                            )

                        } else {

                            Text(
                                "MASUK",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (errorMessage.isNotEmpty()) {

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = errorMessage,
                            color = Color.Red,
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {

                        Text(
                            "Belum punya akun?",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )

                        Spacer(modifier = Modifier.width(4.dp))

                        TextButton(onClick = onNavigateToRegister) {

                            Text(
                                "Daftar",
                                color = Color(0xFFC62828),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            "© 2026 UTD PMI Padang by Aisyah Jelita",
            fontSize = 12.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(12.dp))
    }
}