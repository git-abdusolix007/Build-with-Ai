package com.example.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EvaluationDao {
    @Query("SELECT * FROM evaluations ORDER BY timestamp DESC")
    fun getAllEvaluations(): Flow<List<EvaluationEntity>>

    @Query("SELECT * FROM evaluations WHERE id = :id LIMIT 1")
    suspend fun getEvaluationById(id: Int): EvaluationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvaluation(evaluation: EvaluationEntity): Long

    @Query("DELETE FROM evaluations WHERE id = :id")
    suspend fun deleteEvaluationById(id: Int)

    @Query("DELETE FROM evaluations")
    suspend fun deleteAllEvaluations()
}
