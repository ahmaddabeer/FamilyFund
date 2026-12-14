package com.example.familyfund.data.remote

import com.example.familyfund.model.MemberModel
import com.google.android.gms.tasks.Task
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import jakarta.inject.Inject
import kotlinx.coroutines.tasks.await

class FirebaseMemberDataSource@Inject constructor(db: FirebaseDatabase) {


    private val ref = db.getReference("FamilyFund").child("members")

    fun newId():String? = ref.push().key

    suspend fun saveMember(member: MemberModel){
        ref.child(member.memberId).setValue(member).await()
    }

    suspend fun deleteMember(memberId:String){

        ref.child(memberId).removeValue().await()
    }

    suspend fun getMember(memberId:String): MemberModel? {

        val snapshot = ref.child(memberId).get().await()
        return if(snapshot.exists()) snapshot.getValue(MemberModel::class.java) else
            null
    }

    fun updateMember(memberId: String,updates: Map<String,Any?>): Task<Void> {

        return ref.child(memberId).updateChildren(updates)

    }

    //Lister return karta hai, taaki steps 6 ma hata sakein
    fun observeMembers(
        onResult:(List<MemberModel>) ->Unit,
        onError:(Exception)-> Unit
    ): ValueEventListener{


        val listener = object : ValueEventListener{

            override fun onDataChange(snapshot: DataSnapshot) {

                onResult(snapshot.children.mapNotNull { it.getValue(MemberModel::class.java) })
            }

            override fun onCancelled(error: DatabaseError) {
                onError(error.toException())
            }


        }

        ref.addValueEventListener(listener)
        return listener
    }


    fun removeListener(listener: ValueEventListener){

        ref.removeEventListener(listener)
    }

}

