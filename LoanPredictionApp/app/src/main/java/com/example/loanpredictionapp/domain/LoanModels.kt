package com.example.loanpredictionapp.domain

enum class Education(val apiValue: String) {
    GRADUATE("Graduate"),
    NOT_GRADUATE("Not Graduate"),
}

/** A validated loan application. Money values are plain rupee amounts. */
data class LoanApplication(
    val dependents: Int,
    val education: Education,
    val selfEmployed: Boolean,
    val annualIncome: Long,
    val loanAmount: Long,
    val loanTerm: Int,
    val cibilScore: Int,
    val residentialAssets: Long,
    val commercialAssets: Long,
    val luxuryAssets: Long,
    val bankAssets: Long,
)

enum class LoanStatus { APPROVED, REJECTED }

/**
 * @property approvalProbability always the probability of APPROVAL (0..1),
 * even when [status] is REJECTED.
 */
data class LoanPrediction(
    val status: LoanStatus,
    val approvalProbability: Double,
) {
    val isApproved: Boolean get() = status == LoanStatus.APPROVED
}
