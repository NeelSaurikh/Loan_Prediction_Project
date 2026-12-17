package com.example.loanpredictionapp.data.remote

import com.google.gson.annotations.SerializedName

/** Fields are nullable because Gson bypasses Kotlin null-safety; validated in the repository. */
data class LoanResponse(
    @SerializedName("loan_status") val loanStatus: String?,
    @SerializedName("approval_probability") val approvalProbability: Double?,
)
