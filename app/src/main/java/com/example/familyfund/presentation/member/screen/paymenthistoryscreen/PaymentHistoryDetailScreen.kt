package com.example.familyfund.presentation.member.screen.paymenthistoryscreen

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateValue
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.familyfund.presentation.admin.screen.BoldFont
import com.example.familyfund.presentation.admin.screen.GreenColor
import com.example.familyfund.presentation.admin.screen.MediumFont
import com.example.familyfund.presentation.admin.screen.PrimaryColor
import com.example.familyfund.presentation.admin.screen.PrimaryTextColor
import com.example.familyfund.presentation.admin.screen.SecondaryTextColor
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.Point


@Preview(showSystemUi = true)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentHistoryDetailScreen() {

    var expanded by remember { mutableStateOf(false) }

    val height by animateDpAsState(
        targetValue = if (expanded) 50.dp else 0.dp,
        animationSpec = tween(durationMillis = 5000),
        label = ""
    )

    val alpha by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = tween(durationMillis = 5000),
        label = "line alpha"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "blink")

    val blink by infiniteTransition.animateValue(
        initialValue = 24.dp,
        targetValue = 30.dp,
        typeConverter = Dp.VectorConverter,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blink"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Payment Details",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = MediumFont,
                        color = PrimaryTextColor
                    )
                },
                actions = {
                    TextButton(
                        onClick = { expanded = !expanded },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.textButtonColors(
                            containerColor = GreenColor,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            "Varified",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MediumFont
                        )
                    }
                }
            )
        }
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {

            item {

                // Member Information
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "A",
                            style = MaterialTheme.typography.titleLarge,
                            color = PrimaryColor,
                            fontFamily = MediumFont
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Text(
                            "Aman Khan",
                            style = MaterialTheme.typography.titleLarge,
                            color = PrimaryTextColor,
                            fontFamily = MediumFont
                        )

                        Text(
                            "Member ID: FF120",
                            style = MaterialTheme.typography.labelMedium,
                            color = SecondaryTextColor,
                            fontFamily = MediumFont
                        )

                        Text(
                            "Monthly Contribution",
                            style = MaterialTheme.typography.labelMedium,
                            color = SecondaryTextColor,
                            fontFamily = MediumFont
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    color = SecondaryTextColor
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Payment Information
                Text(
                    "Payment Information",
                    style = MaterialTheme.typography.titleMedium,
                    color = PrimaryTextColor,
                    fontFamily = BoldFont
                )

                Spacer(modifier = Modifier.height(12.dp))

                PaymentInformation("Member Name", "Aman Khan")
                PaymentInformation("Phone Number", "98xxxx998")
                PaymentInformation("Payment For", "November 2026")
                PaymentInformation("Amount", "₹250")

                Spacer(modifier = Modifier.height(12.dp))

                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 5.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Payment Timeline
                Text(
                    "Payment Timeline",
                    style = MaterialTheme.typography.titleLarge,
                    color = PrimaryTextColor,
                    fontFamily = BoldFont
                )

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                ) {

                    // First Timeline Event
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {

                        Box(
                            modifier = Modifier.size(30.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = TablerIcons.Outlined.Point,
                                contentDescription = "Request submitted",
                                tint = Color(0xFFEA580C)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                "Payment Request Submitted",
                                style = MaterialTheme.typography.titleSmall,
                                fontFamily = BoldFont,
                                color = PrimaryTextColor
                            )

                            Text(
                                "25 Nov 2026 10:20 AM",
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = MediumFont,
                                color = PrimaryTextColor,
                                modifier = Modifier.padding(start = 5.dp)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                "Request Submitted",
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = MediumFont,
                                color = Color(0xFFEA580C),
                                modifier = Modifier
                                    .background(
                                        color = Color(0xFFFFF7ED),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .padding(
                                        horizontal = 6.dp,
                                        vertical = 3.dp
                                    )
                            )
                        }
                    }

                    // Connecting Line
                    Row {
                        Box(
                            modifier = Modifier.width(30.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            VerticalDivider(
                                modifier = Modifier.height(height),
                                color = SecondaryTextColor
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))
                    }

                    // Second Timeline Event
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {

                        Box(
                            modifier = Modifier.size(30.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = TablerIcons.Outlined.Point,
                                contentDescription = "Payment verified",
                                modifier = Modifier.size(blink),
                                tint = GreenColor
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                "Payment Verified by Admin",
                                style = MaterialTheme.typography.titleSmall,
                                fontFamily = BoldFont,
                                color = PrimaryTextColor
                            )

                            Text(
                                "26 Nov 2026 10:20 AM",
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = MediumFont,
                                color = PrimaryTextColor,
                                modifier = Modifier.padding(start = 5.dp)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                "Verified Successfully",
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = MediumFont,
                                color = Color(0xFF059669),
                                modifier = Modifier
                                    .background(
                                        color = Color(0xFFECFDF5),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .padding(
                                        horizontal = 6.dp,
                                        vertical = 3.dp
                                    )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Admin Note
                Text(
                    "Admin Note",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MediumFont,
                    color = PrimaryTextColor
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    "Payment received and verified successfully.",
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = MediumFont,
                    color = PrimaryTextColor
                )

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}


@Composable
fun PaymentInformation(
    first: String,
    second: String
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Text(
            first,
            style = MaterialTheme.typography.labelMedium,
            fontFamily = MediumFont,
            color = PrimaryTextColor
        )

        Text(
            second,
            style = MaterialTheme.typography.labelMedium,
            fontFamily = BoldFont,
            color = PrimaryTextColor
        )
    }
}
