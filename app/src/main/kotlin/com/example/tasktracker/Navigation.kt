package com.example.tasktracker

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.tasktracker.data.InMemoryTaskRepository
import com.example.tasktracker.ui.detail.TaskDetailScreen
import com.example.tasktracker.ui.main.MainScreen
import com.example.tasktracker.ui.main.MainScreenViewModel

@Composable
fun MainNavigation(
  viewModel: MainScreenViewModel = viewModel { MainScreenViewModel(InMemoryTaskRepository()) },
) {
  val backStack = rememberNavBackStack(Main)

  NavDisplay(
    backStack = backStack,
    onBack = { backStack.removeLastOrNull() },
    entryProvider =
      entryProvider {
        entry<Main> {
          MainScreen(
            viewModel = viewModel,
            onItemClick = { navKey -> backStack.add(navKey) },
          )
        }
        entry<TaskDetail> { key ->
          TaskDetailScreen(
            taskId = key.taskId,
            viewModel = viewModel,
            onNavigateBack = { backStack.removeLastOrNull() },
          )
        }
      },
  )
}
