package com.example.loanpredictionapp.ui.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.loanpredictionapp.R
import com.example.loanpredictionapp.domain.Education
import com.example.loanpredictionapp.ui.FormField
import com.example.loanpredictionapp.ui.FormOptions
import com.example.loanpredictionapp.ui.LoanEvent
import com.example.loanpredictionapp.ui.LoanUiState
import com.example.loanpredictionapp.ui.SubmitError
import com.example.loanpredictionapp.ui.theme.LoanCheckerTheme
import com.example.loanpredictionapp.ui.util.IndianGroupingTransformation
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(
    state: LoanUiState,
    onEvent: (LoanEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val form = state.form
    val editable = !state.isLoading

    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(stringResource(R.string.form_title)) }) },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // ---- Personal ----
            SectionHeader(stringResource(R.string.section_personal))

            DropdownField(
                label = stringResource(R.string.label_dependents),
                options = FormOptions.dependents,
                selected = form.dependents,
                onSelected = { onEvent(LoanEvent.DependentsChanged(it)) },
                optionLabel = { it.toString() },
                enabled = editable,
            )
            DropdownField(
                label = stringResource(R.string.label_education),
                options = Education.entries,
                selected = form.education,
                onSelected = { onEvent(LoanEvent.EducationChanged(it)) },
                optionLabel = { stringResource(it.labelRes) },
                enabled = editable,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.label_self_employed), style = MaterialTheme.typography.bodyLarge)
                Switch(
                    checked = form.selfEmployed,
                    onCheckedChange = { onEvent(LoanEvent.SelfEmployedChanged(it)) },
                    enabled = editable,
                )
            }

            // ---- Financial ----
            SectionHeader(stringResource(R.string.section_financial))

            MoneyField(FormField.INCOME, state, ImeAction.Next, onEvent)
            MoneyField(FormField.LOAN_AMOUNT, state, ImeAction.Next, onEvent)
            DropdownField(
                label = stringResource(R.string.label_loan_term),
                options = FormOptions.loanTerms,
                selected = form.loanTerm,
                onSelected = { onEvent(LoanEvent.LoanTermChanged(it)) },
                optionLabel = { it.toString() },
                enabled = editable,
            )
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(stringResource(R.string.label_cibil), style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = form.cibilScore.toString(),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Slider(
                    value = form.cibilScore.toFloat(),
                    onValueChange = { onEvent(LoanEvent.CibilChanged(it.roundToInt())) },
                    valueRange = FormOptions.CIBIL_MIN.toFloat()..FormOptions.CIBIL_MAX.toFloat(),
                    enabled = editable,
                )
            }

            // ---- Assets ----
            SectionHeader(stringResource(R.string.section_assets))

            MoneyField(FormField.RESIDENTIAL_ASSETS, state, ImeAction.Next, onEvent)
            MoneyField(FormField.COMMERCIAL_ASSETS, state, ImeAction.Next, onEvent)
            MoneyField(FormField.LUXURY_ASSETS, state, ImeAction.Next, onEvent)
            MoneyField(FormField.BANK_ASSETS, state, ImeAction.Done, onEvent)

            state.submitError?.let { ErrorCard(it) }

            // Single primary button. Taps while loading are ignored by the ViewModel.
            Button(
                onClick = { onEvent(LoanEvent.SubmitClicked) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                } else {
                    Text(stringResource(R.string.action_check))
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.padding(top = 8.dp),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun MoneyField(
    field: FormField,
    state: LoanUiState,
    imeAction: ImeAction,
    onEvent: (LoanEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val error = state.errors[field]
    OutlinedTextField(
        value = state.form.amount(field),
        onValueChange = { onEvent(LoanEvent.AmountChanged(field, it)) },
        modifier = modifier.fillMaxWidth(),
        enabled = !state.isLoading,
        label = { Text(stringResource(field.labelRes)) },
        singleLine = true,
        isError = error != null,
        supportingText = if (error != null) {
            { Text(error.asText(field)) }
        } else {
            null
        },
        visualTransformation = IndianGroupingTransformation,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = imeAction),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> DropdownField(
    label: String,
    options: List<T>,
    selected: T,
    onSelected: (T) -> Unit,
    optionLabel: @Composable (T) -> String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded && enabled,
        onExpandedChange = { if (enabled) expanded = it },
        modifier = modifier,
    ) {
        OutlinedTextField(
            value = optionLabel(selected),
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option)) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun ErrorCard(error: SubmitError, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        ),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.Warning, contentDescription = null)
            Text(stringResource(error.messageRes), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FormScreenPreview() {
    LoanCheckerTheme(dynamicColor = false) {
        FormScreen(
            state = LoanUiState(submitError = SubmitError.NETWORK),
            onEvent = {},
        )
    }
}
