package com.example.loanpredictionapp.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.loanpredictionapp.ui.form.FormScreen
import com.example.loanpredictionapp.ui.result.ResultScreen

private object Routes {
    const val FORM = "form"
    const val RESULT = "result"
}

/**
 * App root. The ViewModel is scoped to the Activity, so form input survives rotation
 * and is shared between the Form and Result destinations ("Edit details" keeps all values).
 */
@Composable
fun LoanApp(
    viewModel: LoanViewModel = viewModel(factory = LoanViewModel.Factory),
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                LoanEffect.NavigateToResult ->
                    navController.navigate(Routes.RESULT) { launchSingleTop = true }
            }
        }
    }

    NavHost(navController = navController, startDestination = Routes.FORM) {
        composable(Routes.FORM) {
            FormScreen(state = uiState, onEvent = viewModel::onEvent)
        }
        composable(Routes.RESULT) {
            ResultScreen(
                prediction = uiState.prediction,
                onEditDetails = { navController.popBackStack() },
            )
        }
    }
}
