package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import com.example.ui.AppLanguageProvider
import com.example.ui.Localization
import com.example.ui.NovelViewModel
import com.example.ui.screens.*
import com.example.ui.theme.NovelCraftTheme

class MainActivity : ComponentActivity() {

    private val viewModel: NovelViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Handle incoming intent (e.g. shared text from ChatGPT, Obsidian, or Chrome)
        handleIncomingIntent(intent)

        setContent {
            val appLang by viewModel.appLanguage.collectAsState()
            val sharedText by viewModel.sharedIncomingText.collectAsState()

            NovelCraftTheme {
                AppLanguageProvider(language = appLang) {
                    var selectedTab by remember { mutableStateOf(0) }

                    val navItems = listOf(
                        NavigationItem(Localization.getString("library", appLang), Icons.Default.Book),
                        NavigationItem(Localization.getString("editor", appLang), Icons.Default.Edit),
                        NavigationItem(Localization.getString("characters", appLang), Icons.Default.Groups),
                        NavigationItem(Localization.getString("ai_hub", appLang), Icons.Default.Psychology),
                        NavigationItem(Localization.getString("settings", appLang), Icons.Default.Settings)
                    )

                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        bottomBar = {
                            NavigationBar {
                                navItems.forEachIndexed { index, item ->
                                    NavigationBarItem(
                                        selected = selectedTab == index,
                                        onClick = { selectedTab = index },
                                        icon = { Icon(item.icon, contentDescription = item.label) },
                                        label = { Text(item.label) },
                                        modifier = Modifier.testTag("nav_item_$index")
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        val contentModifier = Modifier.padding(innerPadding)
                        when (selectedTab) {
                            0 -> LibraryScreen(
                                viewModel = viewModel,
                                onSelectNovel = { selectedTab = 1 },
                                modifier = contentModifier
                            )
                            1 -> ChapterEditorScreen(
                                viewModel = viewModel,
                                modifier = contentModifier
                            )
                            2 -> CodexAndCharactersScreen(
                                viewModel = viewModel,
                                modifier = contentModifier
                            )
                            3 -> AIIntegrationsHubScreen(
                                viewModel = viewModel,
                                modifier = contentModifier
                            )
                            4 -> SettingsAndShareScreen(
                                viewModel = viewModel,
                                modifier = contentModifier
                            )
                        }

                        // Shared import dialog if text was shared to app
                        sharedText?.let { text ->
                            SharedImportDialog(
                                sharedText = text,
                                viewModel = viewModel,
                                onDismiss = { viewModel.sharedIncomingText.value = null }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
            if (!sharedText.isNullBlink()) {
                viewModel.sharedIncomingText.value = sharedText
            }
        }
    }

    private fun String?.isNullBlink(): Boolean {
        return this == null || this.isBlank()
    }
}

data class NavigationItem(
    val label: String,
    val icon: ImageVector
)
