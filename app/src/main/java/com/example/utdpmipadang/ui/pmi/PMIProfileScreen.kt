package com.example.utdpmipadang.ui.pmi

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.utdpmipadang.utils.SessionManager
import com.example.utdpmipadang.viewmodel.PMIProfileViewModel
import androidx.compose.ui.platform.LocalContext

@Composable
fun PMIProfileScreen() {

    val context = LocalContext.current
    val session = SessionManager(context)

    val viewModel: PMIProfileViewModel = viewModel()
    val profile by viewModel.profile.collectAsState()

    var imageUri by remember { mutableStateOf<Uri?>(null) }

    // 🔥 IMAGE PICKER
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->

        imageUri = uri

        uri?.let {

            val userCode = session.getUserCode()

            if (userCode != null) {
                viewModel.uploadPhoto(
                    context = context,
                    uri = it,
                    userCode = userCode
                )
            }
        }
    }

    // 🔥 LOAD PROFILE
    LaunchedEffect(Unit) {
        session.getUserCode()?.let {
            viewModel.loadProfile(it)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Profil PMI",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 🔥 FOTO PROFILE
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {

            AsyncImage(
                model = imageUri ?: profile?.photo_url,
                contentDescription = null,
                modifier = Modifier
                    .size(100.dp)
                    .background(Color.LightGray, CircleShape)
            )

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = {
                    launcher.launch("image/*")
                }
            ) {
                Text("Ganti Foto")
            }
        }
    }
}