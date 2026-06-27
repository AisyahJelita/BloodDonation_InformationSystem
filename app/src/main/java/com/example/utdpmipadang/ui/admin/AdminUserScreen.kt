package com.example.utdpmipadang.ui.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.utdpmipadang.navigation.Routes
import com.example.utdpmipadang.viewmodel.AdminUserViewModel
import com.example.utdpmipadang.ui.admin.components.AdminUserCard
import com.example.utdpmipadang.utils.PdfExporter
import com.example.utdpmipadang.utils.PdfReportGenerator
import kotlinx.coroutines.launch
import android.widget.Toast
import androidx.compose.material.icons.filled.Download

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUserScreen(
    navController: NavController
) {

    val viewModel: AdminUserViewModel = viewModel()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val userList = viewModel.userList

    val pendonorList = userList.filter { it.role_id == 4 }
    val rsList = userList.filter { it.role_id == 3 }
    val pmiList = userList.filter { it.role_id == 2 }
    val adminList = userList.filter { it.role_id == 1 }

    // ================= STATE DELETE =================
    var showDeleteDialog by remember { mutableStateOf(false) }
    var selectedUserId by remember { mutableStateOf<Int?>(null) }

    // ================= RESULT DIALOG =================
    var showResultDialog by remember { mutableStateOf(false) }
    var resultMessage by remember { mutableStateOf("") }
    var isSuccess by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadUsers()
    }

    // ================= CONFIRM DELETE DIALOG =================
    if (showDeleteDialog && selectedUserId != null) {

        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
                selectedUserId = null
            },
            title = { Text("Hapus User") },
            text = { Text("Apakah kamu yakin ingin menghapus user ini?") },
            confirmButton = {

                TextButton(
                    onClick = {

                        viewModel.deleteUser(selectedUserId!!) { success, message ->

                            showDeleteDialog = false

                            isSuccess = success
                            resultMessage = message
                            showResultDialog = true

                            if (success) {
                                viewModel.loadUsers()
                            }

                            selectedUserId = null
                        }
                    }
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        selectedUserId = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }

    // ================= RESULT DIALOG =================
    if (showResultDialog) {

        AlertDialog(
            onDismissRequest = { showResultDialog = false },
            title = {
                Text(if (isSuccess) "Berhasil" else "Gagal")
            },
            text = {
                Text(resultMessage)
            },
            confirmButton = {
                TextButton(
                    onClick = { showResultDialog = false }
                ) {
                    Text("OK")
                }
            }
        )
    }

    Scaffold(

        topBar = {
            TopAppBar(
                title = { Text("Kelola User") }
            )
        },

        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    navController.navigate("admin_add_user")
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
            }
        }

    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ================= ADMIN =================
            item {
                Text("Super Admin", style = MaterialTheme.typography.titleMedium)
            }

            items(adminList) { user ->

                AdminUserCard(
                    user = user,
                    onEdit = {
                        navController.navigate("admin_edit_user/${user.id}")
                    },
                    onResetPassword = {
                        navController.navigate(Routes.adminResetPassword(user.id))
                    },
                    onDelete = {
                        selectedUserId = user.id
                        showDeleteDialog = true
                    }
                )
            }

            // ================= PMI =================
            // ================= PMI =================

            item {

                Text(
                    "Petugas PMI",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            items(pmiList) { user ->

                AdminUserCard(

                    user = user,

                    onEdit = {
                        navController.navigate("admin_edit_user/${user.id}")
                    },

                    onResetPassword = {
                        navController.navigate(
                            Routes.adminResetPassword(user.id)
                        )
                    },

                    onDelete = {

                        selectedUserId = user.id

                        showDeleteDialog = true
                    }
                )
            }

            item {

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                Button(

                    modifier = Modifier.fillMaxWidth(),

                    onClick = {

                        scope.launch {

                            try {

                                val file =

                                    PdfReportGenerator.generateUserInformationPdf(

                                        context = context,

                                        title = "LAPORAN INFORMASI PETUGAS PMI",

                                        fileName = "laporan_petugas_pmi.pdf",

                                        users = pmiList
                                    )

                                PdfExporter.sharePdf(

                                    context = context,

                                    file = file
                                )

                            } catch (e: Exception) {

                                Toast.makeText(

                                    context,

                                    e.message ?: "Terjadi kesalahan",

                                    Toast.LENGTH_LONG

                                ).show()
                            }
                        }
                    }

                ) {

                    Icon(
                        Icons.Default.Download,
                        contentDescription = null
                    )

                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )

                    Text(
                        "Download Laporan Petugas PMI"
                    )
                }
            }

            // ================= RS =================
            // ================= RS =================

            item {

                Text(
                    "Rumah Sakit",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            items(rsList) { user ->

                AdminUserCard(

                    user = user,

                    onEdit = {
                        navController.navigate("admin_edit_user/${user.id}")
                    },

                    onResetPassword = {
                        navController.navigate(
                            Routes.adminResetPassword(user.id)
                        )
                    },

                    onDelete = {

                        selectedUserId = user.id

                        showDeleteDialog = true
                    }
                )
            }

            item {

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                Button(

                    modifier = Modifier.fillMaxWidth(),

                    onClick = {

                        scope.launch {

                            try {

                                val file =

                                    PdfReportGenerator.generateUserInformationPdf(

                                        context = context,

                                        title = "LAPORAN INFORMASI RUMAH SAKIT",

                                        fileName = "laporan_rumah_sakit.pdf",

                                        users = rsList
                                    )

                                PdfExporter.sharePdf(

                                    context = context,

                                    file = file
                                )

                            } catch (e: Exception) {

                                Toast.makeText(

                                    context,

                                    e.message ?: "Terjadi kesalahan",

                                    Toast.LENGTH_LONG

                                ).show()
                            }
                        }
                    }

                ) {

                    Icon(
                        Icons.Default.Download,
                        contentDescription = null
                    )

                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )

                    Text(
                        "Download Laporan Rumah Sakit"
                    )
                }
            }

            // ================= PENDONOR =================

            item {

                Text(
                    "Pendonor",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            items(pendonorList) { user ->

                AdminUserCard(

                    user = user,

                    onEdit = {
                        navController.navigate("admin_edit_user/${user.id}")
                    },

                    onResetPassword = {
                        navController.navigate(
                            Routes.adminResetPassword(user.id)
                        )
                    },

                    onDelete = {

                        selectedUserId = user.id

                        showDeleteDialog = true
                    }
                )
            }

            item {

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                Button(

                    modifier = Modifier.fillMaxWidth(),

                    onClick = {

                        scope.launch {

                            try {

                                val file =

                                    PdfReportGenerator.generateUserInformationPdf(

                                        context = context,

                                        title = "LAPORAN INFORMASI PENDONOR",

                                        fileName = "laporan_pendonor.pdf",

                                        users = pendonorList,

                                        showBloodType = true
                                    )

                                PdfExporter.sharePdf(

                                    context = context,

                                    file = file
                                )

                            } catch (e: Exception) {

                                Toast.makeText(

                                    context,

                                    e.message ?: "Terjadi kesalahan",

                                    Toast.LENGTH_LONG

                                ).show()
                            }
                        }
                    }

                ) {

                    Icon(
                        Icons.Default.Download,
                        contentDescription = null
                    )

                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )

                    Text(
                        "Download Laporan Pendonor"
                    )
                }
            }
        }
    }
}