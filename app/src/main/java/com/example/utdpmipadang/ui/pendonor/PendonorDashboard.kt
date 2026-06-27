package com.example.utdpmipadang.ui.pendonor

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

import com.example.utdpmipadang.data.remote.Profile
import com.example.utdpmipadang.ui.pendonor.components.*
import com.example.utdpmipadang.ui.pmi.components.ProfileBottomSheet
import com.example.utdpmipadang.utils.*
import com.example.utdpmipadang.viewmodel.*

@Composable
fun PendonorDashboard(navController: NavController) {

    var visibleIndex by remember {
        mutableStateOf(0)
    }

    val context = LocalContext.current
    val session = SessionManager(context)

    val dashboardVM: DashboardViewModel = viewModel()
    val profileVM: ProfileViewModel = viewModel()



    val requestViewModel: PmiRequestViewModel = viewModel()
    val participantViewModel: DonorParticipantViewModel = viewModel()

    val dashboardData = dashboardVM.dashboardData
    val profileData by profileVM.profile.collectAsState()

    val lastDonorMillis =
        convertDateToMillis(
            dashboardData?.profile?.lastDonorDate
        )

    // 🔥 URGENT LIST
    val urgentList = requestViewModel.urgentList

    val userCode = session.getUserCode() ?: ""
    val userName = session.getUserName() ?: "Pendonor"

    var showProfileSheet by remember {
        mutableStateOf(false)
    }

    // 🔥 PHOTO FEATURE STATE
    var showPhotoMenu by remember {
        mutableStateOf(false)
    }

    var showPhotoPreview by remember {
        mutableStateOf(false)
    }

    var showDeleteDialog by remember {
        mutableStateOf(false)
    }

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    val scope = rememberCoroutineScope()

    var hasPendingDonor by remember {
        mutableStateOf(false)
    }

    // 📷 PICK IMAGE
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->

        uri?.let {

            session.getUserCode()?.let { code ->
                profileVM.uploadPhoto(context, it, code)
            }
        }
    }

    // 🔄 LOAD DATA
    LaunchedEffect(Unit) {

        session.getUserCode()?.let {

            android.util.Log.d(
                "DEBUG_USER",
                "SESSION USER = $it"
            )

            dashboardVM.loadDashboard(it)
            profileVM.loadProfile(it)

            requestViewModel.loadUrgent("approved")

            participantViewModel.checkPendingDonor(it)

            participantViewModel.loadRegisteredUrgent(it)
        }

        repeat(6) {
            delay(120)
            visibleIndex++
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFFF8F8F8))
                .verticalScroll(rememberScrollState())
        ) {

            // =========================
            // 🔴 HEADER
            // =========================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xFFC62828),
                                Color(0xFFE53935)
                            )
                        )
                    )
                    .padding(16.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    Column {

                        Text(
                            text = "Halo, ${profileData?.name ?: dashboardData?.profile?.name ?: "Pendonor"} 👋",
                            color = Color.White
                        )

                        Text(
                            text = "Setetes darahmu menyelamatkan nyawa ❤️",
                            color = Color.White.copy(alpha = 0.8f)
                        )

                    }

                    IconButton(
                        onClick = {
                            showProfileSheet = true
                        }
                    ) {

                        val photoUrl = profileData?.photo_url

                        if (!photoUrl.isNullOrEmpty()) {

                            AsyncImage(
                                model = photoUrl,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                            )

                        } else {

                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            // =========================
            // 🔥 CONTENT
            // =========================
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // 🔥 DONOR STATUS
                AnimatedItem(visibleIndex >= 1) {

                    val profile: Profile? = dashboardData?.profile

                    if (profile != null) {



                        DonorStatusCard(
                            lastDonorDate = lastDonorMillis,
                            bloodType = profile.bloodType ?: "-",

                            hasPendingDonor =
                                participantViewModel.hasPendingDonor,

                            pendingDonorType =
                                participantViewModel.pendingDonorType,

                            onDonorNowClick = {

                                participantViewModel.registerRoutineDonor(
                                    userCode = userCode,
                                    name = profile.name ?: "",
                                    bloodType = profile.bloodType ?: ""
                                ) { success, message ->

                                    Toast.makeText(
                                        context,
                                        message,
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    if (success) {
                                        participantViewModel.checkPendingDonor(userCode)
                                    }
                                }
                            }
                        )

                    } else {

                        Text(
                            text = "Memuat data...",
                            color = Color.Gray
                        )
                    }
                }

                // 🔥 QUICK ACTION
                AnimatedItem(visibleIndex >= 2) {
                    QuickActionGrid(navController)
                }

                // 🔥 URGENT REQUEST SLIDER
                AnimatedItem(visibleIndex >= 3) {

                    if (urgentList.isNotEmpty()) {

                        UrgentRequestCard(

                            requests = urgentList.map {

                                UrgentSliderItem(
                                    requestId = it.id,
                                    bloodType = it.blood_type,
                                    location = it.location,

                                    isRegistered =
                                        it.id in participantViewModel.registeredUrgentRequestIds
                                )
                            },

                            lastDonorDate = lastDonorMillis,

                            hasPendingDonor =
                                participantViewModel.hasPendingDonor,

                            pendingDonorType =
                                participantViewModel.pendingDonorType,

                            onDonorClick = { requestId ->

                                participantViewModel.joinDonorRequest(
                                    requestId = requestId,
                                    userCode = userCode,
                                    name = userName,
                                    bloodType = urgentList.first {
                                        it.id == requestId
                                    }.blood_type
                                ) { success, message ->

                                    if (success) {
                                        participantViewModel.loadParticipants(requestId)

                                        participantViewModel.loadRegisteredUrgent(userCode)

                                        Toast.makeText(
                                            context,
                                            message,
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                        )

                    } else {

                        Text(
                            text = "Tidak ada kebutuhan mendesak",
                            color = Color.Gray
                        )
                    }
                }

                // 🔥 STOCK
                AnimatedItem(visibleIndex >= 4) {

                    val stockList = dashboardData?.stock

                    if (!stockList.isNullOrEmpty()) {

                        BloodStockSection(stockList)

                    } else {

                        Text(
                            text = "Stok darah belum tersedia",
                            color = Color.Gray
                        )
                    }
                }

                // 🔥 STATISTIC
                AnimatedItem(visibleIndex >= 5) {

                    StatisticSection(
                        totalDonor = 5,
                        bloodType = dashboardData?.profile?.bloodType ?: "-",
                        points = 120
                    )
                }
            }
        }
    }

    // =========================
    // 🔥 PROFILE BOTTOM SHEET
    // =========================
    if (showProfileSheet) {

        ProfileBottomSheet(
            name = profileData?.name ?: "Pendonor",
            email = profileData?.email ?: "-",
            photoUrl = profileData?.photo_url,

            onDismiss = {
                showProfileSheet = false
            },

            onProfileClick = {
                showProfileSheet = false
                navController.navigate("profile_detail")
            },

            onNotificationClick = {
                showProfileSheet = false
                navController.navigate("notification")
            },

            onHelpClick = {
                showProfileSheet = false
                navController.navigate("help")
            },

            onChangePhotoClick = {
                showPhotoMenu = true
            },

            onLogout = {

                showProfileSheet = false

                session.logout()

                navController.navigate("login") {
                    popUpTo(0)
                }
            }
        )
    }

    // =========================
    // 🔥 PHOTO MENU
    // =========================
    if (showPhotoMenu) {

        AlertDialog(
            onDismissRequest = {
                showPhotoMenu = false
            },

            title = {
                Text("Foto Profil")
            },

            text = {

                Column {

                    Text(
                        text = "Lihat Foto",

                        modifier = Modifier
                            .clickable {
                                showPhotoMenu = false
                                showPhotoPreview = true
                            }
                            .padding(12.dp)
                    )

                    Text(
                        text = "Ganti Foto",

                        modifier = Modifier
                            .clickable {
                                showPhotoMenu = false
                                launcher.launch("image/*")
                            }
                            .padding(12.dp)
                    )

                    Text(
                        text = "Hapus Foto",
                        color = Color.Red,

                        modifier = Modifier
                            .clickable {
                                showPhotoMenu = false
                                showDeleteDialog = true
                            }
                            .padding(12.dp)
                    )
                }
            },

            confirmButton = {}
        )
    }

    // =========================
    // 🔥 PHOTO PREVIEW
    // =========================
    if (showPhotoPreview) {

        Dialog(
            onDismissRequest = {
                showPhotoPreview = false
            }
        ) {

            AsyncImage(
                model = profileData?.photo_url,
                contentDescription = null,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    // =========================
    // 🔥 DELETE PHOTO
    // =========================
    if (showDeleteDialog) {

        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },

            title = {
                Text("Hapus Foto")
            },

            text = {
                Text("Yakin ingin hapus foto profil?")
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        showDeleteDialog = false

                        session.getUserCode()?.let { code ->

                            profileVM.deletePhoto(code) { success ->

                                scope.launch {

                                    snackbarHostState.showSnackbar(
                                        if (success)
                                            "Foto berhasil dihapus"
                                        else
                                            "Gagal menghapus foto"
                                    )
                                }
                            }
                        }
                    }
                ) {

                    Text(
                        text = "Hapus",
                        color = Color.Red
                    )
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

// 🔥 ANIMATION
@Composable
fun AnimatedItem(
    visible: Boolean,
    content: @Composable () -> Unit
) {

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(500)) + slideInVertically(),
        exit = fadeOut()
    ) {

        content()
    }
}