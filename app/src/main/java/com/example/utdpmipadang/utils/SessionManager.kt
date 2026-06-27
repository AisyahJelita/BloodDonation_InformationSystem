package com.example.utdpmipadang.utils

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("user_session", Context.MODE_PRIVATE)

    // ===============================
    // 🔐 SAVE SESSION
    // ===============================
    fun saveUser(userCode: String, roleId: Int) {
        prefs.edit()
            .putString("user_code", userCode)
            .putInt("role_id", roleId)
            .apply()
    }

    // 🔥 TAMBAHAN (optional - biar fleksibel)
    fun saveUserCode(userCode: String) {
        prefs.edit()
            .putString("user_code", userCode)
            .apply()
    }

    fun saveRole(roleId: Int) {
        prefs.edit()
            .putInt("role_id", roleId)
            .apply()
    }

    fun saveUserName(userName: String) {

        prefs.edit()
            .putString("user_name", userName)
            .apply()
    }

    // ===============================
    // 📥 GET SESSION
    // ===============================
    fun getUserCode(): String? {
        return prefs.getString("user_code", null)
    }

    fun getRoleId(): Int {
        return prefs.getInt("role_id", -1)
    }

    // 🔥 TAMBAHAN (lebih readable)
    fun isLoggedIn(): Boolean {
        return getUserCode() != null
    }

    fun isPMI(): Boolean {
        val code = getUserCode()
        return code?.startsWith("PMI") == true
    }

    fun isPendonor(): Boolean {
        val code = getUserCode()
        return code?.startsWith("USR") == true
    }

    fun getUserName(): String? {
        return prefs.getString("user_name", null)
    }

    
    // ===============================
    // 🚪 LOGOUT
    // ===============================
    fun logout() {
        prefs.edit().clear().apply()
    }
}