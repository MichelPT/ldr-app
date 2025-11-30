package com.ldrconnect.app.ui.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ldrconnect.app.data.repository.PairingRepository
import com.ldrconnect.app.data.repository.TasksRepository
import com.ldrconnect.app.utils.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TasksViewModel @Inject constructor(
    private val tasksRepository: TasksRepository,
    private val pairingRepository: PairingRepository
) : ViewModel() {
    
    private val _tasksState = MutableStateFlow(TasksState())
    val tasksState: StateFlow<TasksState> = _tasksState.asStateFlow()
    
    private var pairId: String? = null
    
    init {
        viewModelScope.launch {
            pairId = pairingRepository.getCurrentPairId()
            pairId?.let { id ->
                tasksRepository.getTasks(id).collect { tasks ->
                    _tasksState.update { it.copy(tasks = tasks, isLoading = false) }
                }
            }
        }
    }
    
    fun addTask(text: String, assignedTo: String? = null) {
        val currentPairId = pairId ?: return
        
        viewModelScope.launch {
            when (tasksRepository.addTask(currentPairId, text, assignedTo)) {
                is Result.Error -> {
                    _tasksState.update { it.copy(error = "Failed to add task") }
                }
                else -> {}
            }
        }
    }
    
    fun toggleTask(taskId: String, done: Boolean) {
        val currentPairId = pairId ?: return
        
        viewModelScope.launch {
            tasksRepository.toggleTaskDone(currentPairId, taskId, done)
        }
    }
    
    fun deleteTask(taskId: String) {
        val currentPairId = pairId ?: return
        
        viewModelScope.launch {
            tasksRepository.deleteTask(currentPairId, taskId)
        }
    }
    
    fun clearError() {
        _tasksState.update { it.copy(error = null) }
    }
}
