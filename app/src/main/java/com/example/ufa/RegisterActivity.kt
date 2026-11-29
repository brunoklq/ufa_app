package com.example.ufa
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import com.example.ufa.ui.theme.UfaTheme

class RegisterActivity : ComponentActivity() {

    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UfaTheme {
                // When registration succeeds, open Home
                LaunchedEffect(viewModel.loggedIn) {
                    if (viewModel.loggedIn) {
                        // Open Home and remove Login + Register from the back stack
                        val intent = Intent(this@RegisterActivity, MainActivity::class.java)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        startActivity(intent)
                    }
                }
                RegisterScreen(
                    onBackClick = { finish() },
                    // The screen sends the 6 values; the ViewModel validates and saves them
                    onRegisterClick = { name, email, phone, password, isLandlord, accepted ->
                        viewModel.register(name, email, phone, password, isLandlord, accepted)
                    },
                    onLoginClick = { finish() },
                    error = viewModel.error
                )
            }
        }
    }
}