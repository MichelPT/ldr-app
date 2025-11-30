package com.ldrconnect.app.ui.pairing

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun PairingScreen(
    onPairingComplete: () -> Unit,
    viewModel: PairingViewModel = hiltViewModel()
) {
    var showCodeEntry by remember { mutableStateOf(false) }
    var enteredCode by remember { mutableStateOf("") }
    
    val pairingState by viewModel.pairingState.collectAsState()
    
    LaunchedEffect(pairingState) {
        if (pairingState is PairingState.Paired) {
            onPairingComplete()
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Connect with Your Partner",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 32.dp),
            textAlign = TextAlign.Center
        )
        
        if (!showCodeEntry) {
            // Option to generate code
            Button(
                onClick = { viewModel.generateCode() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = pairingState !is PairingState.Loading
            ) {
                Text("Generate Pairing Code")
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedButton(
                onClick = { 
                    showCodeEntry = true
                    viewModel.resetState()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Enter Partner's Code")
            }
            
            // Show generated code
            if (pairingState is PairingState.CodeGenerated) {
                Spacer(modifier = Modifier.height(32.dp))
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Your Pairing Code:",
                            style = MaterialTheme.typography.titleMedium
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = (pairingState as PairingState.CodeGenerated).code,
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = "Share this code with your partner",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            // Code entry screen
            OutlinedTextField(
                value = enteredCode,
                onValueChange = { 
                    if (it.length <= 6 && it.all { char -> char.isDigit() }) {
                        enteredCode = it
                    }
                },
                label = { Text("Pairing Code") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Enter 6-digit code") }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = { viewModel.pairWithCode(enteredCode) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = pairingState !is PairingState.Loading && enteredCode.length == 6
            ) {
                if (pairingState is PairingState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Connect")
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            TextButton(
                onClick = {
                    showCodeEntry = false
                    enteredCode = ""
                    viewModel.resetState()
                }
            ) {
                Text("Back")
            }
        }
        
        // Error message
        if (pairingState is PairingState.Error) {
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = (pairingState as PairingState.Error).message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}
