package com.example.familyfund.data.remote

import com.example.familyfund.model.PaymentRequestModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirebasePaymentDataSource @Inject constructor(
    db: FirebaseDatabase
) {

    private val requestRef = db.getReference("FamilyFund").child("paymentRequests")

    // ---------- Write ----------

    suspend fun saveRequest(month: String, request: PaymentRequestModel) {
        val monthRef = requestRef.child(month)
        val requestKey = monthRef.push().key
            ?: throw Exception("Request ID not generated")
        monthRef.child(requestKey).setValue(request).await()
    }

    suspend fun updateStatusForMember(
        month: String,
        memberId: String,
        updates: Map<String, Any?>
    ) {
        val snapshot = requestRef
            .child(month)
            .orderByChild("memberId")
            .equalTo(memberId)
            .get()
            .await()

        for (request in snapshot.children) {
            request.ref.updateChildren(updates).await()
        }
    }

    // ---------- Reject ke baad dobara pay ----------

    // is member ki us mahine ki request (key, model)
    suspend fun getMemberRequests(
        month: String,
        memberId: String
    ): List<Pair<String, PaymentRequestModel>> {
        val snapshot = requestRef
            .child(month)
            .orderByChild("memberId")
            .equalTo(memberId)
            .get()
            .await()

        return snapshot.children.mapNotNull { child ->
            val key = child.key ?: return@mapNotNull null
            val model = child.getValue(PaymentRequestModel::class.java) ?: return@mapNotNull null
            key to model
        }
    }

    suspend fun updateRequest(month: String, key: String, updates: Map<String, Any?>) {
        requestRef.child(month).child(key).updateChildren(updates).await()
    }

    // ---------- One time read ----------

    suspend fun getMonthKeys(): List<String> {
        return requestRef.get().await().children.mapNotNull { it.key }
    }

    suspend fun getRequestsOfMonth(month: String): List<PaymentRequestModel> {
        return requestRef.child(month).get().await().children
            .mapNotNull { it.getValue(PaymentRequestModel::class.java) }
    }

    // ---------- Realtime ----------

    fun observeAllRequests(
        onResult: (List<PaymentRequestModel>) -> Unit,
        onError: (Exception) -> Unit
    ): ValueEventListener {

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.flatMap { monthSnapshot ->
                    monthSnapshot.children.mapNotNull {
                        it.getValue(PaymentRequestModel::class.java)
                    }
                }
                onResult(list)
            }

            override fun onCancelled(error: DatabaseError) {
                onError(error.toException())
            }
        }

        requestRef.addValueEventListener(listener)
        return listener
    }

    fun observeMonthRequests(
        month: String,
        onResult: (List<PaymentRequestModel>) -> Unit,
        onError: (Exception) -> Unit
    ): ValueEventListener {

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                onResult(snapshot.children.mapNotNull {
                    it.getValue(PaymentRequestModel::class.java)
                })
            }

            override fun onCancelled(error: DatabaseError) {
                onError(error.toException())
            }
        }

        requestRef.child(month).addValueEventListener(listener)
        return listener
    }

    fun removeAllListener(listener: ValueEventListener) {
        requestRef.removeEventListener(listener)
    }

    fun removeMonthListener(month: String, listener: ValueEventListener) {
        requestRef.child(month).removeEventListener(listener)
    }
}