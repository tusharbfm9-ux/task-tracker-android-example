package com.example.tasktracker.ui.main

import com.example.tasktracker.data.InMemoryTaskRepository
import com.example.tasktracker.data.TaskFilter
import com.example.tasktracker.data.TaskItem
import com.example.tasktracker.data.TaskPriority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainScreenViewModelTest {
  private val testDispatcher = StandardTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun addTask_validTitle_addsToTopOfList() = runTest {
    val repository = InMemoryTaskRepository(initialTasks = emptyList())
    val viewModel = MainScreenViewModel(repository)
    val job = backgroundScope.launch { viewModel.uiState.collect {} }

    val added = viewModel.addTask("Write Compose UI", "Include Material 3", TaskPriority.HIGH)
    advanceUntilIdle()

    assertTrue(added)
    assertEquals(1, viewModel.uiState.value.totalCount)
    assertEquals("Write Compose UI", viewModel.uiState.value.filteredTasks.first().title)
    assertEquals(TaskPriority.HIGH, viewModel.uiState.value.filteredTasks.first().priority)
    job.cancel()
  }

  @Test
  fun addTask_blankTitle_returnsFalseAndDoesNotAdd() = runTest {
    val repository = InMemoryTaskRepository(initialTasks = emptyList())
    val viewModel = MainScreenViewModel(repository)

    val added = viewModel.addTask("   ", "Ignored note", TaskPriority.LOW)
    advanceUntilIdle()

    assertFalse(added)
    assertEquals(0, viewModel.uiState.value.totalCount)
  }

  @Test
  fun toggleTaskAndFilter_updatesCountsAndFilteredTasks() = runTest {
    val initial =
      listOf(
        TaskItem(id = 1L, title = "Task 1", isCompleted = false),
        TaskItem(id = 2L, title = "Task 2", isCompleted = false),
      )
    val viewModel = MainScreenViewModel(InMemoryTaskRepository(initial))
    val job = backgroundScope.launch { viewModel.uiState.collect {} }

    viewModel.toggleTask(1L)
    viewModel.selectFilter(TaskFilter.COMPLETED)
    advanceUntilIdle()

    assertEquals(2, viewModel.uiState.value.totalCount)
    assertEquals(1, viewModel.uiState.value.completedCount)
    assertEquals(0.5f, viewModel.uiState.value.progress, 0.001f)
    assertEquals(listOf(1L), viewModel.uiState.value.filteredTasks.map { it.id })

    viewModel.selectFilter(TaskFilter.ACTIVE)
    advanceUntilIdle()
    assertEquals(listOf(2L), viewModel.uiState.value.filteredTasks.map { it.id })
    job.cancel()
  }

  @Test
  fun deleteAndRestoreTask_restoresDeletedItem() = runTest {
    val initial = listOf(TaskItem(id = 10L, title = "Temporary Task"))
    val viewModel = MainScreenViewModel(InMemoryTaskRepository(initial))
    val job = backgroundScope.launch { viewModel.uiState.collect {} }

    val deleted = viewModel.deleteTask(10L)
    advanceUntilIdle()
    assertNotNull(deleted)
    assertEquals(0, viewModel.uiState.value.totalCount)

    viewModel.restoreTask(deleted!!)
    advanceUntilIdle()
    assertEquals(1, viewModel.uiState.value.totalCount)
    assertEquals("Temporary Task", viewModel.uiState.value.allTasks.first().title)
    job.cancel()
  }

  @Test
  fun updatePriority_changesTaskPriority() = runTest {
    val initial = listOf(TaskItem(id = 5L, title = "Priority Task", priority = TaskPriority.LOW))
    val viewModel = MainScreenViewModel(InMemoryTaskRepository(initial))
    val job = backgroundScope.launch { viewModel.uiState.collect {} }

    viewModel.updatePriority(5L, TaskPriority.HIGH)
    advanceUntilIdle()

    assertEquals(TaskPriority.HIGH, viewModel.uiState.value.allTasks.first().priority)
    job.cancel()
  }
}
