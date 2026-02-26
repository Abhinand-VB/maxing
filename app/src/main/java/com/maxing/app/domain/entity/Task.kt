package com.maxing.app.domain.entity

data class Task(
    val id: String,
    val title: String,
    val isDone: Boolean,
    val createdAt: Long
)
