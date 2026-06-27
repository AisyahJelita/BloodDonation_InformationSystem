package com.example.utdpmipadang.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utdpmipadang.data.remote.ConfirmDonorParticipantRequest
import com.example.utdpmipadang.data.remote.DonorHistoryRequest
import com.example.utdpmipadang.data.remote.DonorParticipant
import com.example.utdpmipadang.data.remote.JoinDonorRequest
import com.example.utdpmipadang.data.remote.RegisterEventRequest
import com.example.utdpmipadang.data.remote.RegisterRoutineDonorRequest
import com.example.utdpmipadang.data.remote.RejectDonorParticipantRequest
import com.example.utdpmipadang.data.remote.RetrofitInstance
import com.example.utdpmipadang.data.remote.RoutineDonorRequest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.runtime.Stable


class DonorParticipantViewModel : ViewModel() {

    // ============================================
    // 👥 LIST PARTICIPANT
    // ============================================

    var participantList by mutableStateOf<List<DonorParticipant>>(emptyList())
        private set

    var participantMap by mutableStateOf<
            Map<Int, List<DonorParticipant>>
            >(emptyMap())
        private set

    var registeredEventIds by mutableStateOf<List<Int>>(emptyList())
        private set

    var registeredUrgentRequestIds by mutableStateOf<List<Int>>(emptyList())
        private set

    val eventParticipantList = mutableStateListOf<DonorParticipant>()
    val routineParticipantList = mutableStateListOf<DonorParticipant>()

    private fun normalizeStatus(status: String?): String {
        return status?.trim()?.lowercase() ?: ""
    }

    var pendingDonorType by mutableStateOf("")
        private set

    var hasPendingDonor by mutableStateOf(false)
        private set

    var pendingReferenceId by mutableStateOf(0)
        private set

    var pendingUrgentRequestId by mutableStateOf(-1)
        private set



    var registeredUrgentIds by mutableStateOf<List<Int>>(emptyList())
        private set
    // ============================================
    // 🔥 LOAD PARTICIPANTS
    // ============================================

    private fun getCurrentTime(): String {
        val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return format.format(Date())
    }

    fun loadParticipants(requestId: Int) {

        viewModelScope.launch {

            try {



                val response =
                    RetrofitInstance.api
                        .getDonorParticipants(
                            requestId
                        )

                Log.d(
                    "LOAD_PARTICIPANT",
                    "STATUS = ${response.status}"
                )

                if (response.status == "success") {

                    participantList =
                        response.data

                    participantMap =
                        participantMap.toMutableMap().apply {

                            put(
                                requestId,
                                response.data
                            )
                        }
                }

            } catch (e: Exception) {

                Log.e(
                    "LOAD_PARTICIPANT",
                    "ERROR = ${e.message}"
                )

                e.printStackTrace()
            }
        }
    }

    // ============================================
    // ❤️ JOIN DONOR REQUEST
    // ============================================

    fun joinDonorRequest(

        requestId: Int,

        userCode: String,

        name: String,

        bloodType: String,

        onResult: (Boolean, String) -> Unit

    ) {

        viewModelScope.launch {

            try {

                val response =

                    RetrofitInstance.api
                        .joinDonorRequest(

                            JoinDonorRequest(

                                request_id = requestId,

                                user_code = userCode,

                                name = name,

                                blood_type = bloodType,

                                donor_type = "URGENT"
                            )
                        )

                onResult(

                    response.status == "success",

                    response.message ?: ""
                )

            } catch (e: Exception) {

                onResult(

                    false,

                    e.message ?: "Terjadi kesalahan"
                )
            }
        }
    }

    // ============================================
    // ✅ CONFIRM DONOR
    // ============================================

    fun confirmDonorFinished(

        participantId: Int,

        userCode: String,

        bloodType: String,

        location: String,

        note: String,

        onResult: (Boolean, String) -> Unit

    ) {

        viewModelScope.launch {

            try {

                Log.d(
                    "EVENT_VERIFY",
                    "participantId=$participantId userCode=$userCode bloodType=$bloodType"
                )

                val response =

                    RetrofitInstance.api
                        .confirmDonorParticipant(

                            ConfirmDonorParticipantRequest(

                                participant_id = participantId,

                                user_code = userCode,

                                blood_type = bloodType,

                                location = location,

                                note = note
                            )
                        )

                Log.d(
                    "CONFIRM_DONOR",
                    "STATUS = ${response.status}"
                )

                Log.d(
                    "CONFIRM_DONOR",
                    "MESSAGE = ${response.message}"
                )

                onResult(

                    response.status == "success",

                    response.message
                        ?: "Tidak ada pesan"
                )

            } catch (e: Exception) {

                Log.e(
                    "CONFIRM_DONOR",
                    "ERROR = ${e.message}"
                )

                e.printStackTrace()

                onResult(

                    false,

                    e.message
                        ?: "Terjadi kesalahan"
                )
            }
        }
    }

    // ============================================
    // ❌ REJECT PARTICIPANT
    // ============================================

    fun rejectDonorParticipant(

        participantId: Int,

        reason: String = "Golongan darah tidak sesuai",

        onResult: (Boolean) -> Unit

    ) {

        viewModelScope.launch {

            try {

                val response =

                    RetrofitInstance.api
                        .rejectDonorParticipant(

                            RejectDonorParticipantRequest(

                                participant_id = participantId,

                                reason = reason
                            )
                        )

                Log.d(
                    "REJECT_DONOR",
                    "STATUS = ${response.status}"
                )

                Log.d(
                    "REJECT_DONOR",
                    "MESSAGE = ${response.message}"
                )

                onResult(
                    response.status == "success"
                )

            } catch (e: Exception) {

                Log.e(
                    "REJECT_DONOR",
                    "ERROR = ${e.message}"
                )

                e.printStackTrace()

                onResult(false)
            }
        }
    }

    // ============================================
    // 🔥 REGISTER EVENT DONOR
    // ============================================

    fun registerEventDonor(

        userCode: String,

        eventId: Int,

        donorType: String,

        onResult: (Boolean, String) -> Unit

    ) {

        viewModelScope.launch {

            try {

                val response =

                    RetrofitInstance.api
                        .registerEventDonor(

                            RegisterEventRequest(

                                user_code = userCode,

                                event_id = eventId,

                                donor_type = donorType
                            )
                        )

                Log.d(
                    "REGISTER_EVENT",
                    "STATUS = ${response.status}"
                )

                Log.d(
                    "REGISTER_EVENT",
                    "MESSAGE = ${response.message}"
                )

                onResult(

                    response.status == "success",

                    response.message
                        ?: "Tidak ada pesan"
                )

            } catch (e: Exception) {

                Log.e(
                    "REGISTER_EVENT",
                    "ERROR = ${e.message}"
                )

                e.printStackTrace()

                onResult(

                    false,

                    e.message
                        ?: "Terjadi kesalahan"
                )
            }
        }
    }

    fun loadRegisteredEvents(

        userCode: String

    ) {

        viewModelScope.launch {

            try {

                val response =

                    RetrofitInstance.api
                        .getRegisteredEvents(
                            userCode
                        )

                if (response.status == "success") {

                    registeredEventIds =
                        response.data
                }

            } catch (e: Exception) {

                e.printStackTrace()
            }
        }
    }

    fun loadEventParticipants(

    ) {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api
                        .getEventParticipants()

                if (response.status == "success") {

                    eventParticipantList.clear()
                    eventParticipantList.addAll(response.data.toList())
                }

            } catch (e: Exception) {

                e.printStackTrace()
            }
        }
    }
    fun loadRoutineParticipants() {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api.getRoutineDonors()
                Log.d("ROUTINE_DEBUG", "jumlah=${response.data.size}")
                response.data.forEach {
                    Log.d("ROUTINE_DEBUG", "STATUS=${it.status} USER=${it.user_code}")
                }



                if (response.status == "success") {

                    routineParticipantList.clear()
                    routineParticipantList.addAll(
                        response.data.map{
                            it.copy(
                                status = normalizeStatus(it.status)
                            )
                        }
                    )
                }

            } catch (e: Exception) {


            }
        }
    }
    fun registerRoutineDonor(

        userCode: String,

        name: String,

        bloodType: String,

        onResult: (Boolean, String) -> Unit

    ) {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api
                        .registerRoutineDonor(

                            RegisterRoutineDonorRequest(

                                user_code = userCode,

                                name = name,

                                blood_type = bloodType
                            )
                        )

                onResult(

                    response.status == "success",

                    response.message ?: ""
                )

            } catch (e: Exception) {

                onResult(

                    false,

                    e.message ?: "Terjadi kesalahan"
                )
            }
        }
    }
    fun createRoutineDonor(
        userCode: String,
        name: String,
        bloodType: String,
        onResult: (Boolean, String) -> Unit
    ) {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api.createRoutineDonor(

                        RoutineDonorRequest(
                            user_code = userCode,
                            name = name,
                            blood_type = bloodType
                        )
                    )

                onResult(
                    response.status == "success",
                    response.message ?: ""
                )

            } catch (e: Exception) {

                onResult(
                    false,
                    e.message ?: "Terjadi kesalahan"
                )
            }
        }
    }

    fun checkPendingDonor(
        userCode: String
    ) {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api
                        .checkPendingDonor(
                            userCode
                        )

                if (response.status == "success") {

                    hasPendingDonor =
                        response.pending

                    pendingDonorType =
                        response.donor_type

                    pendingReferenceId =
                        response.reference_id

                } else {

                    hasPendingDonor = false
                    pendingDonorType = ""
                    pendingReferenceId = 0
                }

            } catch (e: Exception) {

                hasPendingDonor = false
                pendingDonorType = ""
                pendingReferenceId = 0

                e.printStackTrace()
            }
        }
    }
    fun insertDonorHistory(
        userCode: String,
        bloodType: String,
        location: String,
        note: String
    ) {
        viewModelScope.launch {
            try {
                RetrofitInstance.api.insertDonorHistory(
                    DonorHistoryRequest(
                        user_code = userCode,
                        donor_date = getCurrentTime(),
                        location = location,
                        note = note
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun loadRegisteredUrgent(
        userCode: String
    ) {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api
                        .getRegisteredUrgent(userCode)

                if (response.status == "success") {

                    registeredUrgentRequestIds =
                        response.data
                }

            } catch (e: Exception) {

                e.printStackTrace()
            }
        }
    }

}