package com.example.utdpmipadang.ui.pmi

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext
import com.example.utdpmipadang.utils.SessionManager
import com.example.utdpmipadang.viewmodel.PMIProfileViewModel
import com.example.utdpmipadang.data.remote.UpdateProfileRequest

@Composable
fun PMIProfileDetailScreen(navController: NavController) {

    val context = LocalContext.current
    val session = SessionManager(context)
    val viewModel: PMIProfileViewModel = viewModel()

    val profile by viewModel.profile.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val message by viewModel.message.collectAsState()

    var isEditMode by remember { mutableStateOf(false) }

    var username by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    // 🔥 LOAD DATA
    LaunchedEffect(Unit) {
        session.getUserCode()?.let {
            viewModel.loadProfile(it)
        }
    }

    // 🔥 SET DATA KE FORM
    LaunchedEffect(profile) {
        profile?.let {
            username = it.name ?: ""
            phone = it.phone ?: ""

        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {

        // 🔴 HEADER
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFC62828), Color(0xFFE53935))
                    )
                )
                .padding(16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                IconButton(onClick = {
                    navController.popBackStack()
                }) {
                    Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                }

                IconButton(onClick = {
                    isEditMode = !isEditMode
                }) {
                    Icon(Icons.Default.Edit, null, tint = Color.White)
                }
            }
        }

        Column(
            modifier = Modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // 🔥 FIELD YANG BISA DI EDIT
            ProfileField("Username", username, isEditMode) {
                username = it
            }

            ProfileField("No HP", phone, isEditMode) {
                phone = it
            }

            ProfileField("Alamat", address, isEditMode) {
                address = it
            }

            // 🔒 FIELD LOCK
            ProfileField("Email", profile?.email ?: "-", false) {}

            ProfileField("Password", "********", false, true) {}

            Spacer(modifier = Modifier.height(16.dp))

            // 🔥 SAVE BUTTON
            if (isEditMode) {
                Button(
                    onClick = {

                        val request = UpdateProfileRequest(
                            user_code = session.getUserCode() ?: "",
                            name = username,
                            phone = phone,
                            address = address
                        )

                        viewModel.updateProfile(request) { success ->
                            if (success) isEditMode = false

                            session.getUserCode()?.let {
                                viewModel.loadProfile(it)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFC62828)
                    )
                ) {

                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text("Simpan Perubahan", color = Color.White)
                    }
                }
            }

            // 🔥 MESSAGE
            if (message.isNotEmpty()) {
                Text(
                    text = message,
                    color = Color(0xFF2E7D32)
                )
            }
        }
    }
}

@Composable
fun ProfileField(
    label: String,
    value: String,
    isEditMode: Boolean,
    isPassword: Boolean = false,
    onValueChange: (String) -> Unit
) {

    Column {

        Text(label)

        Spacer(modifier = Modifier.height(4.dp))

        if (isEditMode) {

            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                visualTransformation =
                    if (isPassword)
                        PasswordVisualTransformation()
                    else
                        VisualTransformation.None,
                shape = RoundedCornerShape(12.dp)
            )

        } else {

            Card(
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = value,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}