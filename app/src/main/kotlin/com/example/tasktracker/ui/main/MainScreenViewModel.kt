package com.example.tasktracker.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tasktracker.data.InMemoryTaskRepository
import com.example.tasktracker.data.TaskFilter
import com.example.tasktracker.data.TaskItem
import com.example.tasktracker.data.TaskPriority
import com.example.tasktracker.data.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class TaskListUiState(
  val allTasks: List<TaskItem> = emptyList(),
  val filteredTasks: List<TaskItem> = emptyList(),
  val selectedFilter: TaskFilter = TaskFilter.ALL,
) {
  val totalCount: Int
    get() = allTasks.size

  val completedCount: Int
    get() = allTasks.count { it.isCompleted }

  val activeCount: Int
    get() = totalCount - completedCount

  val progress: Float
    get() = if (totalCount == 0) 0f else completedCount.toFloat() / totalCount.toFloat()
}

class MainScreenViewModel(
  private val repository: TaskRepository = InMemoryTaskRepository(),
) : ViewModel() {
  private val selectedFilter = MutableStateFlow(TaskFilter.ALL)

  val uiState: StateFlow<TaskListUiState> =
    combine(repository.tasks, selectedFilter) { tasks, filter ->
      val filtered =
        when (filter) {
          TaskFilter.ALL -> tasks
          TaskFilter.ACTIVE -> tasks.filter { !it.isCompleted }
          TaskFilter.COMPLETED -> tasks.filter { it.isCompleted }
        }
      TaskListUiState(
        allTasks = tasks,
        filteredTasks = filtered,
        selectedFilter = filter,
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue =
        TaskListUiState(
          allTasks = repository.tasks.value,
          filteredTasks = repository.tasks.value,
          selectedFilter = TaskFilter.ALL,
        ),
    )

  fun selectFilter(filter: TaskFilter) {
    selectedFilter.value = filter
  }

  fun addTask(title: String, note: String, priority: TaskPriority): Boolean {
    if (title.isBlank()) return false
    repository.addTask(title = title, note = note, priority = priority)
    return true
  }

  fun toggleTask(taskId: Long) {
    repository.toggleTask(taskId)
  }

  fun updatePriority(taskId: Long, priority: TaskPriority) {
    repository.updatePriority(taskId, priority)
  }

  fun deleteTask(taskId: Long): TaskItem? = repository.deleteTask(taskId)

  fun restoreTask(task: TaskItem) {
    repository.restoreTask(task)
  }
}
