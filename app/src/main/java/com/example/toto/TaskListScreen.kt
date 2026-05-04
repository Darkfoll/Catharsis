package com.example.toto

import android.R.attr.title
import android.view.TouchDelegate
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.test.espresso.base.Default

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(

    onTaskClick:(Task)-> Unit = {},

    viewModel: TaskViewModel = viewModel()
){
    var showAddDialog by remember { mutableStateOf(false) }
    var newTaskTitle by remember {mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()
    var selectedTask by remember { mutableStateOf<Task?>(null) }
    Scaffold(
        topBar = {
            TopAppBar(
                title ={Text("Мои задачи")},
                actions = {
                    IconButton(
                        onClick = {viewModel.loadTasksFromNetwork()}
                    ){
                        Icon(Icons.Default.Refresh,contentDescription = "Обновить")
                    }
                    IconButton(
                        onClick = {viewModel.deleteCompletedTasks()}
                    ){
                        Icon(Icons.Default.Delete,contentDescription = "Удалить")
                    }
                }
            )
        },
       floatingActionButton = {
           FloatingActionButton(
               onClick = {showAddDialog = true}
           ) {
               Icon(Icons.Default.Add, contentDescription = "Add task")
           }
       },
        snackbarHost = {SnackbarHost(snackbarHostState)}
    ) {
        paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding((paddingValues))
        ){
          if(viewModel.isLoading.value){
              Box(
                  modifier = Modifier.fillMaxSize(),
                  contentAlignment = Alignment.Center
              ){
                  CircularProgressIndicator()
              }
          }
          else if(viewModel.tasks.isEmpty()){
              Column(
                  modifier = Modifier.fillMaxSize(),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.Center
              ) {
                  Icon(
                      imageVector = Icons.Default.CheckCircle,
                      contentDescription = null,
                      modifier = Modifier.size(64.dp),
                      tint = MaterialTheme.colorScheme.primary
                  )
                  Spacer(modifier= Modifier.height(16.dp))
                  Text(
                      text = "Нет задач",
                      fontSize = MaterialTheme.typography.titleLarge.fontSize,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                  Text(
                      text = "Нажмите + что бы добавить",
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
              }
          }
          else {
              LazyColumn(
                  state = listState,
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                  modifier = Modifier.fillMaxSize()
              ) {
                  items(
                      items = viewModel.tasks,
                      key = {task -> task.id}
                  ){ task ->
                      TaskItem(
                          task = task,
                          onToggle = {viewModel.toggleTaskCompletion(task)},
                          onDelete = {viewModel.deleteTask(task) },
                          onClick = { selectedTask = task }
                      )
                  }
              }
          }

        }
    }
    if(showAddDialog){
        AlertDialog(
            onDismissRequest = {showAddDialog = false},
            title = {Text(text = "New Task")},
            text = {
                OutlinedTextField(
                    value = newTaskTitle,
                    onValueChange = {newTaskTitle = it},
                    label = {Text(text  ="Task title")},
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newTaskTitle.isNotBlank()){
                            viewModel.addTask(newTaskTitle)
                            newTaskTitle = ""
                            showAddDialog = false
                        }
                    }
                ){
                    Text(text = "Add")
                }
            },
            dismissButton = {
                TextButton(onClick =  {showAddDialog = false }){
                    Text(text = "Cancel")
                }
            }
        )
    }
    selectedTask?.let { task ->
        TaskDetailScreen(
            task = task,
            onBack = { selectedTask = null },
            onDelete = {
                viewModel.deleteTask(task)
                selectedTask = null
            },
            onEdit = {

            }
        )
    }
}
@Composable
fun TaskItem(
    task: Task,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp , vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors =CardDefaults.cardColors(
            containerColor = if (task.isCompleted)
                MaterialTheme.colorScheme.secondaryContainer
            else
                MaterialTheme.colorScheme.surface
        )
    ){
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable{onClick()}
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ){
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = {onToggle()}
            )
            Spacer(modifier = Modifier.size(8.dp))

            Text(
                text = task.title,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDelete){
                Icon(
                    imageVector =  Icons.Default.Delete,
                    contentDescription = "Удалить"
                )
            }
        }
    }
}