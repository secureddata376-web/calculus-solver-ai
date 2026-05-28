package com.example.data

import android.content.Context
import androidx.room.Room
import com.example.data.db.AppDatabase
import com.example.data.db.MathProblemEntity
import kotlinx.coroutines.flow.Flow

class MathProblemRepository(context: Context) {
    private val db = Room.databaseBuilder(
        context.applicationContext,
        AppDatabase::class.java,
        "math_problems_db"
    ).fallbackToDestructiveMigration().build()

    private val dao = db.mathProblemDao()

    val allProblems: Flow<List<MathProblemEntity>> = dao.getAllProblems()

    suspend fun insert(problem: MathProblemEntity) {
        dao.insertProblem(problem)
    }

    suspend fun deleteById(id: Int) {
        dao.deleteProblemById(id)
    }

    suspend fun clearAll() {
        dao.clearHistory()
    }
}
