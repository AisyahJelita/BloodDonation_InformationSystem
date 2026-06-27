package com.example.utdpmipadang.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utdpmipadang.data.remote.RetrofitInstance
import com.example.utdpmipadang.data.remote.UpdateStockRequest
import kotlinx.coroutines.launch

class PMIStockViewModel : ViewModel() {

    fun updateStock(

        request: UpdateStockRequest,

        onResult: (Boolean, String) -> Unit

    ) {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api
                        .updateBloodStock(
                            request
                        )

                onResult(
                    response.status == "success",
                    response.message
                )

            } catch (e: Exception) {

                onResult(
                    false,
                    e.message ?: "Terjadi kesalahan"
                )
            }
        }
    }
}