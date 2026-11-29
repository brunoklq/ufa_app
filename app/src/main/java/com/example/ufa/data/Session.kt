package com.example.ufa.data

import android.content.Context
import androidx.core.content.edit

// Remembers who is logged in (Tutorial Six: Shared Preferences)
class Session(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("ufa_session", Context.MODE_PRIVATE)

    var userId: Int?
        get() = prefs.getInt(KEY_USER_ID, -1).takeIf { it != -1 }   // -1 = nobody
        set(value) = prefs.edit {
            if (value == null) remove(KEY_USER_ID) else putInt(KEY_USER_ID, value)
        }

    companion object {
        private const val KEY_USER_ID = "user_id"
    }
}