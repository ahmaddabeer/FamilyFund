package com.example.familyfund.data.repository

import com.example.familyfund.model.LoanRequestModel
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await

class LoanRequestRepository {


    private val loanRequestReference =
        FirebaseDatabase
            .getInstance()
            .getReference("FamilyFund")
            .child("loanRequest")



    suspend fun createLoanRequest(id:String,name:String,amount:Double,monthlyInstallment:Double,returndate:Long,note: String){

        val loanRequestReference = loanRequestReference.push()


        val loaRequestModel = LoanRequestModel(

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


        loanRequestReference.setValue(loaRequestModel).await()





    }
}