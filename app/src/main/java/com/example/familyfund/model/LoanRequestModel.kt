package com.example.familyfund.model

data class LoanRequestModel(

    val memberId:String,
    val memberName:String,
    val amount:Double,
    val monthlyInstallment:Double,
    val status:String,
    val requestedDate:Long,
    val approvedAmount:Double,
    val approvedDate:Long,
    val adminNote:String,
    val rejectionReasong:String,
)
