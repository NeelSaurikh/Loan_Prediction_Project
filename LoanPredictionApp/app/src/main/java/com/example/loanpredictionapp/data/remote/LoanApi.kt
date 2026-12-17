package com.example.loanpredictionapp.data.remote

import retrofit2.http.Body
import retrofit2.http.POST

interface LoanApi {
    @POST("predict")
    suspend fun predict(@Body request: LoanRequest): LoanResponse
}
