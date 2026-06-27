package com.example.utdpmipadang.ui.pmi.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
class ManualBloodInput(

    val bloodType: String,
) {
    var selected by mutableStateOf (false)

    var amount by mutableStateOf (  "")
}