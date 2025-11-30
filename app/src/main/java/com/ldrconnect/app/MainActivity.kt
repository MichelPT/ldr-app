package com.ldrconnect.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.ldrconnect.app.ui.auth.AuthState
import com.ldrconnect.app.ui.auth.AuthViewModel
import com.ldrconnect.app.ui.navigation.AppNavigation
import com.ldrconnect.app.ui.theme.LDRConnectTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    private val authViewModel: AuthViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val initialScreen = intent.getStringExtra("openScreen")
        
        setContent {
            LDRConnectTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val authState by authViewModel.authState.collectAsState()
                    
                    val isPaired = remember(authState) {
                        if (authState is AuthState.Authenticated) {
                            (authState as AuthState.Authenticated).user.pairedWith != null
                        } else {
                            false
                        }
                    }
                    
                    AppNavigation(
                        authState = authState,
                        isPaired = isPaired,
                        initialScreen = initialScreen
                    )
                }
            }
        }
    }
}
