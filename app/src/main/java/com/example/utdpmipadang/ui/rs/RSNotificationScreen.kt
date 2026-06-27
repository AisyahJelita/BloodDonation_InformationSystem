package com.example.utdpmipadang.ui.rs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.utdpmipadang.utils.SessionManager
import com.example.utdpmipadang.viewmodel.NotificationViewModel

@Composable
fun RSNotificationScreen(
    navController: NavController
) {

    val context = LocalContext.current

    val session = remember {
        SessionManager(context)
    }

    val notificationVM: NotificationViewModel =
        viewModel()

    LaunchedEffect(Unit) {

        session.getUserCode()?.let { userCode ->

            notificationVM.startPolling(
                userCode = userCode,
                onNewNotif = {}
            )
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        // 🔴 HEADER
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
                .padding(16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(
                    onClick = {
                        navController.popBackStack()
                    }
                ) {

                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = null,
                        tint = Color.White
                    )
                }

                Text(
                    text = "Notifikasi Rumah Sakit",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(
                    modifier = Modifier.width(48.dp)
                )
            }
        }

        if (notificationVM.notifList.isEmpty()) {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {

                Column(
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.Notifications,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(64.dp)
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(
                        text = "Belum ada notifikasi",
                        color = Color.Gray
                    )
                }
            }

        } else {

            LazyColumn(

                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)

            ) {

                items(
                    notificationVM.notifList
                ) { notif ->

                    Card(

                        modifier =
                            Modifier.fillMaxWidth(),

                        colors =
                            CardDefaults.cardColors(
                                containerColor = Color.White
                            )
                    ) {

                        Row(

                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)

                        ) {

                            Icon(

                                imageVector =
                                    when (notif.type) {

                                        "success" ->
                                            Icons.Default.CheckCircle

                                        "rejected" ->
                                            Icons.Default.Close

                                        "urgent" ->
                                            Icons.Default.Warning

                                        else ->
                                            Icons.Default.Notifications
                                    },

                                contentDescription = null,

                                tint =
                                    when (notif.type) {

                                        "success" ->
                                            Color(0xFF2E7D32)

                                        "rejected" ->
                                            Color.Red

                                        "urgent" ->
                                            Color(0xFFFF9800)

                                        else ->
                                            Color.Gray
                                    }
                            )

                            Spacer(
                                modifier =
                                    Modifier.width(12.dp)
                            )

                            Column(
                                modifier =
                                    Modifier.weight(1f)
                            ) {

                                Text(
                                    text =
                                        notif.title ?: "",

                                    style =
                                        MaterialTheme
                                            .typography
                                            .titleSmall
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(4.dp)
                                )

                                Text(
                                    text =
                                        notif.message ?: "",

                                    color = Color.Gray
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(8.dp)
                                )

                                Text(
                                    text =
                                        notif.created_at ?: "",

                                    color = Color.Gray,

                                    style =
                                        MaterialTheme
                                            .typography
                                            .labelSmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}