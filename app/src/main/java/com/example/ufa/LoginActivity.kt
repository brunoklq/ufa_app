package com.example.ufa

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import com.example.ufa.data.Session
import com.example.ufa.ui.theme.UfaTheme

class LoginActivity : ComponentActivity() {

    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Already logged in? Skip this screen.
        if (Session(this).userId != null) {
            openHome()
            return
        }

        enableEdgeToEdge()
        setContent {
            UfaTheme {
                LaunchedEffect(viewModel.loggedIn) {
                    if (viewModel.loggedIn) openHome()
                }
                LoginScreen(
                    onLoginClick = { email, password -> viewModel.login(email, password) },
                    onSignUpClick = { startActivity(Intent(this, RegisterActivity::class.java)) },
                    error = viewModel.error
                )
            }
        }
    }

    private fun openHome() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()   // so Back from Home doesn't return to Login
    }
}