package com.example.data.db

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.data.api.RetrofitClient
import com.example.data.api.SolutionStep
import com.squareup.moshi.Types
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "math_problems")
data class MathProblemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val detectedProblem: String,
    val problemType: String,
    val solution: String,
    val steps: List<SolutionStep>,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface MathProblemDao {
    @Query("SELECT * FROM math_problems ORDER BY timestamp DESC")
    fun getAllProblems(): Flow<List<MathProblemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProblem(problem: MathProblemEntity)

    @Query("DELETE FROM math_problems WHERE id = :id")
    suspend fun deleteProblemById(id: Int)

    @Query("DELETE FROM math_problems")
    suspend fun clearHistory()
}

class SolutionStepConverters {
    private val moshi = RetrofitClient.moshiInstance
    private val type = Types.newParameterizedType(List::class.java, SolutionStep::class.java)
    private val adapter = moshi.adapter<List<SolutionStep>>(type)

    @TypeConverter
    fun fromString(value: String?): List<SolutionStep>? {
        return value?.let { adapter.fromJson(it) }
    }

    @TypeConverter
    fun fromList(list: List<SolutionStep>?): String? {
        return list?.let { adapter.toJson(it) }
    }
}

@Database(entities = [MathProblemEntity::class], version = 1, exportSchema = false)
@TypeConverters(SolutionStepConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun mathProblemDao(): MathProblemDao
}
