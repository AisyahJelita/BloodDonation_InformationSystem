package com.example.utdpmipadang.ui.admin.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.utdpmipadang.data.remote.AdminUser

@Composable
fun AdminUserCard(

    user: AdminUser,

    onEdit: () -> Unit,

    onResetPassword: () -> Unit,

    onDelete: () -> Unit

) {

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {

            Text(
                text = user.name ?: "-",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(text = "Kode : ${user.user_code ?: "-"}")
            Text(text = "Email : ${user.email ?: "-"}")

            if (!user.phone.isNullOrEmpty()) {
                Text(text = "No HP : ${user.phone}")
            }

            if (!user.address.isNullOrEmpty()) {
                Text(text = "Alamat : ${user.address}")
            }

            Spacer(modifier = Modifier.height(8.dp))

            AssistChip(
                onClick = {},
                label = {
                    Text(user.role ?: "-")
                }
            )

            if (user.role_id == 4 && !user.blood_type.isNullOrEmpty()) {

                Spacer(modifier = Modifier.height(8.dp))

                AssistChip(
                    onClick = {},
                    label = {
                        Text("Golongan Darah : ${user.blood_type}")
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                OutlinedButton(onClick = onEdit) {

                    Icon(
                        Icons.Default.Edit,
                        contentDescription = null
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    Text("Edit")
                }

                OutlinedButton(onClick = onResetPassword) {

                    Icon(
                        Icons.Default.LockReset,
                        contentDescription = null
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    Text("Reset")
                }

                OutlinedButton(onClick = onDelete) {

                    Icon(
                        Icons.Default.Delete,
                        contentDescription = null
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    Text("Hapus")
                }
            }
        }
    }
}