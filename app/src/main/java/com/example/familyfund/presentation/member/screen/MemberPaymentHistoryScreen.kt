package com.example.familyfund.presentation.member.screen.paymenthistoryscreen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.familyfund.data.local.UserPreferences
import com.example.familyfund.presentation.admin.screen.*
import com.example.familyfund.presentation.member.component.MemberBottomNavigationBar
import com.example.familyfund.presentation.member.component.TransactionCard
import com.example.familyfund.presentation.member.uistate.MemberPaymentHistoryUiState
import com.example.familyfund.presentation.member.viewmodel.MemberViewModel

// Ek mahine ki contribution. Amount badalna ho to sirf yaha badlo.
private const val MONTHLY_AMOUNT = 250

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberPaymentHistoryScreen(controller: NavController) {

    val context = LocalContext.current
    val userpreference = remember { UserPreferences(context.applicationContext) }

    val user by userpreference.userSession.collectAsStateWithLifecycle(initialValue = null)
    val id = user?.id

    val viewmodel: MemberViewModel = hiltViewModel()
    val paymentHistoryUiState by viewmodel.memberPaymentHistoryUiState.collectAsStateWithLifecycle()

    LaunchedEffect(id) {
        viewmodel.getMemberPaymetHistory(id.toString())
    }

    // Scaffold bahar rakha hai, taaki loading / error me bhi TopBar aur BottomBar dikhe
    Scaffold(

        containerColor = BackgroundColor,

        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Payment History",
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

        when (val state = paymentHistoryUiState) {

            is MemberPaymentHistoryUiState.Loading -> {

                MemberPaymentHistoryShimmer(
                    modifier = Modifier.padding(innerPadding)
                )
            }

            is MemberPaymentHistoryUiState.Success -> {

                // Ek hi baar filter karke use kar rahe hain (pehle 3 baar ho raha tha)
                val myPayments = remember(state.allPaymentList, id) {
                    state.allPaymentList.filter { it.memberId == id }
                }
                val completedPayments = remember(myPayments) {
                    myPayments.filter { it.status == "Complete" }
                }
                val completedCount = completedPayments.size
                val pendingCount = myPayments.size - completedCount
                val totalAmount = completedCount * MONTHLY_AMOUNT

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    // Summary card
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = PrimaryColor,
                                contentColor = Color.White
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {

                                Text(
                                    "Total Contribution",
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontFamily = MediumFont,
                                    style = MaterialTheme.typography.titleSmall
                                )

                                Text(
                                    "₹ $totalAmount",
                                    color = Color.White,
                                    fontFamily = BoldFont,
                                    style = MaterialTheme.typography.headlineMedium
                                )

                                HorizontalDivider(
                                    color = Color.White.copy(alpha = 0.30f),
                                    thickness = 1.dp
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {

                                    HistoryStat(
                                        modifier = Modifier.weight(1f),
                                        label = "Successful Payments",
                                        value = "$completedCount Payments"
                                    )

                                    HistoryStat(
                                        modifier = Modifier.weight(1f),
                                        label = "Pending",
                                        value = "$pendingCount Payments"
                                    )
                                }
                            }
                        }
                    }

                    // Heading + count
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "All Transactions",
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = BoldFont,
                                color = HeadingColor
                            )

                            if (completedCount > 0) {
                                Text(
                                    "$completedCount total",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = MediumFont,
                                    color = SecondaryTextColor
                                )
                            }
                        }
                    }

                    if (completedPayments.isEmpty()) {

                        // Empty state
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
                                        .padding(vertical = 32.dp, horizontal = 20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        "No payments yet",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontFamily = BoldFont,
                                        color = HeadingColor
                                    )
                                    Text(
                                        "Your completed payments will show up here.",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = MediumFont,
                                        color = SecondaryTextColor
                                    )
                                }
                            }
                        }

                    } else {

                        items(items = completedPayments) { item ->
                            TransactionCard(item, {})
                        }

                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }

            is MemberPaymentHistoryUiState.Error -> {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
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
}


@Composable
private fun HistoryStat(
    modifier: Modifier = Modifier,
    label: String,
    value: String
) {

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {

        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontFamily = MediumFont,
            color = Color.White.copy(alpha = 0.85f)
        )

        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontFamily = BoldFont,
            color = Color.White
        )
    }
}