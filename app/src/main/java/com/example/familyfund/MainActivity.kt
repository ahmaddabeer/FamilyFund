package com.example.familyfund

import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.familyfund.common.ApplicationViewModel
import com.example.familyfund.common.FullScreenLoading
import com.example.familyfund.common.NoInternetScreen
import com.example.familyfund.common.isNetworkAvailable
import com.example.familyfund.common.rememberIsOnline
import com.example.familyfund.data.local.UserPreferences
import com.example.familyfund.presentation.admin.navigation.AdminNavController
import com.example.familyfund.presentation.auth.LoginScreen
import com.example.familyfund.presentation.auth.LoginUIState
import com.example.familyfund.presentation.member.navigation.MemberNavController
import com.example.familyfund.presentation.theme.FamilyFundTheme
import dagger.hilt.android.AndroidEntryPoint

// Admin ka ID. Is ID se login hone par Admin screens khulti hain, baaki sab Member.
private const val ADMIN_ID = ""


@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {

            val context = LocalContext.current

            val viewmodel: ApplicationViewModel = hiltViewModel()
            val loginUIState by viewmodel.loginuistate.collectAsStateWithLifecycle()

            val userPreferences = remember { UserPreferences(context.applicationContext) }
            val member by userPreferences.userSession.collectAsStateWithLifecycle(initialValue = null)

            // Live internet status
            val isOnline = rememberIsOnline()

            val id = member?.id

            FamilyFundTheme {

                when {

                    // 1. Sabse pehle internet check
                    !isOnline.value -> {

                        NoInternetScreen(
                            onRetry = {
                                val online = isNetworkAvailable(context)
                                isOnline.value = online

                                if (!online) {
                                    Toast.makeText(
                                        context,
                                        "Still no internet connection",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        )
                    }

                    // 2. Saved session padh rahe hain (already login hai ya nahi)
                    member == null -> {

                        FullScreenLoading(
                            title = "Logging you in...",
                            subtitle = "Fetching your data, please wait"
                        )
                    }

                    // 3. Already login: Admin ya Member
                    member?.login == true -> {

                        if (id == ADMIN_ID) {
                            AdminNavController()
                        } else {
                            MemberNavController()
                        }
                    }

                    // 4. Login nahi hai: Login flow
                    else -> {

                        when (val state = loginUIState) {

                            is LoginUIState.Idle -> {
                                LoginScreen(viewmodel)
                            }

                            is LoginUIState.Loading -> {

                                FullScreenLoading(
                                    title = "Signing you in...",
                                    subtitle = "Verifying your details"
                                )
                            }

                            is LoginUIState.Sucess -> {

                                // Session save + welcome message (ek hi baar)
                                LaunchedEffect(state.id.memberId) {

                                    userPreferences.saveUserSession(
                                        state.id.memberId,
                                        true,
                                        state.id.name
                                    )

                                    Toast.makeText(
                                        context,
                                        "Welcome ${state.id.name}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                                if (state.id.memberId == ADMIN_ID) {
                                    AdminNavController()
                                } else {
                                    MemberNavController()
                                }
                            }

                            is LoginUIState.Empty -> {

                                LoginScreen(viewmodel)

                                LaunchedEffect(state) {
                                    Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                                }
                            }

                            is LoginUIState.Error -> {

                                LoginScreen(viewmodel)

                                LaunchedEffect(state) {
                                    Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}