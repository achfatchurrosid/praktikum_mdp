package com.example.mdp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Base64
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import okhttp3.*
import org.json.JSONObject
import java.io.IOException

class InsertPengajuanActivity : ComponentActivity() {

    data class Paket(val id: Int, val nama: String, val harga: Int)

    private var customerId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ambil customer id dari JWT
        customerId = readUserIdFromJwt()

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    InsertPengajuanScreen(
                        customerId = customerId,
                        onSubmit = { kontak, hp, email, jumlah, paketId ->
                            insertPengajuan(kontak, hp, email, jumlah, paketId)
                        }
                    )
                }
            }
        }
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

    private fun insertPengajuan(
        kontak: String,
        hp: String,
        email: String,
        jumlah: String,
        paketId: Int
    ) {
        val url = "http://202.154.5.83:9099/insert_data_pengajuan"
        val client = OkHttpClient()

        val formBody = FormBody.Builder()
            .add("customer", customerId ?: "0")
            .add("kontak_person", kontak)
            .add("no_hp", hp)
            .add("email", email)
            .add("jumlah", jumlah)
            .add("paket", paketId.toString())
            .build()

        val request = Request.Builder()
            .url(url)
            .post(formBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@InsertPengajuanActivity, "Gagal: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string().orEmpty()
                runOnUiThread {
                    if (response.isSuccessful) {
                        Toast.makeText(this@InsertPengajuanActivity, "Sukses tambah pengajuan", Toast.LENGTH_LONG).show()
                        startActivity(Intent(this@InsertPengajuanActivity, DataPengajuanActivity::class.java))
                        finish()
                    } else {
                        Toast.makeText(this@InsertPengajuanActivity, "Error ${response.code}: $body", Toast.LENGTH_LONG).show()
                    }
                }
            }
        })
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun InsertPengajuanScreen(
        customerId: String?,
        onSubmit: (String, String, String, String, Int) -> Unit
    ) {
        var kontak by remember { mutableStateOf("") }
        var hp by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var jumlah by remember { mutableStateOf("") }

        var paketList by remember { mutableStateOf(listOf<Paket>()) }
        var selectedPaket by remember { mutableStateOf<Paket?>(null) }
        var expanded by remember { mutableStateOf(false) }

        // load paket sekali
        LaunchedEffect(Unit) {
            val client = OkHttpClient()
            val req = Request.Builder().url("http://202.154.5.83:9099/master_paket").build()
            client.newCall(req).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {}
                override fun onResponse(call: Call, response: Response) {
                    val body = response.body?.string().orEmpty()
                    val arr = try { org.json.JSONArray(body) } catch (_: Exception) { null }
                    arr?.let {
                        val temp = mutableListOf<Paket>()
                        for (i in 0 until it.length()) {
                            val o = it.getJSONObject(i)
                            temp.add(Paket(o.getInt("id"), o.getString("paket_pengujian"), o.getInt("harga")))
                        }
                        paketList = temp
                    }
                }
            })
        }

        Column(modifier = Modifier.padding(16.dp)) {
            OutlinedTextField(
                value = kontak,
                onValueChange = { kontak = it },
                label = { Text("Kontak Person") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = hp,
                onValueChange = { hp = it },
                label = { Text("Nomor HP") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = jumlah,
                onValueChange = { jumlah = it },
                label = { Text("Jumlah") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))

            // dropdown paket
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                TextField(
                    value = selectedPaket?.nama ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Pilih Paket Pengujian") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    paketList.forEach { paket ->
                        DropdownMenuItem(
                            text = { Text("${paket.nama} - Rp${paket.harga}") },
                            onClick = {
                                selectedPaket = paket
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    if (kontak.isNotBlank() && hp.isNotBlank() && email.isNotBlank() &&
                        jumlah.isNotBlank() && selectedPaket != null
                    ) {
                        onSubmit(kontak, hp, email, jumlah, selectedPaket!!.id)
                    } else {
                        Toast.makeText(this@InsertPengajuanActivity, "Lengkapi semua data", Toast.LENGTH_LONG).show()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Submit")
            }
        }
    }
}
