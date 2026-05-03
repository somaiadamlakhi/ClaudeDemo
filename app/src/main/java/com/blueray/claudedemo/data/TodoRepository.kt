package com.blueray.claudedemo.data

import kotlinx.coroutines.flow.Flow

class TodoRepository(private val dao: TodoDao) {
    fun observeAll(): Flow<List<Todo>> = dao.observeAll()
    suspend fun findById(id: Long): Todo? = dao.findById(id)

    /** New items go to the top: position = (current min) - 1. */
    suspend fun create(): Long {
        val top = (dao.minPosition() ?: 0L) - 1L
        return dao.insert(Todo(position = top))
    }

    suspend fun setDone(id: Long, isDone: Boolean) = dao.setDone(id, isDone)

    suspend fun updateContent(
        id: Long,
        title: String,
        description: String,
        priority: Priority,
        dueDate: Long?,
    ) = dao.updateContent(id, title, description, priority.name, dueDate)

    suspend fun applyOrder(orderedIds: List<Long>) = dao.applyOrder(orderedIds)

    suspend fun delete(todo: Todo) = dao.delete(todo)
    suspend fun deleteById(id: Long) = dao.deleteById(id)
    suspend fun deleteByIds(ids: List<Long>) = dao.deleteByIds(ids)
    suspend fun restore(todo: Todo): Long = dao.insert(todo)
}
