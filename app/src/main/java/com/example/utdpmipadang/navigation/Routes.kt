package com.example.utdpmipadang.navigation

object Routes {

    const val LOGIN = "login"
    const val REGISTER = "register"

    // HOME
    const val HOME = "home"
    const val HOME_WITH_ROLE = "home/{role}"

    fun homeWithRole(role: String) = "home/$role"

    // ===== PENDONOR =====
    const val PENDONOR_JADWAL = "pendonor_jadwal"
    const val PENDONOR_RIWAYAT = "pendonor_riwayat"
    const val PENDONOR_LOKASI = "pendonor_lokasi"
    const val PENDONOR_PERMINTAAN = "pendonor_permintaan"

    // ===== ADMIN USER MANAGEMENT =====
    const val ADMIN_USER = "admin_user"

    // 🔥 RESET PASSWORD
    const val ADMIN_RESET_PASSWORD = "admin_reset_password/{id}"

    fun adminResetPassword(id: Int) = "admin_reset_password/$id"
    //EDIT USER
    const val ADMIN_EDIT_USER = "admin_edit_user/{id}"

    fun adminEditUser(id: Int) = "admin_edit_user/$id"

    const val ADMIN_LOGS = "admin_logs"
}