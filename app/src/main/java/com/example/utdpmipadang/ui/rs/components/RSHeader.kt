package com.example.utdpmipadang.ui.rumah_sakit.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun RSHeader(

    hospitalName: String,

    onProfileClick: () -> Unit

) {

    Box(

        modifier = Modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(24.dp)
            )
            .background(

                brush = Brush.verticalGradient(

                    colors = listOf(
                        Color(0xFFD32F2F),
                        Color(0xFFB71C1C)
                    )
                )
            )
            .padding(20.dp)

    ) {

        Row(

            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.SpaceBetween,

            verticalAlignment =
                Alignment.CenterVertically

        ) {

            Column {

                Text(

                    text = "Selamat Datang 👋",

                    color = Color.White,

                    style =
                        MaterialTheme.typography
                            .bodyLarge
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(

                    text = hospitalName,

                    color = Color.White,

                    fontWeight = FontWeight.Bold,

                    style =
                        MaterialTheme.typography
                            .headlineSmall
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(

                    text =
                        "Kelola permintaan darah dengan mudah",

                    color =
                        Color.White.copy(
                            alpha = 0.85f
                        )
                )
            }

            Surface(

                onClick = onProfileClick,

                shape = CircleShape,

                color =
                    Color.White.copy(
                        alpha = 0.2f
                    )

            ) {

                Box(

                    modifier = Modifier
                        .size(56.dp),

                    contentAlignment =
                        Alignment.Center

                ) {

                    Icon(

                        imageVector =
                            Icons.Default.Person,

                        contentDescription = null,

                        tint = Color.White
                    )
                }
            }
        }
    }
}