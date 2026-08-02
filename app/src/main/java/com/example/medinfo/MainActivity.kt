package com.example.medinfo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.medinfo.ui.navigation.MedInfoNavHost
import com.example.medinfo.ui.theme.MedInfoTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MedInfoTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MedInfoNavHost()
                }
            }
        }
    }
}
