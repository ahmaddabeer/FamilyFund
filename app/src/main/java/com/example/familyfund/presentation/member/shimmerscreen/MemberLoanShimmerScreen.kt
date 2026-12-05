package com.example.familyfund.presentation.member.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.familyfund.presentation.admin.screen.BackgroundColor
import com.example.familyfund.presentation.shummer.shimmerEffect

/**
 * Poori screen wala shimmer (TopBar ke saath), Home shimmer ki tarah.
 * Seedha use karo:  MemberLoanShimmerScreen()
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberLoanShimmerScreen() {

    Scaffold(

        containerColor = BackgroundColor,

        topBar = {
            TopAppBar(
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        LoanShimmerBox(width = 140.dp, height = 16.dp)
                        LoanShimmerBox(width = 200.dp, height = 10.dp)
                    }
                }
            )
        }

    ) { innerPadding ->

        MemberLoanShimmerContent(modifier = Modifier.padding(innerPadding))
    }
}


/**
 * Sirf content (agar apna Scaffold / BottomBar alag rakhna ho):
 *   MemberLoanShimmerContent(modifier = Modifier.padding(innerPadding))
 */
@Composable
fun MemberLoanShimmerContent(modifier: Modifier = Modifier) {

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        userScrollEnabled = false
    ) {

        // 1. Summary card
        item {
            LoanShimmerCard(corner = 22.dp, elevation = 2.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        LoanStatShimmer(Modifier.weight(1f), labelWidth = 110.dp, valueWidth = 90.dp)
                        LoanStatShimmer(Modifier.weight(1f), labelWidth = 100.dp, valueWidth = 90.dp)
                    }

                    HorizontalDivider(color = Color.Black.copy(alpha = 0.06f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        LoanStatShimmer(Modifier.weight(1f), labelWidth = 90.dp, valueWidth = 40.dp)
                        LoanStatShimmer(Modifier.weight(1f), labelWidth = 80.dp, valueWidth = 30.dp)
                    }
                }
            }
        }

        // 2. "My Loans" heading
        item {
            LoanShimmerBox(width = 100.dp, height = 20.dp)
        }

        // 3. My Loans rows (Active / Rejected / Completed)
        item {
            LoanShimmerCard(corner = 20.dp, elevation = 1.dp) {

                LoanOptionRowShimmer(titleWidth = 110.dp, subtitleWidth = 170.dp)

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = Color.Black.copy(alpha = 0.06f)
                )

                LoanOptionRowShimmer(titleWidth = 120.dp, subtitleWidth = 160.dp)

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = Color.Black.copy(alpha = 0.06f)
                )

                LoanOptionRowShimmer(titleWidth = 130.dp, subtitleWidth = 150.dp)
            }
        }

        // 4. "Apply for Loan" heading
        item {
            LoanShimmerBox(width = 130.dp, height = 20.dp)
        }

        // 5. Form card: 3 fields + note
        item {
            LoanShimmerCard(corner = 20.dp, elevation = 1.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    // Loan Amount
                    LoanShimmerBox(
                        modifier = Modifier.fillMaxWidth(),
                        height = 56.dp,
                        shape = RoundedCornerShape(14.dp)
                    )

                    // Loan Date
                    LoanShimmerBox(
                        modifier = Modifier.fillMaxWidth(),
                        height = 56.dp,
                        shape = RoundedCornerShape(14.dp)
                    )

                    // Return Date
                    LoanShimmerBox(
                        modifier = Modifier.fillMaxWidth(),
                        height = 56.dp,
                        shape = RoundedCornerShape(14.dp)
                    )

                    // Note (3 lines)
                    LoanShimmerBox(
                        modifier = Modifier.fillMaxWidth(),
                        height = 100.dp,
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }
        }

        // 6. Info card
        item {
            LoanShimmerCard(corner = 14.dp, elevation = 0.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LoanShimmerBox(width = 24.dp, height = 24.dp, shape = CircleShape)

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LoanShimmerBox(modifier = Modifier.fillMaxWidth(), height = 12.dp)
                        LoanShimmerBox(width = 140.dp, height = 12.dp)
                    }
                }
            }
        }

        // 7. Submit button
        item {
            LoanShimmerBox(
                modifier = Modifier.fillMaxWidth(),
                height = 52.dp,
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}


@Composable
private fun LoanShimmerCard(
    corner: Dp,
    elevation: Dp,
    content: @Composable () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(corner),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation)
    ) {
        content()
    }
}


@Composable
private fun LoanStatShimmer(
    modifier: Modifier = Modifier,
    labelWidth: Dp,
    valueWidth: Dp
) {

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LoanShimmerBox(width = labelWidth, height = 11.dp)
        LoanShimmerBox(width = valueWidth, height = 22.dp, shape = RoundedCornerShape(10.dp))
    }
}


@Composable
private fun LoanOptionRowShimmer(titleWidth: Dp, subtitleWidth: Dp) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        // Round status icon
        LoanShimmerBox(width = 42.dp, height = 42.dp, shape = CircleShape)

        // Title + subtitle
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LoanShimmerBox(width = titleWidth, height = 14.dp)
            LoanShimmerBox(width = subtitleWidth, height = 11.dp)
        }

        // Arrow
        LoanShimmerBox(width = 10.dp, height = 16.dp)
    }
}


@Composable
private fun LoanShimmerBox(
    modifier: Modifier = Modifier,
    width: Dp? = null,
    height: Dp,
    shape: Shape = RoundedCornerShape(8.dp)
) {

    val sized = if (width != null) {
        modifier
            .width(width)
            .height(height)
    } else {
        modifier.height(height)
    }

    Box(
        modifier = sized
            .clip(shape)
            .shimmerEffect()
    )
}