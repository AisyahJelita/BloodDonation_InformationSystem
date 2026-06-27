package com.example.utdpmipadang.ui.pendonor.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.utdpmipadang.data.remote.Stock

@Composable
fun BloodStockSection(
    stockList: List<Stock>
) {

    Column {

        Text(
            text = "Stok Darah PMI",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            stockList.chunked(2).forEach { rowItems ->

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    rowItems.forEach { item ->

                        val stockValue = item.stock.toIntOrNull() ?: 0

                        BloodItem(
                            type = item.bloodType,
                            stock = stockValue,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BloodItem(
    type: String,
    stock: Int,
    modifier: Modifier = Modifier
) {

    val lowStock = stock <= 5

    Card(
        modifier = modifier.height(90.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (lowStock) Color(0xFFFFEBEE) else Color.White
        ),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            // 🔴 GOLONGAN DARAH
            Text(
                text = type,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFC62828)
            )

            // 🔴 JUMLAH STOCK
            Text(
                text = "$stock kantong",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}