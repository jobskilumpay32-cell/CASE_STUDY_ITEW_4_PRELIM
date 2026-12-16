package com.example.groupings.feature.auth.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch

@Composable
fun AuthAndProfileScreen(
    webClientId: String,
    onContinueToApp: () -> Unit = {},
    viewModel: AuthViewModel = hiltViewModel()
) {
    val user by viewModel.currentUser.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var isRegisterMode by remember { mutableStateOf(false) }
    var displayName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var profileNameInput by remember(user?.displayName) {
        mutableStateOf(user?.displayName.orEmpty())
    }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    fun launchGoogleSignIn() {
        if (webClientId.isBlank()) {
            viewModel.onGoogleSignInError("Google Web Client ID is not configured yet.")
            return
        }
        coroutineScope.launch {
            try {
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(webClientId)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val result = credentialManager.getCredential(context = context, request = request)
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(result.credential.data)
                viewModel.onGoogleIdTokenReceived(googleIdTokenCredential.idToken)
            } catch (e: GetCredentialException) {
                viewModel.onGoogleSignInError(e.message ?: "Google sign-in cancelled or failed")
            } catch (e: Exception) {
                viewModel.onGoogleSignInError(e.message ?: "Unexpected sign-in error")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (user == null) {
            Text(
                text = if (isRegisterMode) "Create PresyoGas Account" else "PresyoGas Sign In",
                style = MaterialTheme.typography.headlineSmall
            )

            if (isRegisterMode) {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (uiState.isLoading) {
                CircularProgressIndicator()
            } else {
                Button(
                    onClick = {
                        if (isRegisterMode) {
                            viewModel.register(email, password, displayName)
                        } else {
                            viewModel.login(email, password)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isRegisterMode) "Register" else "Sign In")
                }

                OutlinedButton(
                    onClick = { launchGoogleSignIn() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Continue with Google")
                }

                TextButton(onClick = { isRegisterMode = !isRegisterMode }) {
                    Text(
                        if (isRegisterMode) "Already have an account? Sign in"
                        else "Need an account? Register"
                    )
                }
            }
        } else {
            Text(
                text = "User Profile Setup",
                style = MaterialTheme.typography.headlineSmall
            )

            Text(
                text = "Signed in as: ${user?.email ?: user?.uid.orEmpty()}",
                style = MaterialTheme.typography.bodyMedium
            )

            OutlinedTextField(
                value = profileNameInput,
                onValueChange = { profileNameInput = it },
                label = { Text("Display Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (uiState.statusMessage != null) {
                Text(
                    text = uiState.statusMessage!!,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (uiState.isLoading) {
                CircularProgressIndicator()
            } else {
                Button(
                    onClick = { viewModel.updateProfileName(profileNameInput) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Profile")
                }

                OutlinedButton(
                    onClick = onContinueToApp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Continue to PresyoGas")
                }

                TextButton(onClick = { viewModel.logout() }) {
                    Text("Logout")
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}


