package com.example.utdpmipadang.ui.admin

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.utdpmipadang.viewmodel.AdminUserViewModel
import kotlinx.coroutines.launch

@Composable
fun AdminResetPasswordScreen(
    navController: NavController,
    userId: Int,
    viewModel: AdminUserViewModel = viewModel()
) {

    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    // ================= DIALOG STATE =================
    var showDialog by remember { mutableStateOf(false) }
    var dialogMessage by remember { mutableStateOf("") }
    var isSuccess by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    // ================= PASSWORD VALIDATION =================
    fun isPasswordValid(pass: String): Boolean {
        val hasUppercase = pass.any { it.isUpperCase() }
        val hasDigitOrSpecial = pass.any { !it.isLetterOrDigit() }

        return pass.length >= 8 && hasUppercase && hasDigitOrSpecial
    }

    // ================= DIALOG =================
    if (showDialog) {

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = {
                Text(if (isSuccess) "Berhasil" else "Gagal")
            },
            text = {
                Text(dialogMessage)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDialog = false
                        if (isSuccess) {
                            navController.popBackStack()
                        }
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }

    Scaffold { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = "Reset Password User",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password Baru") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = { Text("Konfirmasi Password") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {

                    when {

                        password.isEmpty() -> {
                            isSuccess = false
                            dialogMessage = "Password tidak boleh kosong"
                            showDialog = true
                            return@Button
                        }

                        !isPasswordValid(password) -> {
                            isSuccess = false
                            dialogMessage =
                                "Password harus minimal 8 karakter, 1 huruf besar, dan 1 karakter khusus/angka"
                            showDialog = true
                            return@Button
                        }

                        password != confirmPassword -> {
                            isSuccess = false
                            dialogMessage = "Password tidak sama"
                            showDialog = true
                            return@Button
                        }

                        else -> {

                            loading = true

                            viewModel.resetPassword(
                                id = userId,
                                password = password
                            ) { success, message ->

                                loading = false

                                isSuccess = success
                                dialogMessage = message
                                showDialog = true
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !loading
            ) {

                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Simpan Password")
                }
            }
        }
    }
}