package com.example.utdpmipadang.utils

import com.example.utdpmipadang.viewmodel.AdminUserViewModel

object AdminLogHelper {

    fun log(
        viewModel: AdminUserViewModel,
        adminId: Int,
        action: String,
        description: String
    ) {
        viewModel.addLog(
            adminId = adminId,
            action = action,
            description = description
        )
    }
}