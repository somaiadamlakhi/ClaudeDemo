package com.blueray.claudedemo.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "todos")
data class Todo(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String = "",
    val description: String = "",
    val isDone: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "MEDIUM") val priority: String = Priority.MEDIUM.name,
    @ColumnInfo(defaultValue = "NULL") val dueDate: Long? = null,
    @ColumnInfo(defaultValue = "0") val position: Long = 0L,
)
