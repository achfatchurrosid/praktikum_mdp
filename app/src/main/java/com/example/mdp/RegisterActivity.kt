package com.example.mdp

import RegisterScreen
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import kotlinx.coroutines.*
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

class RegisterActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            RegisterScreen(
                onRegister = { username, password, fullname, typeCustId, phone ->
                    registerUser(username, password, fullname, typeCustId, phone)
                }
            )
        }
    }

    private fun registerUser(username: String, password: String, fullname: String, typeCustId: Int, phone: String) {
        val client = OkHttpClient()

        val json = JSONObject().apply {
            put("username", username)
            put("password", password)
            put("fullname", fullname)
            put("type_cust", typeCustId)
            put("phone", phone)
        }

        val requestBody = json.toString()
            .toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url("http://202.154.5.83:9099/api/register")
            .post(requestBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@RegisterActivity, "Gagal mendaftar", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string()
                runOnUiThread {
                    if (response.isSuccessful) {
                        Toast.makeText(this@RegisterActivity, "Register berhasil", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this@RegisterActivity, "Gagal: $body", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        })
    }
}
