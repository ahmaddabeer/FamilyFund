
package com.example.familyfund.data.repository

import android.os.Build
import androidx.annotation.RequiresApi
import com.example.familyfund.data.remote.FirebasePaymentDataSource
import com.example.familyfund.model.PaymentRequestModel
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import javax.inject.Inject

class PaymentRepository @Inject constructor(
    private val remote: FirebasePaymentDataSource
) {

    companion object {
        const val STATUS_REJECT = "Reject"
        const val STATUS_OLD_REJECT = "Rejected"
        const val STATUS_COMPLETE = "Complete"
        const val STATUS_VERIFYING = "Verification in progress."
    }

    // Member submits payment notification
    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun submitRequest(request: PaymentRequestModel) {

        val month = YearMonth.now().toString()

        // Get all requests of this member for current month
        val existingRequests = remote.getMemberRequests(
            month,
            request.memberId
        )

        // Find rejected request specifically
        val rejectedRequest = existingRequests.firstOrNull { (_, model) ->
            model.status == STATUS_REJECT ||
                    model.status == STATUS_OLD_REJECT
        }

        if (rejectedRequest != null) {

            val (requestKey, _) = rejectedRequest

            // Update the same Firebase request
            remote.updateRequest(
                month,
                requestKey,
                mapOf(
                    "status" to STATUS_VERIFYING,
                    "message" to request.message,
                    "createdAt" to System.currentTimeMillis()
                )
            )

            return
        }

        // If any request already exists, do not create another one
        if (existingRequests.isNotEmpty()) {
            return
        }

        // First-time request only
        remote.saveRequest(
            month,
            request.copy(
                status = STATUS_VERIFYING
            )
        )
    }

    // Get all payment requests
    fun getAllPaymentRequest(
        onResult: (List<PaymentRequestModel>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        remote.observeAllRequests(
            onResult,
            onError
        )
    }

    // Get current month's requests
    @RequiresApi(Build.VERSION_CODES.O)
    fun getPaymentRequest(
        onResult: (List<PaymentRequestModel>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        remote.observeMonthRequests(
            YearMonth.now().toString(),
            onResult,
            onError
        )
    }

    // Admin updates payment status
    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun updatePaymentRequestStatus(
        memberId: String,
        status: String,
        message: String
    ) {

        val updates = when (status) {

            STATUS_COMPLETE -> mapOf(
                "status" to STATUS_COMPLETE
            )

            STATUS_REJECT -> mapOf(
                "status" to STATUS_REJECT,
                "message" to message
            )

            else -> return
        }

        remote.updateStatusForMember(
            YearMonth.now().toString(),
            memberId,
            updates
        )
    }

    // Get available months
    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun getAvailableMonths(): List<String> {

        return remote.getMonthKeys()
            .sortedDescending()
            .map { month ->

                YearMonth.parse(month)
                    .atDay(1)
                    .atStartOfDay(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli()
                    .toString()
            }
    }

    // Get payments of selected month
    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun getPaymentsByMonth(
        timestamp: Long
    ): List<PaymentRequestModel> {

        val month = Instant.ofEpochMilli(timestamp)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
            .let { YearMonth.from(it).toString() }

        return remote.getRequestsOfMonth(month)
    }
}
