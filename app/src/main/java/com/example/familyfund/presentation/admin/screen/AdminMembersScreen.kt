package com.example.familyfund.presentation.admin.screen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.familyfund.model.MemberModel
import com.example.familyfund.model.PaymentRequestModel
import com.example.familyfund.presentation.admin.component.AdminBottomNavigationBar
import com.example.familyfund.presentation.admin.uistate.AdminMemberScreenUiState
import com.example.familyfund.presentation.admin.viewmodel.AdminViewModel
import com.example.familyfund.presentation.shummer.shimmerEffect
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.ArrowBadgeLeft
import dev.seyfarth.tablericons.outlined.ArrowBadgeRight
import dev.seyfarth.tablericons.outlined.CalendarCheck
import dev.seyfarth.tablericons.outlined.ChevronRight
import dev.seyfarth.tablericons.outlined.Search
import dev.seyfarth.tablericons.outlined.UserPlus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val FILTER_ALL = "All"
private const val FILTER_PAID = "Paid"
private const val FILTER_PENDING = "Pending"
private const val FILTER_LOAN = "Loan"

private const val STATUS_COMPLETE = "Complete"

private val filters = listOf(FILTER_ALL, FILTER_PAID, FILTER_PENDING, FILTER_LOAN)

// =====================================================================
// Admin Members Screen
// =====================================================================

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminMembersScreen(controller: NavController) {

    val viewmodel: AdminViewModel = hiltViewModel()
    val adminMemberUiState by viewmodel.adminMemberUiState.collectAsStateWithLifecycle()

    // Month navigation (Paid / Pending filter ke liye)
    val availableMonths = viewmodel.availableMonths
    val lastMonth = availableMonths.lastIndex
    var monthIndex by remember { mutableStateOf(0) }

    // Screen state
    var addMemberScreenActive by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(FILTER_ALL) }

    // Screen khulte hi data load
    LaunchedEffect(Unit) {
        viewmodel.getAvilableMoths()
        viewmodel.getAllMember()
    }

    // Month badalte hi us mahine ki payments load
    LaunchedEffect(viewmodel.filterDate) {
        viewmodel.getMonthlyPaymentRecord()
    }

    // Selected month ka naam, jaise "2026-12"
    val monthTitle = remember(viewmodel.filterDate) {
        SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date(viewmodel.filterDate))
    }

    val query = searchQuery.trim()

    Scaffold(

        containerColor = BackgroundColor,

        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Members",
                            fontFamily = BoldFont,
                            color = HeadingColor
                        )
                        Text(
                            text = "Manage your family members",
                            style = MaterialTheme.typography.labelSmall,
                            color = SecondaryTextColor
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { addMemberScreenActive = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = SurfaceColor,
                            contentColor = PrimaryColor
                        )
                    ) {
                        Icon(
                            imageVector = TablerIcons.Outlined.UserPlus,
                            contentDescription = "Add Member"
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

            // 1. Total members
            item {
                TotalMembersCard(state = adminMemberUiState)
            }

            // 2. Search
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search by name or phone") },
                    leadingIcon = {
                        Icon(
                            imageVector = TablerIcons.Outlined.Search,
                            contentDescription = "Search"
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // 3. Filter chips
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    filters.forEach { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter) },
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }
            }

            // 4. List (filter ke hisaab se)
            when (selectedFilter) {

                // ---------------- ALL ----------------
                FILTER_ALL -> {

                    item { SectionTitle("Member List") }

                    memberStateContent(adminMemberUiState) { state ->

                        val list = state.member.filter { it.matches(query) }

                        when {

                            state.member.isEmpty() -> item {
                                AddMemberEmptyState(onAddClick = { addMemberScreenActive = true })
                            }

                            list.isEmpty() -> messageItem("No member found")

                            else -> items(items = list) { member ->
                                CardAllMember(member)
                            }
                        }
                    }
                }

                // ---------------- PAID ----------------
                FILTER_PAID -> {

                    item {
                        MonthSwitcher(
                            title = monthTitle,
                            canGoOlder = monthIndex < lastMonth,
                            canGoNewer = monthIndex > 0,
                            onOlder = {
                                monthIndex++
                                viewmodel.onFilterDateChange(availableMonths[monthIndex].toLong())
                            },
                            onNewer = {
                                monthIndex--
                                viewmodel.onFilterDateChange(availableMonths[monthIndex].toLong())
                            }
                        )
                    }

                    memberStateContent(adminMemberUiState) { state ->

                        val paid = state.monthlyPayment
                            .filter { it.status == STATUS_COMPLETE }
                            .filter { it.memberName.matchesQuery(query) }

                        if (paid.isEmpty()) {
                            messageItem("No Activity")
                        } else {
                            items(items = paid) { payment ->
                                CardMontlyPayment(
                                    paymentlist = payment,
                                    icon = TablerIcons.Outlined.CalendarCheck
                                )
                            }
                        }
                    }
                }

                // ---------------- PENDING ----------------
                FILTER_PENDING -> {

                    item {
                        MonthSwitcher(
                            title = monthTitle,
                            canGoOlder = monthIndex < lastMonth,
                            canGoNewer = monthIndex > 0,
                            onOlder = {
                                monthIndex++
                                viewmodel.onFilterDateChange(availableMonths[monthIndex].toLong())
                            },
                            onNewer = {
                                monthIndex--
                                viewmodel.onFilterDateChange(availableMonths[monthIndex].toLong())
                            }
                        )
                    }

                    memberStateContent(adminMemberUiState) { state ->

                        // Jinki is mahine koi payment entry hi nahi hai
                        val pending = state.member
                            .filter { member ->
                                state.monthlyPayment.none { it.memberId == member.memberId }
                            }
                            .filter { it.matches(query) }

                        if (pending.isEmpty()) {
                            messageItem("No Pending Payment")
                        } else {
                            items(items = pending) { member ->
                                CardAllMember(member)
                            }
                        }
                    }
                }

                // ---------------- LOAN ----------------
                FILTER_LOAN -> {

                    item { SectionTitle("Loans") }

                    // TODO: loan members ki list yaha aayegi
                    messageItem("Loan records coming soon")
                }
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (addMemberScreenActive) {
        AdminAddMemberScreen(
            { addMemberScreenActive = false },
            { viewmodel.createMember() }
        )
    }
}


// =====================================================================
// List helpers (LazyColumn ke andar use hote hain)
// =====================================================================

/** Loading / Error ek jagah handle. Success ka content caller deta hai. */
private fun LazyListScope.memberStateContent(
    state: AdminMemberScreenUiState,
    onSuccess: LazyListScope.(AdminMemberScreenUiState.Success) -> Unit
) {
    when (state) {
        is AdminMemberScreenUiState.Loading -> shimmerItems()
        is AdminMemberScreenUiState.Success -> onSuccess(state)
        is AdminMemberScreenUiState.Error -> messageItem(state.message, height = 120.dp)
    }
}


/** Loading ke time 10 shimmer rows. */
private fun LazyListScope.shimmerItems(count: Int = 10) {
    items(count) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .clip(RoundedCornerShape(14.dp))
                .shimmerEffect()
        )
    }
}


/** Beech me ek message (empty state / error). */
private fun LazyListScope.messageItem(text: String, height: Dp = 200.dp) {
    item {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = BoldFont,
                color = SecondaryTextColor
            )
        }
    }
}


// =====================================================================
// Search helpers
// =====================================================================

private fun String.matchesQuery(query: String): Boolean {
    return query.isBlank() || contains(query, ignoreCase = true)
}

private fun MemberModel.matches(query: String): Boolean {
    return name.matchesQuery(query) || phone.matchesQuery(query)
}


// =====================================================================
// UI pieces
// =====================================================================

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontFamily = BoldFont,
        color = HeadingColor
    )
}


@Composable
private fun TotalMembersCard(state: AdminMemberScreenUiState) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceColor)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {

        Text(
            text = "TOTAL MEMBERS",
            style = MaterialTheme.typography.labelMedium,
            color = SecondaryTextColor,
            fontFamily = MediumFont
        )

        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            when (state) {

                is AdminMemberScreenUiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .height(30.dp)
                            .width(150.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .shimmerEffect()
                    )
                }

                is AdminMemberScreenUiState.Success -> {

                    Text(
                        text = state.member.size.toString(),
                        style = MaterialTheme.typography.headlineMedium,
                        fontFamily = BoldFont,
                        color = HeadingColor
                    )

                    Text(
                        text = "Registered members",
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryTextColor,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                }

                is AdminMemberScreenUiState.Error -> Unit
            }
        }
    }
}


/** Paid / Pending ke upar: < 2026-12 > */
@Composable
private fun MonthSwitcher(
    title: String,
    canGoOlder: Boolean,
    canGoNewer: Boolean,
    onOlder: () -> Unit,
    onNewer: () -> Unit
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {

        IconButton(onClick = onOlder, enabled = canGoOlder) {
            Icon(
                imageVector = TablerIcons.Outlined.ArrowBadgeLeft,
                contentDescription = "Previous month",
                tint = if (canGoOlder) PrimaryColor else SecondaryTextColor.copy(alpha = 0.5f)
            )
        }

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontFamily = BoldFont,
            color = HeadingColor
        )

        IconButton(onClick = onNewer, enabled = canGoNewer) {
            Icon(
                imageVector = TablerIcons.Outlined.ArrowBadgeRight,
                contentDescription = "Next month",
                tint = if (canGoNewer) PrimaryColor else SecondaryTextColor.copy(alpha = 0.5f)
            )
        }
    }
}


/** Ek bhi member na ho to. */
@Composable
private fun AddMemberEmptyState(onAddClick: () -> Unit) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        contentAlignment = Alignment.Center
    ) {
        Button(
            onClick = onAddClick,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryColor,
                contentColor = Color.White
            )
        ) {
            Text("Add Member", fontFamily = MediumFont)
        }
    }
}


// =====================================================================
// Rows
// =====================================================================

@Composable
private fun CardAllMember(
    member: MemberModel,
    onClick: () -> Unit = {}
) {
    PersonRow(
        name = member.name,
        subtitle = member.phone,
        icon = TablerIcons.Outlined.ChevronRight,
        iconTint = PrimaryColor,
        onClick = onClick
    )
}


@Composable
private fun CardMontlyPayment(
    paymentlist: PaymentRequestModel,
    onClick: () -> Unit = {},
    icon: ImageVector
) {
    PersonRow(
        name = paymentlist.memberName,
        subtitle = paymentlist.status,
        icon = icon,
        iconTint = GreenColor,
        onClick = onClick
    )
}


/** Dono rows ka same layout: gol avatar + naam + chhoti line + aage icon. */
@Composable
private fun PersonRow(
    name: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    onClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(SurfaceColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = name.firstOrNull()?.uppercase() ?: "?",
                color = PrimaryColor,
                fontFamily = BoldFont,
                style = MaterialTheme.typography.titleMedium
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = name,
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

        Icon(
            imageVector = icon,
            contentDescription = "View Details",
            tint = iconTint,
            modifier = Modifier.size(20.dp)
        )
    }
}