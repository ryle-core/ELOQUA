
package com.ryle.eloqua.ui.screens.Auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ryle.eloqua.ui.theme.ELOQUATheme

private val ForestGreen = Color(0xFF193B32)
private val WarmIvory = Color(0xFFF8F7F2)
private val ChampagneGold = Color(0xFFC6A878)
private val TextMuted = Color(0xFF718078)
private val ErrorRed = Color(0xFFB3261E)

@Composable
fun RegisterScreen(
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    errorMessage: String = "",
    onRegister: (String, String, String) -> Unit = { _, _, _ -> },
    onLogin: () -> Unit = {}
) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }

    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var confirmVisible by rememberSaveable { mutableStateOf(false) }
    var validationError by rememberSaveable { mutableStateOf("") }

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WarmIvory)
            .imePadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        // ELOQUA branding
        Text(
            text = "ELOQUA",
            fontSize = 36.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 3.sp,
            color = ForestGreen
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Your voice. Your way.",
            color = TextMuted,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Heading
        Text(
            text = "Create your account",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = ForestGreen,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Let's get you started.",
            color = TextMuted,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Name field
        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                validationError = ""
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading,
            singleLine = true,
            label = {
                Text("Full name")
            },
            placeholder = {
                Text("Enter your full name")
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Full name",
                    tint = ForestGreen
                )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text
            ),
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = ForestGreen
            ),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = ForestGreen,
                unfocusedTextColor = ForestGreen,
                disabledTextColor = TextMuted,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                disabledContainerColor = Color.White,
                cursorColor = ForestGreen,
                focusedBorderColor = ForestGreen,
                unfocusedBorderColor = ChampagneGold,
                focusedLabelColor = ForestGreen,
                unfocusedLabelColor = TextMuted,
                focusedLeadingIconColor = ForestGreen,
                unfocusedLeadingIconColor = TextMuted
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Email field
        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                validationError = ""
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading,
            singleLine = true,
            label = {
                Text("Email address")
            },
            placeholder = {
                Text("Enter your email")
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = "Email",
                    tint = ForestGreen
                )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = ForestGreen
            ),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = ForestGreen,
                unfocusedTextColor = ForestGreen,
                disabledTextColor = TextMuted,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                disabledContainerColor = Color.White,
                cursorColor = ForestGreen,
                focusedBorderColor = ForestGreen,
                unfocusedBorderColor = ChampagneGold,
                focusedLabelColor = ForestGreen,
                unfocusedLabelColor = TextMuted,
                focusedLeadingIconColor = ForestGreen,
                unfocusedLeadingIconColor = TextMuted
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Password field
        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                validationError = ""
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading,
            singleLine = true,
            label = {
                Text("Password")
            },
            placeholder = {
                Text("Create a password")
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Password",
                    tint = ForestGreen
                )
            },
            trailingIcon = {
                IconButton(
                    onClick = {
                        passwordVisible = !passwordVisible
                    },
                    enabled = !isLoading
                ) {
                    Icon(
                        imageVector = if (passwordVisible) {
                            Icons.Default.VisibilityOff
                        } else {
                            Icons.Default.Visibility
                        },
                        contentDescription = if (passwordVisible) {
                            "Hide password"
                        } else {
                            "Show password"
                        },
                        tint = ForestGreen
                    )
                }
            },
            visualTransformation = if (passwordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = ForestGreen
            ),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = ForestGreen,
                unfocusedTextColor = ForestGreen,
                disabledTextColor = TextMuted,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                disabledContainerColor = Color.White,
                cursorColor = ForestGreen,
                focusedBorderColor = ForestGreen,
                unfocusedBorderColor = ChampagneGold,
                focusedLabelColor = ForestGreen,
                unfocusedLabelColor = TextMuted,
                focusedLeadingIconColor = ForestGreen,
                unfocusedLeadingIconColor = TextMuted
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Confirm password field
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = {
                confirmPassword = it
                validationError = ""
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading,
            singleLine = true,
            label = {
                Text("Confirm password")
            },
            placeholder = {
                Text("Re-enter your password")
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Confirm password",
                    tint = ForestGreen
                )
            },
            trailingIcon = {
                IconButton(
                    onClick = {
                        confirmVisible = !confirmVisible
                    },
                    enabled = !isLoading
                ) {
                    Icon(
                        imageVector = if (confirmVisible) {
                            Icons.Default.VisibilityOff
                        } else {
                            Icons.Default.Visibility
                        },
                        contentDescription = if (confirmVisible) {
                            "Hide confirm password"
                        } else {
                            "Show confirm password"
                        },
                        tint = ForestGreen
                    )
                }
            },
            visualTransformation = if (confirmVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = ForestGreen
            ),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = ForestGreen,
                unfocusedTextColor = ForestGreen,
                disabledTextColor = TextMuted,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                disabledContainerColor = Color.White,
                cursorColor = ForestGreen,
                focusedBorderColor = ForestGreen,
                unfocusedBorderColor = ChampagneGold,
                focusedLabelColor = ForestGreen,
                unfocusedLabelColor = TextMuted,
                focusedLeadingIconColor = ForestGreen,
                unfocusedLeadingIconColor = TextMuted
            )
        )

        // Validation and Firebase errors
        val displayedError = validationError.ifBlank {
            errorMessage
        }

        if (displayedError.isNotBlank()) {
            Text(
                text = displayedError,
                color = ErrorRed,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Create account button
        Button(
            onClick = {
                when {
                    name.isBlank() -> {
                        validationError =
                            "Please enter your full name."
                    }

                    email.isBlank() -> {
                        validationError =
                            "Please enter your email address."
                    }

                    !android.util.Patterns.EMAIL_ADDRESS
                        .matcher(email.trim())
                        .matches() -> {
                        validationError =
                            "Please enter a valid email address."
                    }

                    password.length < 6 -> {
                        validationError =
                            "Password must be at least 6 characters."
                    }

                    password != confirmPassword -> {
                        validationError =
                            "Passwords do not match."
                    }

                    else -> {
                        validationError = ""
                        onRegister(
                            name.trim(),
                            email.trim(),
                            password
                        )
                    }
                }
            },
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ForestGreen,
                contentColor = Color.White,
                disabledContainerColor = ForestGreen.copy(alpha = 0.6f),
                disabledContentColor = Color.White
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 2.dp,
                pressedElevation = 0.dp
            )
        ) {
            if (isLoading) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.height(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )

                    Text(
                        text = "  Creating account...",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            } else {
                Text(
                    text = "Create Account",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Login navigation
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Already have an account?",
                color = TextMuted,
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = " Sign in",
                color = ForestGreen,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .clickable(
                        enabled = !isLoading,
                        onClick = onLogin
                    )
                    .padding(vertical = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "A voice for every thought.",
            color = TextMuted,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun RegisterScreenPreview() {
    ELOQUATheme {
        RegisterScreen()
    }
}
