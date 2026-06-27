package com.example.utdpmipadang.ui.pmi

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.utdpmipadang.ui.pmi.components.*
import com.example.utdpmipadang.utils.SessionManager
import com.example.utdpmipadang.viewmodel.PMIProfileViewModel
import com.example.utdpmipadang.viewmodel.PmiRequestViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.Event
import com.example.utdpmipadang.data.remote.UpdateStockRequest
import com.example.utdpmipadang.viewmodel.PMIStockViewModel

@Composable
fun PMIDashboard(navController: NavController) {

    val context = LocalContext.current
    val session = SessionManager(context)

    val stockVM: PMIStockViewModel = viewModel()

    val profileViewModel: PMIProfileViewModel = viewModel()

    val requestViewModel: PmiRequestViewModel = viewModel()

    val userCode = session.getUserCode()


    val profile by profileViewModel.profile.collectAsState()

    // 🩸 BLOOD STOCK
    val bloodStock = requestViewModel.bloodStockList


    var showProfileSheet by remember { mutableStateOf(false) }

    var showStockDialog by remember {
        mutableStateOf(false)
    }

    var selectedBloodType by remember {
        mutableStateOf("")
    }

    var selectedStock by remember {
        mutableIntStateOf(0)
    }

    var showPhotoMenu by remember { mutableStateOf(false) }
    var showPhotoPreview by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // 📷 PICK IMAGE
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->

        uri?.let {
            userCode?.let { code ->
                profileViewModel.uploadPhoto(context, it, code)
            }
        }
    }

    if (userCode == null) {

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Session tidak ditemukan")
        }

        return
    }

    // 🔥 AUTO REFRESH
    LaunchedEffect(Unit) {

        while (true) {


            profileViewModel.loadProfile(userCode)

            requestViewModel.loadBloodStock()

            delay(10000)


        }
    }



    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFFF5F5F5)),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // =========================
            // 🔴 HEADER
            // =========================
            item {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFFC62828),
                                    Color(0xFFE53935)
                                )
                            )
                        )
                        .padding(
                            horizontal = 20.dp,
                            vertical = 18.dp
                        )
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Column {

                            Text(
                                text = "Selamat Datang 👋",
                                color = Color.White.copy(alpha = 0.9f),
                                style = MaterialTheme.typography.bodyMedium
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = profile?.name ?: "Petugas PMI",
                                color = Color.White,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        IconButton(
                            onClick = {
                                showProfileSheet = true
                            }
                        ) {

                            val photoUrl = profile?.photo_url

                            if (!photoUrl.isNullOrEmpty()) {

                                AsyncImage(
                                    model = photoUrl,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .border(
                                            2.dp,
                                            Color.White,
                                            CircleShape
                                        )
                                )

                            } else {

                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Color.White.copy(alpha = 0.2f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {

                                    Icon(
                                        Icons.Default.Person,
                                        contentDescription = null,
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }



            // =========================
            // 🩸 BLOOD STOCK
            // =========================
            item {

                Column(
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {

                    Text(
                        text = "Stok Darah PMI",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.height(420.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        userScrollEnabled = false
                    ) {

                        items(bloodStock) { item ->

                                Card(

                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {

                                            selectedBloodType =
                                                item.blood_type

                                            selectedStock =
                                                item.stock

                                            showStockDialog = true
                                        },
                                elevation = CardDefaults.cardElevation(4.dp)
                            ) {

                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {

                                    Text(
                                        text = item.blood_type,
                                        color = Color.Red,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Text(
                                        text = "${item.stock} kantong",
                                        color = Color.Gray,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // =========================
            // 📋 MENU
            // =========================
            item {

                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    MenuCard(
                        title = "Kelola Request",
                        icon = Icons.Default.CheckCircle,

                    ) {
                        navController.navigate("pmi_urgent")
                    }

                    MenuCard(
                        title = "Riwayat Aksi",
                        icon = Icons.Default.History
                    ) {
                        navController.navigate("pmi_history")
                    }

                    MenuCard(
                        title = "Distribusi Darah",
                        icon = Icons.Default.LocalShipping
                    ) {
                        navController.navigate("pmi_distribution")
                    }

                    MenuCard(
                        title = "Proses Donor",
                        icon = Icons.Default.VolunteerActivism
                    ) {
                        navController.navigate("donor_process")
                    }

                    MenuCard(

                        title = "Kelola Event",

                        icon = Icons.Default.Event

                    ) {

                        navController.navigate(
                            "event_screen"
                        )
                    }
                }
            }

            // =========================


            item {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }

    // =========================
    // 👤 PROFILE SHEET
    // =========================
    if (showProfileSheet) {

        ProfileBottomSheet(
            name = profile?.name ?: "PMI",
            email = profile?.email ?: "-",
            photoUrl = profile?.photo_url,

            onDismiss = {
                showProfileSheet = false
            },

            onProfileClick = {
                showProfileSheet = false
                navController.navigate("pmi_profile")
            },

            onNotificationClick = {
                showProfileSheet = false
                navController.navigate("pmi_notification")
            },

            onHelpClick = {
                showProfileSheet = false
                navController.navigate("pmi_help")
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
    // 📷 PHOTO MENU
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
                            .fillMaxWidth()
                            .clickable {
                                showPhotoMenu = false
                                showPhotoPreview = true
                            }
                            .padding(12.dp)
                    )

                    Text(
                        text = "Ganti Foto",
                        modifier = Modifier
                            .fillMaxWidth()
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
                            .fillMaxWidth()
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
    // 🖼️ PHOTO PREVIEW
    // =========================
    if (showPhotoPreview) {

        Dialog(
            onDismissRequest = {
                showPhotoPreview = false
            }
        ) {

            AsyncImage(
                model = profile?.photo_url,
                contentDescription = null,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    // =========================
    // 🗑️ DELETE PHOTO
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
                Text("Yakin ingin menghapus foto profil?")
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        showDeleteDialog = false

                        profileViewModel.deletePhoto(userCode) { success ->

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
                ) {

                    Text(
                        "Hapus",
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
    if (showStockDialog) {

        ManageStockDialog(

            bloodType =
                selectedBloodType,

            currentStock =
                selectedStock,

            handledBy =
                profile?.name ?: "PMI",

            stockVM = stockVM,

            onDismiss = {

                showStockDialog = false
            }
        )
    }
}


@Composable
fun ManageStockDialog(

    bloodType: String,

    currentStock: Int,

    handledBy: String,

    stockVM: PMIStockViewModel,

    onDismiss: () -> Unit

) {

    var amount by remember {

        mutableStateOf("")
    }

    var reason by remember {

        mutableStateOf("")
    }

    var action by remember {

        mutableStateOf("add")
    }

    AlertDialog(

        onDismissRequest = onDismiss,

        title = {

            Text("Kelola Stok Darah")
        },

        text = {

            Column {

                Text(
                    "Golongan Darah : $bloodType"
                )

                Text(
                    "Stok Saat Ini : $currentStock"
                )

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )

                Text(
                    "Petugas : $handledBy"
                )

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )

                OutlinedTextField(

                    value = amount,

                    onValueChange = {

                        amount = it
                    },

                    label = {

                        Text("Jumlah")
                    },

                    modifier =
                        Modifier.fillMaxWidth()
                )

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )

                Row(

                    verticalAlignment =
                        Alignment.CenterVertically

                ) {

                    RadioButton(

                        selected =
                            action == "add",

                        onClick = {

                            action = "add"
                        }
                    )

                    Text("Tambah")

                    Spacer(
                        modifier =
                            Modifier.width(16.dp)
                    )

                    RadioButton(

                        selected =
                            action == "subtract",

                        onClick = {

                            action = "subtract"
                        }
                    )

                    Text("Kurangi")
                }

                if (action == "subtract") {

                    Spacer(
                        modifier =
                            Modifier.height(12.dp)
                    )

                    OutlinedTextField(

                        value = reason,

                        onValueChange = {

                            reason = it
                        },

                        label = {

                            Text(
                                "Alasan Pengurangan"
                            )
                        },

                        modifier =
                            Modifier.fillMaxWidth()
                    )
                }
            }
        },

        confirmButton = {

            Button(

                onClick = {

                    if (amount.isBlank())
                        return@Button

                    if (
                        action == "subtract" &&
                        reason.isBlank()
                    ) {
                        return@Button
                    }

                    stockVM.updateStock(

                        UpdateStockRequest(

                            blood_type =
                                bloodType,

                            amount =
                                amount.toInt(),

                            action =
                                action,

                            handled_by =
                                handledBy,

                            reason =
                                if (
                                    action ==
                                    "subtract"
                                )
                                    reason
                                else
                                    null
                        )

                    ) { success, message ->

                        if (success) {

                            onDismiss()
                        }
                    }
                }

            ) {

                Text("Simpan")
            }
        },

        dismissButton = {

            TextButton(

                onClick = onDismiss

            ) {

                Text("Batal")
            }
        }
    )
}