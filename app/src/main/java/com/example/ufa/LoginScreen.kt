package com.example.ufa

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ufa.ui.components.UfaPrimaryButton
import com.example.ufa.ui.components.UfaTextField
import com.example.ufa.ui.theme.UfaTheme

@Composable
fun LoginScreen(
    onLoginClick: (email: String, password: String) -> Unit,
    onSignUpClick: () -> Unit,
    error: String? = null
) {
    var email by rememberSaveable { mutableStateOf("") }      // survives rotation
    var password by remember { mutableStateOf("") }           // not saved on purpose (security)
    var showForgot by remember { mutableStateOf(false) }   // "Forgot password?" dialog

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Logo
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text("UFA", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }

        // Heading
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.login_title), fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text(
                stringResource(R.string.login_subtitle),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        UfaTextField(
            label = stringResource(R.string.email),
            value = email,
            onValueChange = { email = it },
            placeholder = "you@griffith.ie",
            iconRes = R.drawable.ic_mail,
            keyboardType = KeyboardType.Email
        )
        UfaTextField(
            label = stringResource(R.string.password),
            value = password,
            onValueChange = { password = it },
            placeholder = "••••••••",
            iconRes = R.drawable.ic_lock,
            isPassword = true,
            keyboardType = KeyboardType.Password
        )

        // Forgot password -> opens a dialog
        Text(
            text = stringResource(R.string.forgot_password),
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.End,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showForgot = true }
        )

        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }

        UfaPrimaryButton(text = stringResource(R.string.log_in), onClick = { onLoginClick(email, password) })

        Spacer(Modifier.height(24.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text(stringResource(R.string.no_account) + " ", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                stringResource(R.string.sign_up),
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onSignUpClick() }
            )
        }
    }

    if (showForgot) {
        AlertDialog(
            onDismissRequest = { showForgot = false },
            title = { Text("Forgot password?") },
            text = {
                Text("Your account is stored only on this phone, so the password can't be reset by email yet. Create a new account or contact support@ufa.ie.")
            },
            confirmButton = {
                TextButton(onClick = { showForgot = false }) { Text("OK") }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    UfaTheme { LoginScreen(onLoginClick = { _, _ -> }, onSignUpClick = { }) }
}