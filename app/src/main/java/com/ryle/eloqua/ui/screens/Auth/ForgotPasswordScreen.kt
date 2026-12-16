package com.ryle.eloqua.ui.screens.Auth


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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ryle.eloqua.ui.theme.ELOQUATheme

private val ForestGreen = Color(0xFF193B32)
private val WarmIvory = Color(0xFFF8F7F2)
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WarmIvory)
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
                tint = ForestGreen
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "ELOQUA",
            fontSize = 34.sp,
            fontWeight = FontWeight.ExtraBold,
            color = ForestGreen
        )

        Spacer(modifier = Modifier.height(36.dp))

        Text(
            text = "Forgot password?",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = ForestGreen
        )

        Text(
            text = "Don't worry. Enter your email address and we'll send you instructions to reset your password.",
            color = TextMuted,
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
            label = { Text("Email address") },
            leadingIcon = {
                Icon(Icons.Default.Email, contentDescription = null)
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ForestGreen,
                focusedLabelColor = ForestGreen,
                cursorColor = ForestGreen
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
                color = ForestGreen,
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
                when {
                    email.value.isBlank() ->
                        validationError.value = "Please enter your email address."

                    !android.util.Patterns.EMAIL_ADDRESS
                        .matcher(email.value.trim()).matches() ->
                        validationError.value = "Please enter a valid email address."

                    else -> {
                        validationError.value = ""
                        onSendResetLink(email.value.trim())
                    }
                }
            },
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ForestGreen
            )
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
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
            color = ForestGreen,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable(onClick = onBackToLogin)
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
