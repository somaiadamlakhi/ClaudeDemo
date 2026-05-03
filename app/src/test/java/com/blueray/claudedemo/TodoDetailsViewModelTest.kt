package com.blueray.claudedemo

import com.blueray.claudedemo.data.Priority
import com.blueray.claudedemo.data.Todo
import com.blueray.claudedemo.data.TodoDao
import com.blueray.claudedemo.data.TodoRepository
import com.blueray.claudedemo.ui.details.TodoDetailsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TodoDetailsViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test fun `edits are persisted after debounce`() = runTest(dispatcher) {
        val dao = FakeDao(initial = Todo(id = 1, title = "old", description = ""))
        val vm = TodoDetailsViewModel(TodoRepository(dao), todoId = 1)
        advanceUntilIdle()

        vm.onTitleChange("new title")
        vm.onPriorityChange(Priority.HIGH)
        advanceTimeBy(350)
        advanceUntilIdle()

        val saved = dao.findById(1)!!
        assertEquals("new title", saved.title)
        assertEquals(Priority.HIGH.name, saved.priority)
    }

    @Test fun `saveNow flushes immediately`() = runTest(dispatcher) {
        val dao = FakeDao(initial = Todo(id = 1, title = "old", description = ""))
        val vm = TodoDetailsViewModel(TodoRepository(dao), todoId = 1)
        advanceUntilIdle()

        vm.onTitleChange("flushed")
        vm.onDueDateChange(123456L)
        vm.saveNow()
        advanceUntilIdle()

        val saved = dao.findById(1)!!
        assertEquals("flushed", saved.title)
        assertEquals(123456L, saved.dueDate)
    }

    private class FakeDao(initial: Todo) : TodoDao {
        private val store = mutableMapOf(initial.id to initial)
        override fun observeAll(): Flow<List<Todo>> = flowOf(store.values.toList())
        override suspend fun getAll(): List<Todo> = store.values.toList()
        override suspend fun findById(id: Long): Todo? = store[id]
        override suspend fun minPosition(): Long? = store.values.minOfOrNull { it.position }
        override suspend fun insert(todo: Todo): Long {
            val id = if (todo.id == 0L) (store.keys.maxOrNull() ?: 0L) + 1 else todo.id
            store[id] = todo.copy(id = id); return id
        }
        override suspend fun update(todo: Todo) { store[todo.id] = todo }
        override suspend fun setDone(id: Long, isDone: Boolean) {
            store[id]?.let { store[id] = it.copy(isDone = isDone) }
        }
        override suspend fun updateContent(
            id: Long, title: String, description: String, priority: String, dueDate: Long?,
        ) {
            store[id]?.let {
                store[id] = it.copy(
                    title = title, description = description,
                    priority = priority, dueDate = dueDate
                )
            }
        }
        override suspend fun setPosition(id: Long, position: Long) {
            store[id]?.let { store[id] = it.copy(position = position) }
        }
        override suspend fun delete(todo: Todo) { store.remove(todo.id) }
        override suspend fun deleteById(id: Long) { store.remove(id) }
        override suspend fun deleteByIds(ids: List<Long>) { ids.forEach { store.remove(it) } }
    }
}
