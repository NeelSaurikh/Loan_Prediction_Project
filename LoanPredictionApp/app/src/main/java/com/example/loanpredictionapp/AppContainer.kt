package com.example.loanpredictionapp

import com.example.loanpredictionapp.data.LoanRepositoryImpl
import com.example.loanpredictionapp.data.remote.RetrofitClient
import com.example.loanpredictionapp.domain.LoanRepository

/** Minimal manual DI. Swap for Hilt/Koin later without touching the UI layer. */
object AppContainer {
    val loanRepository: LoanRepository by lazy { LoanRepositoryImpl(RetrofitClient.loanApi) }
}
