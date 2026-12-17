package com.example.loanpredictionapp.data

import com.example.loanpredictionapp.data.remote.LoanApi
import com.example.loanpredictionapp.data.remote.LoanResponse
import com.example.loanpredictionapp.data.remote.toRequest
import com.example.loanpredictionapp.domain.LoanApplication
import com.example.loanpredictionapp.domain.LoanPrediction
import com.example.loanpredictionapp.domain.LoanPredictionException
import com.example.loanpredictionapp.domain.LoanRepository
import com.example.loanpredictionapp.domain.LoanStatus
import com.google.gson.JsonParseException
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException

class LoanRepositoryImpl(
    private val api: LoanApi,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : LoanRepository {

    override suspend fun predict(application: LoanApplication): Result<LoanPrediction> =
        withContext(ioDispatcher) {
            try {
                Result.success(api.predict(application.toRequest()).toDomain())
            } catch (e: CancellationException) {
                throw e
            } catch (e: LoanPredictionException) {
                Result.failure(e)
            } catch (e: HttpException) {
                Result.failure(LoanPredictionException.Server(e.code(), e))
            } catch (e: IOException) { // includes timeouts and unreachable host
                Result.failure(LoanPredictionException.Network(e))
            } catch (e: JsonParseException) {
                Result.failure(LoanPredictionException.Server(cause = e))
            }
        }

    private fun LoanResponse.toDomain(): LoanPrediction {
        val status = when (loanStatus) {
            "Approved" -> LoanStatus.APPROVED
            "Rejected" -> LoanStatus.REJECTED
            else -> throw LoanPredictionException.Server()
        }
        val probability = approvalProbability ?: throw LoanPredictionException.Server()
        return LoanPrediction(status, probability.coerceIn(0.0, 1.0))
    }
}
