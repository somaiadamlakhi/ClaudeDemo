package com.blueray.claudedemo

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.blueray.claudedemo.data.Priority
import com.blueray.claudedemo.data.Todo
import com.blueray.claudedemo.data.TodoDao
import com.blueray.claudedemo.data.TodoDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TodoDaoTest {

    @get:Rule val instantExecutor = InstantTaskExecutorRule()

    private lateinit var db: TodoDatabase
    private lateinit var dao: TodoDao

    @Before fun setUp() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        db = Room.inMemoryDatabaseBuilder(context, TodoDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.todoDao()
    }

    @After fun tearDown() { db.close() }

    @Test fun insert_then_findById_returns_inserted_row() = runTest {
        val id = dao.insert(Todo(title = "A", priority = Priority.HIGH.name))
        val found = dao.findById(id)
        assertNotNull(found)
        assertEquals("A", found!!.title)
        assertEquals(Priority.HIGH.name, found.priority)
    }

    @Test fun observeAll_orders_by_position_then_createdAt_desc() = runTest {
        // position-tied: newest createdAt first
        dao.insert(Todo(title = "older", createdAt = 100, position = 0))
        dao.insert(Todo(title = "newer", createdAt = 200, position = 0))
        // explicit ordering wins over createdAt
        dao.insert(Todo(title = "first", createdAt = 50, position = -10))

        val titles = dao.observeAll().first().map { it.title }
        assertEquals(listOf("first", "newer", "older"), titles)
    }

    @Test fun setDone_toggles_persisted_value() = runTest {
        val id = dao.insert(Todo(title = "x"))
        dao.setDone(id, true)
        assertTrue(dao.findById(id)!!.isDone)
        dao.setDone(id, false)
        assertEquals(false, dao.findById(id)!!.isDone)
    }

    @Test fun updateContent_writes_all_editable_fields() = runTest {
        val id = dao.insert(Todo())
        dao.updateContent(id, "T", "D", Priority.LOW.name, 999L)
        val updated = dao.findById(id)!!
        assertEquals("T", updated.title)
        assertEquals("D", updated.description)
        assertEquals(Priority.LOW.name, updated.priority)
        assertEquals(999L, updated.dueDate)
    }

    @Test fun applyOrder_assigns_sequential_positions() = runTest {
        val a = dao.insert(Todo(title = "a"))
        val b = dao.insert(Todo(title = "b"))
        val c = dao.insert(Todo(title = "c"))

        dao.applyOrder(listOf(c, a, b))

        val ordered = dao.observeAll().first().map { it.title }
        assertEquals(listOf("c", "a", "b"), ordered)
    }

    @Test fun delete_removes_row() = runTest {
        val id = dao.insert(Todo(title = "gone"))
        dao.deleteById(id)
        assertNull(dao.findById(id))
    }

    @Test fun minPosition_returns_smallest_or_null_when_empty() = runTest {
        assertNull(dao.minPosition())
        dao.insert(Todo(position = 5))
        dao.insert(Todo(position = -3))
        dao.insert(Todo(position = 2))
        assertEquals(-3L, dao.minPosition())
    }
}
