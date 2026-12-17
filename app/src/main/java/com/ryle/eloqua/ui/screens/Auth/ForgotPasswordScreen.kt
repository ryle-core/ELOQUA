
package com.ryle.eloqua.ui.screens.Auth

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ryle.eloqua.ui.theme.ELOQUATheme

private val ForestGreen = Color(0xFF193B32)
private val TextMuted = Color(0xFF718078)

@Composable
fun ForgotPasswordScreen(
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    successMessage: String = "",
    errorMessage: String = "",
    onSendResetLink: (String) -> Unit = {},
    onBackToLogin: () -> Unit = {}
) {
    val email = remember { mutableStateOf("") }
    val validationError = remember { mutableStateOf("") }

    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        IconButton(
            onClick = onBackToLogin,
            modifier = Modifier.align(Alignment.Start)
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back to login",
                tint = colors.primary
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "ELOQUA",
            fontSize = 34.sp,
            fontWeight = FontWeight.ExtraBold,
            color = colors.primary
        )

        Spacer(modifier = Modifier.height(36.dp))

        Text(
            text = "Forgot password?",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = colors.onBackground
        )

        Text(
            text = "Enter your email address and we'll send you instructions to reset your password.",
            color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 12.dp, bottom = 28.dp)
        )

        OutlinedTextField(
            value = email.value,
            onValueChange = {
                email.value = it
                validationError.value = ""
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !isLoading,
            label = { Text("Email address") },
            placeholder = { Text("example@email.com") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = null
                )
            },
            trailingIcon = {
                if (email.value.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            email.value = ""
                            validationError.value = ""
                        },
                        enabled = !isLoading
                    ) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear email"
                        )
                    }
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            visualTransformation = VisualTransformation.None,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = colors.onSurface
            ),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = colors.onSurface,
                unfocusedTextColor = colors.onSurface,
                disabledTextColor = colors.onSurfaceVariant,
                focusedBorderColor = colors.primary,
                unfocusedBorderColor = colors.outline,
                focusedLabelColor = colors.primary,
                cursorColor = colors.primary,
                focusedLeadingIconColor = colors.primary,
                unfocusedLeadingIconColor = colors.onSurfaceVariant
            )
        )

        val displayedError = validationError.value.ifBlank {
            errorMessage
        }

        if (displayedError.isNotBlank()) {
            Text(
                text = displayedError,
                color = Color(0xFFB3261E),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
            )
        }

        if (successMessage.isNotBlank()) {
            Text(
                text = successMessage,
                color = Color(0xFF26834A),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val enteredEmail = email.value.trim()

                when {
                    enteredEmail.isBlank() -> {
                        validationError.value =
                            "Please enter your email address."
                    }

                    !Patterns.EMAIL_ADDRESS.matcher(enteredEmail).matches() -> {
                        validationError.value =
                            "Please enter a valid email address."
                    }

                    else -> {
                        validationError.value = ""
                        onSendResetLink(enteredEmail)
                    }
                }
            },
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.primary,
                contentColor = colors.onPrimary
            )
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = colors.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "Send Reset Instructions",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Back to Sign In",
            color = colors.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable(
                enabled = !isLoading,
                onClick = onBackToLogin
            )
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun ForgotPasswordScreenPreview() {
    ELOQUATheme {
        ForgotPasswordScreen()
    }
}
