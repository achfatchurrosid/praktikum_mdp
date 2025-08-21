package com.example.mdp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.example.mdp.ui.MainScreen
import okhttp3.*
import org.json.JSONObject
import java.io.IOException
import java.text.NumberFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private var currentUserId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()

        setContent {
            val jumlahPengajuanState = remember { mutableStateOf(0) }
            val jumlahDiprosesState = remember { mutableStateOf(0) }
            val totalBiayaState = remember { mutableStateOf(0.0) }
            val totalPaymentState = remember { mutableStateOf(0.0) }

            MaterialTheme {
                MainScreen(
                    title = "Dashboard Pelanggan",
                    jumlahPengujian = jumlahPengajuanState.value,
                    jumlahDiproses = jumlahDiprosesState.value,
                    biayaFormatted = formatRupiah(totalBiayaState.value),
                    paymentFormatted = formatRupiah(totalPaymentState.value),
                    onDashboardClick = { currentUserId?.let {
                        loadDashboard(it, jumlahPengajuanState, jumlahDiprosesState, totalBiayaState, totalPaymentState)
                    } },
                    onDataPengajuanClick = {
                        startActivity(Intent(this, DataPengajuanActivity::class.java))
                    },
                    onRefreshClick = {
                        // panggil ulang loadDashboard biar refresh data dari API
                        currentUserId?.let {
                            loadDashboard(it, jumlahPengajuanState, jumlahDiprosesState, totalBiayaState, totalPaymentState)
                        }
                    }
                )
            }

            // Baca userId (dari intent atau JWT)
            val userId = intent.getStringExtra("userId")?.takeIf { it.isNotBlank() }
                ?: readUserIdFromJwt()

            if (userId.isNullOrBlank()) {
                Toast.makeText(this, "User ID tidak ditemukan. Silakan login ulang.", Toast.LENGTH_LONG).show()
                finish()
                return@setContent
            }

            currentUserId = userId
            loadDashboard(userId, jumlahPengajuanState, jumlahDiprosesState, totalBiayaState, totalPaymentState)
        }
    }

    override fun onResume() {
        super.onResume()
        currentUserId?.let {
            // refresh dashboard setiap balik ke activity
            val jumlahPengajuanState = mutableStateOf(0)
            val jumlahDiprosesState = mutableStateOf(0)
            val totalBiayaState = mutableStateOf(0.0)
            val totalPaymentState = mutableStateOf(0.0)
            loadDashboard(it, jumlahPengajuanState, jumlahDiprosesState, totalBiayaState, totalPaymentState)
        }
    }

    private fun loadDashboard(
        userId: String,
        jumlahPengajuanState: androidx.compose.runtime.MutableState<Int>,
        jumlahDiprosesState: androidx.compose.runtime.MutableState<Int>,
        totalBiayaState: androidx.compose.runtime.MutableState<Double>,
        totalPaymentState: androidx.compose.runtime.MutableState<Double>
    ) {
        val url = "http://202.154.5.83:9099/dashboard_cust/$userId"
        val client = OkHttpClient()
        val requestBuilder = Request.Builder().url(url)

        val token = getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE)
            .getString("jwt_token", null)
        if (!token.isNullOrBlank()) {
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }

        client.newCall(requestBuilder.build()).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@MainActivity, "Gagal memuat dashboard: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    runOnUiThread {
                        Toast.makeText(this@MainActivity, "Error ${response.code}: $body", Toast.LENGTH_LONG).show()
                    }
                    return
                }

                val json = JSONObject(body)
                val jmlPengajuan = json.optInt("jumlah_pengajuan", 0)
                val jmlDiproses = json.optInt("jumlah_sedang_diproses", 0)
                val biaya = if (json.isNull("total_biaya")) 0.0 else json.optDouble("total_biaya", 0.0)
                val payment = if (json.isNull("total_payment")) 0.0 else json.optDouble("total_payment", 0.0)

                runOnUiThread {
                    jumlahPengajuanState.value = jmlPengajuan
                    jumlahDiprosesState.value = jmlDiproses
                    totalBiayaState.value = biaya
                    totalPaymentState.value = payment
                }
            }
        })
    }

    private fun readUserIdFromJwt(): String? {
        val prefs = getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE)
        val token = prefs.getString("jwt_token", null) ?: return null
        return try {
            val parts = token.split(".")
            val payload = String(Base64.decode(parts[1], Base64.URL_SAFE))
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

    private fun formatRupiah(value: Double?): String {
        val amount = value ?: 0.0
        val format = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        return format.format(amount)
    }
}
