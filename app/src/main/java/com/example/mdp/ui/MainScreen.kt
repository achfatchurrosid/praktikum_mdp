package com.example.mdp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun MainScreen(
    title: String,
    jumlahPengujian: Int,
    jumlahDiproses: Int,
    biayaFormatted: String,
    paymentFormatted: String,
    onDashboardClick: () -> Unit,
    onDataPengajuanClick: () -> Unit,
    onRefreshClick: () -> Unit
) {
    Scaffold(
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(
                    onClick = onDashboardClick,
                    modifier = Modifier.weight(1f)
                ) { Text("Dashboard") }

                Button(
                    onClick = onDataPengajuanClick,
                    modifier = Modifier.weight(1f)
                ) { Text("Data Pengajuan") }

                Button(
                    onClick = onRefreshClick,
                    modifier = Modifier.weight(1f)
                ) { Text("Refresh") }
            }
        }
    ) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(Modifier.height(16.dp))

            MetricCard(
                value = jumlahPengujian.toString(),
                label = "Total Pengujian",
                color = Color(0xFF9C27B0)
            )
            Spacer(Modifier.height(12.dp))

            MetricCard(
                value = biayaFormatted,
                label = "Total Biaya",
                color = Color(0xFFF44336)
            )
            Spacer(Modifier.height(12.dp))

            MetricCard(
                value = paymentFormatted,
                label = "Total Pembayaran",
                color = Color(0xFF4CAF50)
            )
            Spacer(Modifier.height(12.dp))

            MetricCard(
                value = jumlahDiproses.toString(),
                label = "Sedang Diproses",
                color = Color(0xFFFFC107)
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun MetricCard(
    value: String,
    label: String,
    color: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        shape = CardDefaults.shape
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = label,
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
