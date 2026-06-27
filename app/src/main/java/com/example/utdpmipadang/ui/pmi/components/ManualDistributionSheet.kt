package com.example.utdpmipadang.ui.pmi.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.utdpmipadang.ui.pmi.model.ManualBloodInput
import android.widget.Toast
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import com.example.utdpmipadang.data.remote.ManualBloodRequest
import com.example.utdpmipadang.data.remote.ManualDistributionRequest
import com.example.utdpmipadang.viewmodel.DistributionViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.utdpmipadang.viewmodel.HospitalViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualDistributionSheet(

    bloodInputs: List<ManualBloodInput>,

    petugas: String,

    viewModel: DistributionViewModel,

    onClose: () -> Unit

) {

    var selectedHospitalName by remember {
        mutableStateOf("")
    }

    var selectedHospitalCode by remember {
        mutableStateOf("")
    }

    var expandedHospital by remember {
        mutableStateOf(false)
    }

    var note by remember {
        mutableStateOf("")
    }

    val context = LocalContext.current

    val hospitalViewModel: HospitalViewModel = viewModel()

    val hospitals =
        hospitalViewModel.hospitalList

    LaunchedEffect(Unit) {

        hospitalViewModel.loadHospitals()
    }

    var showConfirmDialog by remember {
        mutableStateOf(false)
    }



    Column(

        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .verticalScroll(
                rememberScrollState()
            )

    ) {

        Text(
            text = "Distribusi Manual",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 🔥 PETUGAS
        OutlinedTextField(

            value = petugas,

            onValueChange = {},

            readOnly = true,

            label = {
                Text("Petugas")
            },

            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 🔥 RS
        ExposedDropdownMenuBox(

            expanded = expandedHospital,

            onExpandedChange = {

                expandedHospital = !expandedHospital
            }

        ) {

            OutlinedTextField(

                value = selectedHospitalName,

                onValueChange = {},

                readOnly = true,

                label = {

                    Text("Tujuan RS")
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )

            ExposedDropdownMenu(

                expanded = expandedHospital,

                onDismissRequest = {

                    expandedHospital = false
                }

            ) {

                hospitals.forEach { hospital ->

                    DropdownMenuItem(

                        text = {

                            Text(hospital.name)
                        },

                        onClick = {

                            selectedHospitalName =
                                hospital.name

                            selectedHospitalCode =
                                hospital.user_code

                            expandedHospital = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Pilih Golongan Darah"
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (showConfirmDialog) {

            AlertDialog(

                onDismissRequest = {

                    showConfirmDialog = false
                },

                title = {

                    Text(
                        text = "Konfirmasi Distribusi"
                    )
                },

                text = {

                    Column {

                        Text(
                            text =
                                "Apakah data distribusi sudah benar?"
                        )

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        Text(
                            text =
                                "RS Tujuan : $selectedHospitalName"
                        )

                        Text(
                            text =
                                "Total Golongan : ${
                                    bloodInputs.count {
                                        it.selected
                                    }
                                }"
                        )
                    }
                },

                confirmButton = {

                    TextButton(

                        onClick = {

                            showConfirmDialog = false

                            val selectedBloods =

                                bloodInputs
                                    .filter {

                                        it.selected &&
                                                it.amount.isNotEmpty()
                                    }
                                    .map {

                                        ManualBloodRequest(

                                            blood_type = it.bloodType,

                                            amount = it.amount.toInt()
                                        )
                                    }

                            val request = ManualDistributionRequest(

                                hospital_code =
                                    selectedHospitalCode,

                                hospital_name =
                                    selectedHospitalName,

                                distributed_by =
                                    petugas,

                                note =
                                    note,

                                bloods =
                                    selectedBloods
                            )

                            viewModel.createManualDistribution(
                                request
                            ) { success ->

                                if (success) {

                                    Toast.makeText(
                                        context,
                                        "Distribusi manual berhasil",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    viewModel.loadDistribution(
                                        "ready"
                                    )

                                    onClose()

                                } else {

                                    Toast.makeText(
                                        context,
                                        "Gagal membuat distribusi",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }

                    ) {

                        Text("Ya")
                    }
                },

                dismissButton = {

                    TextButton(

                        onClick = {

                            showConfirmDialog = false
                        }

                    ) {

                        Text("Tidak")
                    }
                }
            )
        }
        Column {

            bloodInputs.forEach { item ->

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.SpaceBetween,

                    verticalAlignment =
                        Alignment.CenterVertically

                ) {

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Checkbox(

                            checked = item.selected,

                            onCheckedChange = {

                                item.selected = it
                            }
                        )

                        Text(
                            text = item.bloodType
                        )
                    }

                    if (item.selected) {

                        OutlinedTextField(

                            value = item.amount,

                            onValueChange = {

                                item.amount = it
                            },

                            label = {
                                Text("Jumlah")
                            },

                            modifier = Modifier.width(120.dp),

                            singleLine = true
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 🔥 NOTE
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

        Spacer(modifier = Modifier.height(20.dp))

        // 🔥 BUTTON
        Button(



                onClick = {

                    if (
                        selectedHospitalCode.isEmpty()
                    ) {

                        Toast.makeText(

                            context,

                            "Pilih rumah sakit terlebih dahulu",

                            Toast.LENGTH_SHORT

                        ).show()

                        return@Button
                    }

                    showConfirmDialog = true
                },

                modifier = Modifier.fillMaxWidth()

            ) {

                Text("Selesai")
            }

        Spacer(modifier = Modifier.height(20.dp))
    }
}