package com.blueray.claudedemo.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.blueray.claudedemo.data.Todo
import com.blueray.claudedemo.data.TodoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TodoListViewModel(private val repo: TodoRepository) : ViewModel() {

    /**
     * Local override of the order — applied immediately on drag so the list
     * doesn't snap back while the DB write is in flight. Cleared once the DB
     * emits a list whose order matches the override.
     */
    private val orderOverride = MutableStateFlow<List<Long>?>(null)

    val todos: StateFlow<List<Todo>> = combine(repo.observeAll(), orderOverride) { dbList, override ->
        if (override == null) {
            dbList
        } else {
            val byId = dbList.associateBy { it.id }
            val reordered = override.mapNotNull { byId[it] }
            // If DB has caught up, the override matches dbList — clear it.
            if (reordered.map { it.id } == dbList.map { it.id }) {
                orderOverride.value = null
                dbList
            } else reordered
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun toggleDone(todo: Todo) {
        viewModelScope.launch { repo.setDone(todo.id, !todo.isDone) }
    }

    fun create(onCreated: (Long) -> Unit) {
        viewModelScope.launch {
            val id = repo.create()
            onCreated(id)
        }
    }

    fun delete(todo: Todo) {
        viewModelScope.launch { repo.delete(todo) }
    }

    fun restore(todo: Todo) {
        viewModelScope.launch { repo.restore(todo) }
    }

    private val _selectedIds = MutableStateFlow<Set<Long>>(emptySet())
    val selectedIds: StateFlow<Set<Long>> = _selectedIds.asStateFlow()

    private val _selectionMode = MutableStateFlow(false)
    val selectionMode: StateFlow<Boolean> = _selectionMode.asStateFlow()

    fun enterSelectionMode() { _selectionMode.value = true }

    fun toggleSelection(id: Long) {
        _selectionMode.value = true
        _selectedIds.value = _selectedIds.value.toMutableSet().apply {
            if (!add(id)) remove(id)
        }
    }

    fun selectAll() {
        _selectionMode.value = true
        _selectedIds.value = todos.value.map { it.id }.toSet()
    }

    fun clearSelection() {
        _selectedIds.value = emptySet()
        _selectionMode.value = false
    }

    fun deleteSelected() {
        val ids = _selectedIds.value.toList()
        if (ids.isEmpty()) return
        _selectedIds.value = emptySet()
        viewModelScope.launch { repo.deleteByIds(ids) }
    }

    fun move(fromIndex: Int, toIndex: Int) {
        val current = todos.value
        if (fromIndex !in current.indices || toIndex !in current.indices) return
        val reordered = current.toMutableList().apply { add(toIndex, removeAt(fromIndex)) }
        val newIds = reordered.map { it.id }
        orderOverride.value = newIds
        viewModelScope.launch { repo.applyOrder(newIds) }
    }
}
