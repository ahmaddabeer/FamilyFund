package com.example.familyfund.presentation.admin.screen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.familyfund.presentation.admin.component.AdminBottomNavigationBar

/* ------------------------------------------------------------------ */
/* SHIMMER SCREEN                                                      */
/* Layout, padding, spacing aur sizes AdminLoanManagementScreen se     */
/* same hain, isliye data aate waqt koi jump nahi hoga.                */
/* ------------------------------------------------------------------ */
@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminLoanManagementShimmer(controller: NavController) {

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Loan Dashboard", fontWeight = FontWeight.Bold, color = Color(0xFF1E3A5F))
                        Text("Interest-free family loans", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            )
        },
        bottomBar = { AdminBottomNavigationBar(controller) }
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFC))
                .padding(innerPadding),
            userScrollEnabled = false,
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 90.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // ---------- Fund overview (donut) ----------
            item {
                ShimmerCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Donut: 120dp outer, 16dp ring => 88dp hole
                        Box(modifier = Modifier.size(120.dp)) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clip(CircleShape)
                                    .shimmerEffect()
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(88.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            )
                            Column(
                                modifier = Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                ShimmerText(width = 36.dp, fontSize = 20.sp)
                                ShimmerText(width = 40.dp, fontSize = 10.sp)
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            LegendShimmer()
                            LegendShimmer()
                            ShimmerText(width = 110.dp, fontSize = 11.sp)
                        }
                    }
                }
            }

            // ---------- KPI strip ----------
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MiniStatShimmer(modifier = Modifier.weight(1f))
                    MiniStatShimmer(modifier = Modifier.weight(1f))
                    MiniStatShimmer(modifier = Modifier.weight(1f))
                }
            }

            // ---------- Repayment progress ----------
            item {
                ShimmerCard {
                    SectionHeaderShimmer(titleWidth = 130.dp)

                    repeat(3) { LoanProgressShimmer() }

                    ShimmerDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ShimmerText(width = 90.dp, fontSize = 12.sp)
                        ShimmerText(width = 60.dp, fontSize = 13.sp)
                    }
                }
            }

            // ---------- Loan queue ----------
            item {
                ShimmerCard {
                    SectionHeaderShimmer(titleWidth = 110.dp)

                    repeat(3) { index ->
                        if (index > 0) ShimmerDivider()
                        QueueRowShimmer(isNext = index == 0)
                    }
                }
            }

            // ---------- Completed loans ----------
            item {
                ShimmerCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            ShimmerText(width = 150.dp, fontSize = 14.sp)
                            ShimmerText(width = 170.dp, fontSize = 12.sp)
                        }
                        ShimmerText(width = 52.dp, fontSize = 13.sp)
                    }
                }
            }

            // ---------- Footer note ----------
            item {
                ShimmerText(width = 210.dp, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/* BUILDING BLOCKS                                                     */
/* ------------------------------------------------------------------ */

/** DashCard jaisa hi: 16 radius, 16 padding, 10 spacing */
@Composable
private fun ShimmerCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content
    )
}

/**
 * Text ki jagah shimmer line.
 * Andar ek invisible Text hai jo same fontSize ki line-height reserve karta hai,
 * is liye height hamesha real Text ke barabar aati hai (theme/font kuch bhi ho).
 * Dikhne wala shimmer Box us line ke andar thoda chhota rehta hai, gap natural lagta hai.
 */
@Composable
private fun ShimmerText(
    width: Dp,
    fontSize: TextUnit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.width(width)) {
        Text(text = " ", fontSize = fontSize, color = Color.Transparent)
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(vertical = 2.dp)
                .clip(RoundedCornerShape(4.dp))
                .shimmerEffect()
        )
    }
}

@Composable
private fun ShimmerDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Color(0xFFF1F5F9))
    )
}

/** SectionHeader: Row + TextButton (min height 40dp, 12dp horizontal padding) */
@Composable
private fun SectionHeaderShimmer(titleWidth: Dp) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ShimmerText(width = titleWidth, fontSize = 15.sp)
        Box(modifier = Modifier.padding(horizontal = 12.dp)) {
            ShimmerText(width = 48.dp, fontSize = 12.sp)
        }
    }
}

@Composable
private fun LegendShimmer() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .shimmerEffect()
        )
        Column {
            ShimmerText(width = 56.dp, fontSize = 11.sp)
            ShimmerText(width = 80.dp, fontSize = 15.sp)
        }
    }
}

@Composable
private fun MiniStatShimmer(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .height(4.dp)
                .width(22.dp)
                .clip(RoundedCornerShape(50))
                .shimmerEffect()
        )
        ShimmerText(width = 36.dp, fontSize = 11.sp)
        ShimmerText(width = 54.dp, fontSize = 17.sp)
        ShimmerText(width = 62.dp, fontSize = 10.sp)
    }
}

@Composable
private fun LoanProgressShimmer() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ShimmerText(width = 90.dp, fontSize = 13.sp)
            ShimmerText(width = 80.dp, fontSize = 12.sp)
        }
        // progress bar: height 8dp, fully rounded
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .shimmerEffect()
        )
        ShimmerText(width = 170.dp, fontSize = 11.sp)
    }
}

@Composable
private fun QueueRowShimmer(isNext: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .shimmerEffect()
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ShimmerText(width = 90.dp, fontSize = 14.sp)
                if (isNext) {
                    // StatusBadge jaisa: 10sp text, 8dp/2dp padding
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .shimmerEffect()
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Next",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Transparent
                        )
                    }
                }
            }
            ShimmerText(width = 150.dp, fontSize = 11.sp)
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            ShimmerText(width = 64.dp, fontSize = 14.sp)
            ShimmerText(width = 52.dp, fontSize = 10.sp)
        }
    }
}

/* ------------------------------------------------------------------ */
/* SHIMMER MODIFIER                                                    */
/* Agar project me pehle se shimmerEffect() hai to ye wala delete kar  */
/* dena aur apna import kar lena.                                      */
/* ------------------------------------------------------------------ */
private fun Modifier.shimmerEffect(): Modifier = composed {
    var size by remember { mutableStateOf(IntSize.Zero) }

    val transition = rememberInfiniteTransition(label = "shimmer")
    val startOffsetX by transition.animateFloat(
        initialValue = -2f * size.width,
        targetValue = 2f * size.width,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1300, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerOffset"
    )

    background(
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFFE2E8F0),
                Color(0xFFF1F5F9),
                Color(0xFFE2E8F0)
            ),
            start = Offset(startOffsetX, 0f),
            end = Offset(startOffsetX + size.width.toFloat(), size.height.toFloat())
        )
    ).onGloballyPositioned { size = it.size }
}