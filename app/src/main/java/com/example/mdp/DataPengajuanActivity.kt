package com.example.mdp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.mdp.ui.DataPengajuanScreen
import okhttp3.*
import org.json.JSONObject

class DataPengajuanActivity : ComponentActivity() {

    private val client = OkHttpClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val userId = intent.getStringExtra("userId") ?: readUserIdFromJwt()
        if (userId == null) {
            Toast.makeText(this, "User ID tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setContent {
            DataPengajuanScreen(
                userId = userId,
                client = client,
                token = getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE)
                    .getString("jwt_token", null),
                onBack = { finish() },
                onAdd = {
                    val intent = Intent(this, InsertPengajuanActivity::class.java)
                    startActivity(intent)
                }
            )
        }
    }

    private fun readUserIdFromJwt(): String? {
        val prefs = getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE)
        val token = prefs.getString("jwt_token", null) ?: return null
        return try {
            val parts = token.split(".")
            val payload = String(android.util.Base64.decode(parts[1], android.util.Base64.URL_SAFE))
            val values = JSONObject(payload).optJSONObject("values")
            when {
                values?.has("userprimarykey") == true -> values.opt("userprimarykey").toString()
                values?.has("userid") == true -> values.opt("userid").toString()
                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }
}
