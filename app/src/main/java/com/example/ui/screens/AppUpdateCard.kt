package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

private data class AshikaAndroidRelease(
    val version: String,
    val pageUrl: String,
    val apkUrl: String
)

@Composable
internal fun AppUpdateCard(isBangla: Boolean) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var checking by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf(if (isBangla) "আপডেট খোঁজা হচ্ছে…" else "Checking for updates…") }
    var release by remember { mutableStateOf<AshikaAndroidRelease?>(null) }
    var checked by remember { mutableStateOf(false) }

    suspend fun findRelease(): AshikaAndroidRelease? = withContext(Dispatchers.IO) {
        val connection = (URL("https://api.github.com/repos/Ali-Haider1l/Ashika-Android/releases?per_page=30").openConnection() as HttpURLConnection)
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 10_000
            connection.readTimeout = 15_000
            connection.setRequestProperty("Accept", "application/vnd.github+json")
            connection.setRequestProperty("User-Agent", "Ashika-TV-Android")
            if (connection.responseCode !in 200..299) {
                throw IllegalStateException("GitHub returned HTTP ${connection.responseCode}")
            }
            val json = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val releases = JSONArray(json)
            val current = context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
            var best: AshikaAndroidRelease? = null
            for (i in 0 until releases.length()) {
                val item = releases.getJSONObject(i)
                val tag = item.optString("tag_name")
                if (item.optBoolean("draft") || item.optBoolean("prerelease") || !tag.startsWith("android-v")) continue
                val version = tag.removePrefix("android-v")
                val apkAssets = item.optJSONArray("assets") ?: continue
                var apkUrl = ""
                for (j in 0 until apkAssets.length()) {
                    val asset = apkAssets.getJSONObject(j)
                    val name = asset.optString("name")
                    if (name.endsWith(".apk", ignoreCase = true) && !name.contains("QA", ignoreCase = true) && !name.contains("debug", ignoreCase = true)) {
                        apkUrl = asset.optString("browser_download_url")
                        break
                    }
                }
                if (apkUrl.isBlank()) continue
                val candidate = AshikaAndroidRelease(version, item.optString("html_url"), apkUrl)
                if (best == null || compareVersions(candidate.version, best!!.version) > 0) best = candidate
            }
            best?.takeIf { compareVersions(it.version, current) > 0 }
        } finally {
            connection.disconnect()
        }
    }

    suspend fun refresh() {
        if (checking) return
        checking = true
        status = if (isBangla) "আপডেট পরীক্ষা করা হচ্ছে…" else "Checking GitHub Releases…"
        try {
            release = findRelease()
            status = when {
                release != null -> if (isBangla) "নতুন সংস্করণ ${release!!.version} পাওয়া গেছে।" else "Version ${release!!.version} is available."
                else -> if (isBangla) "আপনার অ্যাপ সর্বশেষ সংস্করণে আছে।" else "You're using the latest available version."
            }
        } catch (error: Exception) {
            status = if (isBangla) "আপডেট পরীক্ষা করা যায়নি। ইন্টারনেট সংযোগ পরীক্ষা করুন।" else "Could not check updates. Check your internet connection and try again."
        } finally {
            checking = false
            checked = true
        }
    }

    LaunchedEffect(Unit) { refresh() }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth().testTag("app_update_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                androidx.compose.material3.Icon(Icons.Rounded.SystemUpdate, contentDescription = null)
                Text(
                    text = if (isBangla) "Ashika TV আপডেট" else "Ashika TV Updates",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = {
                        if (release != null) {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(release!!.apkUrl)))
                        } else {
                            scope.launch { refresh() }
                        }
                    },
                    enabled = !checking && (release != null || !checked),
                    modifier = Modifier.weight(1f).testTag("app_update_primary_button")
                ) {
                    if (checking) CircularProgressIndicator(strokeWidth = 2.dp)
                    else Text(if (release != null) {
                        if (isBangla) "আপডেট ডাউনলোড" else "Download Update"
                    } else {
                        if (isBangla) "আপডেট পরীক্ষা করুন" else "Check for Updates"
                    })
                }
                OutlinedButton(
                    onClick = { scope.launch { refresh() } },
                    enabled = !checking,
                    modifier = Modifier.testTag("app_update_check_button")
                ) {
                    Text(if (isBangla) "আবার দেখুন" else "Check")
                }
            }
            Text(
                text = if (isBangla) {
                    "ডাউনলোডের পর Android-এর ইনস্টলার খুলবে। ইনস্টল নিশ্চিত করতে হবে।"
                } else {
                    "The APK downloads from the official Ashika GitHub Releases page. Android will ask you to confirm installation."
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun compareVersions(left: String, right: String): Int {
    val a = left.split('.', '-', '+').map { it.toIntOrNull() ?: 0 }
    val b = right.split('.', '-', '+').map { it.toIntOrNull() ?: 0 }
    for (index in 0 until maxOf(a.size, b.size)) {
        val x = a.getOrElse(index) { 0 }
        val y = b.getOrElse(index) { 0 }
        if (x != y) return x.compareTo(y)
    }
    return 0
}
