package com.example.familyfund.presentation.admin.screen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.familyfund.presentation.admin.component.AdminBottomNavigationBar
import java.text.NumberFormat
import java.util.Locale

/* ------------------------------------------------------------------ */
/* ROUTES                                                              */
/* ------------------------------------------------------------------ */
object AdminLoanRoutes {
    const val ALL_REQUESTS = "admin_loan_requests"
    const val ALL_ACTIVE_LOANS = "admin_active_loans"
    const val LOAN_HISTORY = "admin_loan_history"
    const val NEW_LOAN = "admin_new_loan"
    const val BALANCE_DETAILS = "admin_balance_details"

    fun requestDetail(requestId: Int) = "admin_loan_request_detail/$requestId"
    fun loanDetail(loanId: Int) = "admin_loan_detail/$loanId"
    fun completedLoanDetail(loanId: Int) = "admin_loan_detail/$loanId"
}

/* ------------------------------------------------------------------ */
/* MODELS                                                              */
/* ------------------------------------------------------------------ */
data class LoanRequestUi(
    val id: Int,
    val queuePosition: Int,
    val memberName: String,
    val amount: Long,
    val requestDate: String,
    val reason: String,
    val installments: Int
)

data class ActiveLoanUi(
    val id: Int,
    val memberName: String,
    val loanAmount: Long,
    val returnedAmount: Long,
    val monthlyReturn: Long,
    val totalInstallments: Int,
    val paidInstallments: Int,
    val nextDueDate: String
) {
    val remaining: Long get() = loanAmount - returnedAmount
    val progress: Float get() = if (loanAmount == 0L) 0f else returnedAmount.toFloat() / loanAmount
}

data class CompletedLoanUi(
    val id: Int,
    val memberName: String,
    val loanAmount: Long,
    val completedDate: String
)

/* ------------------------------------------------------------------ */
/* DUMMY DATA                                                          */
/* ------------------------------------------------------------------ */
private const val TOTAL_FUND_COLLECTED = 90_000L

private val sampleRequests = listOf(
    LoanRequestUi(1, 1, "Rahul Kumar", 20_000, "02 Dec 2026", "Business stock", 4),
    LoanRequestUi(2, 2, "Priya Singh", 15_000, "04 Dec 2026", "Medical expense", 3),
    LoanRequestUi(3, 3, "Mohd Faiz", 40_000, "05 Dec 2026", "Shop renovation", 8)
)

private val sampleActiveLoans = listOf(
    ActiveLoanUi(1, "Aman Ahmad", 30_000, 10_000, 5_000, 6, 2, "10 Dec 2026"),
    ActiveLoanUi(2, "Sana Khan", 25_000, 10_000, 5_000, 5, 2, "12 Dec 2026"),
    ActiveLoanUi(3, "Imran Ali", 15_000, 5_000, 2_500, 6, 2, "15 Dec 2026")
)

private val sampleCompletedLoans = listOf(
    CompletedLoanUi(1, "Zoya Parveen", 10_000, "28 Nov 2026")
)

/* ------------------------------------------------------------------ */
/* THEME COLORS                                                        */
/* ------------------------------------------------------------------ */
private val Navy = Color(0xFF1E3A5F)
private val Green = Color(0xFF16855A)
private val Blue = Color(0xFF2563EB)
private val Orange = Color(0xFFF59E0B)
private val Red = Color(0xFFDC2626)
private val Slate = Color(0xFF64748B)
private val Track = Color(0xFFE2E8F0)

/* ------------------------------------------------------------------ */
/* SCREEN                                                              */
/* ------------------------------------------------------------------ */
@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminLoanManagementScreen(controller: NavController) {

    val requests = remember { sampleRequests.sortedBy { it.queuePosition } }
    val activeLoans = remember { sampleActiveLoans }
    val completedLoans = remember { sampleCompletedLoans }

    val totalGiven = activeLoans.sumOf { it.loanAmount } + completedLoans.sumOf { it.loanAmount }
    val totalReturned = activeLoans.sumOf { it.returnedAmount } + completedLoans.sumOf { it.loanAmount }
    val outstanding = totalGiven - totalReturned
    val availableBalance = TOTAL_FUND_COLLECTED - totalGiven + totalReturned
    val totalRequested = requests.sumOf { it.amount }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Loan Dashboard", fontWeight = FontWeight.Bold, color = Navy)
                        Text("Interest-free family loans", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            )
        },
        bottomBar = { AdminBottomNavigationBar(controller) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { controller.navigate(AdminLoanRoutes.NEW_LOAN) },
                containerColor = Navy,
                contentColor = Color.White
            ) {
                Text("+ New Loan", fontWeight = FontWeight.SemiBold)
            }
        }
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFC))
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 90.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // ---------- Fund overview (donut) ----------
            item {
                DashCard(onClick = { controller.navigate(AdminLoanRoutes.BALANCE_DETAILS) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            DonutChart(
                                available = availableBalance,
                                outstanding = outstanding,
                                modifier = Modifier.size(120.dp)
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "${percent(availableBalance, TOTAL_FUND_COLLECTED)}%",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Navy
                                )
                                Text("available", fontSize = 10.sp, color = Slate)
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            LegendItem("Available", formatRupees(availableBalance), Blue)
                            LegendItem("Outstanding", formatRupees(outstanding), Orange)
                            Text(
                                "Total fund ${formatRupees(TOTAL_FUND_COLLECTED)}",
                                fontSize = 11.sp,
                                color = Slate
                            )
                        }
                    }
                }
            }

            // ---------- KPI strip ----------
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MiniStat(
                        label = "Given",
                        value = formatCompact(totalGiven),
                        hint = "${activeLoans.size + completedLoans.size} loans",
                        color = Green,
                        modifier = Modifier.weight(1f),
                        onClick = { controller.navigate(AdminLoanRoutes.LOAN_HISTORY) }
                    )
                    MiniStat(
                        label = "Returned",
                        value = formatCompact(totalReturned),
                        hint = "${percent(totalReturned, totalGiven)}% of given",
                        color = Blue,
                        modifier = Modifier.weight(1f),
                        onClick = { controller.navigate(AdminLoanRoutes.LOAN_HISTORY) }
                    )
                    MiniStat(
                        label = "Pending",
                        value = formatCompact(totalRequested),
                        hint = "${requests.size} requests",
                        color = Orange,
                        modifier = Modifier.weight(1f),
                        onClick = { controller.navigate(AdminLoanRoutes.ALL_REQUESTS) }
                    )
                }
            }

            // ---------- Repayment progress (bar chart) ----------
            item {
                DashCard {
                    SectionHeader(
                        title = "Repayment Progress",
                        actionText = "View All",
                        onActionClick = { controller.navigate(AdminLoanRoutes.ALL_ACTIVE_LOANS) }
                    )

                    if (activeLoans.isEmpty()) {
                        EmptyText("No active loans")
                    } else {
                        activeLoans.forEach { loan ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        controller.navigate(AdminLoanRoutes.loanDetail(loan.id))
                                    }
                                    .padding(vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(loan.memberName, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "${formatCompact(loan.returnedAmount)} / ${formatCompact(loan.loanAmount)}",
                                        fontSize = 12.sp,
                                        color = Slate
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { loan.progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = Green,
                                    trackColor = Track,
                                    strokeCap = StrokeCap.Round
                                )
                                Text(
                                    "${loan.paidInstallments}/${loan.totalInstallments} installments • Due ${loan.nextDueDate}",
                                    fontSize = 11.sp,
                                    color = Color(0xFF94A3B8)
                                )
                            }
                        }

                        HorizontalDivider(color = Color(0xFFF1F5F9))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total outstanding", fontSize = 12.sp, color = Slate)
                            Text(
                                formatRupees(outstanding),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF9A3412)
                            )
                        }
                    }
                }
            }

            // ---------- Loan queue (compact list) ----------
            item {
                DashCard {
                    SectionHeader(
                        title = "Loan Queue (${requests.size})",
                        actionText = "View All",
                        onActionClick = { controller.navigate(AdminLoanRoutes.ALL_REQUESTS) }
                    )

                    if (requests.isEmpty()) {
                        EmptyText("No pending requests")
                    } else {
                        requests.forEachIndexed { index, request ->
                            if (index > 0) HorizontalDivider(color = Color(0xFFF1F5F9))
                            QueueRow(
                                request = request,
                                isNext = index == 0,
                                availableBalance = availableBalance,
                                onClick = {
                                    controller.navigate(AdminLoanRoutes.requestDetail(request.id))
                                }
                            )
                        }
                    }
                }
            }

            // ---------- Completed (one-line summary) ----------
            item {
                DashCard(onClick = { controller.navigate(AdminLoanRoutes.LOAN_HISTORY) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "Completed Loans (${completedLoans.size})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Navy
                            )
                            Text(
                                completedLoans.firstOrNull()
                                    ?.let { "Last: ${it.memberName} • ${it.completedDate}" }
                                    ?: "No completed loans yet",
                                fontSize = 12.sp,
                                color = Slate
                            )
                        }
                        Text("History ›", fontSize = 13.sp, color = Blue, fontWeight = FontWeight.Medium)
                    }
                }
            }

            item {
                Text(
                    "All loans are interest-free • 0% Interest",
                    modifier = Modifier.fillMaxWidth(),
                    color = Green,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/* CHART                                                               */
/* ------------------------------------------------------------------ */
@Composable
private fun DonutChart(
    available: Long,
    outstanding: Long,
    modifier: Modifier = Modifier
) {
    val total = (available + outstanding).coerceAtLeast(1L).toFloat()
    val availableSweep = 360f * available / total
    val outstandingSweep = 360f - availableSweep

    Canvas(modifier = modifier) {
        val strokeWidth = 16.dp.toPx()
        val inset = strokeWidth / 2
        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
        val topLeft = Offset(inset, inset)

        drawArc(
            color = Blue,
            startAngle = -90f,
            sweepAngle = availableSweep,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth)
        )
        drawArc(
            color = Orange,
            startAngle = -90f + availableSweep,
            sweepAngle = outstandingSweep,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth)
        )
    }
}

/* ------------------------------------------------------------------ */
/* COMPONENTS                                                          */
/* ------------------------------------------------------------------ */
@Composable
private fun DashCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content
    )
}

@Composable
private fun SectionHeader(
    title: String,
    actionText: String?,
    onActionClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Navy)
        if (actionText != null) {
            TextButton(onClick = onActionClick) {
                Text(actionText, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun LegendItem(label: String, value: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Column {
            Text(label, fontSize = 11.sp, color = Slate)
            Text(value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Navy)
        }
    }
}

@Composable
private fun MiniStat(
    label: String,
    value: String,
    hint: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .clickable { onClick() }
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 22.dp, height = 4.dp)
                .clip(RoundedCornerShape(50))
                .background(color)
        )
        Text(label, fontSize = 11.sp, color = Slate)
        Text(value, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Navy)
        Text(hint, fontSize = 10.sp, color = Color(0xFF94A3B8))
    }
}

@Composable
private fun QueueRow(
    request: LoanRequestUi,
    isNext: Boolean,
    availableBalance: Long,
    onClick: () -> Unit
) {
    val enough = request.amount <= availableBalance

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(if (isNext) Navy else Color(0xFFF1F5F9)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "${request.queuePosition}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isNext) Color.White else Slate
            )
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(request.memberName, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                if (isNext) StatusBadge("Next", Color(0xFFD97706), Color(0xFFFEF3C7))
            }
            Text(
                "${request.reason} • ${request.installments} months",
                fontSize = 11.sp,
                color = Slate
            )
        }

        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(formatRupees(request.amount), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Navy)
            Text(
                if (enough) "Balance OK" else "Short ${formatCompact(request.amount - availableBalance)}",
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = if (enough) Green else Red
            )
        }
    }
}

@Composable
private fun StatusBadge(text: String, textColor: Color, bgColor: Color) {
    Text(
        text = text,
        color = textColor,
        fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}

@Composable
private fun EmptyText(message: String) {
    Text(message, color = Color.Gray, fontSize = 13.sp)
}

/* ------------------------------------------------------------------ */
/* HELPERS                                                             */
/* ------------------------------------------------------------------ */
private fun formatRupees(value: Long): String {
    val formatter = NumberFormat.getInstance(Locale("en", "IN"))
    return "₹" + formatter.format(value)
}

private fun formatCompact(value: Long): String = when {
    value >= 100_000 -> "₹" + String.format(Locale.US, "%.1fL", value / 100_000f)
    value >= 1_000 -> "₹" + String.format(Locale.US, "%.1fK", value / 1_000f)
    else -> "₹$value"
}.replace(".0", "")

private fun percent(part: Long, whole: Long): Int =
    if (whole <= 0L) 0 else ((part * 100f) / whole).toInt().coerceIn(0, 100)