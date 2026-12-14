package com.example.familyfund.presentation.member.screen

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.familyfund.presentation.admin.screen.BoldFont
import com.example.familyfund.presentation.admin.screen.HeadingColor
import com.example.familyfund.presentation.admin.screen.MediumFont
import com.example.familyfund.presentation.admin.screen.PrimaryColor
import com.example.familyfund.presentation.admin.screen.SecondaryTextColor
import com.example.familyfund.presentation.member.viewmodel.MemberViewModel
import kotlin.toString

@Composable
fun MemberEditProfileDialog(
    initialName: String,
    initialPhone: String,
    initialEmail:String,
    id: String,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var phone by remember { mutableStateOf(initialPhone) }
    var email by remember {mutableStateOf(initialEmail)}
    val context = LocalContext.current

    val nameError = name.isBlank()
    val phoneError = phone.length != 10
    val hasChanges = name.trim() != initialName || phone != initialPhone || email != initialEmail

    val viewModel: MemberViewModel = hiltViewModel()


    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                Text(
                    text = "Edit Profile",
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = BoldFont,
                    color = HeadingColor
                )

                DialogField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Full name",
                    isError = nameError && name.isNotEmpty(),
                    keyboardType = KeyboardType.Text
                )

                DialogField(
                    value = phone,
                    onValueChange = { input -> phone = input.filter { it.isDigit() }.take(10) },
                    label = "Phone number",
                    isError = phoneError && phone.isNotEmpty(),
                    keyboardType = KeyboardType.Phone
                )
                DialogField(
                    value = email,
                    onValueChange = { input ->
                        email = input.trim()
                    },
                    label = "Email address",
                    isError = email.isNotEmpty() &&
                            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches(),
                    keyboardType = KeyboardType.Email
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Cancel", fontFamily = MediumFont, color = SecondaryTextColor)
                    }

                    Button(
                        onClick = {
                           viewModel.updateMember(id,name,phone,email)
                            Toast.makeText(context,"$name Updated Successfully",Toast.LENGTH_SHORT).show()


                            onDismiss()
                            viewModel.getProfileMemberDetails(id)



                        },
                        enabled = !nameError && !phoneError && hasChanges,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryColor,
                            contentColor = Color.White,
                            disabledContainerColor = PrimaryColor.copy(alpha = 0.25f),
                            disabledContentColor = Color.White
                        )
                    ) {
                        Text("Save", fontFamily = MediumFont)
                    }
                }
            }
        }
    }
}

@Composable
private fun DialogField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isError: Boolean,
    keyboardType: KeyboardType
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        isError = isError,
        label = { Text(label, fontFamily = MediumFont) },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PrimaryColor,
            focusedLabelColor = PrimaryColor,
            cursorColor = PrimaryColor,
            unfocusedBorderColor = Color.Black.copy(alpha = 0.15f),
            unfocusedLabelColor = SecondaryTextColor,
            focusedTextColor = HeadingColor,
            unfocusedTextColor = HeadingColor
        )
    )
}