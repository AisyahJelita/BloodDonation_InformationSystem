package com.example.utdpmipadang.data.remote


import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.Part
import retrofit2.http.Query


interface ApiService {

    @POST("register.php")
    suspend fun register(
        @Body request: RegisterRequest
    ): RegisterResponse

    @POST("login.php")
    suspend fun login(
        @Body request: LoginRequest
    ): LoginResponse

    @GET("get_profile.php")
    suspend fun getProfile(
        @Query("user_code") userCode: String
    ): ProfileResponse

    @Multipart
    @POST("upload_profile.php")
    suspend fun uploadProfile(
        @Part("user_code") userCode: RequestBody,
        @Part photo: MultipartBody.Part
    ): UploadPhoto

    @POST("update_profile.php")
    suspend fun updateProfile(
        @Body request: UpdateProfileRequest
    ): BasicResponse

    @POST("input_donor_history.php")
    suspend fun inputDonorHistory(
        @Body request: DonorHistoryRequest
    ): BasicResponse

    @POST("update_blood_stock.php")
    suspend fun updateBloodStock(
        @Body request: UpdateStockRequest
    ): BasicResponse


    @POST("create_urgent_requests.php")
    suspend fun createUrgentRequest(
        @Body request: CreateUrgentRequest
    ): BasicResponse

    @POST("approve_urgent_requests.php")
    suspend fun approveUrgent(
        @Body request: ApproveRequest
    ): BasicResponse

    @GET("get_dashboard_data.php")
    suspend fun getDashboard(
        @Query("user_code") userCode: String
    ): DashboardResponse

    @GET("get_donor_history.php")
    suspend fun getDonationHistory(
        @Query("user_code") userCode: String
    ): HistoryResponse

    @GET("get_urgent_requests.php")
    suspend fun getUrgentRequests(
        @Query("status") status: String
    ): UrgentResponse

    @POST("reject_urgent_requests.php")
    suspend fun rejectUrgent(
        @Body request: RejectRequest
    ): BasicResponse

    @GET("get_notification.php")
    suspend fun getNotifications(
        @Query("user_code") userCode: String
    ): NotificationResponse

    @POST("mark_as_read.php")
    suspend fun markAsRead(
        @Body request: MarkReadRequest
    ): BasicResponse

    @GET("get_pmi_dashboard.php")
    suspend fun getPmiDashboard(): PmiDashboardResponse

    @POST("get_pmi_profile.php")
    suspend fun getPmiProfile(
        @Body request: IdRequest
    ): PmiProfileResponse



    @Multipart
    @POST("upload_profile_photo.php")
    suspend fun uploadPhoto(
        @Part("user_code") userCode: RequestBody,
        @Part photo: MultipartBody.Part
    ): Response<UploadPhoto>

    @GET("pmi/pending-count")
    suspend fun getPendingCount(): PendingResponse



    @GET("pmi/dashboard_stats.php")
    suspend fun getDashboardStats(): DashboardStatsResponse

    @GET("pmi/dashboard_chart.php")
    suspend fun getChartData(): ChartResponse

    @FormUrlEncoded
    @POST("delete_photo.php")
    suspend fun deletePhoto(
        @Field("user_code") userCode: String
    ): Response <DeleteResponse>

    @GET("get_users.php")
    suspend fun getUsers(): ListResponse<User>

    @GET("get_donors.php")
    suspend fun getDonors(): ListResponse<Donor>

    @GET("get_blood_stock.php")
    suspend fun getBloodStock(): BloodStockResponse

    @POST("add_blood_stock.php")
    suspend fun addBloodStock(
        @Body request: AddBloodStockRequest
    ): BasicResponse

    @POST("confirm_donor_participant.php")
    suspend fun confirmDonorParticipant(
        @Body request: ConfirmDonorParticipantRequest
    ): BasicResponse

    @POST("input_donor_history.php")
    suspend fun inputDonorHistory(
        @Body request: InputDonorHistoryRequest
    ): BasicResponse



    @POST("join_donor_request.php")
    suspend fun joinDonorRequest(
        @Body request: JoinDonorRequest
    ): BasicResponse

    @GET("get_donor_participants.php")
    suspend fun getDonorParticipants(
        @Query("request_id") requestId: Int
    ): DonorParticipantResponse

    @POST("reject_donor_participant.php")
    suspend fun rejectDonorParticipant(
        @Body request: RejectDonorParticipantRequest
    ): BasicResponse

    @POST("complete_request.php")
    suspend fun completeRequest(
        @Query("request_id")
        requestId: Int
    ): BasicResponse

    @GET("get_distribution.php")
    suspend fun getDistribution(
        @Query("status")
        status: String
    ): DistributionResponse

    @POST("create_distribution.php")
    suspend fun createDistribution(
        @Body request: CreateDistributionRequest
    ): BasicResponse

    @GET("get_ready_distribution.php")
    suspend fun getReadyDistribution():
            ReadyDistributionResponse

    @POST("create_manual_distribution.php")
    suspend fun createManualDistribution(
        @Body request: ManualDistributionRequest
    ): BasicResponse

    @POST("update_distribution_status.php")
    suspend fun updateDistributionStatus(
        @Body request: UpdateDistributionRequest
    ): BasicResponse

    @GET("get_events.php")
    suspend fun getEvents(
        @Query("status") status: String
    ): EventResponse

    @POST("create_event.php")
    suspend fun createEvent(
        @Body request: CreateEventRequest
    ): BasicResponse

    @POST("update_event_status.php")
    suspend fun updateEventStatus(
        @Body request: UpdateEventRequest
    ): BasicResponse

    @POST("register_event_donor.php")
    suspend fun registerEventDonor(
        @Body request: RegisterEventRequest
    ): BasicResponse

    @GET("get_registered_events.php")
    suspend fun getRegisteredEvents(
        @Query("user_code")
        userCode: String
    ): RegisteredEventsResponse

    @GET("get_event_participants.php")
    suspend fun getEventParticipants(
    ): DonorParticipantResponse

    @GET("get_rs_profile.php")
    suspend fun getRSProfile(
        @Query("user_code")
        userCode: String
    ): RSProfileResponse

    @POST("create_rs_request.php")
    suspend fun createRSRequest(
        @Body request: CreateRSUrgentRequest
    ): CreateRSRequestResponse

    @GET("get_rs_requests.php")
    suspend fun getRSRequests(
        @Query("hospital_code")
        hospitalCode: String
    ): UrgentResponse

    @POST("confirm_distribution.php")
    suspend fun confirmDistribution(
        @Body request: ConfirmDistributionRequest
    ): BasicResponse

    @POST("reject_distribution.php")
    suspend fun rejectDistribution(
        @Body request: RejectDistributionRequest
    ): BasicResponse

    @GET("get_distribution.php")
    suspend fun getRSDistribution(
        @Query("status")
        status: String,
        @Query("hospital_code")
        hospitalCode: String
    ): DistributionResponse

    @GET("get_rs_history.php")
    suspend fun getRSHistory(
        @Query("hospital_code")
        hospitalCode: String
    ): RSHistoryResponse

    @GET("get_stock_history.php")
    suspend fun getStockHistory():
            StockHistoryResponse

    @GET("get_pmi_history.php")
    suspend fun getPMIHistory():
            PMIHistoryResponse

    @GET("get_hospitals.php")
    suspend fun getHospitals(): HospitalResponse

    @GET("get_rs_dashboard.php")
    suspend fun getRSDashboard(
        @Query("hospital_code")
        hospitalCode: String
    ): RSDashboardResponse

    @GET("get_users.php")
    suspend fun getAdminUsers(): AdminUserResponse

    @POST("delete_user.php")
    suspend fun deleteUser(
        @Body request: DeleteUserRequest
    ): DeleteUserResponse

    @GET("get_roles.php")
    suspend fun getRoles(): RoleResponse


    @POST("admin_create_user.php")
    suspend fun createUser(
        @Body request: AdminCreateUserRequest
    ): AdminCreateUserResponse

    @POST("admin_reset_password.php")
    suspend fun resetUserPassword(
        @Body request:
        AdminResetPasswordRequest
    ): AdminResetPasswordResponse

    @POST("admin_update_user.php")
    suspend fun updateUser(
        @Body request: AdminUpdateUserRequest
    ): AdminUpdateUserResponse

    @GET("get_logs.php")
    suspend fun getLogs(): AdminLogResponse

    @POST("add_log.php")
    suspend fun addLog(
        @Body request: AdminLogRequest
    ): BasicResponse

    @GET("get_routine_donors.php")
    suspend fun getRoutineDonors():
            DonorParticipantResponse

    @POST("register_routine_donor.php")
    suspend fun registerRoutineDonor(
        @Body request: RegisterRoutineDonorRequest
    ): BasicResponse

    @POST("create_routine_donor.php")
    suspend fun createRoutineDonor(
        @Body request: RoutineDonorRequest
    ): BasicResponse


    @POST("add_donor_history.php")
    suspend fun insertDonorHistory(
        @Body request: DonorHistoryRequest
    ): BasicResponse

    @GET("get_registered_urgent.php")
    suspend fun getRegisteredUrgent(
        @Query("user_code")
        userCode: String
    ): RegisteredUrgentResponse

    @GET("get_donor_activity_report.php")
    suspend fun getDonorActivityReport():
            DonorActivityReportResponse

    @GET("check_pending_donor.php")
    suspend fun checkPendingDonor(
        @Query("user_code")
        userCode: String
    ): PendingDonorResponse
}



