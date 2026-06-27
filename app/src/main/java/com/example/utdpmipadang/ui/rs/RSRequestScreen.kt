package com.example.utdpmipadang.ui.rs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.utdpmipadang.viewmodel.RSRequestViewModel
import androidx.compose.ui.platform.LocalContext
import com.example.utdpmipadang.utils.SessionManager
import com.example.utdpmipadang.data.remote.CreateRSUrgentRequest
import com.example.utdpmipadang.data.remote.UrgentRequest
import androidx.compose.foundation.lazy.items

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RSRequestScreen(
    navController: NavController
) {

    var showAddDialog by remember {
        mutableStateOf(false)
    }

    var selectedTab by remember {
        mutableIntStateOf(0)
    }

    val tabs = listOf(
        "Pending",
        "Approved",
        "Rejected"
    )

    val requestVM: RSRequestViewModel =
        viewModel()

    val context = LocalContext.current

    val session = remember {

        SessionManager(context)
    }

    LaunchedEffect(Unit) {

        session.getUserCode()?.let {

            requestVM.loadRequests(it)
        }
    }

    Scaffold(

        floatingActionButton = {

            if (selectedTab == 0) {

                FloatingActionButton(

                    onClick = {

                        showAddDialog = true
                    }

                ) {

                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Tambah Request"
                    )
                }
            }
        }

    ) { padding ->

        Column(

            modifier = Modifier
                .fillMaxSize()
                .padding(padding)

        ) {

            // HEADER
            Text(

                text = "Permintaan Darah",

                style =
                    MaterialTheme.typography
                        .headlineSmall,

                modifier =
                    Modifier.padding(16.dp)
            )

            // TAB
            TabRow(
                selectedTabIndex = selectedTab
            ) {

                tabs.forEachIndexed { index, title ->

                    Tab(

                        selected =
                            selectedTab == index,

                        onClick = {

                            selectedTab = index
                        },

                        text = {

                            Text(title)
                        }
                    )
                }
            }

            // CONTENT
            when (selectedTab) {

                0 -> PendingTab(
                    requestVM.requestList
                )

                1 -> ApprovedTab(
                    requestVM.requestList
                )

                2 -> RejectedTab(
                    requestVM.requestList
                )
            }
        }
    }

    if (showAddDialog) {

        AddRequestDialog(

            onDismiss = {

                showAddDialog = false
            },

            onSubmit = {

                    patientName,
                    bloodType,
                    amount,
                    doctorName,
                    requestBy,
                    location,
                    message,
                    purpose,
                    contact ->

                val userCode =
                    session.getUserCode()
                        ?: return@AddRequestDialog

                requestVM.createRequest(

                    CreateRSUrgentRequest(

                        patient_name =
                            patientName,

                        doctor_name =
                            doctorName,

                        request_by =
                            requestBy,

                        blood_type =
                            bloodType,

                        location =
                            location,

                        amount =
                            amount,

                        message =
                            message,

                        purpose =
                            purpose,
                        contact =
                            contact,

                        hospital_code =
                            userCode
                    )

                ) {
                    session.getUserCode()?.let {

                        requestVM.loadRequests(it)
                    }

                    showAddDialog = false
                }
            }
        )
    }
}

@Composable
fun PendingTab(
    requests: List<UrgentRequest>
) {

    val pendingList =
        requests.filter {

            it.status.equals(
                "pending",
                true
            )
        }

    LazyColumn(

        modifier =
            Modifier.fillMaxSize(),

        contentPadding =
            PaddingValues(16.dp),

        verticalArrangement =
            Arrangement.spacedBy(12.dp)

    ) {

        items(pendingList) { request ->

            Card(

                modifier = Modifier.fillMaxWidth(),

                elevation =
                    CardDefaults.cardElevation(
                        defaultElevation = 4.dp
                    )

            ) {

                Column(

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)

                ) {

                    Text(

                        text = request.patient_name,

                        style =
                            MaterialTheme.typography
                                .titleMedium
                    )

                    Spacer(
                        modifier =
                            Modifier.height(12.dp)
                    )
                    InfoRow(
                        "Rumah Sakit",
                        request.hospital_name ?: "-"
                    )

                    Spacer(
                        modifier =
                            Modifier.height(12.dp)
                    )

                    InfoRow(
                        "Golongan Darah",
                        request.blood_type
                    )

                    InfoRow(
                        "Jumlah Kantong",
                        request.amount?.toString() ?: "-"
                    )

                    InfoRow(
                        "Nama Dokter",
                        request.doctor_name ?: "-"
                    )
                    InfoRow(
                        "Kebutuhan",
                        request.purpose ?: "-"
                    )

                    InfoRow(
                        "Kontak",
                        request.contact ?: "-"
                    )

                    InfoRow(
                        "Petugas Pengaju",
                        request.request_by ?: "-"
                    )

                    InfoRow(
                        "Unit / Ruangan",
                        request.location
                    )

                    InfoRow(
                        "Status",
                        "Pending"
                    )


                    InfoRow(
                         "Catatan",
                        request.message ?: "-"

                    )


                    Spacer(
                        modifier =
                            Modifier.height(10.dp)
                    )

                    Text(
                        text =
                            "Dibuat: ${request.created_at}",
                        style =
                            MaterialTheme.typography
                                .bodySmall
                    )
                }
            }
        }
    }
}

@Composable
fun ApprovedTab(
    requests: List<UrgentRequest>
) {

    val approvedList =
        requests.filter {

            it.status.equals(
                "approved",
                true
            )
        }

    LazyColumn(

        modifier =
            Modifier.fillMaxSize(),

        contentPadding =
            PaddingValues(16.dp),

        verticalArrangement =
            Arrangement.spacedBy(12.dp)

    ) {

        if (approvedList.isEmpty()) {

            item {

                Text(
                    "Belum ada request yang disetujui"
                )
            }

        } else {

            items(approvedList) { request ->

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
                                request.patient_name,

                            style =
                                MaterialTheme.typography
                                    .titleMedium
                        )

                        Spacer(
                            modifier =
                                Modifier.height(12.dp)
                        )

                        InfoRow(
                            "Golongan Darah",
                            request.blood_type
                        )

                        InfoRow(
                            "Jumlah Kantong",
                            request.amount?.toString() ?: "-"
                        )

                        InfoRow(
                            "Nama Dokter",
                            request.doctor_name ?: "-"
                        )

                        InfoRow(
                            "Kebutuhan",
                            request.purpose ?: "-"
                        )

                        InfoRow(
                            "Petugas Pengaju",
                            request.request_by ?: "-"
                        )

                        InfoRow(
                            "Kontak",
                            request.contact ?: "-"
                        )

                        InfoRow(
                            "Rumah Sakit",
                            request.hospital_name ?: "-"
                        )

                        InfoRow(
                            "Unit / Ruangan",
                            request.location
                        )

                        InfoRow(
                            "Status",
                            "Disetujui"
                        )

                        InfoRow(
                            "Disetujui Oleh",
                            request.handled_by ?: "-"
                        )

                        InfoRow(
                            "Tanggal Persetujuan",
                            request.handled_at ?: "-"
                        )

                        Spacer(
                            modifier =
                                Modifier.height(10.dp)
                        )

                        Text(
                            text = "Keterangan"
                        )

                        Text(
                            text =
                                request.message ?: "-"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RejectedTab(
    requests: List<UrgentRequest>
) {

    val rejectedList =
        requests.filter {

            it.status.equals(
                "rejected",
                true
            )
        }

    LazyColumn(

        modifier =
            Modifier.fillMaxSize(),

        contentPadding =
            PaddingValues(16.dp),

        verticalArrangement =
            Arrangement.spacedBy(12.dp)

    ) {

        if (rejectedList.isEmpty()) {

            item {

                Text(
                    "Belum ada request yang ditolak"
                )
            }

        } else {

            items(rejectedList) { request ->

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
                                request.patient_name,

                            style =
                                MaterialTheme.typography
                                    .titleMedium
                        )

                        Spacer(
                            modifier =
                                Modifier.height(12.dp)
                        )

                        InfoRow(
                            "Golongan Darah",
                            request.blood_type
                        )

                        InfoRow(
                            "Jumlah Kantong",
                            request.amount?.toString() ?: "-"
                        )

                        InfoRow(
                            "Nama Dokter",
                            request.doctor_name ?: "-"
                        )

                        InfoRow(
                            "Kebutuhan",
                            request.purpose ?: "-"
                        )

                        InfoRow(
                            "Petugas Pengaju",
                            request.request_by ?: "-"
                        )

                        InfoRow(
                            "Kontak",
                            request.contact ?: "-"
                        )

                        InfoRow(
                            "Rumah Sakit",
                            request.hospital_name ?: "-"
                        )

                        InfoRow(
                            "Unit / Ruangan",
                            request.location
                        )

                        InfoRow(
                            "Status",
                            "Ditolak"
                        )

                        InfoRow(
                            "Ditolak Oleh",
                            request.handled_by ?: "-"
                        )

                        InfoRow(
                            "Tanggal Penolakan",
                            request.handled_at ?: "-"
                        )

                        Spacer(
                            modifier =
                                Modifier.height(10.dp)
                        )

                        Text(
                            text = "Alasan Penolakan"
                        )

                        Text(
                            text =
                                request.reject_reason ?: "-"
                        )

                        Spacer(
                            modifier =
                                Modifier.height(10.dp)
                        )

                        Text(
                            text = "Keterangan"
                        )

                        Text(
                            text =
                                request.message ?: "-"
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRequestDialog(

    onDismiss: () -> Unit,

    onSubmit: (

        patientName: String,
        bloodType: String,
        amount: Int,
        doctorName: String,
        requestBy: String,
        location: String,
        message: String,
        purpose: String,
        contact: String

    ) -> Unit

) {

    var patientName by remember {
        mutableStateOf("")
    }

    var bloodType by remember {
        mutableStateOf("A+")
    }

    var expanded by remember {
        mutableStateOf(false)
    }

    var amount by remember {
        mutableStateOf("")
    }

    var doctorName by remember {
        mutableStateOf("")
    }

    var requestBy by remember {
        mutableStateOf("")
    }

    var location by remember {
        mutableStateOf("")
    }

    var message by remember {
        mutableStateOf("")
    }

    var purpose by remember {
        mutableStateOf("")
    }

    var contact by remember {
        mutableStateOf("")
    }

    AlertDialog(

        onDismissRequest = onDismiss,

        title = {
            Text("Permintaan Darah")
        },

        text = {

            Column(

                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 500.dp)
                    .verticalScroll(
                        rememberScrollState()
                    )

            ) {

                OutlinedTextField(

                    value = patientName,

                    onValueChange = {
                        patientName = it
                    },

                    modifier = Modifier.fillMaxWidth(),

                    label = {
                        Text("Nama Pasien")
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                ExposedDropdownMenuBox(

                    expanded = expanded,

                    onExpandedChange = {
                        expanded = !expanded
                    }

                ) {

                    OutlinedTextField(

                        value = bloodType,

                        onValueChange = {},

                        readOnly = true,

                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),

                        label = {
                            Text("Golongan Darah")
                        },

                        trailingIcon = {

                            ExposedDropdownMenuDefaults
                                .TrailingIcon(
                                    expanded = expanded
                                )
                        }
                    )

                    ExposedDropdownMenu(

                        expanded = expanded,

                        onDismissRequest = {
                            expanded = false
                        }

                    ) {

                        listOf(
                            "A+",
                            "A-",
                            "B+",
                            "B-",
                            "AB+",
                            "AB-",
                            "O+",
                            "O-"
                        ).forEach { item ->

                            DropdownMenuItem(

                                text = {
                                    Text(item)
                                },

                                onClick = {

                                    bloodType = item

                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(

                    value = amount,

                    onValueChange = {

                        if (it.all { c -> c.isDigit() }) {

                            amount = it
                        }
                    },

                    modifier = Modifier.fillMaxWidth(),

                    label = {
                        Text("Jumlah Kantong")
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(

                    value = doctorName,

                    onValueChange = {
                        doctorName = it
                    },

                    modifier = Modifier.fillMaxWidth(),

                    label = {
                        Text("Nama Dokter")
                    }
                )
                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                OutlinedTextField(

                    value = purpose,

                    onValueChange = {
                        purpose = it
                    },

                    modifier = Modifier.fillMaxWidth(),

                    label = {
                        Text("Kebutuhan")
                    }

                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(

                    value = requestBy,

                    onValueChange = {
                        requestBy = it
                    },

                    modifier = Modifier.fillMaxWidth(),

                    label = {
                        Text("Nama Petugas")
                    }
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                OutlinedTextField(

                    value = contact,

                    onValueChange = {
                        contact = it
                    },

                    modifier = Modifier.fillMaxWidth(),

                    label = {
                        Text("Nomor Kontak")
                    }

                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(

                    value = location,

                    onValueChange = {
                        location = it
                    },

                    modifier = Modifier.fillMaxWidth(),

                    label = {
                        Text("Lokasi / Ruangan Pasien")
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(

                    value = message,

                    onValueChange = {
                        message = it
                    },

                    modifier = Modifier.fillMaxWidth(),

                    label = {
                        Text("Keterangan")
                    },

                    minLines = 3
                )
            }
        },

        confirmButton = {

            Button(

                onClick = {

                    if (

                        patientName.isNotBlank() &&
                        doctorName.isNotBlank() &&
                        requestBy.isNotBlank() &&
                        location.isNotBlank() &&
                        amount.isNotBlank()

                    ) {

                        onSubmit(

                            patientName,

                            bloodType,

                            amount.toInt(),

                            doctorName,

                            requestBy,

                            location,

                            message,
                            purpose,
                            contact
                        )
                    }
                }

            ) {

                Text("Kirim Request")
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
fun InfoRow(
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