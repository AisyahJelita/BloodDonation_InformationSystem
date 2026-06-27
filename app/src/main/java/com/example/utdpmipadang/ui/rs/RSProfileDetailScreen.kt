package com.example.utdpmipadang.ui.rs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.utdpmipadang.data.remote.UpdateProfileRequest
import com.example.utdpmipadang.utils.SessionManager
import com.example.utdpmipadang.viewmodel.RSProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RSProfileDetailScreen(
    navController: NavController
) {

    val context = LocalContext.current

    val session =
        remember {
            SessionManager(context)
        }

    val viewModel: RSProfileViewModel =
        viewModel()

    var name by remember {
        mutableStateOf("")
    }

    var phone by remember {
        mutableStateOf("")
    }

    var address by remember {
        mutableStateOf("")
    }

    LaunchedEffect(Unit) {

        session.getUserCode()?.let {

            viewModel.loadProfile(it)
        }
    }

    LaunchedEffect(viewModel.profile) {

        viewModel.profile?.let {

            name = it.name

            phone = it.phone ?: ""

            address = it.address ?: ""
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        TopAppBar(

            title = {
                Text("Detail Profil RS")
            },

            navigationIcon = {

                IconButton(
                    onClick = {
                        navController.popBackStack()
                    }
                ) {

                    Icon(
                        Icons.Default.ArrowBack,
                        null
                    )
                }
            }
        )

        Column(

            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(
                    rememberScrollState()
                ),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)

        ) {

            OutlinedTextField(

                value = name,

                onValueChange = {
                    name = it
                },

                label = {
                    Text("Nama Rumah Sakit")
                },

                modifier =
                    Modifier.fillMaxWidth()
            )

            OutlinedTextField(

                value = phone,

                onValueChange = {
                    phone = it
                },

                label = {
                    Text("Nomor Telepon")
                },

                modifier =
                    Modifier.fillMaxWidth()
            )

            OutlinedTextField(

                value = address,

                onValueChange = {
                    address = it
                },

                label = {
                    Text("Alamat")
                },

                modifier =
                    Modifier.fillMaxWidth()
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Button(

                onClick = {

                    session.getUserCode()?.let {

                        viewModel.updateProfile(

                            UpdateProfileRequest(

                                user_code = it,

                                name = name,

                                phone = phone,

                                address = address
                            )

                        ) { success ->

                            if (success) {

                                navController.popBackStack()
                            }
                        }
                    }
                },

                modifier =
                    Modifier.fillMaxWidth()

            ) {

                Text("Simpan Perubahan")
            }
        }
    }
}