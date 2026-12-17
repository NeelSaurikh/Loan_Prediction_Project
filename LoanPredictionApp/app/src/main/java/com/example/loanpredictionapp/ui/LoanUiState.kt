package com.example.loanpredictionapp.ui

import com.example.loanpredictionapp.domain.Education
import com.example.loanpredictionapp.domain.LoanPrediction

/** The six free-entry money fields. */
enum class FormField {
    INCOME,
    LOAN_AMOUNT,
    RESIDENTIAL_ASSETS,
    COMMERCIAL_ASSETS,
    LUXURY_ASSETS,
    BANK_ASSETS,
}

object FormOptions {
    val dependents: List<Int> = (0..5).toList()
    val loanTerms: List<Int> = (2..20 step 2).toList()
    const val CIBIL_MIN = 300
    const val CIBIL_MAX = 900
}

/** Raw form input. Money fields are kept as digit-only strings so partial input is representable. */
data class LoanFormState(
    val dependents: Int = 0,
    val education: Education = Education.GRADUATE,
    val selfEmployed: Boolean = false,
    val loanTerm: Int = 12,
    val cibilScore: Int = 700,
    val amounts: Map<FormField, String> = emptyMap(),
) {
    fun amount(field: FormField): String = amounts[field].orEmpty()
    fun withAmount(field: FormField, value: String): LoanFormState =
        copy(amounts = amounts + (field to value))
}

sealed interface FieldError {
    data object Empty : FieldError
    data object NotPositive : FieldError
    data class TooLarge(val max: Long) : FieldError
}

enum class SubmitError { NETWORK, SERVER }

data class LoanUiState(
    val form: LoanFormState = LoanFormState(),
    val errors: Map<FormField, FieldError> = emptyMap(),
    val isLoading: Boolean = false,
    val submitError: SubmitError? = null,
    val prediction: LoanPrediction? = null,
)

sealed interface LoanEvent {
    data class DependentsChanged(val value: Int) : LoanEvent
    data class EducationChanged(val value: Education) : LoanEvent
    data class SelfEmployedChanged(val value: Boolean) : LoanEvent
    data class LoanTermChanged(val value: Int) : LoanEvent
    data class CibilChanged(val value: Int) : LoanEvent
    data class AmountChanged(val field: FormField, val raw: String) : LoanEvent
    data object SubmitClicked : LoanEvent
}

/** One-shot effects (not part of persistent state). */
sealed interface LoanEffect {
    data object NavigateToResult : LoanEffect
}
