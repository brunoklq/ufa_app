package com.example.ufa.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// Remembers who is logged in (Tutorial Six: Shared Preferences)
class Session(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("ufa_session", Context.MODE_PRIVATE)

    var userId: Int?
        get() = prefs.getInt(KEY_USER_ID, -1).takeIf { it != -1 }   // -1 = nobody
        set(value) {
            prefs.edit {
                if (value == null) remove(KEY_USER_ID) else putInt(KEY_USER_ID, value)
            }
            state(prefs).value = value   // tell everyone who is listening (e.g. favourites)
        }

    // The logged-in user as a Flow: changes on login / logout
    val userIdFlow: StateFlow<Int?> get() = state(prefs)

    companion object {
        private const val KEY_USER_ID = "user_id"

        // One shared state for the whole app, read from SharedPreferences the first time
        private var shared: MutableStateFlow<Int?>? = null

        @Synchronized
        private fun state(prefs: SharedPreferences): MutableStateFlow<Int?> =
            shared ?: MutableStateFlow(prefs.getInt(KEY_USER_ID, -1).takeIf { it != -1 })
                .also { shared = it }
    }
}