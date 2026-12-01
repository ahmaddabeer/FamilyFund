package com.example.familyfund.presentation.admin

import com.example.familyfund.model.MemberModel
import com.example.familyfund.model.PaymentRequestModel

sealed interface AdminHomeScreenUiState {


    data object Loading : AdminHomeScreenUiState

    data class Success(
        val allMonthPaymentRecord: List<PaymentRequestModel>,

        val allPaymentRecordCurrentMonth: List<PaymentRequestModel>,
        val allmember:List<MemberModel>

    ) : AdminHomeScreenUiState

    data class Error(

        val message: String
    ) : AdminHomeScreenUiState
}