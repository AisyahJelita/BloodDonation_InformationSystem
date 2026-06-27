package com.example.utdpmipadang.data.remote

data class DonorActivityReportResponse(

    val status: String,

    val routine: List<RoutineReportItem>,

    val event: List<EventReportItem>,

    val urgent: List<UrgentReportItem>
)