package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.AppLanguage
import com.example.ui.Localization
import com.example.ui.NovelViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AIIntegrationsHubScreen(
    viewModel: NovelViewModel,
    modifier: Modifier = Modifier
) {
    val appLang by viewModel.appLanguage.collectAsState()
    val selectedNovel by viewModel.selectedNovel.collectAsState()
    val consistencyIssues by viewModel.consistencyIssues.collectAsState()

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Obsidian", "NotebookLM", "ChatGPT", "Gemini", "Cloud Check", "DeepSeek")

    Column(modifier = modifier.fillMaxSize()) {
        ScrollableTabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title, fontWeight = FontWeight.Bold) }
                )
            }
        }

        if (selectedNovel == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (appLang == AppLanguage.ARABIC) "الرجاء اختيار رواية لاستخدام أدوات الذكاء الاصطناعي." else "Please select a novel to use AI integrations.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } else {
            val novel = selectedNovel!!

            when (selectedTab) {
                // 1. Obsidian Vault Integration
                0 -> {
                    val markdownText = viewModel.getObsidianVaultExport()
                    IntegrationCardView(
                        toolTitle = "Obsidian Vault Export",
                        description = if (appLang == AppLanguage.ARABIC)
                            "تنسيق الماركدوان القياسي لجعل الرواية متوافقة تماماً مع خزن Obsidian وربط صفحات الـ [[Wikilinks]]."
                        else
                            "Generates clean Markdown with Frontmatter metadata and [[Wikilinks]] for character & lore vault organization in Obsidian.",
                        contentString = markdownText,
                        onCopy = { clipboardManager.setText(AnnotatedString(markdownText)) },
                        onShare = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "${novel.title} - Obsidian Markdown")
                                putExtra(Intent.EXTRA_TEXT, markdownText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Markdown"))
                        }
                    )
                }

                // 2. NotebookLM Integration
                1 -> {
                    val notebookLMText = viewModel.getNotebookLMSourceExport()
                    IntegrationCardView(
                        toolTitle = "NotebookLM Source Builder",
                        description = if (appLang == AppLanguage.ARABIC)
                            "تجمِيع الرواية وملفات الشخصيات في مستند مصدر واحد للرفع والتفاعل المباشر على NotebookLM."
                        else
                            "Compiles manuscript chapters, lore dossiers, and character arcs into a structured source document optimized for NotebookLM Q&A.",
                        contentString = notebookLMText,
                        onCopy = { clipboardManager.setText(AnnotatedString(notebookLMText)) },
                        onShare = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "${novel.title} - NotebookLM Source")
                                putExtra(Intent.EXTRA_TEXT, notebookLMText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share to NotebookLM"))
                        }
                    )
                }

                // 3. ChatGPT Studio Integration
                2 -> {
                    var chatGptAction by remember { mutableStateOf("Outline") }
                    val promptText = viewModel.getChatGPTStudioPrompt(chatGptAction)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "ChatGPT Studio & Outliner",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (appLang == AppLanguage.ARABIC) "استوديو وصيغ التوجيه المحسنة لتخطيط ومراجعة الفصول عبر ChatGPT." else "Prompt engine for story outline, chapter structure, and literary revisions with ChatGPT.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = chatGptAction == "Outline",
                                onClick = { chatGptAction = "Outline" },
                                label = { Text("5-Act Outline") }
                            )
                            FilterChip(
                                selected = chatGptAction == "Revision",
                                onClick = { chatGptAction = "Revision" },
                                label = { Text("Revision Agent") }
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = promptText,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            textStyle = MaterialTheme.typography.bodyMedium
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            Button(onClick = {
                                clipboardManager.setText(AnnotatedString(promptText))
                            }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(Localization.getString("copy_to_clipboard", appLang))
                            }
                        }
                    }
                }

                // 4. Gemini Co-Author
                3 -> {
                    var promptInput by remember { mutableStateOf("") }
                    val isAiLoading by viewModel.isAiLoading.collectAsState()
                    val aiResult by viewModel.aiResultText.collectAsState()

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Gemini Co-Author Live Studio",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (appLang == AppLanguage.ARABIC) "تواصل مباشر مع نموذج Gemini لتوليد الأفكار، الحبكات الفرعية، والترجمة." else "Direct interactive session with Gemini for plot brainstorms and world expansion.",
                            style = MaterialTheme.typography.bodySmall
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = promptInput,
                            onValueChange = { promptInput = it },
                            placeholder = { Text(if (appLang == AppLanguage.ARABIC) "اكتب سؤالك أو فكرتك لـ Gemini..." else "Ask Gemini anything about your novel...") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                if (promptInput.isNotBlank()) {
                                    viewModel.runAiActionOnActiveChapter("brainstorm: $promptInput")
                                }
                            },
                            enabled = !isAiLoading,
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text(if (appLang == AppLanguage.ARABIC) "إرسال لـ Gemini" else "Send to Gemini")
                        }

                        if (isAiLoading) {
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Box(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = aiResult.ifBlank { if (appLang == AppLanguage.ARABIC) "ستظهر إجابة Gemini هنا..." else "Gemini response will appear here..." },
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }

                // 5. Cloud Consistency Checker
                4 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Cloud & Local Consistency Engine",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (appLang == AppLanguage.ARABIC) "اكتشاف التناقضات والأخطاء الزمنية وتعارض الشخصيات" else "Detects plot holes, timeline conflicts and lore rule mismatches.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = { viewModel.runCloudConsistencyCheck() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (appLang == AppLanguage.ARABIC) "بدء فحص الاتساق الآن" else "Run Consistency Audit")
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(consistencyIssues) { issue ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Text(
                                        text = issue,
                                        modifier = Modifier.padding(12.dp),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }

                // 6. DeepSeek Dialogue & Scripting Studio
                5 -> {
                    val deepSeekPrompt = viewModel.getDeepSeekScriptingPrompt()
                    IntegrationCardView(
                        toolTitle = "DeepSeek Narrative & Dialogue Studio",
                        description = if (appLang == AppLanguage.ARABIC) "صياغة الحوارات وتوجيهات الحركة السينمائية بين الشخصيات باستخدام نموذج DeepSeek." else "DeepSeek prompt framework for sharp character dialogue and dramatic scene pacing.",
                        contentString = deepSeekPrompt,
                        onCopy = { clipboardManager.setText(AnnotatedString(deepSeekPrompt)) },
                        onShare = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "${novel.title} - DeepSeek Scripting")
                                putExtra(Intent.EXTRA_TEXT, deepSeekPrompt)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Scripting Prompt"))
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun IntegrationCardView(
    toolTitle: String,
    description: String,
    contentString: String,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(text = toolTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(text = description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = contentString,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            textStyle = MaterialTheme.typography.bodySmall
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            OutlinedButton(onClick = onShare) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = onCopy) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Copy")
            }
        }
    }
}
