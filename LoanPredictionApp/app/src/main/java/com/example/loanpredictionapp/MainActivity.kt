package com.example.loanpredictionapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.loanpredictionapp.ui.LoanApp
import com.example.loanpredictionapp.ui.theme.LoanCheckerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LoanCheckerTheme {
                LoanApp()
            }
        }
    }
}
