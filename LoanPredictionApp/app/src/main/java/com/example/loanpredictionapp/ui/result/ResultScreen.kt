package com.example.loanpredictionapp.ui.result

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.loanpredictionapp.R
import com.example.loanpredictionapp.domain.LoanPrediction
import com.example.loanpredictionapp.domain.LoanStatus
import com.example.loanpredictionapp.ui.theme.ApprovedDark
import com.example.loanpredictionapp.ui.theme.ApprovedLight
import com.example.loanpredictionapp.ui.theme.LoanCheckerTheme
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    prediction: LoanPrediction?,
    onEditDetails: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // After process death the ViewModel is empty; fall back to the form.
    if (prediction == null) {
        LaunchedEffect(Unit) { onEditDetails() }
        return
    }

    val colors = MaterialTheme.colorScheme
    val approved = if (isSystemInDarkTheme()) ApprovedDark else ApprovedLight

    val containerColor = if (prediction.isApproved) approved.container else colors.errorContainer
    val contentColor = if (prediction.isApproved) approved.onContainer else colors.onErrorContainer
    val accentColor = if (prediction.isApproved) approved.accent else colors.error

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.result_title)) },
                navigationIcon = {
                    IconButton(onClick = onEditDetails) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            StatusCard(
                approved = prediction.isApproved,
                containerColor = containerColor,
                contentColor = contentColor,
                accentColor = accentColor,
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.result_probability_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurfaceVariant,
                )
                Text(
                    text = formatPercent(prediction.approvalProbability),
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                )
                LinearProgressIndicator(
                    progress = { prediction.approvalProbability.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = accentColor,
                    trackColor = colors.surfaceVariant,
                )
            }

            Text(
                text = stringResource(R.string.result_explanation),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = stringResource(R.string.result_disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )

            Button(
                onClick = onEditDetails,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Text(stringResource(R.string.action_edit))
            }
        }
    }
}

@Composable
private fun StatusCard(
    approved: Boolean,
    containerColor: Color,
    contentColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor, contentColor = contentColor),
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(accentColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (approved) Icons.Filled.Check else Icons.Filled.Close,
                    contentDescription = null,
                    tint = Color.White,
                )
            }
            Text(
                text = stringResource(if (approved) R.string.result_approved else R.string.result_rejected),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

/** 0.9719 -> "97.2%" (one decimal place, per PRD). */
private fun formatPercent(probability: Double): String =
    String.format(Locale.getDefault(), "%.1f%%", probability * 100)

@Preview(showBackground = true)
@Composable
private fun ResultApprovedPreview() {
    LoanCheckerTheme(dynamicColor = false) {
        ResultScreen(LoanPrediction(LoanStatus.APPROVED, 0.9719), onEditDetails = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun ResultRejectedPreview() {
    LoanCheckerTheme(dynamicColor = false) {
        ResultScreen(LoanPrediction(LoanStatus.REJECTED, 0.021), onEditDetails = {})
    }
}
