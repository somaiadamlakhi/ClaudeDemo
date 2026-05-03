package com.blueray.claudedemo.di

import com.blueray.claudedemo.data.TodoDatabase
import com.blueray.claudedemo.data.TodoRepository
import com.blueray.claudedemo.ui.details.TodoDetailsViewModel
import com.blueray.claudedemo.ui.list.TodoListViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { TodoDatabase.get(get()) }
    single { get<TodoDatabase>().todoDao() }
    single { TodoRepository(get()) }

    viewModel { TodoListViewModel(get()) }
    viewModel { (todoId: Long) -> TodoDetailsViewModel(get(), todoId) }
}
