package com.example.utdpmipadang.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utdpmipadang.data.remote.Hospital
import com.example.utdpmipadang.data.remote.RetrofitInstance
import kotlinx.coroutines.launch

class HospitalViewModel : ViewModel() {

    var hospitalList by mutableStateOf<List<Hospital>>(emptyList())
        private set

    fun loadHospitals() {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api
                        .getHospitals()

                if (
                    response.status ==
                    "success"
                ) {

                    hospitalList =
                        response.data
                }

            } catch (e: Exception) {

                e.printStackTrace()
            }
        }
    }
}