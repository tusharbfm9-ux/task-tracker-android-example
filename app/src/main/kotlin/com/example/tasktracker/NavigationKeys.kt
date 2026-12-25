package com.example.tasktracker

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Main : NavKey

@Serializable data class TaskDetail(val taskId: Long) : NavKey
