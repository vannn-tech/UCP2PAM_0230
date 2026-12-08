package com.example.ucp2pam_0230

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ucp2pam_0230.ui.navigation.AppNavHost
import com.example.ucp2pam_0230.ui.theme.UCP2PAM_0230Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UCP2PAM_0230Theme {
                AppNavHost()
            }
        }
    }
}
