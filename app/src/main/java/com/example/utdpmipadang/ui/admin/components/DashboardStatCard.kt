package com.example.utdpmipadang.ui.admin.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun DashboardStatCard(

    title: String,

    value: String,

    color: Color,

    modifier: Modifier = Modifier

) {

    Card(

        modifier = modifier,

        shape = RoundedCornerShape(16.dp),

        colors = CardDefaults.cardColors(
            containerColor = color
        )

    ) {

        Column(

            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)

        ) {

            Text(

                text = title,

                color = Color.White,

                style = MaterialTheme.typography.bodyMedium

            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(

                text = value,

                color = Color.White,

                style = MaterialTheme.typography.headlineMedium

            )
        }
    }
}