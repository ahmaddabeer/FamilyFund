package com.example.familyfund.presentation.member.screen

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.familyfund.MainActivity
import com.example.familyfund.data.local.UserPreferences
import com.example.familyfund.presentation.admin.screen.BackgroundColor
import com.example.familyfund.presentation.admin.screen.BoldFont
import com.example.familyfund.presentation.admin.screen.HeadingColor
import com.example.familyfund.presentation.admin.screen.MediumFont
import com.example.familyfund.presentation.admin.screen.PrimaryColor
import com.example.familyfund.presentation.admin.screen.PrimaryTextColor
import com.example.familyfund.presentation.admin.screen.SecondaryTextColor
import com.example.familyfund.presentation.member.component.MemberBottomNavigationBar
import com.example.familyfund.presentation.member.shimmerscreen.MemberProfileShimmerScreen
import com.example.familyfund.presentation.member.uistate.MemberProfileUiState
import com.example.familyfund.presentation.member.viewmodel.MemberViewModel
import kotlinx.coroutines.launch

private val LogoutRed = Color(0xFFC62828)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberProfileScreen(controller: NavController) {

    val context = LocalContext.current
    val coroutine = rememberCoroutineScope()
    val userPreferences = remember { UserPreferences(context.applicationContext) }

    val userdata by userPreferences.userSession.collectAsStateWithLifecycle(initialValue = null)
    val id = userdata?.id



    val viewmodel: MemberViewModel =hiltViewModel()

    LaunchedEffect(id) {
        viewmodel.getProfileMemberDetails(id.toString())
    }

    val memberProfileUiState by viewmodel.memberProfileUiState.collectAsStateWithLifecycle()

    val showLogoutDialog = remember { mutableStateOf(false) }
    val showEditDialog = remember { mutableStateOf(false) }

    when (val state = memberProfileUiState) {

        is MemberProfileUiState.Loading -> {
            MemberProfileShimmerScreen()
        }

        is MemberProfileUiState.Success -> {

            val memberName = state.member?.name?.takeIf { it.isNotBlank() } ?: "Member"
            val initial = memberName.first().uppercase()

            Scaffold(

                containerColor = BackgroundColor,

                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                "My Profile",
                                style = MaterialTheme.typography.titleLarge,
                                fontFamily = BoldFont,
                                color = HeadingColor
                            )
                        }
                    )
                },

                bottomBar = {
                    MemberBottomNavigationBar(controller)
                }

            ) { innerPadding ->

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    // 1. Header: avatar + name + role
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {

                                Box(
                                    modifier = Modifier
                                        .size(88.dp)
                                        .clip(CircleShape)
                                        .background(PrimaryColor.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = initial,
                                        style = MaterialTheme.typography.headlineLarge,
                                        fontFamily = BoldFont,
                                        color = PrimaryColor
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = memberName,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontFamily = BoldFont,
                                    color = HeadingColor
                                )

                                Text(
                                    text = "Family Member",
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(PrimaryColor.copy(alpha = 0.10f))
                                        .padding(horizontal = 12.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = MediumFont,
                                    color = PrimaryColor
                                )
                            }
                        }
                    }

                    // 2. Details heading
                    item {
                        Text(
                            "Personal Details",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = BoldFont,
                            color = HeadingColor
                        )
                    }

                    // 3. Details card
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                ProfileDetail("Full Name", memberName)

                                ProfileDivider()

                                ProfileDetail("Email Address", state.member?.email ?: "Not added")

                                ProfileDivider()

                                ProfileDetail("Phone Number", "+91 ${state.member?.phone ?: "-"}")

                                ProfileDivider()

                                ProfileDetail("Member ID", state.member?.memberId ?: "-")

                                ProfileDivider()

                                ProfileDetail("Account Role", "Member")
                            }
                        }
                    }

                    // 4. Buttons
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                            Button(
                                onClick = { showEditDialog.value = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PrimaryColor,
                                    contentColor = Color.White
                                )
                            ) {
                                Text(
                                    "Edit Profile",
                                    fontFamily = BoldFont,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            OutlinedButton(
                                onClick = { showLogoutDialog.value = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, LogoutRed.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    "Log Out",
                                    fontFamily = BoldFont,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = LogoutRed
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }

            // Edit profile dialog (logic baad mein dalna hai)
            if (showEditDialog.value) {
                MemberEditProfileDialog(
                    initialName = state.member?.name.orEmpty(),
                    initialPhone = state.member?.phone.orEmpty(),
                    initialEmail = state.member?.email.orEmpty(),
                    id = id.toString(),
                    onDismiss = { showEditDialog.value = false}
                )
            }

            // Logout confirmation (galti se tap na ho jaye)
            if (showLogoutDialog.value) {

                AlertDialog(
                    onDismissRequest = { showLogoutDialog.value = false },
                    title = {
                        Text(
                            "Log out?",
                            fontFamily = BoldFont,
                            color = HeadingColor
                        )
                    },
                    text = {
                        Text(
                            "You will need to sign in again to use FamilyFund.",
                            fontFamily = MediumFont,
                            color = SecondaryTextColor
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showLogoutDialog.value = false

                                coroutine.launch {
                                    // Pehle session clear, uske baad hi screen badlo
                                    userPreferences.clearSession()

                                    val intent = Intent(context, MainActivity::class.java).apply {
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                                                Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    }
                                    context.startActivity(intent)

                                    Toast.makeText(context, "Logged out", Toast.LENGTH_SHORT).show()
                                }
                            }
                        ) {
                            Text("Log Out", fontFamily = BoldFont, color = LogoutRed)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showLogoutDialog.value = false }) {
                            Text("Cancel", fontFamily = MediumFont, color = SecondaryTextColor)
                        }
                    }
                )
            }
        }

        is MemberProfileUiState.Error -> {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = MediumFont,
                    color = SecondaryTextColor
                )
            }
        }
    }
}


@Composable
private fun ProfileDivider() {
    HorizontalDivider(color = Color.Black.copy(alpha = 0.06f))
}


@Composable
private fun ProfileDetail(
    title: String,
    value: String
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            title,
            style = MaterialTheme.typography.bodySmall,
            fontFamily = MediumFont,
            color = SecondaryTextColor
        )

        Text(
            value,
            style = MaterialTheme.typography.bodyLarge,
            fontFamily = BoldFont,
            color = PrimaryTextColor
        )
    }
}