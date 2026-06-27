package com.example.utdpmipadang

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import com.example.utdpmipadang.navigation.AppNavigation
import com.example.utdpmipadang.ui.theme.UTDPMIPADANGTheme
import com.google.android.libraries.places.api.Places

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            UTDPMIPADANGTheme {
                Surface {
                    AppNavigation()
                }
            }
        }
        if (!Places.isInitialized()){
            Places.initialize(applicationContext, "AIzaSyDLBJzqjTqNzeMtQMJoVtkBGqs5_kZZqfM")
        }
    }
}