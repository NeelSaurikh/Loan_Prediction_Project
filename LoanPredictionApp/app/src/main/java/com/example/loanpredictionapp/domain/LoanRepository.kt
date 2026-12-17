package com.example.loanpredictionapp.domain

interface LoanRepository {
    /** Failure is always a [LoanPredictionException]. */
    suspend fun predict(application: LoanApplication): Result<LoanPrediction>
}
