package com.example.utdpmipadang.viewmodel

import android.util.Log
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utdpmipadang.data.remote.AdminLog
import com.example.utdpmipadang.data.remote.AdminLogRequest
import com.example.utdpmipadang.data.remote.AdminResetPasswordRequest
import com.example.utdpmipadang.data.remote.AdminUpdateUserRequest
import com.example.utdpmipadang.data.remote.AdminUser
import com.example.utdpmipadang.data.remote.DeleteUserRequest
import com.example.utdpmipadang.data.remote.RetrofitInstance
import kotlinx.coroutines.launch

class AdminUserViewModel : ViewModel() {

    var userList by mutableStateOf<List<AdminUser>>(emptyList())
        private set

    fun loadUsers() {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api.getAdminUsers()

                if (response.status == "success") {

                    userList = response.data
                }

            } catch (e: Exception) {

                e.printStackTrace()
            }
        }
    }

    fun deleteUser(
        id: Int,
        callback: (Boolean, String) -> Unit
    ) {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api.deleteUser(

                        DeleteUserRequest(id)
                    )

                if (response.status == "success") {

                    addLog(
                        adminId = 1,
                        action = "DELETE_USER",
                        description = "Menghapus user ID $id"
                    )

                    loadUsers()
                }

                callback(
                    response.status == "success",
                    response.message
                )

            } catch (e: Exception) {

                callback(
                    false,
                    e.message ?: "Error"
                )
            }
        }
    }

    fun resetPassword(
        id: Int,
        password: String,
        callback: (Boolean, String) -> Unit
    ) {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api.resetUserPassword(

                        AdminResetPasswordRequest(
                            id = id,
                            password = password
                        )
                    )

                if (response.status == "success") {

                    // ================= ADD LOG (TAMBAHAN SAJA) =================
                    addLog(
                        adminId = 1,
                        action = "RESET_PASSWORD",
                        description = "Reset password user ID $id"
                    )
                }

                callback(
                    response.status == "success",
                    response.message
                )

            } catch (e: Exception) {

                callback(
                    false,
                    e.message ?: "Error"
                )
            }
        }
    }

    fun updateUser(
        id: Int,
        name: String,
        email: String,
        phone: String,
        bloodType: String,
        address: String,
        callback: (Boolean, String) -> Unit
    ) {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api.updateUser(

                        AdminUpdateUserRequest(
                            id,
                            name,
                            email,
                            phone,
                            bloodType,
                            address
                        )
                    )

                if (response.status == "success") {

                    // ================= ADD LOG (TAMBAHAN SAJA) =================
                    addLog(
                        adminId = 1,
                        action = "UPDATE_USER",
                        description = "Mengedit user ID $id"
                    )
                }

                callback(
                    response.status == "success",
                    response.message
                )

            } catch (e: Exception) {

                callback(false, e.message ?: "Error")
            }
        }
    }

    fun getUserById(
        id: Int,
        callback: (AdminUser?) -> Unit
    ) {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api.getAdminUsers()

                if (response.status == "success") {

                    val user =
                        response.data.find { it.id == id }

                    callback(user)
                } else {
                    callback(null)
                }

            } catch (e: Exception) {
                callback(null)
            }
        }
    }

    var logList by mutableStateOf<List<AdminLog>>(emptyList())
        private set

    fun loadLogs() {
        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.getLogs()

                if (response.status == "success") {
                    logList = response.data ?: emptyList()
                } else {
                    logList = emptyList()
                }

            } catch (e: Exception) {
                e.printStackTrace()
                logList = emptyList()
            }
        }
    }

    fun addLog(
        adminId: Int,
        action: String,
        description: String
    ) {
        viewModelScope.launch {
            try {

                // 🔥 DEBUG 1: pastikan fungsi terpanggil
                println("🔥 [ADD LOG] FUNCTION DIPANGGIL")
                println("🔥 adminId=$adminId")
                println("🔥 action=$action")
                println("🔥 description=$description")

                val request = AdminLogRequest(
                    admin_id = adminId,
                    action = action,
                    description = description
                )

                // 🔥 DEBUG 2: sebelum kirim ke server
                println("🔥 [ADD LOG] SENDING REQUEST -> $request")

                val response = RetrofitInstance.api.addLog(request)

                // 🔥 DEBUG 3: response dari server
                println("🔥 [ADD LOG] RESPONSE STATUS = ${response.status}")
                println("🔥 [ADD LOG] RESPONSE MESSAGE = ${response.message}")

                if (response.status == "success") {
                    println("✅ LOG BERHASIL DISIMPAN KE SERVER")
                } else {
                    println("❌ SERVER MENOLAK LOG")
                }

            } catch (e: Exception) {

                // 🔥 DEBUG 4: kalau crash / gagal network
                println("❌ [ADD LOG ERROR] ${e.message}")
                e.printStackTrace()
            }
        }
    }

}