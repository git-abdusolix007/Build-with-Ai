package com.example.database

import kotlinx.coroutines.flow.Flow

class EvaluationRepository(private val evaluationDao: EvaluationDao) {
    val allEvaluations: Flow<List<EvaluationEntity>> = evaluationDao.getAllEvaluations()

    suspend fun getEvaluationById(id: Int): EvaluationEntity? {
        return evaluationDao.getEvaluationById(id)
    }

    suspend fun insertEvaluation(evaluation: EvaluationEntity): Long {
        return evaluationDao.insertEvaluation(evaluation)
    }

    suspend fun deleteEvaluationById(id: Int) {
        evaluationDao.deleteEvaluationById(id)
    }

    suspend fun deleteAll() {
        evaluationDao.deleteAllEvaluations()
    }
}
