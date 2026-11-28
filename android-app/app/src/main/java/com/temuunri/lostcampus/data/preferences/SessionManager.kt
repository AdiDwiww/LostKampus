package com.temuunri.lostcampus.data.preferences

import android.content.Context
import android.content.SharedPreferences
import com.temuunri.lostcampus.data.model.User
import com.temuunri.lostcampus.utils.Constants

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE)

    fun saveAuthToken(token: String) {
        prefs.edit().putString(Constants.KEY_TOKEN, token).apply()
    }

    fun getAuthToken(): String? {
        return prefs.getString(Constants.KEY_TOKEN, null)
    }

    fun saveUser(user: User) {
        prefs.edit()
            .putInt(Constants.KEY_USER_ID, user.id)
            .putString(Constants.KEY_USER_NAME, user.name ?: "")
            .putString(Constants.KEY_USER_EMAIL, user.email ?: "")
            .putString(Constants.KEY_USER_ROLE, user.role ?: "user")
            .putString(Constants.KEY_USER_NIM, user.nim ?: "")
            .putString(Constants.KEY_USER_AVATAR, user.fotoProfilUrl ?: "")
            .apply()
    }

    fun getUserId(): Int = prefs.getInt(Constants.KEY_USER_ID, -1)
    fun getUserName(): String = prefs.getString(Constants.KEY_USER_NAME, "") ?: ""
    fun getUserEmail(): String = prefs.getString(Constants.KEY_USER_EMAIL, "") ?: ""
    fun getUserRole(): String = prefs.getString(Constants.KEY_USER_ROLE, "user") ?: "user"
    fun getUserNim(): String = prefs.getString(Constants.KEY_USER_NIM, "") ?: ""
    fun getUserAvatar(): String? = prefs.getString(Constants.KEY_USER_AVATAR, null)

    val isLoggedIn: Boolean
        get() = !getAuthToken().isNullOrBlank()

    val isAdmin: Boolean
        get() = getUserRole().equals("admin", ignoreCase = true)

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}

