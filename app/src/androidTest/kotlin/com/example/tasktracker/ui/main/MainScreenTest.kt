package com.example.tasktracker.ui.main

import androidx.activity.ComponentActivity
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.tasktracker.data.TaskFilter
import com.example.tasktracker.data.TaskItem
import com.example.tasktracker.data.TaskPriority
import com.example.tasktracker.ui.theme.ExampleAppTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** UI tests for [MainScreenContent]. */
class MainScreenTest {

  @get:Rule val composeTestRule = createAndroidComposeRule<ComponentActivity>()

  @Before
  fun setup() {
    composeTestRule.setContent {
      ExampleAppTheme {
        MainScreenContent(
          uiState =
            TaskListUiState(
              allTasks = FAKE_TASKS,
              filteredTasks = FAKE_TASKS,
              selectedFilter = TaskFilter.ALL,
            ),
          snackbarHostState = remember { SnackbarHostState() },
          onFilterSelected = {},
          onToggleTask = {},
          onTaskClick = {},
          onAddTask = { _, _, _ -> },
          onDeleteTask = {},
        )
      }
    }
  }

  @Test
  fun sampleTasks_areDisplayed() {
    FAKE_TASKS.forEach { task ->
      composeTestRule.onNodeWithText(task.title).assertExists()
    }
  }
}

private val FAKE_TASKS =
  listOf(
    TaskItem(id = 1L, title = "Sample Task 1", priority = TaskPriority.HIGH),
    TaskItem(id = 2L, title = "Sample Task 2", priority = TaskPriority.MEDIUM),
  )
