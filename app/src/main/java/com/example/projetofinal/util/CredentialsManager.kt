package com.example.projetofinal.util

import android.content.Context
import android.content.SharedPreferences

class CredentialsManager(context: Context) {

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("login_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_EMAIL = "key_email"
        private const val KEY_PASSWORD = "key_password"
        private const val KEY_REMEMBER_ME = "key_remember_me"
    }

    fun saveCredentials(email: String, password: String, remember: Boolean) {
        with(sharedPreferences.edit()) {
            if (remember) {
                putString(KEY_EMAIL, email)
                // ATENÇÃO: Em um app real, a senha deve ser criptografada!
                putString(KEY_PASSWORD, password) 
                putBoolean(KEY_REMEMBER_ME, remember)
            } else {
                // Se o usuário não quer salvar, limpa as preferências salvas
                clear()
            }
            apply()
        }
    }

    /**
     * Carrega as credenciais salvas.
     * Retorna uma "Triple" contendo: <Email, Senha, DeveLembrar?>
     */
    fun loadCredentials(): Triple<String, String, Boolean>? {
        val remember = sharedPreferences.getBoolean(KEY_REMEMBER_ME, false)
        if (!remember) return null

        val email = sharedPreferences.getString(KEY_EMAIL, null)
        val password = sharedPreferences.getString(KEY_PASSWORD, null)

        return if (email != null && password != null) {
            Triple(email, password, remember)
        } else {
            null
        }
    }
}
