package com.example.datmoccoffee

import android.os.Bundle
import androidx.activity.viewModels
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
    private val session: AuthViewModel by viewModels()

    private fun receiveTable(intent: android.content.Intent) {
        val link = intent.data ?: return
        if (link.scheme == "datmoc" && link.host == "table") {
            session.requestedTable = link.lastPathSegment?.takeIf { it.matches(Regex("T[0-9]{2}")) }
            intent.data = null
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        receiveTable(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        receiveTable(intent)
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