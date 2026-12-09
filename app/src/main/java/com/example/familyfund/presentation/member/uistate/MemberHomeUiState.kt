package com.example.familyfund.presentation.member.uistate

import com.example.familyfund.model.MemberModel
import com.example.familyfund.model.PaymentRequestModel


sealed interface MemberHomeUiState{




    data object Loading: MemberHomeUiState

    data class Sucess(
        val member: List<MemberModel>,
        val paymentList:List<PaymentRequestModel>,
        val allPaymentList:List<PaymentRequestModel>

    ): MemberHomeUiState


    data class Error(

        val message:String
    ): MemberHomeUiState



}