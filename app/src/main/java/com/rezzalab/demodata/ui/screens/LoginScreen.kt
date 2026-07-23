package com.rezzalab.demodata.ui.screens

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.rezzalab.demodata.data.remote.NetworkConstants
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onSubmit: (email: String, password: String, onResult: (Boolean) -> Unit) -> Unit,
    onRegisterNavigate: () -> Unit,
    onGoogleLogin: (googleToken: String, onResult: (Boolean) -> Unit) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var checking by remember { mutableStateOf(false) }
    var checkingGoogle by remember { mutableStateOf(false) }

    suspend fun processCredentialResult(result: GetCredentialResponse) {
        val credential = result.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
            checkingGoogle = true
            onGoogleLogin(idToken) { success ->
                checkingGoogle = false
                if (!success) {
                    error = "El servidor no reconocio la cuenta de Google."
                }
            }
        } else {
            error = "Google devolvio una credencial no compatible."
        }
    }

    fun handleGoogleLogin() {
        scope.launch {
            try {
                error = ""
                checkingGoogle = true
                val signInOption = GetSignInWithGoogleOption
                    .Builder(NetworkConstants.GOOGLE_WEB_CLIENT_ID)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(signInOption)
                    .build()

                val result = credentialManager.getCredential(
                    context = context,
                    request = request
                )
                processCredentialResult(result)
            } catch (e: GetCredentialCancellationException) {
                error = ""
                checkingGoogle = false
            } catch (e: NoCredentialException) {
                checkingGoogle = false
                error = "No se pudo abrir el selector. Revisa conexion y Google Play Services."
            } catch (e: Exception) {
                checkingGoogle = false
                error = "Error al iniciar con Google: ${e.message ?: "intenta nuevamente"}"
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("DemoData Lab 8", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                error = ""
            },
            label = { Text("Email") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                error = ""
            },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (passwordVisible) "Ocultar password" else "Mostrar password"
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        )

        if (error.isNotBlank()) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Button(
            enabled = !checking && !checkingGoogle,
            onClick = {
                checking = true
                onSubmit(email.trim(), password) { success ->
                    checking = false
                    if (!success) {
                        error = "No se pudo iniciar sesion. Revisa tus credenciales."
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
        ) {
            if (checking) {
                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.height(20.dp))
            } else {
                Text("Iniciar sesion")
            }
        }

        OutlinedButton(
            onClick = ::handleGoogleLogin,
            enabled = !checking && !checkingGoogle,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) {
            if (checkingGoogle) {
                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.height(20.dp))
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Continuar con Google")
                }
            }
        }

        OutlinedButton(
            onClick = onRegisterNavigate,
            enabled = !checking && !checkingGoogle,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) {
            Text("Registrar usuario")
        }
    }
}
