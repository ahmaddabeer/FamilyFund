package com.example.familyfund.presentation.admin.screen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.familyfund.R
import com.example.familyfund.presentation.admin.AdminHomeScreenUiState
import com.example.familyfund.presentation.admin.component.AdminBottomNavigationBar
import com.example.familyfund.presentation.admin.viewmodel.AdminViewModel
import com.example.familyfund.presentation.member.screen.AdminHomeShimmerScreen
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.Clock
import dev.seyfarth.tablericons.outlined.Menu2
import dev.seyfarth.tablericons.outlined.Moneybag
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// =====================================================================
// Fonts
// =====================================================================

val BoldFont = FontFamily(
    Font(R.font.popin_bold, FontWeight.Bold)
)

val MediumFont = FontFamily(
    Font(R.font.medium, FontWeight.Medium)
)

// =====================================================================
// Colors (poori app me use hote hain)
// =====================================================================

val PrimaryColor = Color(0xFF3B82F6)
val HeadingColor = Color(0xFF1E3A5F)
val SurfaceColor = Color(0xFFEFF6FF)
val BackgroundColor = Color(0xFFF8FAFC)
val PrimaryTextColor = Color(0xFF334155)
val SecondaryTextColor = Color(0xFF94A3B8)

val CardColor = Color.White
val GreenColor = Color(0xFF16A269)
val OrangeColor = Color(0xFFEEB42E)

private val TrackColor = Color(0xFFE2E8F0)

// Ek member ki ek mahine ki contribution. Amount badalna ho to sirf yaha badlo.
private const val MONTHLY_AMOUNT = 250

private const val STATUS_COMPLETE = "Complete"
private const val STATUS_VERIFYING = "Verification in progress."

// =====================================================================
// Admin Home Screen
// =====================================================================

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminHomeScreen(controller: NavHostController) {

    val viewModel: AdminViewModel = hiltViewModel()
    val adminHomeScreenUiState by viewModel.adminHomeScreenUiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.getAllCurrentMonthPaymentForAdminHomeScreen()
    }

    when (val state = adminHomeScreenUiState) {

        is AdminHomeScreenUiState.Loading -> {
            AdminHomeShimmerScreen()
        }

        is AdminHomeScreenUiState.Success -> {

            // ---- Saara hisab ek jagah (UI me koi calculation nahi) ----
            val totalMembers = state.allmember.size

            val paidCount = state.allPaymentRecordCurrentMonth
                .count { it.status == STATUS_COMPLETE }

            val verifyCount = state.allPaymentRecordCurrentMonth
                .count { it.status == STATUS_VERIFYING }

            val remainingCount = (totalMembers - paidCount).coerceAtLeast(0)

            val collectedAmount = paidCount * MONTHLY_AMOUNT
            val expectedAmount = totalMembers * MONTHLY_AMOUNT

            val progress = if (totalMembers > 0) {
                (paidCount.toFloat() / totalMembers).coerceIn(0f, 1f)
            } else 0f

            val percentage = (progress * 100).toInt()

            val availableBalance = state.allMonthPaymentRecord
                .count { it.status == STATUS_COMPLETE } * MONTHLY_AMOUNT

            val today = remember { Date() }
            val fullDate = remember(today) {
                SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault()).format(today)
            }
            val monthYear = remember(today) {
                SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(today)
            }

            Scaffold(

                containerColor = BackgroundColor,

                topBar = {
                    TopAppBar(
                        title = {
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "Dashboard",
                                    fontSize = 19.sp,
                                    fontFamily = BoldFont,
                                    color = HeadingColor
                                )
                                Text(
                                    text = fullDate,
                                    fontSize = 11.sp,
                                    fontFamily = MediumFont,
                                    color = SecondaryTextColor
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = BackgroundColor
                        ),
                        actions = {
                            IconButton(onClick = {},modifier = Modifier.padding(bottom = 5.dp)) {

                                Icon(imageVector = TablerIcons.Outlined.Menu2,contentDescription = "Menu")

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
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    // 1. Balance
                    item {
                        OverviewCard(balance = availableBalance)
                    }

                    // 2. Section heading
                    item {
                        SectionHeader(
                            title = "This Month Overview",
                            trailing = monthYear
                        )
                    }

                    // 3. Monthly collection
                    item {
                        MonthlyCollectionCard(
                            collectedAmount = collectedAmount,
                            expectedAmount = expectedAmount,
                            percentage = percentage,
                            progress = progress,
                            paidCount = paidCount,
                            totalMembers = totalMembers,
                            remainingCount = remainingCount
                        )
                    }

                    // 4. Verify + Active loans
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {

                            ThisMonthCard(
                                icon = TablerIcons.Outlined.Clock,
                                type = "Verify",
                                amount = "$verifyCount",
                                desc = "Pending to verify",
                                md = Modifier.weight(1f)
                            )

                            ThisMonthCard(
                                icon = TablerIcons.Outlined.Moneybag,
                                type = "Active Loans",
                                amount = "01", // TODO: real data
                                desc = "Running Loans",
                                md = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }

        is AdminHomeScreenUiState.Error -> {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = state.message,
                    fontSize = 14.sp,
                    fontFamily = MediumFont,
                    color = SecondaryTextColor
                )
            }
        }
    }
}


// =====================================================================
// Helpers
// =====================================================================

/** 2500 -> "₹ 2,500" */
private fun formatRupees(amount: Int): String {
    val number = NumberFormat.getIntegerInstance(Locale("en", "IN")).format(amount)
    return "₹ $number"
}


// =====================================================================
// Section heading
// =====================================================================

@Composable
private fun SectionHeader(
    title: String,
    trailing: String
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = title,
            fontSize = 15.sp,
            fontFamily = BoldFont,
            color = HeadingColor
        )

        Text(
            text = trailing,
            fontSize = 11.sp,
            fontFamily = MediumFont,
            color = SecondaryTextColor
        )
    }
}


// =====================================================================
// Overview (balance) card
// =====================================================================

@Composable
private fun OverviewCard(balance: Int) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = PrimaryColor,
            contentColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Text(
                text = "Available Balance",
                fontSize = 12.sp,
                fontFamily = MediumFont,
                color = Color.White.copy(alpha = 0.85f)
            )

            Text(
                text = formatRupees(balance),
                fontSize = 27.sp,
                fontFamily = BoldFont,
                color = Color.White
            )

            HorizontalDivider(
                color = Color.White.copy(alpha = 0.25f),
                thickness = 1.dp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // TODO: real data
                OverviewStat(
                    modifier = Modifier.weight(1f),
                    label = "Total Collected",
                    value = "₹ 2,000"
                )

                // TODO: real data
                OverviewStat(
                    modifier = Modifier.weight(1f),
                    label = "Loan Outstanding",
                    value = "₹ 40,000"
                )
            }
        }
    }
}


@Composable
private fun OverviewStat(
    modifier: Modifier = Modifier,
    label: String,
    value: String
) {

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {

        Text(
            text = label,
            fontSize = 11.sp,
            fontFamily = MediumFont,
            color = Color.White.copy(alpha = 0.85f)
        )

        Text(
            text = value,
            fontSize = 16.sp,
            fontFamily = BoldFont,
            color = Color.White
        )
    }
}


// =====================================================================
// Monthly collection card (amount, %, progress bar)
// =====================================================================

@Composable
private fun MonthlyCollectionCard(
    collectedAmount: Int,
    expectedAmount: Int,
    percentage: Int,
    progress: Float,
    paidCount: Int,
    totalMembers: Int,
    remainingCount: Int
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Amount + percentage
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {

                    Text(
                        text = formatRupees(collectedAmount),
                        fontSize = 23.sp,
                        fontFamily = BoldFont,
                        color = HeadingColor
                    )

                    Text(
                        text = "of ${formatRupees(expectedAmount)} collected",
                        fontSize = 11.sp,
                        fontFamily = MediumFont,
                        color = SecondaryTextColor
                    )
                }

                Text(
                    text = "$percentage%",
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(GreenColor.copy(alpha = 0.12f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    fontSize = 14.sp,
                    fontFamily = BoldFont,
                    color = GreenColor
                )
            }

            // Progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(TrackColor)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(GreenColor)
                )
            }

            // Paid / Remaining
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Text(
                    text = "Paid: $paidCount of $totalMembers members",
                    fontSize = 11.sp,
                    fontFamily = MediumFont,
                    color = GreenColor
                )

                Text(
                    text = "Remaining: $remainingCount",
                    fontSize = 11.sp,
                    fontFamily = MediumFont,
                    color = OrangeColor
                )
            }
        }
    }
}


// =====================================================================
// Small stat card (Verify / Active Loans)
// =====================================================================

@Composable
fun ThisMonthCard(
    icon: ImageVector,
    type: String,
    amount: String,
    desc: String,
    md: Modifier
) {

    OutlinedCard(
        modifier = md,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, color = Color(0xFFEAF0F6)),
        colors = CardDefaults.outlinedCardColors(containerColor = CardColor),
        elevation = CardDefaults.outlinedCardElevation(defaultElevation = 2.dp)
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 15.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(SurfaceColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = desc,
                        tint = PrimaryColor,
                        modifier = Modifier.size(17.dp)
                    )
                }

                Text(
                    text = type,
                    fontSize = 11.sp,
                    fontFamily = MediumFont,
                    color = PrimaryTextColor
                )
            }

            Text(
                text = amount,
                fontSize = 23.sp,
                fontFamily = BoldFont,
                color = HeadingColor
            )

            Text(
                text = desc,
                fontSize = 10.sp,
                fontFamily = MediumFont,
                color = SecondaryTextColor
            )
        }
    }
}