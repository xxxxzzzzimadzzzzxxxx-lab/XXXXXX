package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ChapterEntity
import com.example.ui.AppLanguage
import com.example.ui.Localization
import com.example.ui.NovelViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterEditorScreen(
    viewModel: NovelViewModel,
    modifier: Modifier = Modifier
) {
    val chapters by viewModel.chapters.collectAsState()
    val activeChapter by viewModel.activeChapter.collectAsState()
    val activeText by viewModel.activeChapterText.collectAsState()
    val appLang by viewModel.appLanguage.collectAsState()
    val isAiLoading by viewModel.isAiLoading.collectAsState()
    val aiResultText by viewModel.aiResultText.collectAsState()

    val clipboardManager = LocalClipboardManager.current
    var showAddChapterDialog by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        // Chapter Horizontal Switcher Bar
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(chapters) { ch ->
                        FilterChip(
                            selected = activeChapter?.id == ch.id,
                            onClick = { viewModel.setActiveChapter(ch) },
                            label = { Text(ch.title) },
                            leadingIcon = {
                                if (activeChapter?.id == ch.id) {
                                    Icon(Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                        )
                    }
                }

                IconButton(
                    onClick = { showAddChapterDialog = true },
                    modifier = Modifier.testTag("add_chapter_btn")
                ) {
                    Icon(Icons.Default.AddCircle, contentDescription = "Add Chapter", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        if (activeChapter == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.ImportContacts, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (appLang == AppLanguage.ARABIC) "اختر أو أنشئ فصلاً للبدء بالكتابة والقراءة" else "Select or create a chapter to start reading and writing",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { showAddChapterDialog = true }) {
                        Text(Localization.getString("add_chapter", appLang))
                    }
                }
            }
        } else {
            val ch = activeChapter!!

            // Chapter Header Stats Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = ch.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${Localization.getString("word_count", appLang)}: ${ch.wordCount}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(activeText))
                            }
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy text")
                        }
                        IconButton(onClick = { viewModel.deleteChapter(ch) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete Chapter", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            // AI Co-Author Action Ribbon
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    AiActionButton(
                        label = Localization.getString("ai_continue", appLang),
                        icon = Icons.Default.AutoFixHigh,
                        onClick = { viewModel.runAiActionOnActiveChapter("continue") }
                    )
                }
                item {
                    AiActionButton(
                        label = Localization.getString("ai_polish", appLang),
                        icon = Icons.Default.AutoAwesome,
                        onClick = { viewModel.runAiActionOnActiveChapter("polish") }
                    )
                }
                item {
                    AiActionButton(
                        label = Localization.getString("ai_expand", appLang),
                        icon = Icons.Default.AspectRatio,
                        onClick = { viewModel.runAiActionOnActiveChapter("expand") }
                    )
                }
                item {
                    AiActionButton(
                        label = Localization.getString("ai_summarize", appLang),
                        icon = Icons.Default.Summarize,
                        onClick = { viewModel.runAiActionOnActiveChapter("summarize") }
                    )
                }
                item {
                    AiActionButton(
                        label = Localization.getString("ai_translate", appLang),
                        icon = Icons.Default.Translate,
                        onClick = { viewModel.runAiActionOnActiveChapter("translate") }
                    )
                }
            }

            if (isAiLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            // AI Output banner preview if available
            AnimatedVisibility(visible = aiResultText.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (appLang == AppLanguage.ARABIC) "استجابة مساعد الكتابة AI" else "AI Co-Author Output",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            IconButton(onClick = { viewModel.aiResultText.value = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = aiResultText,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 6,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(aiResultText))
                                },
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Text(Localization.getString("copy_to_clipboard", appLang))
                            }
                            Button(onClick = {
                                viewModel.updateActiveChapterContent("$activeText\n\n$aiResultText")
                                viewModel.aiResultText.value = ""
                            }) {
                                Text(if (appLang == AppLanguage.ARABIC) "إدراج في الفصل" else "Append to Text")
                            }
                        }
                    }
                }
            }

            // Main Markdown Editor TextField
            OutlinedTextField(
                value = activeText,
                onValueChange = { viewModel.updateActiveChapterContent(it) },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .testTag("chapter_editor_text_field"),
                placeholder = {
                    Text(
                        if (appLang == AppLanguage.ARABIC)
                            "ابدأ بكتابة الفصل هنا بالتنسيق الماركدوان (Markdown)... أو استخدم زر الإكمال التلقائي بالذكاء الاصطناعي أعلاه."
                        else
                            "Start writing your chapter here in Markdown... or tap any AI co-author button above."
                    )
                },
                textStyle = MaterialTheme.typography.bodyLarge
            )
        }
    }

    if (showAddChapterDialog) {
        var newTitle by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddChapterDialog = false },
            title = { Text(Localization.getString("add_chapter", appLang)) },
            text = {
                OutlinedTextField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    label = { Text(Localization.getString("chapter_title", appLang)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_chapter_title_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.addChapter(newTitle)
                        showAddChapterDialog = false
                    },
                    modifier = Modifier.testTag("submit_add_chapter")
                ) {
                    Text(Localization.getString("save", appLang))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddChapterDialog = false }) {
                    Text(Localization.getString("cancel", appLang))
                }
            }
        )
    }
}

@Composable
fun AiActionButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    ElevatedButton(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, style = MaterialTheme.typography.labelMedium)
    }
}
