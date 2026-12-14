package com.example.familyfund.data.repository

import com.example.familyfund.data.remote.FirebaseLoanDataSource
import com.example.familyfund.model.LoanRequestModel
import javax.inject.Inject

class LoanRequestRepository @Inject constructor(
    private val remote: FirebaseLoanDataSource
) {

    suspend fun createLoanRequest(
        id: String,
        name: String,
        amount: Double,
        monthlyInstallment: Double,
        returndate: Long,
        note: String
    ) {

        val loanRequestModel = LoanRequestModel(
            id,
            name,
            amount,
            monthlyInstallment,
            returndate,
            status = "Pending",
            memberNote = note,
            requestedDate = System.currentTimeMillis(),
            approvedAmount = 0.0,
            approvedDate = 0L,
            adminNote = "",
            rejectionReasong = ""
        )

        remote.saveLoanRequest(loanRequestModel)
    }
}