package com.example.tasktracker.ui.main

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import com.example.tasktracker.R
import com.example.tasktracker.TaskDetail
import com.example.tasktracker.data.InMemoryTaskRepository
import com.example.tasktracker.data.TaskFilter
import com.example.tasktracker.data.TaskItem
import com.example.tasktracker.data.TaskPriority
import com.example.tasktracker.ui.theme.ExampleAppTheme
import kotlinx.coroutines.launch

@Composable
fun MainScreen(
  viewModel: MainScreenViewModel,
  onItemClick: (NavKey) -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  MainScreenContent(
    uiState = uiState,
    snackbarHostState = snackbarHostState,
    onFilterSelected = viewModel::selectFilter,
    onToggleTask = viewModel::toggleTask,
    onTaskClick = { taskId -> onItemClick(TaskDetail(taskId)) },
    onAddTask = { title, note, priority -> viewModel.addTask(title, note, priority) },
    onDeleteTask = { taskId ->
      val deleted = viewModel.deleteTask(taskId)
      if (deleted != null) {
        scope.launch {
          snackbarHostState.currentSnackbarData?.dismiss()
          val result =
            snackbarHostState.showSnackbar(
              message = "Deleted \"${deleted.title}\"",
              actionLabel = "Undo",
              duration = SnackbarDuration.Short,
            )
          if (result == SnackbarResult.ActionPerformed) {
            viewModel.restoreTask(deleted)
          }
        }
      }
    },
    modifier = modifier,
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MainScreenContent(
  uiState: TaskListUiState,
  snackbarHostState: SnackbarHostState,
  onFilterSelected: (TaskFilter) -> Unit,
  onToggleTask: (Long) -> Unit,
  onTaskClick: (Long) -> Unit,
  onAddTask: (title: String, note: String, priority: TaskPriority) -> Unit,
  onDeleteTask: (Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showAddDialog by rememberSaveable { mutableStateOf(false) }

  Scaffold(
    modifier = modifier,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      CenterAlignedTopAppBar(
        title = {
          Text(
            text = stringResource(R.string.app_name),
            fontWeight = FontWeight.SemiBold,
          )
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
          ),
      )
    },
    floatingActionButton = {
      ExtendedFloatingActionButton(
        onClick = { showAddDialog = true },
        icon = { Icon(Icons.Default.Add, contentDescription = null) },
        text = { Text("New Task") },
      )
    },
  ) { innerPadding ->
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .padding(horizontal = 16.dp),
    ) {
      Spacer(modifier = Modifier.height(16.dp))

      ProgressSummaryCard(
        completedCount = uiState.completedCount,
        totalCount = uiState.totalCount,
        progress = uiState.progress,
      )

      Spacer(modifier = Modifier.height(12.dp))

      FilterChipRow(
        selectedFilter = uiState.selectedFilter,
        allCount = uiState.totalCount,
        activeCount = uiState.activeCount,
        completedCount = uiState.completedCount,
        onFilterSelected = onFilterSelected,
      )

      Spacer(modifier = Modifier.height(8.dp))

      if (uiState.filteredTasks.isEmpty()) {
        EmptyTaskState(
          filter = uiState.selectedFilter,
          modifier = Modifier.fillMaxSize(),
        )
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(top = 4.dp, bottom = 96.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(items = uiState.filteredTasks, key = { it.id }) { task ->
            TaskItemCard(
              task = task,
              onToggle = { onToggleTask(task.id) },
              onClick = { onTaskClick(task.id) },
              onDelete = { onDeleteTask(task.id) },
            )
          }
        }
      }
    }
  }

  if (showAddDialog) {
    AddTaskDialog(
      onDismiss = { showAddDialog = false },
      onConfirm = { title, note, priority ->
        onAddTask(title, note, priority)
        showAddDialog = false
      },
    )
  }
}

@Composable
private fun ProgressSummaryCard(
  completedCount: Int,
  totalCount: Int,
  progress: Float,
  modifier: Modifier = Modifier,
) {
  ElevatedCard(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Daily Progress",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
        )
        Text(
          text = "$completedCount / $totalCount done",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Medium,
        )
      }
      Spacer(modifier = Modifier.height(10.dp))
      LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier.fillMaxWidth().height(8.dp),
      )
    }
  }
}

@Composable
private fun FilterChipRow(
  selectedFilter: TaskFilter,
  allCount: Int,
  activeCount: Int,
  completedCount: Int,
  onFilterSelected: (TaskFilter) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    TaskFilter.entries.forEach { filter ->
      val count =
        when (filter) {
          TaskFilter.ALL -> allCount
          TaskFilter.ACTIVE -> activeCount
          TaskFilter.COMPLETED -> completedCount
        }
      FilterChip(
        selected = selectedFilter == filter,
        onClick = { onFilterSelected(filter) },
        label = { Text("${filter.label} ($count)") },
      )
    }
  }
}

@Composable
private fun TaskItemCard(
  task: TaskItem,
  onToggle: () -> Unit,
  onClick: () -> Unit,
  onDelete: () -> Unit,
) {
  val containerColor by
    animateColorAsState(
      targetValue =
        if (task.isCompleted) {
          MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        } else {
          MaterialTheme.colorScheme.surfaceContainerLow
        },
      label = "taskCardColor",
    )

  Card(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = containerColor),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onToggle) {
        Icon(
          imageVector = if (task.isCompleted) Icons.Default.CheckCircle else Icons.Outlined.Circle,
          contentDescription = if (task.isCompleted) "Mark incomplete" else "Mark complete",
          tint =
            if (task.isCompleted) {
              MaterialTheme.colorScheme.primary
            } else {
              MaterialTheme.colorScheme.outline
            },
        )
      }

      Column(modifier = Modifier.weight(1f).padding(vertical = 2.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = task.title,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
            color =
              if (task.isCompleted) {
                MaterialTheme.colorScheme.onSurfaceVariant
              } else {
                MaterialTheme.colorScheme.onSurface
              },
            modifier = Modifier.weight(1f, fill = false),
          )
          PriorityBadge(priority = task.priority)
        }

        if (task.note.isNotBlank()) {
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = task.note,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Spacer(modifier = Modifier.width(4.dp))

      IconButton(onClick = onDelete) {
        Icon(
          imageVector = Icons.Default.DeleteOutline,
          contentDescription = "Delete task",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
internal fun PriorityBadge(priority: TaskPriority, modifier: Modifier = Modifier) {
  val (bgColor, textColor) =
    when (priority) {
      TaskPriority.HIGH -> Color(0xFFFFDAD6) to Color(0xFF93000A)
      TaskPriority.MEDIUM -> Color(0xFFFFECB3) to Color(0xFF7A4F01)
      TaskPriority.LOW -> Color(0xFFD7F5DD) to Color(0xFF14532D)
    }

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(6.dp),
    color = bgColor,
  ) {
    Text(
      text = priority.label,
      style = MaterialTheme.typography.labelSmall,
      color = textColor,
      fontWeight = FontWeight.SemiBold,
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
    )
  }
}

@Composable
private fun EmptyTaskState(filter: TaskFilter, modifier: Modifier = Modifier) {
  val message =
    when (filter) {
      TaskFilter.ALL -> "No tasks yet. Tap \"New Task\" to add one!"
      TaskFilter.ACTIVE -> "All caught up! No active tasks remaining."
      TaskFilter.COMPLETED -> "No completed tasks yet."
    }

  Box(modifier = modifier.padding(32.dp), contentAlignment = Alignment.Center) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Icon(
        imageVector = Icons.Default.TaskAlt,
        contentDescription = null,
        modifier = Modifier.size(56.dp),
        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
      )
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = message,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun AddTaskDialog(
  onDismiss: () -> Unit,
  onConfirm: (title: String, note: String, priority: TaskPriority) -> Unit,
) {
  var title by rememberSaveable { mutableStateOf("") }
  var note by rememberSaveable { mutableStateOf("") }
  var selectedPriority by rememberSaveable { mutableStateOf(TaskPriority.MEDIUM) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Create New Task") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Task title") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = note,
          onValueChange = { note = it },
          label = { Text("Note (optional)") },
          minLines = 2,
          maxLines = 4,
          modifier = Modifier.fillMaxWidth(),
        )
        Text(
          text = "Priority",
          style = MaterialTheme.typography.labelLarge,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          TaskPriority.entries.forEach { priority ->
            FilterChip(
              selected = selectedPriority == priority,
              onClick = { selectedPriority = priority },
              label = { Text(priority.label) },
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(title, note, selectedPriority) },
        enabled = title.isNotBlank(),
      ) {
        Text("Add")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel")
      }
    },
  )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MainScreenPreview() {
  val sampleTasks = InMemoryTaskRepository.defaultStarterTasks()
  ExampleAppTheme {
    MainScreenContent(
      uiState =
        TaskListUiState(
          allTasks = sampleTasks,
          filteredTasks = sampleTasks,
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
