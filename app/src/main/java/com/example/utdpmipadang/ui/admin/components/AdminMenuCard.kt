package com.example.utdpmipadang.ui.admin.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun AdminMenuCard(

    title: String,

    icon: ImageVector,

    onClick: () -> Unit,

    modifier: Modifier = Modifier

) {

    Card(

        modifier = modifier
            .height(120.dp)
            .clickable {
                onClick()
            },

        shape = RoundedCornerShape(16.dp),

        elevation =
            CardDefaults.cardElevation(4.dp)

    ) {

        Column(

            modifier = Modifier
                .fillMaxSize(),

            verticalArrangement =
                Arrangement.Center,

            horizontalAlignment =
                Alignment.CenterHorizontally

        ) {

            Icon(
                icon,
                contentDescription = title
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = title
            )
        }
    }
}