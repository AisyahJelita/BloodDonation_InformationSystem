package com.example.utdpmipadang.ui.admin

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.utdpmipadang.viewmodel.AdminUserViewModel
import kotlinx.coroutines.launch

@Composable
fun AdminEditUserScreen(
    navController: NavController,
    userId: Int,
    viewModel: AdminUserViewModel = viewModel()
) {

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var bloodType by remember { mutableStateOf("") }

    var roleId by remember { mutableStateOf(0) }
    var loading by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showResultDialog by remember { mutableStateOf(false) }
    var resultMessage by remember { mutableStateOf("") }
    var isSuccess by remember { mutableStateOf(false) }
    // ================= LOAD DATA =================
    LaunchedEffect(userId) {

        viewModel.getUserById(userId) { user ->

            if (user != null) {

                name = user.name ?: ""
                email = user.email ?: ""
                phone = user.phone ?: ""
                address = user.address ?: ""
                bloodType = user.blood_type ?: ""
                roleId = user.role_id ?: 0
            }
        }
    }

    if (showResultDialog) {

        AlertDialog(
            onDismissRequest = { showResultDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResultDialog = false

                        if (isSuccess) {
                            navController.popBackStack()
                        }
                    }
                ) {
                    Text("OK")
                }
            },
            title = {
                Text(
                    if (isSuccess) "Berhasil" else "Gagal"
                )
            },
            text = {
                Text(resultMessage)
            }
        )
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(
                text = "Edit User",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(Modifier.height(8.dp))

            // ================= ROW 1 =================
            Row(Modifier.fillMaxWidth()) {

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama") },
                    modifier = Modifier.weight(1f)
                )

                Spacer(Modifier.width(8.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier.weight(1f)
                )
            }

            // ================= ROW 2 =================
            Row(Modifier.fillMaxWidth()) {

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("No HP") },
                    modifier = Modifier.weight(1f)
                )
            }

            // ================= BLOOD TYPE (ONLY DONOR) =================
            if (roleId == 4) {

                OutlinedTextField(
                    value = bloodType,
                    onValueChange = { bloodType = it },
                    label = { Text("Golongan Darah") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // ================= ADDRESS =================
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Alamat") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            // ================= BUTTON =================
            Button(
                onClick = {

                    loading = true

                    viewModel.updateUser(
                        id = userId,
                        name = name,
                        email = email,
                        phone = phone,
                        address = address,
                        bloodType = bloodType
                    ) { success, message ->

                        loading = false

                        isSuccess = success
                        resultMessage = message
                        showResultDialog = true
                    }
                },
                enabled = !loading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (loading) "Menyimpan..." else "Simpan Perubahan")
            }
        }
    }
}