package com.example.utdpmipadang.ui.rs

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.utdpmipadang.utils.SessionManager
import com.example.utdpmipadang.viewmodel.RSDistributionViewModel
import androidx.compose.foundation.lazy.items
import com.example.utdpmipadang.data.remote.BloodDistribution
import com.example.utdpmipadang.data.remote.ConfirmDistributionRequest
import com.example.utdpmipadang.data.remote.RejectDistributionRequest
import com.example.utdpmipadang.utils.PdfExporter
import com.example.utdpmipadang.utils.PdfReportGenerator
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RSDistributionScreen(
    navController: NavController
) {

    val context = LocalContext.current

    val session = remember {
        SessionManager(context)
    }

    val viewModel: RSDistributionViewModel = viewModel()

    var selectedTab by remember {
        mutableIntStateOf(0)
    }

    val scope = rememberCoroutineScope()

    val tabs = listOf(
        "Pending",
        "Berhasil",
        "Ditolak"
    )

    val hospitalCode = session.getUserCode() ?: ""

    LaunchedEffect(Unit) {
        viewModel.loadDistribution("pending", hospitalCode)
        viewModel.loadDistribution("completed", hospitalCode)
        viewModel.loadDistribution("rejected", hospitalCode)
    }

    Scaffold(

        floatingActionButton = {

            FloatingActionButton(
                onClick = {

                    scope.launch {

                        try {

                            val file =
                                PdfReportGenerator.generateRsDistributionPdf(
                                    context = context,
                                    list = viewModel.completedList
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
                Text("PDF")
            }
        }

    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {

            CenterAlignedTopAppBar(
                title = {
                    Text("Distribusi Darah")
                }
            )

            TabRow(
                selectedTabIndex = selectedTab
            ) {
                tabs.forEachIndexed { index, title ->

                    Tab(
                        selected = selectedTab == index,
                        onClick = {
                            selectedTab = index
                        },
                        text = {
                            Text(title)
                        }
                    )
                }
            }

            when (selectedTab) {

                0 -> PendingDistributionTab(
                    viewModel = viewModel,
                    hospitalCode = hospitalCode
                )

                1 -> CompletedDistributionTab(
                    viewModel = viewModel
                )

                2 -> RejectedDistributionTab(
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
fun PendingDistributionTab(

    viewModel: RSDistributionViewModel,

    hospitalCode: String

) {

    var selectedDistribution by remember {
        mutableStateOf<BloodDistribution?>(null)
    }

    var showAcceptDialog by remember {
        mutableStateOf(false)
    }

    var showRejectDialog by remember {
        mutableStateOf(false)
    }

    var selectedDate by remember {
        mutableStateOf("")
    }

    var selectedTime by remember {
        mutableStateOf("")
    }

    LazyColumn(

        modifier = Modifier.fillMaxSize(),

        contentPadding =
            PaddingValues(16.dp),

        verticalArrangement =
            Arrangement.spacedBy(12.dp)

    ) {

        if (viewModel.pendingList.isEmpty()) {

            item {

                Text(
                    "Belum ada distribusi darah"
                )
            }

        } else {

            items(
                viewModel.pendingList
            ) { item ->

                Card(

                    modifier =
                        Modifier.fillMaxWidth(),

                    elevation =
                        CardDefaults.cardElevation(
                            defaultElevation = 4.dp
                        )

                ) {

                    Column(

                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(16.dp)

                    ) {

                        Text(

                            text =
                                item.distribution_type
                                    .uppercase(),

                            style =
                                MaterialTheme.typography
                                    .titleMedium
                        )

                        Spacer(
                            modifier =
                                Modifier.height(12.dp)
                        )

                        DistributionInfoRow(
                            "Golongan Darah",
                            item.blood_type
                        )

                        DistributionInfoRow(
                            "Jumlah Kantong",
                            item.amount.toString()
                        )

                        DistributionInfoRow(
                            "Petugas PMI",
                            item.distributed_by
                        )

                        DistributionInfoRow(
                            "Waktu Distribusi",
                            item.distributed_at
                        )

                        if (
                            item.patient_name
                                ?.isNotBlank() == true
                        ) {

                            DistributionInfoRow(
                                "Pasien",
                                item.patient_name
                            )
                        }

                        Spacer(
                            modifier =
                                Modifier.height(12.dp)
                        )

                        Row(

                            modifier =
                                Modifier.fillMaxWidth(),

                            horizontalArrangement =
                                Arrangement.spacedBy(8.dp)

                        ) {

                            OutlinedButton(

                                modifier =
                                    Modifier.weight(1f),

                                onClick = {

                                    selectedDistribution =
                                        item

                                    showRejectDialog =
                                        true
                                }

                            ) {

                                Text("Tolak")
                            }

                            Button(

                                modifier =
                                    Modifier.weight(1f),

                                onClick = {

                                    selectedDistribution =
                                        item

                                    showAcceptDialog =
                                        true
                                }

                            ) {

                                Text("Terima")
                            }
                        }
                    }
                }
            }
        }
    }

    if (
        showAcceptDialog &&
        selectedDistribution != null
    ) {

        AcceptDistributionDialog(

            distribution =
                selectedDistribution!!,

            viewModel =
                viewModel,

            hospitalCode =
                hospitalCode,

            onDismiss = {

                showAcceptDialog = false
            }
        )
    }

    if (
        showRejectDialog &&
        selectedDistribution != null
    ) {

        RejectDistributionDialog(

            distribution =
                selectedDistribution!!,

            viewModel =
                viewModel,

            hospitalCode =
                hospitalCode,

            onDismiss = {

                showRejectDialog = false
            }
        )
    }
}

@Composable
fun DistributionInfoRow(

    label: String,

    value: String

) {

    Row(
        modifier = Modifier.fillMaxWidth()
    ) {

        Text(
            text = label,
            modifier = Modifier.width(130.dp)
        )

        Text(
            text = ":",
            modifier = Modifier.width(12.dp)
        )

        Text(
            text = value
        )
    }

    Spacer(
        modifier = Modifier.height(4.dp)
    )
}

@Composable
fun CompletedDistributionTab(
    viewModel: RSDistributionViewModel
) {

    LazyColumn(

        modifier = Modifier.fillMaxSize(),

        contentPadding =
            PaddingValues(16.dp),

        verticalArrangement =
            Arrangement.spacedBy(12.dp)

    ) {

        if (
            viewModel.completedList.isEmpty()
        ) {

            item {

                Text(
                    "Belum ada distribusi diterima"
                )
            }

        } else {

            items(
                viewModel.completedList
            ) { item ->

                Card(

                    modifier =
                        Modifier.fillMaxWidth()

                ) {

                    Column(

                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(16.dp)

                    ) {

                        Text(
                            item.distribution_type
                                .uppercase()
                        )

                        Spacer(
                            modifier =
                                Modifier.height(12.dp)
                        )

                        DistributionInfoRow(
                            "Golongan Darah",
                            item.blood_type
                        )

                        DistributionInfoRow(
                            "Jumlah Kantong",
                            item.amount.toString()
                        )

                        DistributionInfoRow(
                            "Petugas PMI",
                            item.distributed_by
                        )

                        DistributionInfoRow(
                            "Penerima",
                            item.receiver_name ?: "-"
                        )

                        DistributionInfoRow(
                            "Diterima Pada",
                            item.received_at ?: "-"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AcceptDistributionDialog(

    distribution: BloodDistribution,

    viewModel: RSDistributionViewModel,

    hospitalCode: String,

    onDismiss: () -> Unit

) {

    var receiverName by remember {
        mutableStateOf("")
    }

    var receivedAt by remember {
        mutableStateOf("")
    }

    var selectedDate by remember {
        mutableStateOf("")
    }

    var selectedTime by remember {
        mutableStateOf("")
    }

    LaunchedEffect(Unit) {

        val dateFormat =
            SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
            )

        val timeFormat =
            SimpleDateFormat(
                "HH:mm",
                Locale.getDefault()
            )

        val now = Date()

        selectedDate =
            dateFormat.format(now)

        selectedTime =
            timeFormat.format(now)
    }

    AlertDialog(

        onDismissRequest = onDismiss,

        title = {
            Text("Konfirmasi Penerimaan")
        },

        text = {

            Column {

                OutlinedTextField(

                    value = receiverName,

                    onValueChange = {
                        receiverName = it
                    },

                    modifier =
                        Modifier.fillMaxWidth(),

                    label = {
                        Text("Nama Penerima")
                    }
                )

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )

                OutlinedTextField(

                    value = selectedDate,

                    onValueChange = {},

                    readOnly = true,

                    modifier = Modifier.fillMaxWidth(),

                    label = {
                        Text("Tanggal Diterima")
                    }
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                OutlinedTextField(

                    value = selectedTime,

                    onValueChange = {},

                    readOnly = true,

                    modifier = Modifier.fillMaxWidth(),

                    label = {
                        Text("Waktu Diterima")
                    }
                )
            }
        },

        confirmButton = {

            Button(

                onClick = {
                    receivedAt =
                        "$selectedDate $selectedTime"


                    viewModel.confirmDistribution(

                        ConfirmDistributionRequest(

                            id =
                                distribution.id,

                            receiver_name =
                                receiverName,

                            received_at =
                                receivedAt

                        )

                    ) {

                        viewModel.loadDistribution(
                            "pending",
                            hospitalCode
                        )

                        viewModel.loadDistribution(
                            "completed",
                            hospitalCode
                        )

                        onDismiss()
                    }
                }

            ) {

                Text("Konfirmasi")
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

@Composable
fun RejectDistributionDialog(

    distribution: BloodDistribution,

    viewModel: RSDistributionViewModel,

    hospitalCode: String,

    onDismiss: () -> Unit

) {

    var reason by remember {
        mutableStateOf("")
    }

    AlertDialog(

        onDismissRequest = onDismiss,

        title = {
            Text("Tolak Distribusi")
        },

        text = {

            OutlinedTextField(

                value = reason,

                onValueChange = {
                    reason = it
                },

                modifier =
                    Modifier.fillMaxWidth(),

                label = {
                    Text("Alasan Penolakan")
                }
            )
        },

        confirmButton = {

            Button(

                onClick = {

                    viewModel.rejectDistribution(

                        RejectDistributionRequest(

                            id =
                                distribution.id,

                            reject_reason =
                                reason

                        )

                    ) {

                        viewModel.loadDistribution(
                            "pending",
                            hospitalCode
                        )

                        viewModel.loadDistribution(
                            "completed",
                            hospitalCode
                        )

                        viewModel.loadDistribution(
                            "rejected",
                            hospitalCode
                        )

                        onDismiss()
                    }
                }

            ) {

                Text("Kirim")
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

@Composable
fun RejectedDistributionTab(
    viewModel: RSDistributionViewModel
) {

    LazyColumn(

        modifier = Modifier.fillMaxSize(),

        contentPadding =
            PaddingValues(16.dp),

        verticalArrangement =
            Arrangement.spacedBy(12.dp)

    ) {

        if (
            viewModel.rejectedList.isEmpty()
        ) {

            item {

                Text(
                    "Belum ada distribusi ditolak"
                )
            }

        } else {

            items(
                viewModel.rejectedList
            ) { item ->

                Card(

                    modifier =
                        Modifier.fillMaxWidth()

                ) {

                    Column(

                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(16.dp)

                    ) {

                        Text(
                            item.distribution_type
                                .uppercase()
                        )

                        Spacer(
                            modifier =
                                Modifier.height(12.dp)
                        )

                        DistributionInfoRow(
                            "Golongan Darah",
                            item.blood_type
                        )

                        DistributionInfoRow(
                            "Jumlah Kantong",
                            item.amount.toString()
                        )

                        DistributionInfoRow(
                            "Petugas PMI",
                            item.distributed_by
                        )

                        DistributionInfoRow(
                            "Alasan Penolakan",
                            item.reject_reason ?: "-"
                        )
                    }
                }
            }
        }
    }
}