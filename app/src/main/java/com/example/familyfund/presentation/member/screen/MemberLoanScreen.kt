package com.example.familyfund.presentation.member.screen

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.familyfund.presentation.admin.screen.BackgroundColor
import com.example.familyfund.presentation.admin.screen.BoldFont
import com.example.familyfund.presentation.admin.screen.HeadingColor
import com.example.familyfund.presentation.admin.screen.MediumFont
import com.example.familyfund.presentation.admin.screen.PrimaryColor
import com.example.familyfund.presentation.admin.screen.PrimaryTextColor
import com.example.familyfund.presentation.admin.screen.SecondaryTextColor
import com.example.familyfund.presentation.admin.screen.SurfaceColor
import com.example.familyfund.presentation.member.component.MemberBottomNavigationBar
import com.example.familyfund.presentation.member.viewmodel.MemberViewModel

private val LoanActiveColor = Color(0xFFEF6C00)
private val LoanRejectedColor = Color(0xFFC62828)
private val LoanCompletedColor = Color(0xFF2E7D32)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberLoanScreen(controller: NavController) {

    val context = LocalContext.current
    val viewmodel: MemberViewModel = viewModel()

    // Form state (rotation par bhi bacha rahega)
    var amount by rememberSaveable { mutableStateOf("") }
    var loanDate by rememberSaveable { mutableStateOf("") }
    var returnDate by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }

    fun showToast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    Scaffold(

        containerColor = BackgroundColor,

        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Community Loans",
                            fontFamily = BoldFont,
                            color = HeadingColor,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "Request a loan and track your records",
                            fontFamily = MediumFont,
                            style = MaterialTheme.typography.labelSmall,
                            color = SecondaryTextColor
                        )
                    }
                }
            )
        },

        bottomBar = {
            MemberBottomNavigationBar(controller)
        }

    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // 1. Summary card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = PrimaryColor,
                        contentColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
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
                            LoanStat(
                                modifier = Modifier.weight(1f),
                                label = "Remaining Amount",
                                value = "₹ 52,333"
                            )
                            LoanStat(
                                modifier = Modifier.weight(1f),
                                label = "Total Loan Given",
                                value = "₹ 52,333"
                            )
                        }

                        HorizontalDivider(
                            color = Color.White.copy(alpha = 0.30f),
                            thickness = 1.dp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            LoanStat(
                                modifier = Modifier.weight(1f),
                                label = "Total Members",
                                value = "12"
                            )
                            LoanStat(
                                modifier = Modifier.weight(1f),
                                label = "Active Loans",
                                value = "2"
                            )
                        }
                    }
                }
            }

            // 2. My Loans (baad me navigate karna hai, abhi Toast)
            item {
                Text(
                    "My Loans",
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

                    LoanOptionRow(
                        title = "Active Loans",
                        subtitle = "Loans that are running now",
                        color = LoanActiveColor,
                        onClick = {
                            // TODO: navigate to Active Loans screen
                            showToast("Active Loans")
                        }
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = Color.Black.copy(alpha = 0.06f)
                    )

                    LoanOptionRow(
                        title = "Rejected Loans",
                        subtitle = "Requests that were declined",
                        color = LoanRejectedColor,
                        onClick = {
                            // TODO: navigate to Rejected Loans screen
                            showToast("Rejected Loans")
                        }
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = Color.Black.copy(alpha = 0.06f)
                    )

                    LoanOptionRow(
                        title = "Completed Loans",
                        subtitle = "Loans that are fully repaid",
                        color = LoanCompletedColor,
                        onClick = {
                            // TODO: navigate to Completed Loans screen
                            showToast("Completed Loans")
                        }
                    )
                }
            }

            // 3. Apply for loan
            item {
                Text(
                    "Apply for Loan",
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

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {

                        OutlinedTextField(
                            value = amount,
                            onValueChange = { new ->
                                amount = new.filter { it.isDigit() }.take(9)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Loan Amount") },
                            placeholder = { Text("Enter loan amount") },
                            prefix = { Text("₹ ") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(14.dp)
                        )

                        OutlinedTextField(
                            value = loanDate,
                            onValueChange = { new ->
                                loanDate = new.filter { it.isDigit() }.take(8)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Loan Date") },
                            placeholder = { Text("DD/MM/YYYY") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            visualTransformation = DateVisualTransformation(),
                            shape = RoundedCornerShape(14.dp)
                        )

                        OutlinedTextField(
                            value = returnDate,
                            onValueChange = { new ->
                                returnDate = new.filter { it.isDigit() }.take(8)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Return Date") },
                            placeholder = { Text("DD/MM/YYYY") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            visualTransformation = DateVisualTransformation(),
                            shape = RoundedCornerShape(14.dp)
                        )

                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Additional Note (Optional)") },
                            placeholder = { Text("Write something...") },
                            minLines = 3,
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                }
            }

            // 4. Info
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceColor)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "ⓘ",
                            color = PrimaryColor,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            "Your loan request will be sent to the administrator for verification.",
                            color = PrimaryTextColor,
                            fontFamily = MediumFont,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            // 5. Submit
            item {
                Button(
                    onClick = {
                        when {
                            amount.isBlank() || amount.toLongOrNull() == 0L ->
                                showToast("Please enter loan amount")

                            loanDate.length < 8 ->
                                showToast("Please enter a valid loan date")

                            returnDate.length < 8 ->
                                showToast("Please enter a valid return date")

                            else -> {

                                viewmodel.loanRequest("ka8338","ali",amount.toDouble(),1500.0,)

                                showToast("Loan request submitted")
                                amount = ""
                                loanDate = ""
                                returnDate = ""
                                note = ""
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryColor,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        "Submit Loan Request",
                        fontFamily = BoldFont,
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}


@Composable
private fun LoanStat(
    modifier: Modifier = Modifier,
    label: String,
    value: String
) {

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            fontFamily = MediumFont,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.85f)
        )
        Text(
            text = value,
            fontFamily = BoldFont,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White
        )
    }
}


@Composable
private fun LoanOptionRow(
    title: String,
    subtitle: String,
    color: Color,
    onClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(color)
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


/**
 * User sirf digits likhta hai (12052026), screen par DD/MM/YYYY dikhta hai (12/05/2026).
 * State me sirf digits hi rehte hain.
 */
private class DateVisualTransformation : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {

        val digits = text.text.take(8)

        val formatted = buildString {
            digits.forEachIndexed { index, c ->
                if (index == 2 || index == 4) append('/')
                append(c)
            }
        }

        val mapping = object : OffsetMapping {

            override fun originalToTransformed(offset: Int): Int {
                return when {
                    offset <= 2 -> offset
                    offset <= 4 -> offset + 1
                    else -> offset + 2
                }.coerceAtMost(formatted.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                return when {
                    offset <= 2 -> offset
                    offset <= 5 -> offset - 1
                    else -> offset - 2
                }.coerceIn(0, digits.length)
            }
        }

        return TransformedText(AnnotatedString(formatted), mapping)
    }
}