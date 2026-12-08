package com.example.ucp2pam_0230.ui.auth

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2pam_0230.R
import com.example.ucp2pam_0230.ui.AppViewModelProvider
import com.example.ucp2pam_0230.ui.components.FormField

@Composable
fun RegisterScreen(
    onRegistered: () -> Unit,
    onNavigateLogin: () -> Unit,
    viewModel: RegisterViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val successText = stringResource(R.string.register_success)

    // Registrasi berhasil: beri tahu pengguna lalu kembali ke layar Login
    LaunchedEffect(state.done) {
        if (state.done) {
            Toast.makeText(context, successText, Toast.LENGTH_SHORT).show()
            onRegistered()
        }
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(32.dp))
            Text(stringResource(R.string.title_register), style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(24.dp))
            FormField(
                value = state.username,
                onValueChange = viewModel::onUsername,
                label = stringResource(R.string.label_username),
                errorRes = state.usernameError,
            )
            FormField(
                value = state.email,
                onValueChange = viewModel::onEmail,
                label = stringResource(R.string.label_email),
                errorRes = state.emailError,
                keyboardType = KeyboardType.Email,
            )
            FormField(
                value = state.password,
                onValueChange = viewModel::onPassword,
                label = stringResource(R.string.label_password),
                errorRes = state.passwordError,
                keyboardType = KeyboardType.Password,
                isPassword = true,
            )
            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(vertical = 8.dp))
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = viewModel::submit,
                enabled = !state.loading,
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                if (state.loading) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(stringResource(R.string.action_register))
                }
            }
            TextButton(onClick = onNavigateLogin) {
                Text(stringResource(R.string.link_to_login))
            }
        }
    }
}
