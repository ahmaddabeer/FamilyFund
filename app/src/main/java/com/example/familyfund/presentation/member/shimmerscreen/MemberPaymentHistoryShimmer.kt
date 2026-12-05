package com.example.familyfund.presentation.member.screen.paymenthistoryscreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.familyfund.presentation.shummer.shimmerEffect


@Composable
fun MemberPaymentHistoryShimmer(modifier: Modifier = Modifier) {

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        userScrollEnabled = false
    ) {

        // Summary card
        item {
            SummaryShimmerCard()
        }

        // "All Transactions" heading + "N total"
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HistoryShimmerBox(width = 140.dp, height = 20.dp)
                HistoryShimmerBox(width = 50.dp, height = 12.dp)
            }
        }

        // Transaction rows
        items(items = List(5) { it }) {
            TransactionShimmerCard()
        }
    }
}


@Composable
private fun SummaryShimmerCard() {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // "Total Contribution"
            HistoryShimmerBox(width = 130.dp, height = 14.dp)

            // "₹ amount"
            HistoryShimmerBox(
                width = 170.dp,
                height = 32.dp,
                shape = RoundedCornerShape(10.dp)
            )

            HorizontalDivider(color = Color.Black.copy(alpha = 0.06f))

            // Two stats: Successful Payments / Pending
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatShimmer(modifier = Modifier.weight(1f), labelWidth = 120.dp, valueWidth = 90.dp)
                StatShimmer(modifier = Modifier.weight(1f), labelWidth = 60.dp, valueWidth = 90.dp)
            }
        }
    }
}


@Composable
private fun StatShimmer(
    modifier: Modifier = Modifier,
    labelWidth: Dp,
    valueWidth: Dp
) {

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HistoryShimmerBox(width = labelWidth, height = 12.dp)
        HistoryShimmerBox(width = valueWidth, height = 18.dp)
    }
}


@Composable
private fun TransactionShimmerCard() {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // Round icon
            HistoryShimmerBox(width = 44.dp, height = 44.dp, shape = CircleShape)

            // Title + date
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HistoryShimmerBox(width = 130.dp, height = 14.dp)
                HistoryShimmerBox(width = 90.dp, height = 11.dp)
            }

            // Amount / status
            HistoryShimmerBox(width = 60.dp, height = 18.dp)
        }
    }
}


@Composable
private fun HistoryShimmerBox(
    modifier: Modifier = Modifier,
    width: Dp,
    height: Dp,
    shape: Shape = RoundedCornerShape(8.dp)
) {

    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .clip(shape)
            .shimmerEffect()
    )
}