package com.example.utdpmipadang.ui.pmi

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.utdpmipadang.viewmodel.NotificationViewModel
import com.example.utdpmipadang.utils.SessionManager

@Composable
fun PMINotificationScreen(navController: NavController) {

    val viewModel: NotificationViewModel = viewModel()

    val session = remember {
        SessionManager(navController.context)
    }

    val notifList = viewModel.notifList

    LaunchedEffect(Unit) {

        viewModel.startPolling(

            userCode =
                session.getUserCode() ?: "",

            onNewNotif = {}
        )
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
                        listOf(Color(0xFFC62828), Color(0xFFE53935))
                    )
                )
                .padding(16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                }

                Text(
                    "Notifikasi PMI",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.width(48.dp))
            }
        }

        // 🔥 CONTENT (SIMPLE PMI VERSION)
        LazyColumn(

            modifier = Modifier.fillMaxSize(),

            contentPadding = PaddingValues(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)

        ) {

            if (notifList.isEmpty()) {

                item {

                    Text(

                        text =
                            "Belum ada notifikasi",

                        color =
                            Color.Gray
                    )
                }

            } else {

                items(notifList) { notif ->

                    Card(

                        modifier =
                            Modifier.fillMaxWidth(),

                        colors =
                            CardDefaults.cardColors(

                                containerColor =
                                    if (
                                        notif.is_read == 0
                                    )
                                        Color(
                                            0xFFFFEBEE
                                        )
                                    else
                                        Color.White
                            )

                    ) {

                        Column(

                            modifier =
                                Modifier.padding(
                                    16.dp
                                )

                        ) {

                            Text(

                                text =
                                    notif.title ?: "",

                                style =
                                    MaterialTheme
                                        .typography
                                        .titleMedium
                            )

                            Spacer(
                                Modifier.height(6.dp)
                            )

                            Text(
                                notif.message ?: ""
                            )

                            Spacer(
                                Modifier.height(8.dp)
                            )

                            Text(

                                notif.created_at
                                    ?: "",

                                style =
                                    MaterialTheme
                                        .typography
                                        .bodySmall,

                                color =
                                    Color.Gray
                            )
                        }
                    }
                }
            }
        }
    }
}