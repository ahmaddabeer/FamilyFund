package com.example.familyfund.presentation.member.uistate

import com.example.familyfund.model.MemberModel
import com.example.familyfund.model.PaymentRequestModel

sealed interface MemberPaymentHistoryUiState {


    data object Loading : MemberPaymentHistoryUiState

    data class Success(
        val member: MemberModel?,
        val memberList:List<MemberModel>,
        val allPaymentList:List<PaymentRequestModel>

    ) : MemberPaymentHistoryUiState


    data class Error(
        val message: String
    ) : MemberPaymentHistoryUiState
}