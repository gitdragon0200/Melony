package com.music.bitchord.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.music.bitchord.sharedui.resources.Res
import com.music.bitchord.sharedui.resources.ic_google_g
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

@Composable
fun FirebaseAuthDialog(
    onDismiss: () -> Unit,
    onSignedIn: (MelonyFirebaseAuth.UserProfile) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isCreateAccount by rememberSaveable { mutableStateOf(false) }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    fun submitEmail() {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isBlank() || password.length < 6) {
            errorMessage = if (trimmedEmail.isBlank()) {
                "Enter your email address"
            } else {
                "Password must be at least 6 characters"
            }
            return
        }
        errorMessage = null
        infoMessage = null
        busy = true
        scope.launch {
            try {
                val result = if (isCreateAccount) {
                    MelonyFirebaseAuth.signUpWithEmail(trimmedEmail, password)
                } else {
                    MelonyFirebaseAuth.signInWithEmail(trimmedEmail, password)
                }
                result.onSuccess { onSignedIn(it) }
                    .onFailure { errorMessage = it.localizedMessage ?: "Authentication failed" }
            } finally {
                busy = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text("Melony Account") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Sign in to your Melony Firebase account.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                OutlinedButton(
                    onClick = {
                        errorMessage = null
                        infoMessage = null
                        busy = true
                        scope.launch {
                            try {
                                val res = MelonyFirebaseAuth.signInWithGoogle(context)
                                res.onSuccess { onSignedIn(it) }
                                    .onFailure { errorMessage = it.localizedMessage ?: "Google sign-in failed" }
                            } finally {
                                busy = false
                            }
                        }
                    },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Image(
                        painter = painterResource(Res.drawable.ic_google_g),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Continue with Google")
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    HorizontalDivider(Modifier.weight(1f))
                    Text(
                        text = "or",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp),
                    )
                    HorizontalDivider(Modifier.weight(1f))
                }

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = !isCreateAccount,
                        onClick = { isCreateAccount = false; errorMessage = null },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        enabled = !busy,
                    ) {
                        Text("Sign In")
                    }
                    SegmentedButton(
                        selected = isCreateAccount,
                        onClick = { isCreateAccount = true; errorMessage = null },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        enabled = !busy,
                    ) {
                        Text("Create Account")
                    }
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    enabled = !busy,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    singleLine = true,
                    enabled = !busy,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { submitEmail() }),
                    modifier = Modifier.fillMaxWidth(),
                )

                if (!isCreateAccount) {
                    TextButton(
                        onClick = {
                            val trimmed = email.trim()
                            if (trimmed.isBlank()) {
                                errorMessage = "Enter your email first to reset password"
                            } else {
                                errorMessage = null
                                busy = true
                                scope.launch {
                                    try {
                                        val res = MelonyFirebaseAuth.sendPasswordReset(trimmed)
                                        res.onSuccess { infoMessage = "Password reset email sent to $trimmed" }
                                            .onFailure { errorMessage = it.localizedMessage ?: "Couldn't send reset email" }
                                    } finally {
                                        busy = false
                                    }
                                }
                            }
                        },
                        enabled = !busy,
                        modifier = Modifier.align(Alignment.End),
                    ) {
                        Text("Forgot password?")
                    }
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                if (infoMessage != null) {
                    Text(
                        text = infoMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                if (busy) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { submitEmail() }, enabled = !busy) {
                Text(if (isCreateAccount) "Create Account" else "Sign In")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !busy) {
                Text("Cancel")
            }
        },
    )
}
