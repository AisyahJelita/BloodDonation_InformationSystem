package com.example.utdpmipadang.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utdpmipadang.data.remote.*
import kotlinx.coroutines.launch

class PmiReportViewModel : ViewModel() {

    var users = mutableListOf<User>()
    var donors = mutableListOf<Donor>()

    fun loadUsers(onDone: () -> Unit) {
        viewModelScope.launch {
            val res = RetrofitInstance.api.getUsers()
            if (res.status == "success") {
                users = res.data.toMutableList()
                onDone()
            }
        }
    }

    fun loadDonors(onDone: () -> Unit) {
        viewModelScope.launch {
            val res = RetrofitInstance.api.getDonors()
            if (res.status == "success") {
                donors = res.data.toMutableList()
                onDone()
            }
        }
    }
}