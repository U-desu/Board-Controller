package com.udesu.boardcontroller.remote

import android.content.Context
import com.udesu.boardcontroller.BuildConfig

class RemoteConfigStore(context: Context) {
    private val preferences = context.getSharedPreferences("board_controller_prefs", Context.MODE_PRIVATE)

    fun getEndpoint(): String {
        return preferences.getString(KEY_ENDPOINT, null)?.takeIf { it.isNotBlank() }
            ?: BuildConfig.DEFAULT_WS_ENDPOINT
    }

    fun setEndpoint(endpoint: String) {
        preferences.edit().putString(KEY_ENDPOINT, endpoint.trim()).apply()
    }

    companion object {
        private const val KEY_ENDPOINT = "ws_endpoint"
    }
}
