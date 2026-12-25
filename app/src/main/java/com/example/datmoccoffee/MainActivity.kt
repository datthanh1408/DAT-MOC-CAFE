package com.example.datmoccoffee

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.datmoccoffee.core.designsystem.theme.DatMocCoffeeTheme
import com.example.datmoccoffee.core.navigation.DatMocNavGraph
import com.example.datmoccoffee.feature.auth.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val authViewModel: AuthViewModel = hiltViewModel()
            val isDarkMode by authViewModel.isDarkMode.collectAsState()

            DatMocCoffeeTheme(darkTheme = isDarkMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    DatMocNavGraph(authViewModel = authViewModel)
                }
            }
        }
    }
}