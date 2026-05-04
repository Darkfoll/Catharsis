package com.example.toto

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotContextElement
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class TaskViewModel : ViewModel(){

    private val _tasks = mutableStateListOf<Task>()
    val tasks: SnapshotStateList<Task> = _tasks
    private var nextId = 1
    private val _isLoading = mutableStateOf(false)
    val isLoading = _isLoading
    //init блок - выполнение при создании ViewModel
    init{
        loadSampleTasks()
    }

    //Приватный метож длязагурзки тестовых данных
    private  fun loadSampleTasks(){
        // _tasks.addAll -добалвяем несколкьо задачв спис
        _tasks.addAll(
            // listOf - создаём спсок задач
            listOf(
                // Task(id = next Id++,...)-создаём задачу,nextId++ уведичивает ID
                // nextId++ означает : сначала используем значение , потом увеличиваем
                Task(id = nextId++, title = "Купить продукты",isCompleted = false),
                Task(id = nextId++, title = "Сделать домашнее задание",isCompleted = false),
                Task(id = nextId++, title = "Созвон маме",isCompleted = false),
                Task(id = nextId++, title = "Запис к врачю",isCompleted = false),
                Task(id = nextId++, title = "Прочиатть книгу",isCompleted = true),
            )
        )
    }
    //публич метод длядобав зад
    fun addTask(title: String){
        // title.isBlank() - проверяем не пстая лми стркоа
        if (title.isBlank()) return

        _tasks.add(0,Task(id = nextId++,title = title, isCompleted = false))
    }
    fun deleteTask(task:Task){
        _tasks.remove(task)
    }
    fun deleteCompletedTasks(){
        _tasks.removeAll{it.isCompleted}
    }

    fun loadTasksFromNetwork(){
        viewModelScope.launch {
            _isLoading.value = true
            delay(2000)
            _tasks.clear()
            _tasks.addAll(
                listOf(
                    Task(id = nextId++, title = "Задача из интернета 1",isCompleted = false),
                    Task(id = nextId++, title = "Задача из интернета 2",isCompleted = true),
                )
            )
            _isLoading.value = false

        }
    }

    fun toggleTaskCompletion(task: Task){
        val index = _tasks.indexOf(task)
        if(index!= -1){
            _tasks[index] = task.copy(isCompleted = !task.isCompleted)
        }
    }

    fun updateTask(updatedTask: Task){
        val index = _tasks.indexOfFirst { it.id == updatedTask.id }
        if(index != -1){
            _tasks[index] = updatedTask
        }
    }
}
