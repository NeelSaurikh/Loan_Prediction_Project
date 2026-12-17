package com.example.loanpredictionapp.ui

import com.example.loanpredictionapp.domain.LoanApplication

sealed interface ValidationResult {
    data class Valid(val application: LoanApplication) : ValidationResult
    data class Invalid(val errors: Map<FormField, FieldError>) : ValidationResult
}

/** Pure Kotlin so it is trivially unit-testable. Ranges come from the PRD (training data). */
object LoanFormValidator {
    const val MAX_INCOME = 9_900_000L
    const val MAX_LOAN_AMOUNT = 39_500_000L

    fun validate(form: LoanFormState): ValidationResult {
        val errors = mutableMapOf<FormField, FieldError>()

        fun amount(field: FormField, mustBePositive: Boolean, max: Long? = null): Long {
            val value = form.amount(field).toLongOrNull()
            when {
                value == null -> errors[field] = FieldError.Empty
                mustBePositive && value <= 0L -> errors[field] = FieldError.NotPositive
                max != null && value > max -> errors[field] = FieldError.TooLarge(max)
            }
            return value ?: 0L
        }

        val income = amount(FormField.INCOME, mustBePositive = true, max = MAX_INCOME)
        val loan = amount(FormField.LOAN_AMOUNT, mustBePositive = true, max = MAX_LOAN_AMOUNT)
        val residential = amount(FormField.RESIDENTIAL_ASSETS, mustBePositive = false)
        val commercial = amount(FormField.COMMERCIAL_ASSETS, mustBePositive = false)
        val luxury = amount(FormField.LUXURY_ASSETS, mustBePositive = false)
        val bank = amount(FormField.BANK_ASSETS, mustBePositive = false)

        if (errors.isNotEmpty()) return ValidationResult.Invalid(errors)

        return ValidationResult.Valid(
            LoanApplication(
                dependents = form.dependents,
                education = form.education,
                selfEmployed = form.selfEmployed,
                annualIncome = income,
                loanAmount = loan,
                loanTerm = form.loanTerm,
                cibilScore = form.cibilScore,
                residentialAssets = residential,
                commercialAssets = commercial,
                luxuryAssets = luxury,
                bankAssets = bank,
            ),
        )
    }
}
