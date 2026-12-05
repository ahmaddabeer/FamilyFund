package com.example.familyfund.presentation.admin.screen

import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.familyfund.model.PaymentRequestModel
import com.example.familyfund.presentation.admin.component.AdminBottomNavigationBar
import com.example.familyfund.presentation.admin.viewmodel.AdminViewModel

private const val STATUS_VERIFYING = "Verification in progress."

private val AcceptColor = Color(0xFF16855A)
private val RejectColor = Color(0xFFDC2626)
private val WaitingColor = Color(0xFFD97706)
private val WaitingBackground = Color(0xFFFFF7ED)

// =====================================================================
// Admin: Payment Verification
// =====================================================================

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminVarifyPaymentScreen(controller: NavController) {

    val context = LocalContext.current

    val viewmodel: AdminViewModel = viewModel()
    val paymentrequestList = viewmodel.paymentList

    // Screen khulte hi ek baar load (list ko key banane se baar-baar reload ho sakta tha)
    LaunchedEffect(Unit) {
        viewmodel.getAllPaymentList()
    }

    // Jis payment ko "Yes" karna hai (confirm dialog ke liye)
    var paymentToVerify by remember { mutableStateOf<PaymentRequestModel?>(null) }

    // Sirf pending wali payments (ek hi baar filter)
    val pendingList = paymentrequestList.filter { it.status == STATUS_VERIFYING }

    Scaffold(

        containerColor = BackgroundColor,

        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Payment Verification",
                            fontFamily = BoldFont,
                            style = MaterialTheme.typography.titleMedium,
                            color = HeadingColor
                        )
                        Text(
                            text = "Review pending payments",
                            fontFamily = MediumFont,
                            style = MaterialTheme.typography.labelSmall,
                            color = SecondaryTextColor
                        )
                    }
                }
            )
        },

        bottomBar = {
            AdminBottomNavigationBar(controller)
        }

    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Heading + count
            item {
                Text(
                    text = "Pending Requests (${pendingList.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = BoldFont,
                    color = HeadingColor
                )
            }

            if (pendingList.isEmpty()) {

                // Empty state
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No pending requests",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = BoldFont,
                            color = SecondaryTextColor
                        )
                    }
                }

            } else {

                items(
                    items = pendingList,
                    key = { it.memberId }
                ) { payment ->

                    PaymentVerifyCard(
                        payment = payment,
                        onAccept = { paymentToVerify = payment },
                        onReject = {
                            // TODO: viewmodel me reject function banao aur yaha call karo
                            Toast.makeText(context, "Reject coming soon", Toast.LENGTH_SHORT).show()
                        }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }

    // "Yes" dabane par ek baar confirm (paise ka kaam hai, galti se tap na ho)
    paymentToVerify?.let { payment ->

        AlertDialog(
            onDismissRequest = { paymentToVerify = null },
            title = {
                Text(
                    text = "Verify payment?",
                    fontFamily = BoldFont,
                    color = HeadingColor
                )
            },
            text = {
                Text(
                    text = "Mark ${payment.memberName}'s payment as complete.",
                    fontFamily = MediumFont,
                    color = SecondaryTextColor
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewmodel.updatePaymentRequestStatus(payment.memberId)
                        paymentToVerify = null
                    }
                ) {
                    Text("Yes, Verify", fontFamily = BoldFont, color = AcceptColor)
                }
            },
            dismissButton = {
                TextButton(onClick = { paymentToVerify = null }) {
                    Text("Cancel", fontFamily = MediumFont, color = SecondaryTextColor)
                }
            }
        )
    }
}


// =====================================================================
// Ek payment request ka card
// =====================================================================

@Composable
private fun PaymentVerifyCard(
    payment: PaymentRequestModel,
    onAccept: () -> Unit,
    onReject: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Avatar + naam + ID + status chip
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(SurfaceColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = payment.memberName.firstOrNull()?.uppercase() ?: "?",
                        color = PrimaryColor,
                        fontFamily = BoldFont,
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = payment.memberName,
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = BoldFont,
                        color = HeadingColor
                    )

                    Text(
                        text = "ID: ${payment.memberId}",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = MediumFont,
                        color = SecondaryTextColor
                    )
                }
            }

            // Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Verification Status",
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = MediumFont,
                    color = SecondaryTextColor
                )

                Text(
                    text = payment.status,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(WaitingBackground)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = MediumFont,
                    color = WaitingColor
                )
            }

            // Yes / No
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                Button(
                    onClick = onAccept,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AcceptColor,
                        contentColor = Color.White
                    )
                ) {
                    Text("Yes", fontFamily = BoldFont)
                }

                Button(
                    onClick = onReject,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RejectColor,
                        contentColor = Color.White
                    )
                ) {
                    Text("No", fontFamily = BoldFont)
                }
            }
        }
    }
}