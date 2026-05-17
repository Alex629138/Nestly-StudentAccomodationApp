package com.example.studentaccomodationapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.twotone.Email
import androidx.compose.material.icons.twotone.Lock
import androidx.compose.material.icons.twotone.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.studentaccomodationapp.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignupScreen(
    viewModel: AccommodationViewModel,
    onSignupSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("STUDENT") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Join Nestly!",
                style = MaterialTheme.typography.displaySmall,
                color = Black,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Create your account",
                style = MaterialTheme.typography.titleLarge,
                color = Blue,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = "First Name:",
                style = MaterialTheme.typography.titleMedium,
                color = Black,
                modifier = Modifier.padding(bottom = 8.dp),
                fontWeight = FontWeight.SemiBold
            )

            OutlinedTextField(
                value = firstName,
                onValueChange = { firstName = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                placeholder = {Text("Enter your first name...", style = MaterialTheme.typography.titleSmall)},
                textStyle = MaterialTheme.typography.titleSmall,
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Black,
                    unfocusedTextColor = Black,
                    focusedBorderColor = Blue,
                    unfocusedBorderColor = Black,
                    focusedLabelColor = Blue,
                    unfocusedLabelColor = Black
                )
            )
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Last Name:",
                style = MaterialTheme.typography.titleMedium,
                color = Black,
                modifier = Modifier.padding(bottom = 8.dp),
                fontWeight = FontWeight.SemiBold
            )

            OutlinedTextField(
                value = lastName,
                onValueChange = { lastName = it },
                placeholder = { Text("Enter your last name...", style = MaterialTheme.typography.titleSmall) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Black,
                    unfocusedTextColor = Black,
                    focusedBorderColor = Blue,
                    unfocusedBorderColor = Black,
                    focusedLabelColor = Blue,
                    unfocusedLabelColor = Black
                )
            )
            Spacer(modifier = Modifier.height(12.dp))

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
                placeholder = { Text("Enter your email...", style = MaterialTheme.typography.titleSmall)},
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Black,
                    unfocusedTextColor = Black,
                    focusedBorderColor = Blue,
                    unfocusedBorderColor = Black,
                    focusedLabelColor = Blue,
                    unfocusedLabelColor = Black
                )
            )
            Spacer(modifier = Modifier.height(12.dp))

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
                visualTransformation = PasswordVisualTransformation(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Black,
                    unfocusedTextColor = Black,
                    focusedBorderColor = Blue,
                    unfocusedBorderColor = Black,
                    focusedLabelColor = Blue,
                    unfocusedLabelColor = Black
                )
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(
                    selected = role == "STUDENT",
                    onClick = { role = "STUDENT" },
                    colors = RadioButtonDefaults.colors(
                        selectedColor = Blue,
                        unselectedColor = Black
                    )
                )
                Text("Student", color = Black)
                Spacer(modifier = Modifier.width(24.dp))
                RadioButton(
                    selected = role == "LANDLORD",
                    onClick = { role = "LANDLORD" },
                    colors = RadioButtonDefaults.colors(
                        selectedColor = Blue,
                        unselectedColor = Black
                    )
                )
                Text("Landlord", color = Black)
            }

            errorMessage?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    if (firstName.isBlank() || lastName.isBlank() || email.isBlank() || password.isBlank()) {
                        errorMessage = "Please fill all fields"
                    } else {
                        scope.launch {
                            viewModel.signup(firstName, lastName, email, password, role).onSuccess {
                                onSignupSuccess()
                            }.onFailure {
                                errorMessage = it.message ?: "Signup failed"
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
                    "Create Account",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            TextButton(onClick = onNavigateToLogin) {
                Text(
                    "Already have an account? Login",
                    style = MaterialTheme.typography.titleMedium,
                    color = Black
                )
            }
        }
    }
}