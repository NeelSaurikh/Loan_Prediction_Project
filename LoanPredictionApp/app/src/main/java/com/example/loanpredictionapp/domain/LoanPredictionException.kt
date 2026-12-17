package com.example.loanpredictionapp.domain

/** Failure modes the UI cares about. Raw server text is never exposed. */
sealed class LoanPredictionException(cause: Throwable? = null) : Exception(cause) {
    /** No connectivity, unreachable server, or timeout. */
    class Network(cause: Throwable) : LoanPredictionException(cause)

    /** 400, 422, 5xx, or an unreadable / unexpected response body. */
    class Server(val httpCode: Int? = null, cause: Throwable? = null) : LoanPredictionException(cause)
}
