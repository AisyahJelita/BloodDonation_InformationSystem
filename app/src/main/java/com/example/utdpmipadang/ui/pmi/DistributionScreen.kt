package com.example.utdpmipadang.ui.pmi

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.utdpmipadang.ui.pmi.components.ManualDistributionSheet
import com.example.utdpmipadang.ui.pmi.model.ManualBloodInput
import com.example.utdpmipadang.utils.SessionManager
import com.example.utdpmipadang.viewmodel.DistributionViewModel
import kotlin.collections.isNotEmpty

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DistributionScreen() {

    val context = LocalContext.current
    val session = SessionManager(context)

    var selectedTab by remember {
        mutableStateOf(0)
    }

    val viewModel: DistributionViewModel = viewModel()

    LaunchedEffect(Unit) {

        viewModel.loadReadyDistribution()

        // 🔥 MANUAL READY
        viewModel.loadDistribution("ready")

        viewModel.loadDistribution("pending")

        viewModel.loadDistribution("rejected")
    }

    val tabs = listOf(
        "Didistribusikan",
        "Berhasil",
        "Ditolak"
    )

    var showManualSheet by remember {
        mutableStateOf(false)
    }

    val bloodInputs = remember {

        mutableStateListOf(

            ManualBloodInput("O+"),
            ManualBloodInput("A+"),
            ManualBloodInput("B+"),
            ManualBloodInput("AB+"),

            ManualBloodInput("O-"),
            ManualBloodInput("A-"),
            ManualBloodInput("B-"),
            ManualBloodInput("AB-")
        )
    }

    Scaffold(

        floatingActionButton = {

            FloatingActionButton(

                onClick = {

                    showManualSheet = true
                },

                containerColor = Color(0xFFC62828)

            ) {

                Icon(
                    Icons.Default.Add,
                    contentDescription = null,
                    tint = Color.White
                )
            }
        }


    ) { padding ->


        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F5F5))
                .padding(padding)
        ) {

            // ====================================================
            // 🔥 HEADER
            // ====================================================

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Text(
                    text = "Distribusi Darah",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFC62828)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Kelola distribusi darah PMI",
                    color = Color.Gray
                )
            }
            if (showManualSheet) {

                ModalBottomSheet(

                    onDismissRequest = {

                        showManualSheet = false
                    }

                ) {

                    ManualDistributionSheet(

                        bloodInputs = bloodInputs,

                        petugas =
                            session.getUserName()
                                ?: "PMI",
                        viewModel = viewModel,

                        onClose = {

                            showManualSheet = false
                        }
                    )
                }
            }

            // ====================================================
            // 🔥 TAB
            // ====================================================

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = Color(0xFFC62828)
            ) {

                tabs.forEachIndexed { index, title ->

                    Tab(

                        selected = selectedTab == index,

                        onClick = {

                            selectedTab = index

                            when(index) {

                                0 -> {

                                    viewModel.loadReadyDistribution()

                                    viewModel.loadDistribution(
                                        "pending"
                                    )
                                }

                                1 -> {

                                    viewModel.loadDistribution(
                                        "completed"
                                    )
                                }

                                2 -> {

                                    viewModel.loadDistribution(
                                        "rejected"
                                    )
                                }
                            }
                        },

                        text = {
                            Text(title)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ====================================================
            // 🔥 TAB DIDISTRIBUSIKAN
            // ====================================================

            if (selectedTab == 0) {

                LazyColumn(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    // ============================================
                    // 🔥 SIAP DIDISTRIBUSIKAN
                    // ============================================

                    if (viewModel.readyDistributionList.isNotEmpty()) {

                        item {

                            Text(
                                text = "Siap Didistribusikan",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        items(viewModel.readyDistributionList) { item ->

                            DistributionCard(

                                hospital = item.location,

                                patientName = item.patient_name,

                                doctorName = item.doctor_name,

                                requesterName = item.request_by,

                                contact = item.contact,

                                purpose = item.message,

                                bloodType = item.blood_type,

                                amount = item.amount,

                                type = "AUTO",

                                status = "READY",



                                onDistribute = {

                                    viewModel.createDistribution(

                                        requestId = item.id,

                                        hospital = item.location,

                                        hospitalCode =
                                            item.hospital_code ?: "",

                                        bloodType = item.blood_type,

                                        amount = item.amount,

                                        distributedBy =
                                            session.getUserName()
                                                ?: "PMI"

                                    ) { success ->

                                        if (success) {

                                            Toast.makeText(
                                                context,
                                                "Distribusi berhasil dibuat",
                                                Toast.LENGTH_SHORT
                                            ).show()

                                            viewModel.loadReadyDistribution()

                                            viewModel.loadDistribution(
                                                "pending"
                                            )

                                        } else {

                                            Toast.makeText(
                                                context,
                                                "Distribusi gagal",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                }
                            )
                        }
                    }

                    // ============================================
                    // 🔥 DISTRIBUSI AKTIF
                    // ============================================

                    if (viewModel.pendingDistributionList.isNotEmpty()) {

                        item {

                            Spacer(modifier = Modifier.height(20.dp))

                            Text(
                                text = "Distribusi Aktif",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        items(viewModel.pendingDistributionList) { item ->

                            DistributionCard(

                                hospital = item.hospital_name,

                                patientName = item.patient_name,

                                doctorName = item.doctor_name,

                                requesterName = item.request_by,

                                contact = item.contact,

                                purpose = item.message,

                                bloodType = item.blood_type,

                                amount = item.amount,

                                type = item.distribution_type.uppercase(),

                                status = item.status,

                                distributedBy = item.distributed_by,

                                distributedAt = item.distributed_at,

                                receiverName = item.receiver_name,

                                receivedAt = item.received_at,

                                note = item.note,

                                onDistribute = {

                                }
                            )
                        }
                    }

                    // ============================================
// ============================================
// 🔥 DISTRIBUSI MANUAL
// ============================================

                    if (viewModel.readyManualList.isNotEmpty()) {

                        item {

                            Spacer(modifier = Modifier.height(20.dp))

                            Text(
                                text = "Distribusi Manual",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        items(viewModel.readyManualList) { item ->

                            DistributionCard(

                                hospital = item.hospital_name,

                                bloodType = item.blood_type,

                                amount = item.amount,

                                type = "MANUAL",

                                status = item.status,

                                note = item.note,

                                onDistribute = {

                                    println("ID MANUAL = ${item.id}")

                                    viewModel.updateDistributionStatus(

                                        id = item.id,

                                        distributedBy =
                                            session.getUserName()
                                                ?: "PMI"

                                    ) { success ->

                                        if (success) {

                                            Toast.makeText(
                                                context,
                                                "Distribusi berhasil dikirim",
                                                Toast.LENGTH_SHORT
                                            ).show()

                                            viewModel.loadDistribution("ready")

                                            viewModel.loadDistribution("pending")

                                        } else {

                                            Toast.makeText(
                                                context,
                                                "Distribusi gagal",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                }
                            )
                        }
                    }
                    // ============================================
                    // 🔥 EMPTY STATE
                    // ============================================

                    if (

                        viewModel.readyDistributionList.isEmpty()

                        &&

                        viewModel.readyManualList.isEmpty()

                        &&

                        viewModel.pendingDistributionList.isEmpty()

                    ) {

                        item {

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 80.dp),

                                contentAlignment = Alignment.Center
                            ) {

                                Text(
                                    text = "Belum ada distribusi darah",
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }


            } // ====================================================
// 🔥 TAB BERHASIL
// ====================================================

            else if (selectedTab == 1) {

                if (viewModel.completedDistributionList.isEmpty()) {

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {

                        Text(
                            text = "Belum ada distribusi berhasil",
                            color = Color.Gray
                        )
                    }

                } else {

                    LazyColumn(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        items(viewModel.completedDistributionList) { item ->

                            DistributionCard(

                                hospital = item.hospital_name,

                                patientName = item.patient_name,

                                doctorName = item.doctor_name,

                                requesterName = item.request_by,

                                contact = item.contact,

                                purpose = item.message,

                                bloodType = item.blood_type,

                                amount = item.amount,

                                type = item.distribution_type.uppercase(),

                                status = item.status,

                                distributedBy = item.distributed_by,

                                distributedAt = item.distributed_at,

                                receiverName = item.receiver_name,

                                receivedAt = item.received_at,

                                note = item.note,

                                onDistribute = {}
                            )
                        }
                    }
                }
            }

// ====================================================
// 🔥 TAB DITOLAK
// ====================================================

            else if (selectedTab == 2) {

                if (viewModel.rejectedDistributionList.isEmpty()) {

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {

                        Text(
                            text = "Belum ada distribusi ditolak",
                            color = Color.Gray
                        )
                    }

                } else {

                    LazyColumn(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        items(viewModel.rejectedDistributionList) { item ->

                            DistributionCard(

                                hospital = item.hospital_name,

                                patientName = item.patient_name,

                                doctorName = item.doctor_name,

                                requesterName = item.request_by,

                                contact = item.contact,

                                purpose = item.message,

                                bloodType = item.blood_type,

                                amount = item.amount,

                                type = item.distribution_type.uppercase(),

                                status = item.status,

                                distributedBy = item.distributed_by,

                                distributedAt = item.distributed_at,

                                receiverName = item.receiver_name,

                                receivedAt = item.received_at,

                                note = item.note,

                                rejectReason =
                                    item.reject_reason,

                                onDistribute = {}
                            )
                        }
                    }
                }
            }
                }
            }
        }



@Composable
fun DistributionCard(

    hospital: String,

    patientName: String? = null,

    doctorName: String? = null,

    requesterName: String? = null,

    contact: String? = null,

    purpose: String? = null,

    bloodType: String,

    amount: Int,

    type: String,

    status: String,

    distributedBy: String? = null,

    distributedAt: String? = null,

    receiverName: String? = null,

    receivedAt: String? = null,

    note: String? = null,

    rejectReason: String? = null,

    onDistribute: () -> Unit

) {

    var expanded by remember {
        mutableStateOf(false)
    }

    val badgeColor = if (type == "AUTO")
        Color(0xFF2E7D32)
    else
        Color(0xFFF57C00)

    val isReady =
        status.equals("ready", true)

    val isPending =
        status.equals("pending", true)

    val isCompleted =
        status.equals("completed", true)

    val isRejected =
        status.equals("rejected", true)

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(20.dp),

        elevation = CardDefaults.cardElevation(4.dp)

    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            // ====================================================
            // 🔥 HEADER
            // ====================================================

            Row(

                horizontalArrangement =
                    Arrangement.SpaceBetween,

                modifier = Modifier.fillMaxWidth()

            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        Icons.Default.LocalShipping,
                        contentDescription = null,
                        tint = Color(0xFFC62828)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = hospital,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    color = badgeColor,
                    shape = RoundedCornerShape(50)
                ) {

                    Text(
                        text = type,
                        color = Color.White,

                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 4.dp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ====================================================
            // 🔥 REQUEST INFO
            // ====================================================

            if (!patientName.isNullOrEmpty()) {

                InfoRow(
                    label = "Pasien",
                    value = patientName
                )

                Spacer(modifier = Modifier.height(4.dp))
            }

            if (!doctorName.isNullOrEmpty()) {

                InfoRow(
                    label = "Dokter",
                    value = doctorName
                )

                Spacer(modifier = Modifier.height(4.dp))
            }

            if (!requesterName.isNullOrEmpty()) {

                InfoRow(
                    label = "Pengaju",
                    value = requesterName
                )

                Spacer(modifier = Modifier.height(4.dp))
            }

            if (!contact.isNullOrEmpty()) {

                InfoRow(
                    label = "Kontak",
                    value = contact
                )

                Spacer(modifier = Modifier.height(4.dp))
            }

            if (!purpose.isNullOrEmpty()) {

                InfoRow(
                    label = "Kebutuhan",
                    value = purpose
                )

                Spacer(modifier = Modifier.height(10.dp))
            }

            // ====================================================
            // 🔥 BLOOD INFO
            // ====================================================

            InfoRow(
                label = "Golongan Darah",
                value = bloodType
            )

            Spacer(modifier = Modifier.height(4.dp))

            InfoRow(
                label = "Jumlah Kantong",
                value = amount.toString()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ====================================================
            // 🔥 BUTTON
            // ====================================================

            Button(

                onClick = {

                    if (isReady) {
                        onDistribute()
                    }
                },

                enabled = isReady,

                colors = ButtonDefaults.buttonColors(

                    containerColor =
                        if (isReady)
                            Color(0xFFC62828)
                        else
                            Color.LightGray
                ),

                modifier = Modifier.fillMaxWidth()

            ) {

                Text(

                    if (isReady)
                        "Distribusikan"
                    else
                        "Sudah Didistribusikan"
                )
            }

            // ====================================================
            // 🔥 DETAIL TOGGLE
            // ====================================================

            if (!isReady) {

                Row(

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),

                    horizontalArrangement =
                        Arrangement.SpaceBetween,

                    verticalAlignment =
                        Alignment.CenterVertically

                ) {

                    Text(
                        text = "Detail Distribusi",
                        fontWeight = FontWeight.SemiBold
                    )

                    IconButton(

                        onClick = {

                            expanded = !expanded
                        }

                    ) {

                        Icon(

                            imageVector =
                                if (expanded)
                                    Icons.Default.KeyboardArrowUp
                                else
                                    Icons.Default.KeyboardArrowDown,

                            contentDescription = null
                        )
                    }
                }
            }

            // ====================================================
            // 🔥 EXPANDED DETAIL
            // ====================================================

            if (expanded && !isReady) {

                Spacer(modifier = Modifier.height(10.dp))

                HorizontalDivider()

                Spacer(modifier = Modifier.height(10.dp))

                if (!distributedBy.isNullOrEmpty()) {

                    InfoRow(
                        label = "Petugas",
                        value = distributedBy
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                }

                if (!distributedAt.isNullOrEmpty()) {

                    InfoRow(
                        label = "Waktu Distribusi",
                        value = distributedAt
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                }

                if (!receiverName.isNullOrEmpty()) {

                    InfoRow(
                        label = "Diterima Oleh",
                        value = receiverName
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                }

                if (!receivedAt.isNullOrEmpty()) {

                    InfoRow(
                        label = "Waktu Diterima",
                        value = receivedAt
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                }

                if (!note.isNullOrEmpty()) {

                    InfoRow(
                        label = "Catatan",
                        value = note
                    )



                    Spacer(modifier = Modifier.height(4.dp))
                }

                InfoRow(

                    label = "Alasan Penolakan",

                    value = rejectReason?: "-",

                    color = Color.Red
                )
            }

                InfoRow(

                    label = "Status",

                    value = when {

                        isPending ->
                            "Menunggu Konfirmasi RS"

                        isCompleted ->
                            "Sudah Diterima RS"

                        isRejected ->
                            "Ditolak RS"

                        else ->
                            status
                    },

                    color = when {

                        isCompleted ->
                            Color(0xFF2E7D32)

                        isRejected ->
                            Color.Red

                        else ->
                            Color(0xFFF57C00)
                    }
                )
            }
        }
    }


@Composable
fun InfoRow(

    label: String,

    value: String,

    color: Color = Color.Black

) {

    Row(

        modifier = Modifier.fillMaxWidth()

    ) {

        Text(

            text = label,

            modifier = Modifier.width(130.dp),

            color = Color.Gray
        )

        Text(
            text = ": "
        )

        Text(

            text = value,

            color = color
        )
    }
}