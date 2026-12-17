package com.example.loanpredictionapp.ui.form

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.loanpredictionapp.R
import com.example.loanpredictionapp.domain.Education
import com.example.loanpredictionapp.ui.FieldError
import com.example.loanpredictionapp.ui.FormField
import com.example.loanpredictionapp.ui.SubmitError
import com.example.loanpredictionapp.ui.util.groupIndian

@get:StringRes
val FormField.labelRes: Int
    get() = when (this) {
        FormField.INCOME -> R.string.label_income
        FormField.LOAN_AMOUNT -> R.string.label_loan_amount
        FormField.RESIDENTIAL_ASSETS -> R.string.label_residential
        FormField.COMMERCIAL_ASSETS -> R.string.label_commercial
        FormField.LUXURY_ASSETS -> R.string.label_luxury
        FormField.BANK_ASSETS -> R.string.label_bank
    }

@get:StringRes
val FormField.nounRes: Int
    get() = when (this) {
        FormField.INCOME -> R.string.noun_income
        FormField.LOAN_AMOUNT -> R.string.noun_loan_amount
        FormField.RESIDENTIAL_ASSETS -> R.string.noun_residential
        FormField.COMMERCIAL_ASSETS -> R.string.noun_commercial
        FormField.LUXURY_ASSETS -> R.string.noun_luxury
        FormField.BANK_ASSETS -> R.string.noun_bank
    }

@get:StringRes
val Education.labelRes: Int
    get() = when (this) {
        Education.GRADUATE -> R.string.education_graduate
        Education.NOT_GRADUATE -> R.string.education_not_graduate
    }

@get:StringRes
val SubmitError.messageRes: Int
    get() = when (this) {
        SubmitError.NETWORK -> R.string.error_network
        SubmitError.SERVER -> R.string.error_server
    }

@Composable
fun FieldError.asText(field: FormField): String = when (this) {
    FieldError.Empty -> stringResource(R.string.error_required, stringResource(field.nounRes))
    FieldError.NotPositive -> stringResource(R.string.error_not_positive)
    is FieldError.TooLarge -> stringResource(R.string.error_too_large, max.toString().groupIndian())
}
