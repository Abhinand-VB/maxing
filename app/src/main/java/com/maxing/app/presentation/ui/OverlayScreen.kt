package com.maxing.app.presentation.ui

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.maxing.app.presentation.MainActivity
import com.maxing.app.presentation.viewmodel.SessionViewModel
import com.maxing.app.presentation.viewmodel.SettingsViewModel
import com.maxing.app.presentation.viewmodel.TaskViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun OverlayScreen(
    onClose: () -> Unit,
    onCollapse: () -> Unit,
    taskViewModel: TaskViewModel = viewModel(),
    settingsViewModel: SettingsViewModel = viewModel(),
    sessionViewModel: SessionViewModel = viewModel()
) {
    val tasks by taskViewModel.tasks.collectAsState()
    val settings by settingsViewModel.settings.collectAsState()
    val session by sessionViewModel.sessionState.collectAsState()
    val context = LocalContext.current
    var newTaskTitle by remember { mutableStateOf("") }
    var userInteracted by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(settings.collapseAfterSeconds, userInteracted) {
        if (!userInteracted && settings.collapseAfterSeconds > 0) {
            delay(settings.collapseAfterSeconds * 1000L)
            onCollapse()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable { userInteracted = true }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp)
                .windowInsetsPadding(WindowInsets.systemBars)
                .imePadding()
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Maxing",
                    fontSize = 28.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row {
                    IconButton(onClick = {
                        userInteracted = true
                        val intent = Intent(context, MainActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                            putExtra("navigate_to", "Settings")
                        }
                        context.startActivity(intent)
                        onClose()
                    }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }
            }

            // Pause/Resume action
            Button(
                onClick = { 
                    userInteracted = true
                    if (session.isPaused) {
                        sessionViewModel.resumeReminders()
                    } else {
                        sessionViewModel.pauseReminders()
                    }
                    onClose()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (session.isPaused) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                )
            ) {
                Text(if (session.isPaused) "Resume Reminders" else "Pause until next unlock")
            }

            // Task List
            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                items(tasks) { task ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = task.isDone,
                            onCheckedChange = { 
                                userInteracted = true
                                taskViewModel.toggleTaskDone(task) 
                            }
                        )
                        Text(
                            text = task.title,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 8.dp)
                        )
                        IconButton(onClick = { 
                            userInteracted = true
                            taskViewModel.deleteTask(task.id) 
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                    }
                }
            }

            // Add Task
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newTaskTitle,
                    onValueChange = { 
                        userInteracted = true
                        newTaskTitle = it 
                    },
                    modifier = Modifier.weight(1f),
                    label = { Text("New Task") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        userInteracted = true
                        if (newTaskTitle.isNotBlank()) {
                            taskViewModel.addTask(newTaskTitle)
                            newTaskTitle = ""
                        }
                    }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add")
                }
            }
        }
    }
}
