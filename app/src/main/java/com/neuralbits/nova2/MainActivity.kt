package com.neuralbits.nova2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.neuralbits.nova2.presentation.ui.SttScreen
import com.neuralbits.nova2.ui.theme.Nova2Theme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Nova2Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    SttScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

