package com.my.retailbankingapp.data.session

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SessionManager(context: Context? = null) {
    private val prefs = context?.applicationContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _isLoggedIn = MutableStateFlow(prefs?.getBoolean(KEY_LOGGED_IN, false) ?: false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _username = MutableStateFlow(prefs?.getString(KEY_USERNAME, null))
    val username: StateFlow<String?> = _username.asStateFlow()

    fun setLoggedIn(username: String) {
        prefs?.edit()
            ?.putBoolean(KEY_LOGGED_IN, true)
            ?.putString(KEY_USERNAME, username)
            ?.apply()
        _username.value = username
        _isLoggedIn.value = true
    }

    fun clear() {
        prefs?.edit()?.clear()?.apply()
        _username.value = null
        _isLoggedIn.value = false
    }

    private companion object {
        const val PREFS_NAME = "retailbank_session"
        const val KEY_LOGGED_IN = "logged_in"
        const val KEY_USERNAME = "username"
    }
}
