package com.example.mdp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Base64
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.example.mdp.ui.LoginScreen
import org.json.JSONObject

class LoginActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            LoginScreen(
                onLogin = { username, password ->
                    loginToServer(username, password)
                },
                onRegisterClick = {
                    startActivity(Intent(this, RegisterActivity::class.java))
                }
            )
        }
    }

    private fun loginToServer(username: String, password: String) {
        val url = "http://202.154.5.83:9099/api/login"

        val jsonBody = JSONObject().apply {
            put("username", username)
            put("password", password)
        }

        val request = JsonObjectRequest(
            Request.Method.POST, url, jsonBody,
            { response ->
                val token = response.optString("JWT", "")

                if (token.isNotEmpty()) {
                    val prefs = getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE)
                    prefs.edit().putString("jwt_token", token).apply()

                    val payload = decodeJWT(token)
                    val values = payload?.optJSONObject("values")
                    val uname = values?.optString("username", "")
                    val userId = values?.optString("userprimarykey", "")

                    Toast.makeText(this, "Login berhasil! User: $uname (ID: $userId)", Toast.LENGTH_LONG).show()

                    val intent = Intent(this, MainActivity::class.java)
                    intent.putExtra("username", uname)
                    intent.putExtra("userId", userId)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this, "Login gagal: Token kosong", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        )

        Volley.newRequestQueue(this).add(request)
    }

    private fun decodeJWT(jwt: String): JSONObject? {
        return try {
            val parts = jwt.split(".")
            if (parts.size == 3) {
                val payload = String(Base64.decode(parts[1], Base64.URL_SAFE))
                JSONObject(payload)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
}
