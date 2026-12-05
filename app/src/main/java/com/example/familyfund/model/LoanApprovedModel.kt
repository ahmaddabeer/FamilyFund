package com.example.familyfund.model

data class LoanApprovedModel(

    val memberId:String,
    val memberName:String,
    val totalAmount:Double,
    val monthlyInstallment:Double,
    val durationInMonth:Int,
    val paidAmount:Double,
    val remainingAmount:Double,
    val startDate:Long,
    val nextPaymentDate:Long,
    val status:String
)