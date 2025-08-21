package com.example.mdp.ui

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.mdp.model.Pengajuan
import okhttp3.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

@Composable
fun DataPengajuanScreen(
    userId: String,
    client: OkHttpClient,
    token: String?,
    onBack: () -> Unit,
    onAdd: () -> Unit
) {
    val context = LocalContext.current
    val pengajuanList = remember { mutableStateListOf<Pengajuan>() }

    // load data sekali
    LaunchedEffect(Unit) {
        loadDataPengajuan(userId, client, token, pengajuanList, context)
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Data Pengajuan",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.alignByBaseline()
            )

            Button(
                onClick = onAdd,
                modifier = Modifier.height(40.dp)
            ) {
                Text("Add")
            }
        }

        Spacer(Modifier.height(16.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(pengajuanList, key = { it.id_pengajuan }) { item ->
                PengajuanItem(
                    pengajuan = item,
                    onDelete = {
                        deletePengajuan(item.id_pengajuan, client, pengajuanList, context)
                    }
                )
            }
        }

        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
        ) {
            Text("Kembali")
        }
    }
}

private fun loadDataPengajuan(
    userId: String,
    client: OkHttpClient,
    token: String?,
    pengajuanList: MutableList<Pengajuan>,
    context: android.content.Context
) {
    val url = "http://202.154.5.83:9099/data_pengajuan/$userId"
    val requestBuilder = Request.Builder().url(url)
    if (!token.isNullOrBlank()) {
        requestBuilder.addHeader("Authorization", "Bearer $token")
    }

    client.newCall(requestBuilder.build()).enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            (context as? android.app.Activity)?.runOnUiThread {
                Toast.makeText(context, "Gagal load data: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }

        override fun onResponse(call: Call, response: Response) {
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                (context as? android.app.Activity)?.runOnUiThread {
                    Toast.makeText(context, "Error ${response.code}: $body", Toast.LENGTH_LONG).show()
                }
                return
            }

            val jsonArray = JSONArray(body)
            pengajuanList.clear()
            for (i in 0 until jsonArray.length()) {
                val obj: JSONObject = jsonArray.getJSONObject(i)
                val pengajuan = Pengajuan(
                    id_pengajuan = obj.optString("id"), // sesuaikan field dari API
                    no_pengajuan = obj.optString("no_pengajuan"),
                    nama_customer = obj.optString("nama_customer"),
                    tanggal = obj.optString("tanggal")
                )
                pengajuanList.add(pengajuan)
            }
        }
    })
}

private fun deletePengajuan(
    id: String,
    client: OkHttpClient,
    pengajuanList: MutableList<Pengajuan>,
    context: android.content.Context
) {
    val url = "http://202.154.5.83:9099/delete_data_pengajuan/$id"
    val request = Request.Builder().url(url).build()

    client.newCall(request).enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            (context as? android.app.Activity)?.runOnUiThread {
                Toast.makeText(context, "Gagal delete: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }

        override fun onResponse(call: Call, response: Response) {
            if (response.isSuccessful) {
                (context as? android.app.Activity)?.runOnUiThread {
                    pengajuanList.removeAll { it.id_pengajuan == id }
                    Toast.makeText(context, "Data berhasil dihapus", Toast.LENGTH_SHORT).show()
                }
            } else {
                (context as? android.app.Activity)?.runOnUiThread {
                    Toast.makeText(context, "Gagal hapus data", Toast.LENGTH_SHORT).show()
                }
            }
        }
    })
}

@Composable
fun PengajuanItem(pengajuan: Pengajuan, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(Modifier.padding(12.dp)) {
            Text("No Pengajuan: ${pengajuan.no_pengajuan}", style = MaterialTheme.typography.bodyLarge)
            Text("Nama: ${pengajuan.nama_customer}")
            Text("Tanggal: ${pengajuan.tanggal}")

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onDelete,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Delete", color = MaterialTheme.colorScheme.onError)
            }
        }
    }
}
