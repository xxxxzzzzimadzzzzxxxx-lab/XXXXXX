package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.AppLanguage
import com.example.ui.Localization
import com.example.ui.NovelViewModel

@Composable
fun SharedImportDialog(
    sharedText: String,
    viewModel: NovelViewModel,
    onDismiss: () -> Unit
) {
    val appLang by viewModel.appLanguage.collectAsState()
    val isAr = appLang == AppLanguage.ARABIC
    var chapterTitle by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (isAr) "استيراد نص من تطبيق خارجي" else "Import Shared Text as Chapter")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isAr) "تم استلام النص التالي من تطبيق آخر:" else "Received text from external application:",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = chapterTitle,
                    onValueChange = { chapterTitle = it },
                    label = { Text(if (isAr) "عنوان الفصل الجديد" else "New Chapter Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = sharedText,
                    onValueChange = {},
                    readOnly = true,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                viewModel.importSharedTextAsChapter(chapterTitle, sharedText)
                onDismiss()
            }) {
                Text(if (isAr) "إدراج كفصل جديد" else "Import as Chapter")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(Localization.getString("cancel", appLang))
            }
        }
    )
}
