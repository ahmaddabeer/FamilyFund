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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.familyfund.data.local.UserPreferences
import com.example.familyfund.presentation.admin.screen.BackgroundColor
import com.example.familyfund.presentation.admin.screen.BoldFont
import com.example.familyfund.presentation.admin.screen.HeadingColor
import com.example.familyfund.presentation.admin.screen.MediumFont
import com.example.familyfund.presentation.admin.screen.PrimaryColor
import com.example.familyfund.presentation.admin.screen.PrimaryTextColor
import com.example.familyfund.presentation.admin.screen.SecondaryTextColor
import com.example.familyfund.presentation.admin.screen.SurfaceColor
import com.example.familyfund.presentation.member.component.MemberBottomNavigationBar
import com.example.familyfund.presentation.member.uistate.MemberLoanScreenUiState
import com.example.familyfund.presentation.member.viewmodel.MemberViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.logging.SimpleFormatter

private val LoanActiveColor = Color(0xFFEF6C00)
private val LoanRejectedColor = Color(0xFFC62828)
private val LoanCompletedColor = Color(0xFF2E7D32)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberLoanScreen(controller: NavController) {

    val context = LocalContext.current
    val viewmodel: MemberViewModel = hiltViewModel()
    val membeLoanUiState by viewmodel.memberLoanScreenUiState.collectAsStateWithLifecycle()



    var showConfirmationDialog by rememberSaveable {
        mutableStateOf(false)
    }
    val userPreferences = remember { UserPreferences(context.applicationContext) }
    val member by userPreferences.userSession.collectAsStateWithLifecycle(initialValue = null)

    val id = member?.id

    LaunchedEffect(Unit) {

        viewmodel.getLoanScreenData()
    }
    // Form state (rotation par bhi bacha rahega)
    var amount by rememberSaveable { mutableStateOf("") }
    var monthlyinstrallement by rememberSaveable { mutableStateOf("") }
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





       when(val state = membeLoanUiState ){


           is MemberLoanScreenUiState.Loading ->{

               MemberLoanShimmerScreen()
           }

           is MemberLoanScreenUiState.Success->{

               val totalComplete = state.allPaymentRecord.filter { it.status == "Complete" }.count()
               val totalAmount = totalComplete*250
               val totalMember = state.allmember.filter { it.isActive }.count()


               if (showConfirmationDialog) {

                   AlertDialog(
                       onDismissRequest = {
                           showConfirmationDialog = false
                       },

                       title = {
                           Text(
                               text = "Confirm Loan Request",
                               fontFamily = BoldFont,
                               color = HeadingColor
                           )
                       },

                       text = {
                           Column(
                               verticalArrangement = Arrangement.spacedBy(12.dp)
                           ) {

                               Text(
                                   text = "Please review your loan details before submitting.",
                                   color = SecondaryTextColor,
                                   style = MaterialTheme.typography.bodySmall
                               )

                               HorizontalDivider()

                               LoanConfirmationRow(
                                   label = "Loan Amount",
                                   value = "₹ ${amount.toLongOrNull() ?: 0}"
                               )

                               LoanConfirmationRow(
                                   label = "Monthly Installment",
                                   value = "₹ ${monthlyinstrallement.toLongOrNull() ?: 0}"
                               )

                               LoanConfirmationRow(
                                   label = "Return Date",
                                   value = "${returnDate.take(2)}/${returnDate.drop(2).take(2)}/${returnDate.takeLast(4)}"
                               )

                               if (note.isNotBlank()) {
                                   LoanConfirmationRow(
                                       label = "Your Note",
                                       value = note
                                   )
                               }

                               HorizontalDivider()

                               Text(
                                   text = "Your request will be sent to the administrator for approval.",
                                   color = SecondaryTextColor,
                                   style = MaterialTheme.typography.bodySmall
                               )
                           }
                       },

                       confirmButton = {
                           TextButton(
                               onClick = {

                                   val memberName = state.allmember.find {
                                       it.memberId == id
                                   }?.name.orEmpty()

                                   val dateInLong = SimpleDateFormat(
                                       "ddMMyyyy",
                                       Locale.US
                                   ).parse(returnDate)?.time ?: 0L

                                   viewmodel.loanRequest(
                                       id.toString(),
                                       memberName,
                                       amount.toDouble(),
                                       monthlyinstrallement.toDouble(),
                                       dateInLong,
                                       note
                                   )

                                   showConfirmationDialog = false

                                   amount = ""
                                   monthlyinstrallement = ""
                                   returnDate = ""
                                   note = ""

                                   showToast("Loan request submitted")
                               }
                           ) {
                               Text(
                                   "Confirm",
                                   color = PrimaryColor,
                                   fontFamily = BoldFont
                               )
                           }
                       },

                       dismissButton = {
                           TextButton(
                               onClick = {
                                   showConfirmationDialog = false
                               }
                           ) {
                               Text(
                                   "Cancel",
                                   color = SecondaryTextColor
                               )
                           }
                       },

                       containerColor = Color.White,
                       shape = RoundedCornerShape(20.dp)
                   )
               }

               LazyColumn(
                   modifier = Modifier
                       .fillMaxSize()
                       .padding(top=innerPadding.calculateTopPadding())
                       .padding(horizontal = 16.dp)
                       .imePadding()
                   ,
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
                                       value = "₹ $totalAmount"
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
                                       value = totalMember.toString()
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
                                   visualTransformation = IndianCurrencyVisualTransformation(),

                                   shape = RoundedCornerShape(14.dp)
                               )

                               OutlinedTextField(
                                   value = monthlyinstrallement,
                                   onValueChange = { new ->
                                       monthlyinstrallement = new.filter { it.isDigit() }.take(9)
                                   },
                                   modifier = Modifier.fillMaxWidth(),
                                   label = { Text("Monthly Installment") },
                                   singleLine = true,
                                   visualTransformation = IndianCurrencyVisualTransformation(),
                                   keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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

                               val error = validateLoanForm(
                                   amount = amount,
                                   installment = monthlyinstrallement,
                                   returnDate = returnDate,
                                   availableBalance = totalAmount.toLong()
                               )

                               if (error != null) {
                                   showToast(error)
                               } else {
                                   showConfirmationDialog = true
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

           is MemberLoanScreenUiState.Error->{

               Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center){

                   Text(state.message)
               }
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


// , append

class IndianCurrencyVisualTransformation : VisualTransformation {
    private val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))

    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text
        if (digits.isEmpty()) return TransformedText(text, OffsetMapping.Identity)

        val formatted = digits.toLongOrNull()?.let { formatter.format(it) } ?: digits

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                var seen = 0
                formatted.forEachIndexed { index, c ->
                    if (seen == offset) return index
                    if (c.isDigit()) seen++
                }
                return formatted.length
            }

            override fun transformedToOriginal(offset: Int): Int =
                formatted.take(offset.coerceIn(0, formatted.length)).count { it.isDigit() }
        }

        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}


@Composable
private fun LoanConfirmationRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = SecondaryTextColor,
            style = MaterialTheme.typography.bodyMedium
        )

        Text(
            text = value,
            color = HeadingColor,
            fontFamily = BoldFont,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}


private fun validateLoanForm(
    amount: String,
    installment: String,
    returnDate: String,
    availableBalance: Long
): String? {

    val loanAmount = amount.toLongOrNull()
        ?: return "Please enter a valid loan amount"

    val monthlyInstallment = installment.toLongOrNull()
        ?: return "Please enter a valid monthly installment"

    if (loanAmount <= 0) {
        return "Loan amount must be greater than zero"
    }

    if (loanAmount > availableBalance) {
        return "Insufficient available balance"
    }

    if (monthlyInstallment <= 0) {
        return "Monthly installment must be greater than zero"
    }

    if (monthlyInstallment > loanAmount) {
        return "Installment cannot be greater than loan amount"
    }

    if (returnDate.length != 8) {
        return "Enter date in DD/MM/YYYY format"
    }

    val dateFormat = SimpleDateFormat("ddMMyyyy", Locale.US).apply {
        isLenient = false
    }

    val enteredDate = runCatching {
        dateFormat.parse(returnDate)
    }.getOrNull() ?: return "Invalid date. Please check day, month and year"

    val today = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.time

    if (enteredDate.before(today)) {
        return "Return date cannot be in the past"
    }
    return null
}