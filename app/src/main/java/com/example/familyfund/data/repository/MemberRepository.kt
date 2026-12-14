package com.example.familyfund.data.repository

import android.util.Log
import com.example.familyfund.data.remote.FirebaseMemberDataSource
import com.example.familyfund.model.MemberModel
import javax.inject.Inject

class MemberRepository @Inject constructor(
    private val remote: FirebaseMemberDataSource
) {


    suspend fun addMember(name: String, phone: String): String {


        val memberId = remote.newId()
            ?: throw Exception("Member Id not generated")


        val memberModel = MemberModel(

            memberId,
            name,
            250,
            phone,
            email = "",
            createdAt = System.currentTimeMillis(),
            updatedAt = 0L


        )

        remote.saveMember(memberModel)

        return memberId
    }

    suspend fun removeMember(memberId: String): Boolean {


        return try {

            remote.deleteMember(memberId)
            true
        } catch (e: Exception) {

            Log.e("FamilyFund", "Delete Failed", e)
            false

        }


    }

    suspend fun getMemberById(uid: String): MemberModel? = remote.getMember(uid)


    fun getMembers(

        onResult: (List<MemberModel>) -> Unit,
        onError: (Exception) -> Unit
    ) {

        remote.observeMembers(onResult, onError)
    }


    fun updateMember(id: String, name: String, phone: String, email: String) {

        remote.updateMember(
            id,
            mapOf(
                "name" to name,
                "phone" to phone,
                "email" to email,
                "updatedAt" to System.currentTimeMillis()
            )


        )


    }


}