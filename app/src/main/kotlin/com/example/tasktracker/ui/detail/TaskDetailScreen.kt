package com.example.tasktracker.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tasktracker.data.TaskItem
import com.example.tasktracker.data.TaskPriority
import com.example.tasktracker.ui.main.MainScreenViewModel
import com.example.tasktracker.ui.main.PriorityBadge
import com.example.tasktracker.ui.theme.ExampleAppTheme

@Composable
fun TaskDetailScreen(
  taskId: Long,
  viewModel: MainScreenViewModel,
  onNavigateBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val task = uiState.allTasks.firstOrNull { it.id == taskId }

  TaskDetailContent(
    task = task,
    onNavigateBack = onNavigateBack,
    onToggleComplete = { viewModel.toggleTask(taskId) },
    onPriorityChange = { priority -> viewModel.updatePriority(taskId, priority) },
    onDelete = {
      viewModel.deleteTask(taskId)
      onNavigateBack()
    },
    modifier = modifier,
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TaskDetailContent(
  task: TaskItem?,
  onNavigateBack: () -> Unit,
  onToggleComplete: () -> Unit,
  onPriorityChange: (TaskPriority) -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Scaffold(
    modifier = modifier,
    topBar = {
      TopAppBar(
        title = { Text("Task Details") },
        navigationIcon = {
          IconButton(onClick = onNavigateBack) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
            )
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
          ),
      )
    },
  ) { innerPadding ->
    if (task == null) {
      Box(
        modifier = Modifier.fillMaxSize().padding(innerPadding),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "Task not found.",
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      return@Scaffold
    }

    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            PriorityBadge(priority = task.priority)
            Text(
              text = if (task.isCompleted) "Completed" else "In Progress",
              style = MaterialTheme.typography.labelLarge,
              color =
                if (task.isCompleted) {
                  MaterialTheme.colorScheme.primary
                } else {
                  MaterialTheme.colorScheme.secondary
                },
              fontWeight = FontWeight.SemiBold,
            )
          }

          Text(
            text = task.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
          )

          Text(
            text = task.note.ifBlank { "No additional notes added for this task." },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Update Priority",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          TaskPriority.entries.forEach { priority ->
            FilterChip(
              selected = task.priority == priority,
              onClick = { onPriorityChange(priority) },
              label = { Text(priority.label) },
            )
          }
        }
      }

      Spacer(modifier = Modifier.weight(1f))

      Button(
        onClick = onToggleComplete,
        modifier = Modifier.fillMaxWidth().height(50.dp),
      ) {
        Icon(
          imageVector = if (task.isCompleted) Icons.Outlined.Circle else Icons.Default.CheckCircle,
          contentDescription = null,
          modifier = Modifier.padding(end = 8.dp),
        )
        Text(if (task.isCompleted) "Mark as Active" else "Mark as Completed")
      }

      OutlinedButton(
        onClick = onDelete,
        modifier = Modifier.fillMaxWidth().height(50.dp),
      ) {
        Icon(
          imageVector = Icons.Default.DeleteOutline,
          contentDescription = null,
          modifier = Modifier.padding(end = 8.dp),
        )
        Text("Delete Task")
      }
    }
  }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TaskDetailPreview() {
  ExampleAppTheme {
    TaskDetailContent(
      task =
        TaskItem(
          id = 1L,
          title = "Explore Jetpack Compose UI",
          note = "Tap any task card to open its detail view and adjust its priority.",
          priority = TaskPriority.HIGH,
          isCompleted = false,
        ),
      onNavigateBack = {},
      onToggleComplete = {},
      onPriorityChange = {},
      onDelete = {},
    )
  }
}
