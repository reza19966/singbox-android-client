package com.reza19966.singboxclient

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalLayoutDirection
import org.json.JSONArray
import org.json.JSONObject

private data class SavedProfile(val name: String, val content: String)
private data class ProfileLoadResult(val profiles: List<SavedProfile>, val error: String? = null)

class MainActivity : ComponentActivity() {
    private val preferences by lazy { getSharedPreferences("profiles", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val loadResult = remember { loadProfiles() }
            val profiles = remember { mutableStateListOf<SavedProfile>().apply { addAll(loadResult.profiles) } }
            var input by remember { mutableStateOf("") }
            var message by remember { mutableStateOf(loadResult.error.orEmpty()) }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text("SingBox Client", style = MaterialTheme.typography.headlineMedium)
                            Text(
                                "پروفایل‌ها روی همین دستگاه ذخیره می‌شوند. فقط از سرورهایی استفاده کنید که به آن‌ها اعتماد دارید.",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            OutlinedTextField(
                                value = input,
                                onValueChange = { input = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("لینک کانفیگ یا JSON") },
                                minLines = 3,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = {
                                    val profile = parseProfile(input)
                                    if (profile == null) {
                                        message = "لینک یا کانفیگ معتبر نیست."
                                    } else {
                                        profiles.add(profile)
                                        saveProfiles(profiles)
                                        input = ""
                                        message = "پروفایل ذخیره شد."
                                    }
                                }) {
                                    Text("افزودن پروفایل")
                                }
                            }
                            if (message.isNotEmpty()) Text(message)
                            Text("پروفایل‌های ذخیره‌شده: ${profiles.size}")
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                items(profiles) { profile ->
                                    Card(modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(profile.name, style = MaterialTheme.typography.titleMedium)
                                            Text(profile.content.take(100), style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                            Text(
                                "اتصال VPN و آزمون مسیر از طریق هستهٔ sing-box هنوز به این نسخه متصل نشده است.",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }
        }
    }

    private fun loadProfiles(): ProfileLoadResult {
        val saved = preferences.getString("items", "[]") ?: "[]"
        return try {
            val array = JSONArray(saved)
            val profiles = (0 until array.length()).map { index ->
                val item = array.getJSONObject(index)
                SavedProfile(item.getString("name"), item.getString("content"))
            }
            ProfileLoadResult(profiles)
        } catch (_: org.json.JSONException) {
            ProfileLoadResult(emptyList(), "پروفایل‌های ذخیره‌شده خوانده نشدند؛ دادهٔ ذخیره‌شده تغییر نکرد.")
        }
    }

    private fun saveProfiles(profiles: List<SavedProfile>) {
        val array = JSONArray()
        profiles.forEach { profile ->
            array.put(JSONObject().put("name", profile.name).put("content", profile.content))
        }
        preferences.edit().putString("items", array.toString()).apply()
    }
}

private fun parseProfile(value: String): SavedProfile? {
    val content = value.trim()
    if (content.isEmpty()) return null

    val name = when {
        content.startsWith("{") -> {
            val config = try {
                JSONObject(content)
            } catch (_: org.json.JSONException) {
                return null
            }
            if (config.optJSONArray("outbounds") == null) return null
            "کانفیگ sing-box"
        }
        content.startsWith("vless://", ignoreCase = true) -> "پروفایل VLESS"
        content.startsWith("vmess://", ignoreCase = true) -> "پروفایل VMess"
        content.startsWith("trojan://", ignoreCase = true) -> "پروفایل Trojan"
        content.startsWith("ss://", ignoreCase = true) -> "پروفایل Shadowsocks"
        content.startsWith("hysteria2://", ignoreCase = true) -> "پروفایل Hysteria2"
        else -> return null
    }
    return SavedProfile(name, content)
}
