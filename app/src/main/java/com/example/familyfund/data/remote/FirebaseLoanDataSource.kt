package com.example.familyfund.data.remote

import com.example.familyfund.model.LoanRequestModel
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirebaseLoanDataSource @Inject constructor(
    db: FirebaseDatabase
) {

    private val loanRequestRef = db.getReference("FamilyFund").child("loanRequest")

    suspend fun saveLoanRequest(request: LoanRequestModel) {
        val newRef = loanRequestRef.push()
        newRef.setValue(request).await()
    }
}