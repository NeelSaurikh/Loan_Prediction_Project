package com.example.loanpredictionapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.loanpredictionapp.AppContainer
import com.example.loanpredictionapp.domain.LoanPredictionException
import com.example.loanpredictionapp.domain.LoanRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoanViewModel(
    private val repository: LoanRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoanUiState())
    val uiState: StateFlow<LoanUiState> = _uiState.asStateFlow()

    private val _effects = Channel<LoanEffect>(Channel.BUFFERED)
    val effects: Flow<LoanEffect> = _effects.receiveAsFlow()

    fun onEvent(event: LoanEvent) {
        when (event) {
            is LoanEvent.DependentsChanged -> updateForm { it.copy(dependents = event.value) }
            is LoanEvent.EducationChanged -> updateForm { it.copy(education = event.value) }
            is LoanEvent.SelfEmployedChanged -> updateForm { it.copy(selfEmployed = event.value) }
            is LoanEvent.LoanTermChanged -> updateForm { it.copy(loanTerm = event.value) }
            is LoanEvent.CibilChanged -> updateForm {
                it.copy(cibilScore = event.value.coerceIn(FormOptions.CIBIL_MIN, FormOptions.CIBIL_MAX))
            }
            is LoanEvent.AmountChanged -> onAmountChanged(event.field, event.raw)
            LoanEvent.SubmitClicked -> submit()
        }
    }

    private fun onAmountChanged(field: FormField, raw: String) {
        val digits = raw.filter(Char::isDigit).take(MAX_DIGITS)
        // Avoid leading zeros ("05" -> "5") but keep a lone "0" (valid for assets).
        val sanitized = if (digits.length > 1) digits.trimStart('0').ifEmpty { "0" } else digits
        _uiState.update {
            it.copy(
                form = it.form.withAmount(field, sanitized),
                errors = it.errors - field,
            )
        }
    }

    private fun submit() {
        val current = _uiState.value
        if (current.isLoading) return // ignore repeated taps

        when (val result = LoanFormValidator.validate(current.form)) {
            is ValidationResult.Invalid ->
                _uiState.update { it.copy(errors = result.errors, submitError = null) }

            is ValidationResult.Valid -> {
                _uiState.update { it.copy(errors = emptyMap(), isLoading = true, submitError = null) }
                viewModelScope.launch {
                    repository.predict(result.application).fold(
                        onSuccess = { prediction ->
                            _uiState.update { it.copy(isLoading = false, prediction = prediction) }
                            _effects.send(LoanEffect.NavigateToResult)
                        },
                        onFailure = { error ->
                            _uiState.update { it.copy(isLoading = false, submitError = error.toSubmitError()) }
                        },
                    )
                }
            }
        }
    }

    private fun updateForm(transform: (LoanFormState) -> LoanFormState) {
        _uiState.update { it.copy(form = transform(it.form)) }
    }

    private fun Throwable.toSubmitError(): SubmitError = when (this) {
        is LoanPredictionException.Network -> SubmitError.NETWORK
        else -> SubmitError.SERVER
    }

    companion object {
        private const val MAX_DIGITS = 10 // keeps values safely inside Long

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { LoanViewModel(AppContainer.loanRepository) }
        }
    }
}
