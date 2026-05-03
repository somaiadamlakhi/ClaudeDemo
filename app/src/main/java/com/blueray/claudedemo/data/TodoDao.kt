package com.blueray.claudedemo.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {
    @Query("SELECT * FROM todos ORDER BY position ASC, createdAt DESC")
    fun observeAll(): Flow<List<Todo>>

    @Query("SELECT * FROM todos ORDER BY position ASC, createdAt DESC")
    suspend fun getAll(): List<Todo>

    @Query("SELECT * FROM todos WHERE id = :id")
    suspend fun findById(id: Long): Todo?

    @Query("SELECT MIN(position) FROM todos")
    suspend fun minPosition(): Long?

    @Insert
    suspend fun insert(todo: Todo): Long

    @Update
    suspend fun update(todo: Todo)

    @Query("UPDATE todos SET isDone = :isDone WHERE id = :id")
    suspend fun setDone(id: Long, isDone: Boolean)

    @Query("UPDATE todos SET title = :title, description = :description, priority = :priority, dueDate = :dueDate WHERE id = :id")
    suspend fun updateContent(
        id: Long,
        title: String,
        description: String,
        priority: String,
        dueDate: Long?,
    )

    @Query("UPDATE todos SET position = :position WHERE id = :id")
    suspend fun setPosition(id: Long, position: Long)

    @Transaction
    suspend fun applyOrder(orderedIds: List<Long>) {
        orderedIds.forEachIndexed { index, id -> setPosition(id, index.toLong()) }
    }

    @Delete
    suspend fun delete(todo: Todo)

    @Query("DELETE FROM todos WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM todos WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)
}
