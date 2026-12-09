package com.example.familyfund.presentation.member.screen

import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.familyfund.data.local.UserPreferences
import com.example.familyfund.presentation.admin.screen.BackgroundColor
import com.example.familyfund.presentation.admin.screen.BoldFont
import com.example.familyfund.presentation.admin.screen.HeadingColor
import com.example.familyfund.presentation.admin.screen.MediumFont
import com.example.familyfund.presentation.admin.screen.PrimaryColor
import com.example.familyfund.presentation.admin.screen.SecondaryTextColor
import com.example.familyfund.presentation.member.component.MemberBottomNavigationBar
import com.example.familyfund.presentation.member.uistate.MemberHomeUiState
import com.example.familyfund.presentation.member.viewmodel.MemberViewModel
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val PaidGreen = Color(0xFF2E7D32)
private val WaitOrange = Color(0xFFEF6C00)
private val DueRed = Color(0xFFC62828)

private const val STATUS_COMPLETE = "Complete"
private const val STATUS_VERIFYING = "Verification in progress."
private const val MONTHLY_AMOUNT = 250

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberHomeScreen(controller: NavController) {

    val context = LocalContext.current
    val showNotificationDialog = remember { mutableStateOf(false) }

    val userPreferences = remember { UserPreferences(context.applicationContext) }
    val user by userPreferences.userSession.collectAsStateWithLifecycle(initialValue = null)
    val id = user?.id
    val name = user?.name

    val viewmodel: MemberViewModel = viewModel()
    val memberUiState by viewmodel.memberHomeUiState.collectAsStateWithLifecycle()

    val currentMonth = YearMonth.now()
    val monthLabel = currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy"))

    LaunchedEffect(id) {
        if (id != null) viewmodel.getMemberDetails(id.toString())
    }

    when (val state = memberUiState) {

        is MemberHomeUiState.Loading -> MemberHomeShimmerScreen()

        is MemberHomeUiState.Sucess -> {

            val paidCount = state.paymentList.count { it.status == STATUS_COMPLETE }
            val pendingCount = state.member.count { member ->
                state.paymentList.none { it.memberId == member.memberId && it.status == STATUS_COMPLETE }
            }
            val totalAmount = state.allPaymentList.count { it.status == STATUS_COMPLETE } * MONTHLY_AMOUNT

            val myPayment = state.paymentList.find { it.memberId == id }

            // Sirf is mahine ka status maane. Purane mahine ka ya reject hua status = dobara pay kar sakta hai.
            val paymentMonth = myPayment?.createdAt?.let {
                YearMonth.from(Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate())
            }
            val myStatus = if (paymentMonth == currentMonth) myPayment?.status else null

            val canPayNow = myStatus != STATUS_COMPLETE && myStatus != STATUS_VERIFYING

            Scaffold(
                containerColor = BackgroundColor,
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                "FamilyFund",
                                style = MaterialTheme.typography.titleLarge,
                                fontFamily = BoldFont,
                                color = HeadingColor
                            )
                        }
                    )
                },
                bottomBar = { MemberBottomNavigationBar(controller) }
            ) { innerPadding ->

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Hello, ${name ?: "Member"}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontFamily = BoldFont,
                                color = HeadingColor
                            )
                            Text(
                                text = monthLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                fontFamily = MediumFont,
                                color = SecondaryTextColor
                            )
                        }
                    }

                    item {
                        MyPaymentCard(
                            status = myStatus,
                            canPayNow = canPayNow,
                            onPayClick = { showNotificationDialog.value = true }
                        )
                    }

                    item {
                        FundOverviewCard(
                            paid = paidCount,
                            pending = pendingCount,
                            total = state.member.size,
                            totalAmount = totalAmount
                        )
                    }

                    item {
                        Text(
                            "Quick Action",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = BoldFont,
                            color = HeadingColor
                        )
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {

                            ActionRow(
                                icon = Icons.Default.Share,
                                title = "Export payment records",
                                subtitle = "Send all records as a list",
                                onClick = {
                                    if (state.paymentList.isEmpty()) {
                                        Toast.makeText(context, "No payment records yet", Toast.LENGTH_SHORT).show()
                                    } else {
                                        val csv = buildString {
                                            append("No,Member ID,Status,Date\n")
                                            state.paymentList.forEachIndexed { index, payment ->
                                                val date = Instant.ofEpochMilli(payment.createdAt ?: 0L)
                                                    .atZone(ZoneId.systemDefault())
                                                    .toLocalDate()
                                                append("${index + 1},${payment.memberId},${payment.status},$date\n")
                                            }
                                        }
                                        context.share(
                                            text = csv,
                                            subject = "FamilyFund Payment Records",
                                            chooserTitle = "Export payment records"
                                        )
                                    }
                                }
                            )

                            ActionDivider()

                            ActionRow(
                                icon = Icons.Default.Info,
                                title = "Share this month's summary",
                                subtitle = "$paidCount paid, $pendingCount pending",
                                onClick = {
                                    context.share(
                                        text = "FamilyFund - $monthLabel\nPaid Members: $paidCount\nPending Members: $pendingCount",
                                        chooserTitle = "Share summary"
                                    )
                                }
                            )

                            ActionDivider()

                            ActionRow(
                                icon = Icons.Default.Refresh,
                                title = "Refresh",
                                subtitle = "Get the latest payment status",
                                onClick = { id?.let { viewmodel.getMemberDetails(it.toString()) } }
                            )
                        }
                    }
                }
            }

            if (showNotificationDialog.value) {
                MemberNotifyPushScreen(
                    {
                        showNotificationDialog.value = false
                        // Dialog band hone par status fresh le lo
                        id?.let { viewmodel.getMemberDetails(it.toString()) }
                    },
                    name.orEmpty(),
                    id.toString(),
                    context,
                    viewmodel
                )
            }
        }

        is MemberHomeUiState.Error -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(state.message)
            }
        }
    }
}

private fun android.content.Context.share(
    text: String,
    subject: String? = null,
    chooserTitle: String
) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        subject?.let { putExtra(Intent.EXTRA_SUBJECT, it) }
        putExtra(Intent.EXTRA_TEXT, text)
    }
    startActivity(Intent.createChooser(intent, chooserTitle))
}

@Composable
private fun MyPaymentCard(
    status: String?,
    canPayNow: Boolean,
    onPayClick: () -> Unit
) {
    val isRejected = status != null && status != STATUS_COMPLETE && status != STATUS_VERIFYING

    val statusColor = when (status) {
        STATUS_COMPLETE -> PaidGreen
        STATUS_VERIFYING -> WaitOrange
        else -> DueRed
    }

    val statusText = when (status) {
        STATUS_COMPLETE -> "Paid"
        STATUS_VERIFYING -> "Verifying"
        null -> "Not paid"
        else -> "Rejected"
    }

    val helperText = when {
        status == STATUS_COMPLETE -> "Thank you! Your payment for this month is done."
        status == STATUS_VERIFYING -> "We are checking your payment. Please wait."
        isRejected -> "Your payment was rejected. Please pay again."
        else -> "Your payment for this month is pending."
    }

    val buttonText = when {
        isRejected -> "Pay Again"
        canPayNow -> "Pay Now"
        status == STATUS_COMPLETE -> "Payment Done"
        else -> "Waiting for Verification"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "My Payment",
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = BoldFont,
                    color = HeadingColor
                )

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(statusColor.copy(alpha = 0.12f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Dot(statusColor)
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = MediumFont,
                        color = statusColor
                    )
                }
            }

            Text(
                text = helperText,
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = MediumFont,
                color = SecondaryTextColor
            )

            Button(
                onClick = onPayClick,
                enabled = canPayNow,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryColor,
                    contentColor = Color.White,
                    disabledContainerColor = PrimaryColor.copy(alpha = 0.25f),
                    disabledContentColor = Color.White
                )
            ) {
                Text(
                    text = buttonText,
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = MediumFont
                )
            }
        }
    }
}

@Composable
private fun FundOverviewCard(
    paid: Int,
    pending: Int,
    total: Int,
    totalAmount: Int
) {
    val progress = if (total > 0) paid.toFloat() / total else 0f

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Text(
                text = "Family Fund",
                style = MaterialTheme.typography.titleMedium,
                fontFamily = BoldFont,
                color = HeadingColor
            )

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Total Balance",
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = MediumFont,
                    color = SecondaryTextColor
                )
                Text(
                    text = totalAmount.toString(),
                    style = MaterialTheme.typography.headlineMedium,
                    fontFamily = BoldFont,
                    color = PrimaryColor
                )
            }

            HorizontalDivider(color = Color.Black.copy(alpha = 0.06f))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "This month",
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = MediumFont,
                        color = HeadingColor
                    )
                    Text(
                        text = "$paid of $total paid",
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = BoldFont,
                        color = HeadingColor
                    )
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = PaidGreen,
                    trackColor = PaidGreen.copy(alpha = 0.15f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    LegendDot(color = PaidGreen, text = "$paid Paid")
                    LegendDot(color = WaitOrange, text = "$pending Pending")
                }
            }
        }
    }
}

@Composable
private fun Dot(color: Color) {
    Box(
        modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
private fun LegendDot(color: Color, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Dot(color)
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            fontFamily = MediumFont,
            color = SecondaryTextColor
        )
    }
}

@Composable
private fun ActionDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = Color.Black.copy(alpha = 0.06f)
    )
}

@Composable
private fun ActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(PrimaryColor.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = PrimaryColor,
                modifier = Modifier.size(22.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontFamily = BoldFont,
                color = HeadingColor
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = MediumFont,
                color = SecondaryTextColor
            )
        }

        Text(
            text = "›",
            style = MaterialTheme.typography.titleLarge,
            color = SecondaryTextColor
        )
    }
}