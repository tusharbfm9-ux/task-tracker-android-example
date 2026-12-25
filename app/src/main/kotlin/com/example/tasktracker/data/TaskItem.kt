package com.example.tasktracker.data

enum class TaskPriority(val label: String) {
  LOW("Low"),
  MEDIUM("Medium"),
  HIGH("High"),
}

enum class TaskFilter(val label: String) {
  ALL("All"),
  ACTIVE("Active"),
  COMPLETED("Completed"),
}

data class TaskItem(
  val id: Long,
  val title: String,
  val note: String = "",
  val priority: TaskPriority = TaskPriority.MEDIUM,
  val isCompleted: Boolean = false,
)
