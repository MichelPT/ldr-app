package com.ldrconnect.app.ui.prompts

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PromptsScreen(
    viewModel: PromptsViewModel = hiltViewModel()
) {
    val promptsState by viewModel.promptsState.collectAsState()
    var answer by remember { mutableStateOf("") }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Question of the Day") }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            if (promptsState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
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
                                text = "💭",
                                style = MaterialTheme.typography.displayMedium
                            )
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Text(
                                text = promptsState.todayPrompt?.question 
                                    ?: "What made you smile today?",
                                style = MaterialTheme.typography.headlineSmall,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    
                    if (!promptsState.hasAnswered) {
                        // Answer input
                        OutlinedTextField(
                            value = answer,
                            onValueChange = { answer = it },
                            label = { Text("Your Answer") },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 5,
                            minLines = 3
                        )
                        
                        Button(
                            onClick = {
                                if (answer.isNotBlank()) {
                                    viewModel.submitAnswer(answer)
                                    answer = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = answer.isNotBlank()
                        ) {
                            Text("Submit Answer")
                        }
                    } else {
                        // Show user's answer
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Your Answer:",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                val userAnswer = if (promptsState.todayPrompt?.userAAnswer != null) {
                                    promptsState.todayPrompt?.userAAnswer
                                } else {
                                    promptsState.todayPrompt?.userBAnswer
                                }
                                
                                Text(
                                    text = userAnswer ?: "",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                        
                        if (promptsState.partnerHasAnswered) {
                            // Show partner's answer
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                                )
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Partner's Answer:",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    val partnerAnswer = if (promptsState.todayPrompt?.userAAnswer != null 
                                        && promptsState.todayPrompt?.userBAnswer != null) {
                                        if (promptsState.todayPrompt?.userAAnswer == userAnswer) {
                                            promptsState.todayPrompt?.userBAnswer
                                        } else {
                                            promptsState.todayPrompt?.userAAnswer
                                        }
                                    } else {
                                        null
                                    }
                                    
                                    Text(
                                        text = partnerAnswer ?: "",
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "Waiting for your partner to answer...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}
