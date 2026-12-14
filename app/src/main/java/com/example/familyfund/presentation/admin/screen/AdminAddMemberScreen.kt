package com.example.familyfund.presentation.admin.screen

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.familyfund.presentation.admin.viewmodel.AdminViewModel
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.ArrowNarrowLeft

// Phone number kitne digit ka hona chahiye
private const val PHONE_LENGTH = 10

@Composable
fun AdminAddMemberScreen(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {

    val context = LocalContext.current
    val viewmodel: AdminViewModel = hiltViewModel()

    // Dono fields ka error alag-alag
    var nameError by remember { mutableStateOf(false) }
    var phoneError by remember { mutableStateOf(false) }

    /** Check karke member save kare. Button aur keyboard "Done" dono yahi use karte hain. */
    fun submit() {

        val nameOk = viewmodel.memberName.isNotBlank()
        val phoneOk = viewmodel.phoneNumber.length == PHONE_LENGTH

        nameError = !nameOk
        phoneError = !phoneOk

        if (nameOk && phoneOk) {
            onConfirm()
            Toast.makeText(context, "Member Saved", Toast.LENGTH_SHORT).show()
            onDismiss()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                // Header: back + title (title bilkul beech me)
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.align(Alignment.CenterStart)
                    ) {
                        Icon(
                            imageVector = TablerIcons.Outlined.ArrowNarrowLeft,
                            contentDescription = "Back",
                            tint = PrimaryTextColor
                        )
                    }

                    Text(
                        text = "FamilyFund",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = BoldFont,
                        color = PrimaryTextColor
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Heading
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {

                    Text(
                        text = "Create Member",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = BoldFont,
                        color = HeadingColor
                    )

                    Text(
                        text = "Add a new member to your family",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = MediumFont,
                        color = SecondaryTextColor
                    )
                }

                // Name
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = viewmodel.memberName,
                    onValueChange = {
                        viewmodel.changeMemberName(it)
                        if (nameError) nameError = it.isBlank()
                    },
                    label = {
                        Text(
                            text = "Member name",
                            style = MaterialTheme.typography.labelMedium,
                            color = SecondaryTextColor,
                            fontFamily = MediumFont
                        )
                    },
                    isError = nameError,
                    supportingText = {
                        if (nameError) {
                            Text(
                                text = "Please enter member name",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next // Next dabane par phone field par jayega
                    ),
                    shape = RoundedCornerShape(14.dp)
                )

                // Phone
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = viewmodel.phoneNumber,
                    onValueChange = { input ->
                        // Sirf digits, maximum 10
                        val digits = input.filter { it.isDigit() }.take(PHONE_LENGTH)
                        viewmodel.onPhoneNumberChange(digits)
                        if (phoneError) phoneError = digits.length != PHONE_LENGTH
                    },
                    label = {
                        Text(
                            text = "Phone number",
                            style = MaterialTheme.typography.labelMedium,
                            color = SecondaryTextColor,
                            fontFamily = MediumFont
                        )
                    },
                    prefix = { Text("+91 ") },
                    isError = phoneError,
                    supportingText = {
                        if (phoneError) {
                            Text(
                                text = "Enter a valid $PHONE_LENGTH digit phone number",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(modifier = Modifier.height(2.dp))

                // Create button
                Button(
                    onClick = { submit() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryColor,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Create Member",
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = BoldFont
                    )
                }

                Text(
                    text = "Member ID and other details\nwill be generated automatically.",
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.labelSmall,
                    color = SecondaryTextColor,
                    fontFamily = MediumFont,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}