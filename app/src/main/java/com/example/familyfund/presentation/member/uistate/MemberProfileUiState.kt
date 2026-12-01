package com.example.familyfund.presentation.member.uistate

import com.example.familyfund.model.MemberModel

sealed interface MemberProfileUiState{


    data object Loading: MemberProfileUiState

    data class Success(
        val member: MemberModel?
    ): MemberProfileUiState


    data class Error(
        val message:String
    ): MemberProfileUiState
}