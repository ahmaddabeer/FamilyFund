package com.example.familyfund.presentation.member.navigation

import com.example.familyfund.model.PaymentRequestModel
import kotlinx.serialization.Serializable


@Serializable
sealed class MemberRoute {


    @Serializable
    object MemberHomeScreen: MemberRoute()




    @Serializable
    object MemberProfileScreen: MemberRoute()



    @Serializable
    object MemberPaymentHistoryScreen: MemberRoute()






    @Serializable
    object MemberLoanScreen: MemberRoute()




}