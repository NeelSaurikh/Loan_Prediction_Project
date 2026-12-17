package com.example.loanpredictionapp.data.remote

import com.example.loanpredictionapp.domain.LoanApplication
import com.google.gson.annotations.SerializedName

/** Field names must match the backend contract exactly. */
data class LoanRequest(
    @SerializedName("no_of_dependents") val noOfDependents: Int,
    @SerializedName("education") val education: String,
    @SerializedName("self_employed") val selfEmployed: String,
    @SerializedName("income_annum") val incomeAnnum: Long,
    @SerializedName("loan_amount") val loanAmount: Long,
    @SerializedName("loan_term") val loanTerm: Int,
    @SerializedName("cibil_score") val cibilScore: Int,
    @SerializedName("residential_assets_value") val residentialAssetsValue: Long,
    @SerializedName("commercial_assets_value") val commercialAssetsValue: Long,
    @SerializedName("luxury_assets_value") val luxuryAssetsValue: Long,
    @SerializedName("bank_asset_value") val bankAssetValue: Long,
)

fun LoanApplication.toRequest(): LoanRequest = LoanRequest(
    noOfDependents = dependents,
    education = education.apiValue,
    selfEmployed = if (selfEmployed) "Yes" else "No",
    incomeAnnum = annualIncome,
    loanAmount = loanAmount,
    loanTerm = loanTerm,
    cibilScore = cibilScore,
    residentialAssetsValue = residentialAssets,
    commercialAssetsValue = commercialAssets,
    luxuryAssetsValue = luxuryAssets,
    bankAssetValue = bankAssets,
)
