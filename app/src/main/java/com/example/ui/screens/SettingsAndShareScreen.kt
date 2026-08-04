package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.ui.AppLanguage
import com.example.ui.Localization
import com.example.ui.NovelViewModel

@Composable
fun SettingsAndShareScreen(
    viewModel: NovelViewModel,
    modifier: Modifier = Modifier
) {
    val appLang by viewModel.appLanguage.collectAsState()
    val isAr = appLang == AppLanguage.ARABIC

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = Localization.getString("settings", appLang),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        // Language toggle card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isAr) "لغة الواجهة والتطبيق" else "App Display Language",
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isAr) "العربية والإنجليزية تدعمان الاتجاه RTL والمحتوى المزدوج" else "Full RTL & LTR dual support for EN & AR",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Button(onClick = { viewModel.toggleLanguage() }) {
                    Icon(Icons.Default.Language, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isAr) "English" else "العربية")
                }
            }
        }

        // Gemini Key Status Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Gemini API Credentials Status",
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                val key = BuildConfig.GEMINI_API_KEY
                val isSet = key.isNotBlank() && key != "MY_GEMINI_API_KEY"
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isSet) Icons.Default.CheckCircle else Icons.Default.Info,
                        contentDescription = null,
                        tint = if (isSet) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isSet) "Gemini API Key detected via BuildConfig" else "Using AI Studio runtime secrets. Configure key in Secrets panel for production calls.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        // Inter-app Communication Capability
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (isAr) "الربط والتراسل مع التطبيقات الأخرى" else "Inter-App Intent & AI Share Bridge",
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isAr)
                        "تطبيق NovelCraft AI جاهز استقبال أي نصوص تتم مشاركتها من ChatGPT أو Obsidian أو المتصفح مباشرةً لتحويلها إلى فصول أو مسودات في رواياتك."
                    else
                        "NovelCraft AI is registered in Android System as a text handler. Share text from ChatGPT, Obsidian or Browsers directly to NovelCraft AI to import chapters instantly.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
