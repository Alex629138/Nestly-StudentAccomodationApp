package com.example.studentaccomodationapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.AccountCircle
import androidx.compose.material.icons.twotone.Email
import androidx.compose.material.icons.twotone.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.studentaccomodationapp.data.User
import com.example.studentaccomodationapp.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: AccommodationViewModel,
    onLoginSuccess: (User) -> Unit,
    onNavigateToSignup: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
            .padding(vertical = 76.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
        ) {
            Text(
                text = "Welcome to Nestly!",
                style = MaterialTheme.typography.displaySmall,
                color = Black,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Login to get started",
                style = MaterialTheme.typography.titleLarge,
                color = Blue,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = "Email:",
                style = MaterialTheme.typography.titleMedium,
                color = Black,
                modifier = Modifier.padding(bottom = 8.dp),
                fontWeight = FontWeight.SemiBold
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                placeholder = { Text("Enter your email...", style = MaterialTheme.typography.titleSmall) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                textStyle = MaterialTheme.typography.titleSmall,
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                leadingIcon = { Icon(Icons.TwoTone.Email, contentDescription = "Email field icon", tint = Blue) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Black,
                    unfocusedTextColor = Black,
                    focusedBorderColor = Blue,
                    unfocusedBorderColor = Black,
                    focusedLabelColor = Blue,
                    unfocusedLabelColor = Black
                )
            )
            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Password:",
                style = MaterialTheme.typography.titleMedium,
                color = Black,
                modifier = Modifier.padding(bottom = 8.dp),
                fontWeight = FontWeight.SemiBold
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = { Text("Enter your password...", style = MaterialTheme.typography.titleSmall) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                textStyle = MaterialTheme.typography.titleSmall,
                visualTransformation = PasswordVisualTransformation(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                leadingIcon = {Icon(Icons.TwoTone.Lock, contentDescription = "Password field icon", tint = Blue)},
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Black,
                    unfocusedTextColor = Black,
                    focusedBorderColor = Blue,
                    unfocusedBorderColor = Black,
                    focusedLabelColor = Blue,
                    unfocusedLabelColor = Black
                )
            )

            errorMessage?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (email.isBlank() || password.isBlank()) {
                        errorMessage = "Please fill all fields"
                    } else {
                        scope.launch {
                            viewModel.login(email, password).onSuccess { user ->
                                onLoginSuccess(user)
                            }.onFailure {
                                errorMessage = it.message ?: "Login failed"
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Blue,
                    contentColor = White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    "Welcome Back",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(
                  White,
                    Black
                ),
                shape = RoundedCornerShape(12.dp)
            ){
                Icon(Icons.TwoTone.AccountCircle, contentDescription = "Create account with google", tint = Blue)
                Text(
                    "Login with Google",
                    style = MaterialTheme.typography.titleMedium,
                    color = Black
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            TextButton(onClick = onNavigateToSignup) {
                Text(
                    "New here? Create an account",
                    style = MaterialTheme.typography.titleMedium,
                    color = Black
                )
            }
        }
    }
}