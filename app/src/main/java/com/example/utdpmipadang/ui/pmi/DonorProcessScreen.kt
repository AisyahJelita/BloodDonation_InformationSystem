package com.example.utdpmipadang.ui.pmi

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.utdpmipadang.data.remote.RetrofitInstance
import com.example.utdpmipadang.utils.PdfExporter
import com.example.utdpmipadang.utils.PdfReportGenerator
import com.example.utdpmipadang.viewmodel.DonorParticipantViewModel
import com.example.utdpmipadang.viewmodel.PmiRequestViewModel


@Composable
fun DonorProcessScreen() {


    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val requestVM: PmiRequestViewModel = viewModel()
    val participantVM: DonorParticipantViewModel = viewModel()

    val requests = requestVM.urgentList

    var selectedTab by remember {
        mutableIntStateOf(0)
    }

    var search by remember {
        mutableStateOf("")
    }


    val eventList = remember(participantVM.eventParticipantList) {
        participantVM.eventParticipantList.toList()
    }

    val routineList = remember(participantVM.routineParticipantList) {
        participantVM.routineParticipantList.toList()
    }

// 🔥 DIALOG VERIFIKASI
    var showDialog by remember {
        mutableStateOf(false)
    }

// 🔥 DIALOG REJECT
    var showRejectDialog by remember {
        mutableStateOf(false)
    }

    var selectedParticipantId by remember {
        mutableIntStateOf(0)
    }

    var selectedRequestId by remember {
        mutableIntStateOf(0)
    }

    var rejectParticipantId by remember {
        mutableIntStateOf(0)
    }

    var rejectRequestId by remember {
        mutableIntStateOf(0)
    }

    var rejectReason by remember {
        mutableStateOf("")
    }

    var userCode by remember {
        mutableStateOf("")
    }

    var donorName by remember {
        mutableStateOf("")
    }

    var bloodType by remember {
        mutableStateOf("")
    }

    var note by remember {
        mutableStateOf("")
    }

    LaunchedEffect(Unit) {

        participantVM.loadEventParticipants()

        participantVM.loadRoutineParticipants()
    }
    participantVM.eventParticipantList.forEach {
        android.util.Log.d(
            "EVENT_DEBUG",
            "id=${it.id} status=${it.status}"
        )
    }
// 🔥 LOAD REQUEST SEKALI
    LaunchedEffect(Unit) {
        requestVM.loadUrgent("approved")
    }

    LaunchedEffect(requests) {

        requests.forEach { request ->

            participantVM.loadParticipants(
                request.id
            )
        }
    }

// 🔥 FILTER TAB
    val filteredRequests = requests.filter { request ->

        val matchesSearch =
            request.patient_name.contains(
                search,
                ignoreCase = true
            ) ||
                    request.location.contains(
                        search,
                        ignoreCase = true
                    )

        val participants =
            participantVM.participantMap[request.id]
                ?: emptyList()

        when (selectedTab) {

            // ⏳ PENDING
            0 -> {

                matchesSearch &&

                        request.status == "approved" &&

                        (request.fulfilled_amount ?: 0) <
                        (request.amount ?: 0)
            }

            // ✅ BERHASIL
            1 -> {
                matchesSearch &&
                        (request.fulfilled_amount ?: 0) >= (request.amount ?: 0)
            }

            // ❌ DITOLAK
            2 -> {

                matchesSearch &&

                        participants.any {
                            it.status == "ditolak"
                        }
            }

            else -> false
        }
    }



    Scaffold(

        floatingActionButton = {

            FloatingActionButton(

                onClick = {

                    scope.launch {

                        try {

                            val report =
                                RetrofitInstance.api.getDonorActivityReport()

                            val file =
                                PdfReportGenerator.generateDonorActivityPdf(
                                    context,
                                    report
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
                .background(Color(0xFFF5F5F5))
        ) {

        // 🔴 HEADER
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(20.dp)
        ) {

            Text(
                text = "Proses Donor",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFD32F2F)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Kelola pendonor dan proses donor",
                color = Color.Gray
            )
        }

        // 🔍 SEARCH
        OutlinedTextField(
            value = search,

            onValueChange = {
                search = it
            },

            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),

            placeholder = {
                Text("Cari pasien / rumah sakit")
            },

            shape = RoundedCornerShape(16.dp),

            singleLine = true
        )

        // 🔥 TAB
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.White
        ) {

            Tab(
                selected = selectedTab == 0,
                onClick = {
                    selectedTab = 0
                },
                text = {
                    Text("Pending")
                }
            )

            Tab(
                selected = selectedTab == 1,
                onClick = {
                    selectedTab = 1
                },
                text = {
                    Text("Berhasil")
                }
            )

            Tab(
                selected = selectedTab == 2,
                onClick = {
                    selectedTab = 2
                },
                text = {
                    Text("Ditolak")
                }
            )
        }



        // 🔥 LIST REQUEST
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            if (participantVM.eventParticipantList.isNotEmpty()) {


                val eventList = when (selectedTab) {

                    0 -> participantVM.eventParticipantList.filter {
                        it.status.trim().lowercase() == "pending"
                    }

                    1 -> participantVM.eventParticipantList.filter {
                        it.status.trim().lowercase()==
                            "berhasil"


                    }

                    2 -> participantVM.eventParticipantList.filter {
                        it.status.trim().lowercase() == "ditolak"
                    }

                    else -> emptyList()
                }
                items(
                    eventList
                )

                { donor ->

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Box(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Surface(

                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(12.dp),

                                color = Color(0xFF1976D2),

                                shape = RoundedCornerShape(12.dp)

                            ) {

                                Text(
                                    text = "EVENT",
                                    color = Color.White,
                                    modifier = Modifier.padding(
                                        horizontal = 10.dp,
                                        vertical = 4.dp
                                    )
                                )
                            }
                        }

                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {

                                Text(
                                    donor.name,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                ProcessInfoRow(
                                    "Golongan",
                                    donor.blood_type
                                )

                                ProcessInfoRow(
                                    "Event",
                                    donor.title ?: "-"
                                )

                                ProcessInfoRow(
                                    "Lokasi",
                                    donor.location ?: "-"
                                )

                                ProcessInfoRow(
                                    "Waktu",
                                    donor.start_datetime ?: "-"
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                if (
                                    donor.status.equals(
                                        "pending",
                                        ignoreCase = true
                                    )
                                ) {

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {

                                        Button(

                                            onClick = {

                                                selectedParticipantId = donor.id

                                                userCode = donor.user_code

                                                donorName = donor.name

                                                bloodType = donor.blood_type

                                                note = ""

                                                showDialog = true
                                            },

                                            modifier = Modifier.weight(1f),

                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFFD32F2F)
                                            )

                                        ) {

                                            Text("Verifikasi")
                                        }

                                        OutlinedButton(

                                            onClick = {

                                                rejectParticipantId = donor.id

                                                rejectReason = ""

                                                showRejectDialog = true
                                            },

                                            modifier = Modifier.weight(1f)

                                        ) {

                                            Text(
                                                "Tolak",
                                                color = Color.Red
                                            )
                                        }
                                    }

                                } else {

                                    Button(

                                        onClick = { },

                                        enabled = false,

                                        modifier = Modifier.fillMaxWidth(),

                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.Gray
                                        )

                                    ) {

                                        Text(

                                            if (
                                                donor.status.equals(
                                                    "berhasil",
                                                    ignoreCase = true
                                                )
                                            )
                                                "Selesai"
                                            else
                                                "Ditolak"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            val routineList = when (selectedTab) {

                0 -> participantVM.routineParticipantList.filter {
                    it.status.equals("pending", true)
                }

                1 -> participantVM.routineParticipantList.filter {
                    it.status.equals("berhasil", true)

                }

                2 -> participantVM.routineParticipantList.filter {
                    it.status.equals("ditolak", true)
                }

                else -> emptyList()
            }
            items(routineList) { donor ->

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Box(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Surface(

                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp),

                            color = Color(0xFF2E7D32),

                            shape = RoundedCornerShape(12.dp)

                        ) {

                            Text(
                                text = "ROUTINE",
                                color = Color.White,
                                modifier = Modifier.padding(
                                    horizontal = 10.dp,
                                    vertical = 4.dp
                                )
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Text(
                            donor.name,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        ProcessInfoRow(
                            "Golongan",
                            donor.blood_type
                        )

                        ProcessInfoRow(
                            "User Code",
                            donor.user_code
                        )

                        ProcessInfoRow(
                            "Daftar",
                            donor.created_at ?: "-"
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        if (
                            donor.status.equals(
                                "pending",
                                ignoreCase = true
                            )
                        ) {

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {

                                Button(

                                    onClick = {

                                        selectedParticipantId = donor.id

                                        userCode = donor.user_code

                                        donorName = donor.name

                                        bloodType = donor.blood_type

                                        note = ""

                                        showDialog = true
                                    },

                                    modifier = Modifier.weight(1f),

                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFD32F2F)
                                    )

                                ) {

                                    Text("Verifikasi")
                                }

                                OutlinedButton(

                                    onClick = {

                                        rejectParticipantId = donor.id

                                        rejectReason = ""

                                        showRejectDialog = true
                                    },

                                    modifier = Modifier.weight(1f)

                                ) {

                                    Text(
                                        "Tolak",
                                        color = Color.Red
                                    )
                                }
                            }

                        } else {

                            Button(

                                onClick = {},

                                enabled = false,

                                modifier = Modifier.fillMaxWidth(),

                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.Gray
                                )

                            ) {

                                Text(

                                    if (
                                        donor.status.equals(
                                            "berhasil",
                                            ignoreCase = true
                                        )
                                    )
                                        "Selesai"
                                    else
                                        "Ditolak"
                                )
                            }
                        }
                    }
                }
            }


                    items(filteredRequests) { request ->


                        val participants =
                            participantVM.participantMap[request.id]
                                ?: emptyList()

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            )
                        ) {

                            Column(
                                modifier = Modifier.padding(18.dp)
                            ) {

                                Text(
                                    text = request.patient_name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                ProcessInfoRow(
                                    "Golongan",
                                    request.blood_type
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                ProcessInfoRow(
                                    "Lokasi",
                                    request.location
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                ProcessInfoRow(
                                    "Progress",
                                    "${request.fulfilled_amount ?: 0} / ${request.amount ?: 0}"
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                LinearProgressIndicator(
                                    progress = (
                                            (request.fulfilled_amount ?: 0).toFloat() /
                                                    (request.amount ?: 1).toFloat()
                                            ),

                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp),

                                    color = Color(0xFFD32F2F),

                                    trackColor = Color(0xFFFFCDD2)
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = "Daftar Pendonor",
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(12.dp))



                                if (participants.isEmpty()) {

                                    Text("Belum ada pendonor")

                                } else {

                                    participants.forEach { donor ->


                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 10.dp),

                                            shape = RoundedCornerShape(16.dp),

                                            colors = CardDefaults.cardColors(
                                                containerColor = Color(0xFFF8F8F8)
                                            )
                                        ) {

                                            Column(
                                                modifier = Modifier.padding(14.dp)
                                            ) {

                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {

                                                    Column {

                                                        Text(
                                                            text = donor.name,
                                                            fontWeight = FontWeight.Bold
                                                        )

                                                        Spacer(modifier = Modifier.height(4.dp))

                                                        Surface(

                                                            shape = RoundedCornerShape(8.dp),

                                                            color = when (donor.donor_type) {

                                                                "EVENT" -> Color(0xFF1976D2)

                                                                "URGENT" -> Color(0xFFD32F2F)

                                                                else -> Color(0xFF2E7D32)
                                                            }

                                                        ) {

                                                            Text(

                                                                text = donor.donor_type ?: "RUTIN",

                                                                color = Color.White,

                                                                modifier = Modifier.padding(
                                                                    horizontal = 8.dp,
                                                                    vertical = 2.dp
                                                                ),

                                                                style = MaterialTheme.typography.labelSmall
                                                            )
                                                        }
                                                    }

                                                    Surface(
                                                        shape = RoundedCornerShape(10.dp),

                                                        color = when (donor.status) {

                                                            "berhasil" -> Color(0xFF2E7D32)

                                                            "ditolak" -> Color.Red

                                                            else -> Color(0xFFFF9800)
                                                        }
                                                    ) {

                                                        Text(
                                                            text = when (donor.status) {

                                                                "berhasil" -> "Selesai"

                                                                "ditolak" -> "Ditolak"

                                                                else -> "Pending"
                                                            },

                                                            color = Color.White,

                                                            modifier = Modifier.padding(
                                                                horizontal = 10.dp,
                                                                vertical = 4.dp
                                                            )
                                                        )
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(10.dp))

                                                ProcessInfoRow(
                                                    "Golongan",
                                                    donor.blood_type
                                                )

                                                Spacer(modifier = Modifier.height(4.dp))

                                                ProcessInfoRow(
                                                    "Daftar",
                                                    donor.created_at ?: "-"
                                                )

                                                Spacer(modifier = Modifier.height(14.dp))

                                                when (donor.status) {

                                                    // ✅ BERHASIL
                                                    "berhasil" -> {

                                                        Button(
                                                            onClick = { },
                                                            enabled = false,
                                                            modifier = Modifier.fillMaxWidth(),

                                                            colors = ButtonDefaults.buttonColors(
                                                                containerColor = Color.Gray
                                                            )
                                                        ) {

                                                            Text("Donor Selesai")
                                                        }
                                                    }

                                                    // ❌ DITOLAK
                                                    "ditolak" -> {

                                                        OutlinedButton(
                                                            onClick = { },
                                                            enabled = false,
                                                            modifier = Modifier.fillMaxWidth()
                                                        ) {

                                                            Text(
                                                                "Donor Ditolak",
                                                                color = Color.Red
                                                            )
                                                        }
                                                    }

                                                    // ⏳ PENDING
                                                    else -> {

                                                        val requestCompleted =
                                                            (request.fulfilled_amount ?: 0) >=
                                                                    (request.amount ?: 0)

                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.spacedBy(
                                                                8.dp
                                                            )
                                                        ) {

                                                            Button(
                                                                enabled = !requestCompleted,

                                                                onClick = {

                                                                    selectedParticipantId = donor.id
                                                                    selectedRequestId = request.id
                                                                    userCode = donor.user_code
                                                                    donorName = donor.name
                                                                    bloodType = donor.blood_type

                                                                    note = ""

                                                                    showDialog = true
                                                                },

                                                                modifier = Modifier.weight(1f),

                                                                colors = ButtonDefaults.buttonColors(
                                                                    containerColor = Color(
                                                                        0xFFD32F2F
                                                                    )
                                                                )
                                                            ) {

                                                                Text("Verifikasi")
                                                            }

                                                            OutlinedButton(
                                                                enabled = !requestCompleted,

                                                                onClick = {

                                                                    rejectParticipantId = donor.id
                                                                    rejectRequestId = request.id
                                                                    rejectReason = ""

                                                                    showRejectDialog = true
                                                                },

                                                                modifier = Modifier.weight(1f)
                                                            ) {

                                                                Text(
                                                                    "Tolak",
                                                                    color = Color.Red
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

// 🔥 DIALOG VERIFIKASI
            if (showDialog) {

                AlertDialog(
                    onDismissRequest = {
                        showDialog = false
                    },

                    title = {
                        Text(
                            text = "Verifikasi Donor",
                            fontWeight = FontWeight.Bold
                        )
                    },

                    text = {

                        Column {

                            Text(
                                text = donorName,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = note,

                                onValueChange = {
                                    note = it
                                },

                                label = {
                                    Text("Catatan")
                                },

                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },

                    confirmButton = {

                        Button(
                            onClick = {

                                participantVM.confirmDonorFinished(
                                    participantId = selectedParticipantId,
                                    userCode = userCode,
                                    bloodType = bloodType,
                                    location = "PMI Padang",
                                    note = note
                                ) { success, message ->

                                    if (success) {

                                        showDialog = false

                                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()

                                        // 🔥 1. INSERT HISTORY HARUS DI JALANKAN TERLEBIH DAHULU
                                        participantVM.insertDonorHistory(
                                            userCode = userCode,
                                            bloodType = bloodType,
                                            location = "PMI Padang",
                                            note = note
                                        )

                                        // 🔥 2. DELAY SEDIKIT BIAR DATABASE SUDAH COMMIT
                                        scope.launch {
                                            kotlinx.coroutines.delay(300)

                                            participantVM.loadEventParticipants()
                                            participantVM.loadRoutineParticipants()

                                            requests.forEach {
                                                participantVM.loadParticipants(it.id)
                                            }

                                            if (selectedRequestId != 0) {
                                                participantVM.loadParticipants(selectedRequestId)
                                            }

                                            requestVM.loadUrgent(requestVM.currentStatus)
                                        }
                                    }

                                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                }

                            },

                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFD32F2F)
                            )
                        ) {

                            Text("Verifikasi")
                        }
                    },

                    dismissButton = {

                        TextButton(
                            onClick = {
                                showDialog = false
                            }
                        ) {

                            Text("Batal")
                        }
                    }
                )
            }

// 🔥 DIALOG REJECT
            if (showRejectDialog) {

                AlertDialog(
                    onDismissRequest = {
                        showRejectDialog = false
                    },

                    title = {
                        Text(
                            text = "Tolak Pendonor",
                            fontWeight = FontWeight.Bold
                        )
                    },

                    text = {

                        Column {

                            OutlinedTextField(
                                value = rejectReason,

                                onValueChange = {
                                    rejectReason = it
                                },

                                label = {
                                    Text("Alasan Penolakan")
                                },

                                modifier = Modifier.fillMaxWidth(),

                                minLines = 3
                            )
                        }
                    },

                    confirmButton = {

                        Button(
                            onClick = {

                                participantVM.rejectDonorParticipant(
                                    participantId = rejectParticipantId,
                                    reason = rejectReason
                                ) { success ->

                                    if (success) {

                                        participantVM.loadParticipants(
                                            rejectRequestId
                                        )

                                        Toast.makeText(
                                            context,
                                            "Pendonor berhasil ditolak",
                                            Toast.LENGTH_SHORT
                                        ).show()

                                        showRejectDialog = false
                                    }
                                }
                            },

                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Red
                            )
                        ) {

                            Text("Tolak")
                        }
                    },

                    dismissButton = {

                        TextButton(
                            onClick = {
                                showRejectDialog = false
                            }
                        ) {

                            Text("Batal")
                        }
                    }
                )
            }

        }
}

@Composable
fun ProcessInfoRow(
label: String,
value: String?
        ) {

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {

                Text(
                    text = label,
                    modifier = Modifier.width(110.dp),
                    color = Color.Gray
                )

                Text(
                    text = ":",
                    modifier = Modifier.padding(end = 6.dp)
                )

                Text(text = value ?: "-")
            }

        }



