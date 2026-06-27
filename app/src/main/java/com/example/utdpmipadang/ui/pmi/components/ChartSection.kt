package com.example.utdpmipadang.ui.pmi.components

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.patrykandpatrick.vico.compose.chart.line.lineChart
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.core.entry.entryModelOf
import com.example.utdpmipadang.data.remote.ChartItem

@Composable
fun ChartSection(data: List<ChartItem>) {

    val entries = data.mapIndexed { index, item ->
        index to item.total
    }

    val model = entryModelOf(*entries.toTypedArray())

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
    ) {
        Chart(
            chart = lineChart(),
            model = model
        )
    }
}