package com.blueray.claudedemo.ui.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.blueray.claudedemo.data.Priority
import com.blueray.claudedemo.data.TodoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

data class TodoDetailsUi(
    val loaded: Boolean = false,
    val title: String = "",
    val description: String = "",
    val priority: Priority = Priority.MEDIUM,
    val dueDate: Long? = null,
)

class TodoDetailsViewModel(
    private val repo: TodoRepository,
    private val todoId: Long,
) : ViewModel() {

    private val _ui = MutableStateFlow(TodoDetailsUi())
    val ui: StateFlow<TodoDetailsUi> = _ui.asStateFlow()

    init {
        viewModelScope.launch {
            val current = repo.findById(todoId)
            _ui.value = if (current != null) {
                TodoDetailsUi(
                    loaded = true,
                    title = current.title,
                    description = current.description,
                    priority = Priority.fromName(current.priority),
                    dueDate = current.dueDate,
                )
            } else TodoDetailsUi(loaded = true)
        }
        @OptIn(kotlinx.coroutines.FlowPreview::class)
        _ui
            .drop(1)
            .debounce(300)
            .onEach { state ->
                if (state.loaded) {
                    repo.updateContent(
                        id = todoId,
                        title = state.title,
                        description = state.description,
                        priority = state.priority,
                        dueDate = state.dueDate,
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun onTitleChange(value: String) { _ui.value = _ui.value.copy(title = value) }
    fun onDescriptionChange(value: String) { _ui.value = _ui.value.copy(description = value) }
    fun onPriorityChange(value: Priority) { _ui.value = _ui.value.copy(priority = value) }
    fun onDueDateChange(value: Long?) { _ui.value = _ui.value.copy(dueDate = value) }

    private var deleted = false

    fun saveNow() {
        if (deleted) return
        val s = _ui.value
        if (!s.loaded) return
        viewModelScope.launch {
            repo.updateContent(todoId, s.title, s.description, s.priority, s.dueDate)
        }
    }

    fun delete(onDeleted: () -> Unit) {
        deleted = true
        viewModelScope.launch {
            repo.deleteById(todoId)
            onDeleted()
        }
    }
}
