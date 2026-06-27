package com.example.utdpmipadang.ui.pmi

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.utdpmipadang.data.remote.CreateEventRequest
import com.example.utdpmipadang.utils.SessionManager
import com.example.utdpmipadang.viewmodel.EventViewModel
import java.util.Calendar
import androidx.compose.foundation.layout.width

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventScreen() {

    val context = LocalContext.current

    val session = SessionManager(context)

    val viewModel: EventViewModel = viewModel()

    var selectedTab by remember {
        mutableStateOf(0)
    }

    var showSheet by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {

        viewModel.loadEvents("ongoing")

        viewModel.loadEvents("completed")
    }

    val tabs = listOf(
        "Berlangsung",
        "Selesai"
    )

    Scaffold(

        floatingActionButton = {

            FloatingActionButton(

                onClick = {

                    showSheet = true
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

            // ============================================
            // 🔥 HEADER
            // ============================================

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Text(
                    text = "Kelola Event",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFC62828)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Kelola event donor darah PMI",
                    color = Color.Gray
                )
            }

            // ============================================
            // 🔥 TAB
            // ============================================

            TabRow(
                selectedTabIndex = selectedTab
            ) {

                tabs.forEachIndexed { index, title ->

                    Tab(

                        selected = selectedTab == index,

                        onClick = {

                            selectedTab = index
                        },

                        text = {
                            Text(title)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ============================================
            // 🔥 TAB BERLANGSUNG
            // ============================================

            if (selectedTab == 0) {

                LazyColumn(

                    modifier = Modifier.padding(horizontal = 16.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)

                ) {

                    if (viewModel.ongoingEventList.isEmpty()) {

                        item {

                            Box(

                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 80.dp),

                                contentAlignment = Alignment.Center

                            ) {

                                Text(
                                    text = "Belum ada event berlangsung",
                                    color = Color.Gray
                                )
                            }
                        }
                    }

                    items(viewModel.ongoingEventList) { event ->

                        EventCard(

                            title = event.title ?: "-",

                            location = event.location ?: "-",

                            startDate = event.start_datetime ?: "-",

                            endDate = event.end_datetime ?: "-",

                            description = event.description
                                ?: "-",

                            onFinish = {

                                viewModel.finishEvent(
                                    event.id
                                ) { success ->

                                    if (success) {

                                        Toast.makeText(

                                            context,

                                            "Event selesai",

                                            Toast.LENGTH_SHORT

                                        ).show()

                                        viewModel.loadEvents(
                                            "ongoing"
                                        )

                                        viewModel.loadEvents(
                                            "completed"
                                        )
                                    }
                                }
                            }
                        )
                    }
                }

            } else {

                // ============================================
                // 🔥 TAB SELESAI
                // ============================================

                LazyColumn(

                    modifier = Modifier.padding(horizontal = 16.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)

                ) {

                    if (viewModel.completedEventList.isEmpty()) {

                        item {

                            Box(

                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 80.dp),

                                contentAlignment = Alignment.Center

                            ) {

                                Text(
                                    text = "Belum ada event selesai",
                                    color = Color.Gray
                                )
                            }
                        }
                    }

                    items(viewModel.completedEventList) { event ->

                        EventCard(

                            title = event.title ?: "-",

                            location = event.location ?: "-",

                            startDate = event.start_datetime ?: "-",

                            endDate = event.end_datetime ?: "-",

                            description = event.description
                                ?: "-",

                            isCompleted = true,

                            onFinish = {}
                        )
                    }
                }
            }
        }
    }

    // ============================================
    // 🔥 SHEET TAMBAH EVENT
    // ============================================

    if (showSheet) {

        ModalBottomSheet(

            onDismissRequest = {

                showSheet = false
            }

        ) {

            CreateEventSheet(

                createdBy =
                    session.getUserName()
                        ?: "PMI",

                onCreate = { request ->

                    viewModel.createEvent(
                        request
                    ) { success ->

                        if (success) {

                            Toast.makeText(

                                context,

                                "Event berhasil dibuat",

                                Toast.LENGTH_SHORT

                            ).show()

                            showSheet = false

                            viewModel.loadEvents(
                                "ongoing"
                            )

                        } else {

                            Toast.makeText(

                                context,

                                "Gagal membuat event",

                                Toast.LENGTH_SHORT

                            ).show()
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun EventCard(

    title: String,

    location: String,

    startDate: String,

    endDate: String,

    description: String,

    isCompleted: Boolean = false,

    onFinish: () -> Unit

) {

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(20.dp),

        elevation = CardDefaults.cardElevation(4.dp)

    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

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

                    Icon(
                        Icons.Default.Event,
                        contentDescription = null,
                        tint = Color(0xFFC62828)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = title,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(

                    color =
                        if (isCompleted)
                            Color(0xFF2E7D32)
                        else
                            Color(0xFF1565C0),

                    shape = RoundedCornerShape(50)

                ) {

                    Text(

                        text =
                            if (isCompleted)
                                "SELESAI"
                            else
                                "BERLANGSUNG",

                        color = Color.White,

                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 4.dp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            InfoRow(
                label = "Lokasi",
                value = location
            )

            Spacer(modifier = Modifier.height(4.dp))

            InfoRow(
                label = "Mulai",
                value = startDate
            )

            Spacer(modifier = Modifier.height(4.dp))

            InfoRow(
                label = "Selesai",
                value = endDate
            )

            Spacer(modifier = Modifier.height(4.dp))

            InfoRow(
                label = "Deskripsi",
                value = description
            )

            if (!isCompleted) {

                Spacer(modifier = Modifier.height(16.dp))

                Button(

                    onClick = {

                        onFinish()
                    },

                    modifier = Modifier.fillMaxWidth(),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFC62828)
                    )

                ) {

                    Text("Selesaikan Event")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEventSheet(

    createdBy: String,

    onCreate: (CreateEventRequest) -> Unit

) {

    var title by remember {
        mutableStateOf("")
    }

    var location by remember {
        mutableStateOf("")
    }

    var description by remember {
        mutableStateOf("")
    }

    var startDateTime by remember {
        mutableStateOf("")
    }

    var endDateTime by remember {
        mutableStateOf("")
    }

    val context = LocalContext.current

    val calendar = Calendar.getInstance()

    Column(

        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(
                rememberScrollState()
            )
            .padding(16.dp)

    ) {

        Text(
            text = "Tambah Event",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(

            value = title,

            onValueChange = {

                title = it
            },

            label = {
                Text("Nama Event")
            },

            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(

            value = location,

            onValueChange = {

                location = it
            },

            label = {
                Text("Lokasi")
            },

            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(

            value = description,

            onValueChange = {

                description = it
            },

            label = {
                Text("Deskripsi")
            },

            modifier = Modifier.fillMaxWidth(),

            minLines = 3
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(

            onClick = {

                DatePickerDialog(

                    context,

                    { _, year, month, day ->

                        TimePickerDialog(

                            context,

                            { _, hour, minute ->

                                startDateTime =
                                    "$year-${month + 1}-$day $hour:$minute:00"

                            },

                            calendar.get(Calendar.HOUR_OF_DAY),

                            calendar.get(Calendar.MINUTE),

                            true

                        ).show()

                    },

                    calendar.get(Calendar.YEAR),

                    calendar.get(Calendar.MONTH),

                    calendar.get(Calendar.DAY_OF_MONTH)

                ).show()
            },

            modifier = Modifier.fillMaxWidth()

        ) {

            Text(

                if (startDateTime.isEmpty())
                    "Pilih Waktu Mulai"
                else
                    startDateTime
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(

            onClick = {

                DatePickerDialog(

                    context,

                    { _, year, month, day ->

                        TimePickerDialog(

                            context,

                            { _, hour, minute ->

                                endDateTime =
                                    "$year-${month + 1}-$day $hour:$minute:00"

                            },

                            calendar.get(Calendar.HOUR_OF_DAY),

                            calendar.get(Calendar.MINUTE),

                            true

                        ).show()

                    },

                    calendar.get(Calendar.YEAR),

                    calendar.get(Calendar.MONTH),

                    calendar.get(Calendar.DAY_OF_MONTH)

                ).show()
            },

            modifier = Modifier.fillMaxWidth()

        ) {

            Text(

                if (endDateTime.isEmpty())
                    "Pilih Waktu Selesai"
                else
                    endDateTime
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(

            onClick = {

                if (

                    title.isEmpty()
                    ||
                    location.isEmpty()
                    ||
                    startDateTime.isEmpty()
                    ||
                    endDateTime.isEmpty()

                ) {

                    Toast.makeText(

                        context,

                        "Lengkapi semua data",

                        Toast.LENGTH_SHORT

                    ).show()

                    return@Button
                }

                onCreate(

                    CreateEventRequest(

                        title = title,

                        location = location,

                        description = description,

                        start_datetime = startDateTime,

                        end_datetime = endDateTime,

                        created_by = createdBy
                    )
                )
            },

            modifier = Modifier.fillMaxWidth(),

            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFC62828)
            )

        ) {

            Text("Buat Event")
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

