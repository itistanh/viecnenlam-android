package com.example.todolist.di

import android.content.Context
import androidx.room.Room
import com.example.todolist.data.local.db.AppDatabase
import com.example.todolist.data.local.dao.TaskDao
import com.example.todolist.data.local.dao.SubtaskDao
import com.example.todolist.data.local.dao.TaskListDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext app: Context): AppDatabase =
        Room.databaseBuilder(app, AppDatabase::class.java, "todo_db")
            .fallbackToDestructiveMigration().build()

    @Provides
    fun provideTaskDao(db: AppDatabase): TaskDao = db.taskDao()

    @Provides
    fun provideSubtaskDao(db: AppDatabase): SubtaskDao = db.subtaskDao()

    @Provides
    fun provideTaskListDao(db: AppDatabase): TaskListDao = db.taskListDao()
}
