package com.example.utdpmipadang.ui.pmi.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileBottomSheet(
    name: String,
    email: String,
    photoUrl: String? = null,

    onDismiss: () -> Unit,
    onProfileClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onHelpClick: () -> Unit,
    onLogout: () -> Unit,

    // 🔥 ACTION FOTO
    onChangePhotoClick: () -> Unit
) {

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        containerColor = Color.White
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {

            // 🔥 HEADER PROFILE
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                // FOTO PROFILE
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE0E0E0))
                        .clickable { onChangePhotoClick() },
                    contentAlignment = Alignment.Center
                ) {

                    if (!photoUrl.isNullOrEmpty()) {
                        AsyncImage(
                            model = photoUrl,
                            contentDescription = "Foto Profil",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Default Profile",
                            modifier = Modifier.size(36.dp),
                            tint = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = email,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Divider()

            Spacer(modifier = Modifier.height(12.dp))

            // 🔥 MENU
            BottomSheetItem(
                icon = Icons.Default.Person,
                title = "Profile",
                onClick = onProfileClick
            )

            BottomSheetItem(
                icon = Icons.Default.Notifications,
                title = "Notifikasi",
                onClick = onNotificationClick
            )

            BottomSheetItem(
                icon = Icons.Default.Help,
                title = "Help & Support",
                onClick = onHelpClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            Divider()

            Spacer(modifier = Modifier.height(12.dp))

            // 🔥 LOGOUT
            BottomSheetItem(
                icon = Icons.Default.ExitToApp,
                title = "Logout",
                color = Color.Red,
                onClick = onLogout
            )

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun BottomSheetItem(
    icon: ImageVector,
    title: String,
    color: Color = Color.Black,
    onClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = color
        )

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = title,
            color = color,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}