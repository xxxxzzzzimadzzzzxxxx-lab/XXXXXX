package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CharacterEntity
import com.example.data.CodexEntity
import com.example.data.PlotEventEntity
import com.example.ui.AppLanguage
import com.example.ui.Localization
import com.example.ui.NovelViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CodexAndCharactersScreen(
    viewModel: NovelViewModel,
    modifier: Modifier = Modifier
) {
    val appLang by viewModel.appLanguage.collectAsState()
    val characters by viewModel.characters.collectAsState()
    val codexEntries by viewModel.codexEntries.collectAsState()
    val plotEvents by viewModel.plotEvents.collectAsState()

    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf(
        Localization.getString("characters", appLang),
        Localization.getString("codex", appLang),
        Localization.getString("timeline", appLang)
    )

    var showAddCharacterDialog by remember { mutableStateOf(false) }
    var showAddCodexDialog by remember { mutableStateOf(false) }
    var showAddPlotDialog by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        PrimaryTabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title) }
                )
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                0 -> CharacterListContent(
                    characters = characters,
                    appLang = appLang,
                    onAddClick = { showAddCharacterDialog = true },
                    onDelete = { viewModel.deleteCharacter(it) }
                )
                1 -> CodexListContent(
                    codexEntries = codexEntries,
                    appLang = appLang,
                    onAddClick = { showAddCodexDialog = true },
                    onDelete = { viewModel.deleteCodex(it) }
                )
                2 -> TimelineContent(
                    plotEvents = plotEvents,
                    appLang = appLang,
                    onAddClick = { showAddPlotDialog = true },
                    onDelete = { viewModel.deletePlotEvent(it) }
                )
            }
        }
    }

    if (showAddCharacterDialog) {
        AddCharacterDialog(
            appLang = appLang,
            onDismiss = { showAddCharacterDialog = false },
            onSave = { name, role, desc, traits, backstory ->
                viewModel.addCharacter(name, role, desc, traits, backstory)
                showAddCharacterDialog = false
            }
        )
    }

    if (showAddCodexDialog) {
        AddCodexDialog(
            appLang = appLang,
            onDismiss = { showAddCodexDialog = false },
            onSave = { title, cat, desc, rules ->
                viewModel.addCodex(title, cat, desc, rules)
                showAddCodexDialog = false
            }
        )
    }

    if (showAddPlotDialog) {
        AddPlotEventDialog(
            appLang = appLang,
            onDismiss = { showAddPlotDialog = false },
            onSave = { title, chNum, phase, desc, chars ->
                viewModel.addPlotEvent(title, chNum, phase, desc, chars)
                showAddPlotDialog = false
            }
        )
    }
}

@Composable
fun CharacterListContent(
    characters: List<CharacterEntity>,
    appLang: AppLanguage,
    onAddClick: () -> Unit,
    onDelete: (CharacterEntity) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = Localization.getString("characters", appLang),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Button(onClick = onAddClick) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(Localization.getString("add_character", appLang))
                    }
                }
            }

            items(characters) { character ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = character.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            AssistChip(onClick = {}, label = { Text(character.role) })
                        }
                        if (character.description.isNotBlank()) {
                            Text(text = character.description, style = MaterialTheme.typography.bodyMedium)
                        }
                        if (character.personalityTraits.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Traits: ${character.personalityTraits}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (character.backstory.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = character.backstory,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CodexListContent(
    codexEntries: List<CodexEntity>,
    appLang: AppLanguage,
    onAddClick: () -> Unit,
    onDelete: (CodexEntity) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = Localization.getString("codex", appLang),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Button(onClick = onAddClick) {
                        Icon(Icons.Default.Public, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(Localization.getString("add_codex", appLang))
                    }
                }
            }

            items(codexEntries) { entry ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = entry.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            FilterChip(selected = true, onClick = {}, label = { Text(entry.category) })
                        }
                        Text(text = entry.description, style = MaterialTheme.typography.bodyMedium)
                        if (entry.rulesAndNotes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Rules: ${entry.rulesAndNotes}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TimelineContent(
    plotEvents: List<PlotEventEntity>,
    appLang: AppLanguage,
    onAddClick: () -> Unit,
    onDelete: (PlotEventEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = Localization.getString("timeline", appLang),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Button(onClick = onAddClick) {
                    Icon(Icons.Default.Timeline, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(Localization.getString("add_event", appLang))
                }
            }
        }

        items(plotEvents) { event ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ch ${event.chapterNumber}: ${event.title}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        AssistChip(onClick = {}, label = { Text(event.timelinePhase) })
                    }
                    if (event.description.isNotBlank()) {
                        Text(text = event.description, style = MaterialTheme.typography.bodyMedium)
                    }
                    if (event.charactersInvolved.isNotBlank()) {
                        Text(
                            text = "Involved: ${event.charactersInvolved}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddCharacterDialog(
    appLang: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (name: String, role: String, desc: String, traits: String, backstory: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Protagonist") }
    var desc by remember { mutableStateOf("") }
    var traits by remember { mutableStateOf("") }
    var backstory by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(Localization.getString("add_character", appLang)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(Localization.getString("character_name", appLang)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it },
                    label = { Text(Localization.getString("role", appLang)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = traits,
                    onValueChange = { traits = it },
                    label = { Text("Personality Traits") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = backstory,
                    onValueChange = { backstory = it },
                    label = { Text("Backstory") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(name, role, desc, traits, backstory) }) {
                Text(Localization.getString("save", appLang))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(Localization.getString("cancel", appLang))
            }
        }
    )
}

@Composable
fun AddCodexDialog(
    appLang: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (title: String, category: String, desc: String, rules: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Location") }
    var desc by remember { mutableStateOf("") }
    var rules by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(Localization.getString("add_codex", appLang)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category (Location/Magic/Tech/Faction)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = rules,
                    onValueChange = { rules = it },
                    label = { Text("Lore Rules & Notes") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(title, category, desc, rules) }) {
                Text(Localization.getString("save", appLang))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(Localization.getString("cancel", appLang))
            }
        }
    )
}

@Composable
fun AddPlotEventDialog(
    appLang: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (title: String, chNum: Int, phase: String, desc: String, chars: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var chNumText by remember { mutableStateOf("1") }
    var phase by remember { mutableStateOf("Beginning") }
    var desc by remember { mutableStateOf("") }
    var chars by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(Localization.getString("add_event", appLang)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Event Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = chNumText,
                    onValueChange = { chNumText = it },
                    label = { Text("Chapter Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phase,
                    onValueChange = { phase = it },
                    label = { Text("Phase (Beginning/Middle/Climax/Resolution)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Event Description") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = chars,
                    onValueChange = { chars = it },
                    label = { Text("Involved Characters") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val num = chNumText.toIntOrNull() ?: 1
                onSave(title, num, phase, desc, chars)
            }) {
                Text(Localization.getString("save", appLang))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(Localization.getString("cancel", appLang))
            }
        }
    )
}
