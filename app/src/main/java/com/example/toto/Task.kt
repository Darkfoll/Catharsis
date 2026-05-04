package com.example.toto

data class Task(
    val id: Int,
    val title: String,
    val isCompleted: Boolean = false,
    val isDeleted: Boolean = false
    )