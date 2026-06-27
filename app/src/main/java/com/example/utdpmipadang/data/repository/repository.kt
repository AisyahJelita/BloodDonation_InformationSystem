package com.example.utdpmipadang.data.repository

import android.content.Context
import android.net.Uri
import com.example.utdpmipadang.data.remote.RetrofitInstance
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class ProfileRepository {

    // 🔥 UPLOAD FOTO (dipakai semua user)
    suspend fun uploadPhoto(
        context: Context,
        uri: Uri,
        userCode: String
    ): Boolean {
        return try {

            val inputStream = context.contentResolver.openInputStream(uri)
            val file = File.createTempFile("upload", ".jpg")

            file.outputStream().use { output ->
                inputStream?.copyTo(output)
            }

            val requestFile =
                file.asRequestBody("image/*".toMediaTypeOrNull())

            val body = MultipartBody.Part.createFormData(
                "photo",
                file.name,
                requestFile
            )

            val userCodePart =
                userCode.toRequestBody("text/plain".toMediaTypeOrNull())

            val response =
                RetrofitInstance.api.uploadPhoto(userCodePart, body)

            response.isSuccessful

        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // 🔥 DELETE FOTO (dipakai semua user)
    suspend fun deletePhoto(userCode: String): Boolean {
        return try {

            val response = RetrofitInstance.api.deletePhoto(userCode)

            response.isSuccessful && response.body()?.status == "success"

        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}