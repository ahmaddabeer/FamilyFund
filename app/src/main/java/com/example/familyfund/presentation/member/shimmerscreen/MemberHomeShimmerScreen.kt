package com.example.familyfund.presentation.member.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberHomeShimmerScreen() {

    Scaffold(

        containerColor = BackgroundColor,

        topBar = {
            TopAppBar(
                title = {
                    ShimmerBox(width = 150.dp, height = 20.dp)
                }
            )
        }

    ) { innerPadding ->

        LazyColumn(

            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp),

            verticalArrangement = Arrangement.spacedBy(16.dp)

        ) {

            // 1. Greeting: "Hello, name" + month
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ShimmerBox(width = 200.dp, height = 26.dp)
                    ShimmerBox(width = 110.dp, height = 14.dp)
                }
            }

            // 2. My Payment card
            item {
                MyPaymentShimmerCard()
            }

            // 3. Family Fund card
            item {
                FundOverviewShimmerCard()
            }

            // 4. Quick Action heading
            item {
                ShimmerBox(width = 120.dp, height = 20.dp)
            }

            // 5. Quick Action list card
            item {
                ActionListShimmerCard()
            }
        }
    }
}


@Composable
private fun ShimmerCard(content: @Composable () -> Unit) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        content()
    }
}


@Composable
private fun MyPaymentShimmerCard() {

    ShimmerCard {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // Title + status chip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ShimmerBox(width = 110.dp, height = 18.dp)
                ShimmerBox(width = 80.dp, height = 28.dp, shape = RoundedCornerShape(50))
            }

            // Helper text
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ShimmerBox(modifier = Modifier.fillMaxWidth(), height = 14.dp)
                ShimmerBox(width = 180.dp, height = 14.dp)
            }

            // Pay Now button
            ShimmerBox(
                modifier = Modifier.fillMaxWidth(),
                height = 52.dp,
                shape = RoundedCornerShape(14.dp)
            )
        }
    }
}


@Composable
private fun FundOverviewShimmerCard() {

    ShimmerCard {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // "Family Fund" title
            ShimmerBox(width = 110.dp, height = 18.dp)

            // Balance label + amount
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ShimmerBox(width = 100.dp, height = 12.dp)
                ShimmerBox(width = 170.dp, height = 28.dp, shape = RoundedCornerShape(10.dp))
            }

            HorizontalDivider(color = Color.Black.copy(alpha = 0.06f))

            // "This month" + "X of Y paid"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ShimmerBox(width = 90.dp, height = 14.dp)
                ShimmerBox(width = 80.dp, height = 14.dp)
            }

            // Progress bar
            ShimmerBox(
                modifier = Modifier.fillMaxWidth(),
                height = 8.dp,
                shape = RoundedCornerShape(50)
            )

            // Legend: Paid / Pending
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendShimmer(textWidth = 55.dp)
                LegendShimmer(textWidth = 75.dp)
            }
        }
    }
}


@Composable
private fun LegendShimmer(textWidth: Dp) {

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ShimmerBox(width = 8.dp, height = 8.dp, shape = CircleShape)
        ShimmerBox(width = textWidth, height = 12.dp)
    }
}


@Composable
private fun ActionListShimmerCard() {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {

        ActionRowShimmer(titleWidth = 170.dp, subtitleWidth = 130.dp)

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 16.dp),
            color = Color.Black.copy(alpha = 0.06f)
        )

        ActionRowShimmer(titleWidth = 190.dp, subtitleWidth = 110.dp)

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 16.dp),
            color = Color.Black.copy(alpha = 0.06f)
        )

        ActionRowShimmer(titleWidth = 80.dp, subtitleWidth = 150.dp)
    }
}


@Composable
private fun ActionRowShimmer(titleWidth: Dp, subtitleWidth: Dp) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        // Round icon
        ShimmerBox(width = 42.dp, height = 42.dp, shape = CircleShape)

        // Title + subtitle
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ShimmerBox(width = titleWidth, height = 14.dp)
            ShimmerBox(width = subtitleWidth, height = 11.dp)
        }

        // Arrow
        ShimmerBox(width = 10.dp, height = 16.dp)
    }
}



@Composable
private fun ShimmerBox(
    modifier: Modifier = Modifier,
    width: Dp? = null,
    height: Dp,
    shape: Shape = RoundedCornerShape(8.dp)
) {

    val sizeModifier = if (width != null) {
        modifier
            .width(width)
            .height(height)
    } else {
        modifier.height(height)
    }

    Box(
        modifier = sizeModifier
            .clip(shape)
            .shimmerEffect()
    )
}