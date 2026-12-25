package com.example.tasktracker.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicLong

interface TaskRepository {
  val tasks: StateFlow<List<TaskItem>>

  fun addTask(title: String, note: String, priority: TaskPriority): TaskItem

  fun toggleTask(taskId: Long)

  fun updatePriority(taskId: Long, priority: TaskPriority)

  fun deleteTask(taskId: Long): TaskItem?

  fun restoreTask(task: TaskItem)
}

class InMemoryTaskRepository(
  initialTasks: List<TaskItem> = defaultStarterTasks(),
) : TaskRepository {
  private val nextId = AtomicLong((initialTasks.maxOfOrNull { it.id } ?: 0L) + 1L)
  private val _tasks = MutableStateFlow(initialTasks)
  override val tasks: StateFlow<List<TaskItem>> = _tasks.asStateFlow()

  override fun addTask(title: String, note: String, priority: TaskPriority): TaskItem {
    val trimmedTitle = title.trim()
    val newTask =
      TaskItem(
        id = nextId.getAndIncrement(),
        title = trimmedTitle,
        note = note.trim(),
        priority = priority,
        isCompleted = false,
      )
    _tasks.update { current -> listOf(newTask) + current }
    return newTask
  }

  override fun toggleTask(taskId: Long) {
    _tasks.update { current ->
      current.map { task ->
        if (task.id == taskId) task.copy(isCompleted = !task.isCompleted) else task
      }
    }
  }

  override fun updatePriority(taskId: Long, priority: TaskPriority) {
    _tasks.update { current ->
      current.map { task ->
        if (task.id == taskId) task.copy(priority = priority) else task
      }
    }
  }

  override fun deleteTask(taskId: Long): TaskItem? {
    var removed: TaskItem? = null
    _tasks.update { current ->
      val target = current.firstOrNull { it.id == taskId }
      removed = target
      if (target == null) current else current.filterNot { it.id == taskId }
    }
    return removed
  }

  override fun restoreTask(task: TaskItem) {
    _tasks.update { current ->
      if (current.any { it.id == task.id }) current else listOf(task) + current
    }
  }

  companion object {
    fun defaultStarterTasks(): List<TaskItem> =
      listOf(
        TaskItem(
          id = 1L,
          title = "Explore Jetpack Compose UI",
          note = "Tap any task card to open its detail view and adjust its priority.",
          priority = TaskPriority.HIGH,
          isCompleted = false,
        ),
        TaskItem(
          id = 2L,
          title = "Add your first custom task",
          note = "Use the + New Task button at the bottom right to create an item.",
          priority = TaskPriority.MEDIUM,
          isCompleted = false,
        ),
        TaskItem(
          id = 3L,
          title = "Test completing a task",
          note = "Completed tasks update the progress bar and can be filtered.",
          priority = TaskPriority.LOW,
          isCompleted = true,
        ),
      )
  }
}
