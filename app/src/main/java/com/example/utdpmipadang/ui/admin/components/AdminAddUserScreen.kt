package com.example.utdpmipadang.ui.admin

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.utdpmipadang.data.remote.AdminCreateUserRequest
import com.example.utdpmipadang.viewmodel.AdminAddUserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAddUserScreen(
    navController: NavController
) {

    val context = LocalContext.current

    val viewModel: AdminAddUserViewModel =
        viewModel()

    LaunchedEffect(Unit) {
        viewModel.loadRoles()
    }

    var name by remember {
        mutableStateOf("")
    }

    var email by remember {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var phone by remember {
        mutableStateOf("")
    }

    var address by remember {
        mutableStateOf("")
    }

    var selectedRoleId by remember {
        mutableStateOf(0)
    }

    var selectedRoleName by remember {
        mutableStateOf("")
    }

    var bloodType by remember {
        mutableStateOf("")
    }

    var roleExpanded by remember {
        mutableStateOf(false)
    }

    var bloodExpanded by remember {
        mutableStateOf(false)
    }

    Scaffold(

        topBar = {

            TopAppBar(
                title = {
                    Text("Tambah User")
                }
            )
        }

    ) { padding ->

        Column(

            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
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
                    Text("Nama")
                },

                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(

                value = email,

                onValueChange = {
                    email = it
                },

                label = {
                    Text("Email")
                },

                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(

                value = password,

                onValueChange = {
                    password = it
                },

                label = {
                    Text("Password")
                },

                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(

                value = phone,

                onValueChange = {
                    phone = it
                },

                label = {
                    Text("No HP")
                },

                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(

                value = address,

                onValueChange = {
                    address = it
                },

                label = {
                    Text("Alamat")
                },

                modifier = Modifier.fillMaxWidth()
            )

            ExposedDropdownMenuBox(

                expanded = roleExpanded,

                onExpandedChange = {

                    roleExpanded =
                        !roleExpanded
                }

            ) {

                OutlinedTextField(

                    value = selectedRoleName,

                    onValueChange = {},

                    readOnly = true,

                    label = {
                        Text("Role")
                    },

                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),

                    trailingIcon = {

                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = roleExpanded
                        )
                    }
                )

                ExposedDropdownMenu(

                    expanded = roleExpanded,

                    onDismissRequest = {

                        roleExpanded = false
                    }

                ) {

                    viewModel.roleList.forEach { role ->

                        DropdownMenuItem(

                            text = {

                                Text(role.role_name)
                            },

                            onClick = {

                                selectedRoleId =
                                    role.id

                                selectedRoleName =
                                    role.role_name

                                roleExpanded = false
                            }
                        )
                    }
                }
            }

            if (selectedRoleId == 4) {

                ExposedDropdownMenuBox(

                    expanded = bloodExpanded,

                    onExpandedChange = {

                        bloodExpanded =
                            !bloodExpanded
                    }

                ) {

                    OutlinedTextField(

                        value = bloodType,

                        onValueChange = {},

                        readOnly = true,

                        label = {

                            Text(
                                "Golongan Darah"
                            )
                        },

                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),

                        trailingIcon = {

                            ExposedDropdownMenuDefaults.TrailingIcon(
                                expanded = bloodExpanded
                            )
                        }
                    )

                    ExposedDropdownMenu(

                        expanded = bloodExpanded,

                        onDismissRequest = {

                            bloodExpanded = false
                        }

                    ) {

                        listOf(

                            "A",
                            "B",
                            "AB",
                            "O",
                            "A+",
                            "A-",
                            "B+",
                            "B-",
                            "AB+",
                            "AB-",
                            "O+",
                            "O-"

                        ).forEach {

                            DropdownMenuItem(

                                text = {

                                    Text(it)
                                },

                                onClick = {

                                    bloodType = it

                                    bloodExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            Button(

                modifier = Modifier.fillMaxWidth(),

                onClick = {

                    if (
                        selectedRoleId == 4 &&
                        bloodType.isEmpty()
                    ) {

                        Toast.makeText(

                            context,

                            "Pilih golongan darah",

                            Toast.LENGTH_SHORT

                        ).show()

                        return@Button
                    }

                    val request =

                        AdminCreateUserRequest(

                            name = name,

                            email = email,

                            password = password,

                            phone = phone,

                            address = address,

                            role_id = selectedRoleId,

                            blood_type =
                                if (selectedRoleId == 4)
                                    bloodType
                                else
                                    null
                        )

                    viewModel.createUser(
                        request
                    ) { success, message ->

                        Toast.makeText(
                            context,
                            message,
                            Toast.LENGTH_SHORT
                        ).show()

                        if (success) {

                            navController.popBackStack()
                        }
                    }
                }

            ) {

                Text("Simpan User")
            }
        }
    }
}