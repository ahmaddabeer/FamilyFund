package com.example.familyfund.presentation.member.uistate

import com.example.familyfund.model.MemberModel
import com.example.familyfund.model.PaymentRequestModel

interface MemberLoanScreenUiState {

    data object Loading : MemberLoanScreenUiState

    data class Success(

        val allPaymentRecord: List<PaymentRequestModel>,
        val allmember :List<MemberModel>

    ) : MemberLoanScreenUiState

    data class Error(
        val message: String
    ) : MemberLoanScreenUiState


}