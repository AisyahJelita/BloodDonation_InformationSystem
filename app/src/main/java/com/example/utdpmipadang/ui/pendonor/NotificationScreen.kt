package com.example.utdpmipadang.ui.pendonor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext

import com.example.utdpmipadang.ui.pendonor.model.NotificationItem
import com.example.utdpmipadang.viewmodel.NotificationViewModel
import com.example.utdpmipadang.utils.SessionManager
import com.example.utdpmipadang.utils.formatTimeAgo
import com.example.utdpmipadang.utils.getDayCategory

import java.text.SimpleDateFormat
import java.util.*

@Composable
fun NotificationScreen(navController: NavController) {

    val context = LocalContext.current
    val session = SessionManager(context)

    val viewModel: NotificationViewModel = viewModel()
    val notifApi = viewModel.notifList


    val unreadCount = notifApi.count { it.is_read == 0 }

    // 🔥 LOAD DATA
    LaunchedEffect(Unit) {
        session.getUserCode()?.let { userCode ->
            viewModel.startPolling(userCode) {}
        }
    }

    // 🔥 MAP API → UI
    val notifications = notifApi.map { api ->
        NotificationItem(
            id = api.id,

            title = api.title ?: "",

            message = api.message ?: "",

            time = formatTimeAgo(
                api.created_at ?: ""
            ),

            type = api.type ?: "",

            isRead = api.is_read
        )
    }

    // 🔥 GROUPING
    val grouped = notifications.groupBy { getDayCategory(it.time) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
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

                IconButton(onClick = {
                    navController.popBackStack()
                }) {
                    Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {

                    Text(
                        "Notifikasi",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    if (unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .background(Color.White, CircleShape)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                unreadCount.toString(),
                                color = Color(0xFFC62828),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(48.dp))
            }
        }

        // 📋 CONTENT
        if (notifications.isEmpty()) {

            // 🔥 EMPTY STATE (UPGRADE)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Icon(
                    Icons.Default.NotificationsOff,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(80.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    "Belum ada notifikasi",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.Gray
                )

                Text(
                    "Notifikasi akan muncul di sini",
                    color = Color.LightGray
                )
            }

        } else {

            LazyColumn(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                grouped.forEach { (category, list) ->

                    item {
                        Text(
                            text = category,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.Gray
                        )
                    }

                    items(list) { notif ->

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {

                                    // 🔥 MARK AS READ
                                    viewModel.markAsRead(notif.id)

                                    // 🔥 NAVIGASI BERDASARKAN TYPE
                                    when (notif.type) {
                                        "urgent" -> navController.navigate("permintaanDarah")
                                        "reminder" -> navController.navigate("jadwal")
                                    }
                                }
                        ) {
                            NotificationCard(notif)
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun NotificationCard(notif: NotificationItem) {

    val icon = when (notif.type) {

        "urgent" ->
            Icons.Default.Warning

        "reminder" ->
            Icons.Default.AccessTime

        "profile" ->
            Icons.Default.Person

        "success" ->
            Icons.Default.CheckCircle

        "rejected" ->
            Icons.Default.Cancel

        else ->
            Icons.Default.Notifications
    }

    val color = when (notif.type) {

        "urgent" ->
            Color(0xFFD32F2F)

        "reminder" ->
            Color(0xFFF57C00)

        "profile" ->
            Color(0xFF1976D2)

        "success" ->
            Color(0xFF2E7D32)

        "rejected" ->
            Color.Red

        else ->
            Color(0xFFC62828)
    }


    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (notif.isRead == 0)
                Color(0xFFFFEBEE)
            else
                Color.White
        )
    ) {

        Row(modifier = Modifier.padding(16.dp)) {

            Box(
                modifier = Modifier
                    .size(45.dp)
                    .background(color.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = color)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {

                Text(notif.title, fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(4.dp))

                Text(notif.message, color = Color.Gray)

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    notif.time,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.LightGray
                )
            }
        }
    }
}
