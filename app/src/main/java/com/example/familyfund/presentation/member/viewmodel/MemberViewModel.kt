package com.example.familyfund.presentation.member.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.familyfund.data.repository.LoanRequestRepository
import com.example.familyfund.data.repository.MemberRepository
import com.example.familyfund.data.repository.PaymentRepository
import com.example.familyfund.model.PaymentRequestModel
import com.example.familyfund.presentation.member.uistate.MemberHomeUiState
import com.example.familyfund.presentation.member.uistate.MemberLoanScreenUiState
import com.example.familyfund.presentation.member.uistate.MemberNotifyPushUiState
import com.example.familyfund.presentation.member.uistate.MemberPaymentHistoryUiState
import com.example.familyfund.presentation.member.uistate.MemberProfileUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Member side ki saari screens ka ViewModel.
 *
 * Sections:
 *  1. Home            -> MemberHomeScreen
 *  2. Profile         -> MemberProfileScreen
 *  3. Payment Request -> MemberNotifyPushScreen (Pay Now dialog)
 *  4. Payment History -> MemberPaymentHistory
 */
@HiltViewModel
class MemberViewModel @Inject constructor(

    private val memberRepository: MemberRepository,
    private val paymentRepository: PaymentRepository,
    private val loanRequestRepository: LoanRequestRepository
):ViewModel(){

    // ---------------------------------------------------------------------
    // Repositories
    // ---------------------------------------------------------------------



    // ---------------------------------------------------------------------
    // 1. HOME  (MemberHomeScreen)
    // ---------------------------------------------------------------------

    private val _memberHomeUiState =
        MutableStateFlow<MemberHomeUiState>(MemberHomeUiState.Loading)

    val memberHomeUiState: StateFlow<MemberHomeUiState> = _memberHomeUiState.asStateFlow()

    /**
     * Home screen ka data: is mahine ki payments + saare members.
     * Profile ka state bhi yahin refresh hota hai (member details same hain).
     */
    @RequiresApi(Build.VERSION_CODES.O)
    fun getMemberDetails(memberId: String) {

        viewModelScope.launch {

            _memberHomeUiState.value = MemberHomeUiState.Loading
            _memberProfileUiState.value = MemberProfileUiState.Loading

            try {

                val member = memberRepository.getMemberById(memberId)

                // Payments -> phir members (dono aane par hi Home Success hota hai)
                paymentRepository.getPaymentRequest(
                    onResult = { payments ->

                        memberRepository.getMembers(
                            onResult = { memberList ->


                                paymentRepository.getAllPaymentRequest(
                                    onResult = { allPaymentList ->

                                        _memberHomeUiState.value =
                                            MemberHomeUiState.Sucess(
                                                memberList,
                                                payments,
                                                allPaymentList
                                            )


                                    },
                                    onError = { error ->

                                        _memberHomeUiState.value = MemberHomeUiState.Error(
                                            error.localizedMessage
                                                ?: "Somthing went wrong in AllPaymentRequest"
                                        )
                                    }

                                )


                            },
                            onError = { error ->
                                _memberHomeUiState.value =
                                    MemberHomeUiState.Error(error.errorText("Member not found"))
                            }
                        )
                    },
                    onError = { error ->
                        _memberHomeUiState.value =
                            MemberHomeUiState.Error(error.errorText())
                    }
                )

                // Profile screen ke liye bhi wahi member
                _memberProfileUiState.value = MemberProfileUiState.Success(member)

            } catch (e: Exception) {

                _memberHomeUiState.value = MemberHomeUiState.Error(e.errorText())
                _memberProfileUiState.value = MemberProfileUiState.Error(e.errorText())
            }
        }
    }


    // ---------------------------------------------------------------------
    // 2. PROFILE  (MemberProfileScreen)
    // ---------------------------------------------------------------------

    private val _memberProfileUiState =
        MutableStateFlow<MemberProfileUiState>(MemberProfileUiState.Loading)

    val memberProfileUiState: StateFlow<MemberProfileUiState> = _memberProfileUiState.asStateFlow()

    /** Sirf profile ke liye member ki details laata hai. */
    fun getProfileMemberDetails(memberId: String) {

        viewModelScope.launch {

            _memberProfileUiState.value = MemberProfileUiState.Loading

            try {
                val member = memberRepository.getMemberById(memberId)
                _memberProfileUiState.value = MemberProfileUiState.Success(member)

            } catch (e: Exception) {
                _memberProfileUiState.value = MemberProfileUiState.Error(e.errorText())
            }
        }
    }


    // ---------------------------------------------------------------------
    // 3. PAYMENT REQUEST  (MemberNotifyPushScreen / Pay Now)
    // ---------------------------------------------------------------------

    private val _memberPushUiState =
        MutableStateFlow<MemberNotifyPushUiState>(MemberNotifyPushUiState.Idel)

    val memberPushUiState: StateFlow<MemberNotifyPushUiState> = _memberPushUiState.asStateFlow()

    /** Member ki payment request admin ko bhejta hai. */
    @RequiresApi(Build.VERSION_CODES.O)
    fun submitPaymentRequest(request: PaymentRequestModel) {


        viewModelScope.launch {

            _memberPushUiState.value = MemberNotifyPushUiState.Loading

            try {
                paymentRepository.submitRequest(request)

                _memberPushUiState.value =
                    MemberNotifyPushUiState.Success("Payment request submitted successfully")

            } catch (e: Exception) {
                _memberPushUiState.value = MemberNotifyPushUiState.Error(e.errorText())
            }
        }
    }


    // ---------------------------------------------------------------------
    // 4. PAYMENT HISTORY  (MemberPaymentHistory)
    // ---------------------------------------------------------------------

    private val _memberPaymentHistoryUiState =
        MutableStateFlow<MemberPaymentHistoryUiState>(MemberPaymentHistoryUiState.Loading)

    val memberPaymentHistoryUiState: StateFlow<MemberPaymentHistoryUiState> =
        _memberPaymentHistoryUiState.asStateFlow()

    /** Member ki details + saare members + saari payments laata hai. */
    @RequiresApi(Build.VERSION_CODES.O)
    fun getMemberPaymetHistory(id: String) {

        viewModelScope.launch {

            _memberPaymentHistoryUiState.value = MemberPaymentHistoryUiState.Loading

            try {

                val member = memberRepository.getMemberById(id)

                // All payments -> phir members (dono aane par hi Success hota hai)
                paymentRepository.getAllPaymentRequest(
                    onResult = { allPayments ->

                        memberRepository.getMembers(
                            onResult = { memberList ->
                                _memberPaymentHistoryUiState.value =
                                    MemberPaymentHistoryUiState.Success(
                                        member,
                                        memberList,
                                        allPayments
                                    )
                            },
                            onError = { error ->
                                _memberPaymentHistoryUiState.value =
                                    MemberPaymentHistoryUiState.Error(
                                        error.errorText("Something went wrong in MemberList")
                                    )
                            }
                        )
                    },
                    onError = { error ->
                        _memberPaymentHistoryUiState.value =
                            MemberPaymentHistoryUiState.Error(error.errorText())
                    }
                )

            } catch (e: Exception) {
                _memberPaymentHistoryUiState.value =
                    MemberPaymentHistoryUiState.Error(e.errorText())
            }
        }
    }

    //--------------------------------------------------------------------
    // update member profile
    //--------------------------------------------------------------------


    fun updateMember(id: String, name: String, phone: String,email:String) {

        viewModelScope.launch {
            try {
                memberRepository.updateMember(id, name, phone,email)

            } catch (e: Exception) {


            }

        }
    }

    //--------------------------------------------------------------------
    //Loan related request or call
    //-----------------------------------------------------------------------

    private val _memberLoanScreenUiState = MutableStateFlow<MemberLoanScreenUiState>(
        MemberLoanScreenUiState.Loading)

    val memberLoanScreenUiState = _memberLoanScreenUiState.asStateFlow()


    fun getLoanScreenData(){

        viewModelScope.launch {

            _memberLoanScreenUiState.value = MemberLoanScreenUiState.Loading

            try {

                paymentRepository.getAllPaymentRequest(
                    onResult = {allpayment->

                        memberRepository.getMembers(

                            onResult = {allMember->

                                _memberLoanScreenUiState.value = MemberLoanScreenUiState.Success(allpayment,allMember)


                            },
                            onError = {error->

                                _memberLoanScreenUiState.value = MemberLoanScreenUiState.Error(error.localizedMessage ?: "All Member Loading Error")


                            }
                        )



                    },
                    onError = {error->

                        _memberLoanScreenUiState.value = MemberLoanScreenUiState.Error(error.localizedMessage ?: "All payament request somthing error")
                    }
                )


            }catch (e: Exception){

                _memberLoanScreenUiState.value = MemberLoanScreenUiState.Error(e.localizedMessage ?: "Somthing went wrong")


            }
        }
    }



    fun resetMemberPushState() {
        _memberPushUiState.value = MemberNotifyPushUiState.Idel
    }

    fun loanRequest(id:String,name:String,amount:Double,monthlyInstrallement: Double,returnDate:Long,additionNote:String){

        viewModelScope.launch {

            loanRequestRepository.createLoanRequest(id,name,amount,monthlyInstrallement,returnDate,additionNote)
        }


    }


    // ---------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------

    /** Error ka message, na mile to default text. */
    private fun Throwable.errorText(default: String = "Something went wrong"): String {
        return localizedMessage ?: default
    }
}