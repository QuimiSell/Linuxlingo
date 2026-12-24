package com.linuxlingo.app.security

import android.content.Context
import android.content.SharedPreferences
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

object AppSecurity {

    @Volatile
    private var cachedPrefs: SharedPreferences? = null

    fun getEncryptedPreferences(context: Context): SharedPreferences {
        return cachedPrefs ?: synchronized(this) {
            cachedPrefs ?: EncryptedSharedPreferences.create(
                context.applicationContext,
                "linuxlingo_secure_prefs",
                MasterKey.Builder(context.applicationContext)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build(),
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            ).also { cachedPrefs = it }
        }
    }

    fun createEncryptedPreferences(context: Context): SharedPreferences =
        getEncryptedPreferences(context)

    @Suppress("UNUSED_PARAMETER")
    fun enableSecureWindow(activity: ComponentActivity) {
        // Deshabilitado para permitir grabación de pantalla y capturas (ej. tutoriales de cursos)
        // activity.window.setFlags(
        //     WindowManager.LayoutParams.FLAG_SECURE,
        //     WindowManager.LayoutParams.FLAG_SECURE
        // )
    }

    fun disableSecureWindow(activity: ComponentActivity) {
        activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
    }
}
