package com.hanzdev.nusav.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hanzdev.nusav.BuildConfig
import com.hanzdev.nusav.R
import com.hanzdev.nusav.update.UpdateResult

object AppLinks {
    const val TELEGRAM = "https://t.me/hanzdevoffc"
    const val SAWERIA = "https://saweria.co/hanzreally"
}

@Composable
fun AboutDialog(
    updateResult: UpdateResult,
    onCheckUpdate: () -> Unit,
    onOpenLink: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tutup") }
        },
        title = { Text("Tentang Nusav") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.developer_avatar),
                    contentDescription = "Foto developer",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Hanz Dev Official",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Versi ${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = { onOpenLink(AppLinks.TELEGRAM) }) { Text("Telegram") }
                    FilledTonalButton(onClick = { onOpenLink(AppLinks.SAWERIA) }) { Text("Dukung developer") }
                }
                Spacer(modifier = Modifier.height(20.dp))
                UpdateSection(
                    updateResult = updateResult,
                    onCheckUpdate = onCheckUpdate,
                    onOpenLink = onOpenLink
                )
            }
        }
    )
}

@Composable
private fun UpdateSection(
    updateResult: UpdateResult,
    onCheckUpdate: () -> Unit,
    onOpenLink: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (updateResult) {
            UpdateResult.Idle -> {
                Text(
                    text = "Cek apakah ada versi terbaru di GitHub Releases",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onCheckUpdate) { Text("Cek pembaruan") }
            }
            UpdateResult.Checking -> {
                Text(
                    text = "Mengecek pembaruan",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            UpdateResult.UpToDate -> {
                Text(
                    text = "Nusav sudah versi terbaru",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                FilledTonalButton(onClick = onCheckUpdate) { Text("Cek ulang") }
            }
            is UpdateResult.Available -> {
                Text(
                    text = "Versi ${updateResult.release.version} tersedia",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { onOpenLink(updateResult.release.apkUrl ?: updateResult.release.pageUrl) }) {
                    Text("Unduh APK")
                }
            }
            is UpdateResult.Failed -> {
                Text(
                    text = "Gagal mengecek pembaruan: ${updateResult.reason}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(8.dp))
                FilledTonalButton(onClick = onCheckUpdate) { Text("Coba lagi") }
            }
        }
    }
}
