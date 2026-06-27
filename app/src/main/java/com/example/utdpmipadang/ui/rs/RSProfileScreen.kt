package com.example.utdpmipadang.ui.rs

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.utdpmipadang.utils.SessionManager
import com.example.utdpmipadang.viewmodel.RSProfileViewModel

@Composable
fun RSProfileScreen() {

    val context = LocalContext.current

    val session =
        remember {
            SessionManager(context)
        }

    val profileVM: RSProfileViewModel =
        viewModel()

    var imageUri by remember {
        mutableStateOf<Uri?>(null)
    }

    var showPhotoDialog by remember {
        mutableStateOf(false)
    }

    var showDeleteDialog by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {

        session.getUserCode()?.let {

            profileVM.loadProfile(it)
        }
    }

    val launcher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.GetContent()
        ) { uri ->

            imageUri = uri

            uri?.let {

                session.getUserCode()?.let { userCode ->

                    profileVM.uploadPhoto(
                        context = context,
                        uri = it,
                        userCode = userCode
                    )
                }
            }
        }

    Column(

        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)

    ) {

        Text(
            text = "Profil Rumah Sakit",
            style =
                MaterialTheme.typography
                    .titleLarge
        )

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        Box(
            modifier =
                Modifier.fillMaxWidth(),
            contentAlignment =
                Alignment.Center
        ) {

            AsyncImage(

                model =
                    imageUri
                        ?: profileVM.profile?.photo_url,

                contentDescription = null,

                modifier = Modifier
                    .size(120.dp)
                    .background(
                        Color.LightGray,
                        CircleShape
                    )
                    .clickable {

                        showPhotoDialog = true
                    }
            )


        }
    }

    if (showPhotoDialog) {

        AlertDialog(

            onDismissRequest = {
                showPhotoDialog = false
            },



            title = {
                Text("Foto Profil")
            },

            text = {

                Column {

                    TextButton(
                        onClick = {

                            // nanti lihat foto

                            showPhotoDialog = false
                        }
                    ) {
                        Text("Lihat Foto")
                    }

                    TextButton(
                        onClick = {

                            launcher.launch(
                                "image/*"
                            )

                            showPhotoDialog = false
                        }
                    ) {
                        Text("Ganti Foto")
                    }

                    TextButton(
                        onClick = {

                            showDeleteDialog = true

                            showPhotoDialog = false
                        }
                    ) {
                        Text("Hapus Foto")
                    }
                }
            },

            confirmButton = {}
        )
    }
    if (showDeleteDialog) {

        AlertDialog(

            onDismissRequest = {

                showDeleteDialog = false
            },

            title = {

                Text("Hapus Foto")
            },

            text = {

                Text(
                    "Yakin ingin menghapus foto profil?"
                )
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        session.getUserCode()?.let {

                            profileVM.deletePhoto(it) { }
                        }

                        showDeleteDialog = false
                    }
                ) {

                    Text("Ya")
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {

                        showDeleteDialog = false
                    }
                ) {

                    Text("Batal")
                }
            }
        )
    }
}