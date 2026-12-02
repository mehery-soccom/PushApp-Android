package com.mehery.pushapp_android

import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.google.firebase.messaging.FirebaseMessaging
import com.mehery.pushapp.PushApp
import com.mehery.pushapp_android.ui.MykaaApp
import com.mehery.pushapp_android.ui.theme.PushAppAndroidTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pushApp = PushApp.getInstance()
        val debug = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        val ready = pushApp.initialize(
            context = this,
            appId = "demo_1753805479315",
            sandbox = true,
            debugMode = debug,
        )
        if (ready) {
            pushApp.ensureNotificationPermission(this)
            FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                val token = if (task.isSuccessful) task.result.orEmpty() else ""
                pushApp.register(token) { registered ->
                    Log.d("PushAppDemo", "register success=$registered")
                }
            }
        }

        enableEdgeToEdge()
        val loggedIn = loadPref(this, "username") != null
        setContent {
            PushAppAndroidTheme {
                MykaaApp(
                    startLoggedIn = loggedIn,
                    onSaveUser = { savePref(this, "username", it) },
                    onClearUser = { clearPref(this, "username") },
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        PushApp.getInstance().onAppForegrounded()
    }
}

fun savePref(context: Context, key: String, value: String) {
    context.getSharedPreferences("PushAppPrefs", Context.MODE_PRIVATE)
        .edit()
        .putString(key, value)
        .apply()
}

fun loadPref(context: Context, key: String): String? {
    return context.getSharedPreferences("PushAppPrefs", Context.MODE_PRIVATE)
        .getString(key, null)
}

private fun clearPref(context: Context, key: String) {
    context.getSharedPreferences("PushAppPrefs", Context.MODE_PRIVATE)
        .edit()
        .remove(key)
        .apply()
}
