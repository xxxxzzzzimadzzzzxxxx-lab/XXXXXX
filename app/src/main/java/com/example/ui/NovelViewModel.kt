package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.ExternalAIToolHelper
import com.example.ai.GeminiAIService
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class NovelViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: NovelRepository
    private val geminiService = GeminiAIService()

    // App state
    val appLanguage = MutableStateFlow(AppLanguage.ENGLISH)
    val novels: StateFlow<List<NovelEntity>>
    val selectedNovel = MutableStateFlow<NovelEntity?>(null)

    // Current novel child data
    val chapters = MutableStateFlow<List<ChapterEntity>>(emptyList())
    val characters = MutableStateFlow<List<CharacterEntity>>(emptyList())
    val codexEntries = MutableStateFlow<List<CodexEntity>>(emptyList())
    val plotEvents = MutableStateFlow<List<PlotEventEntity>>(emptyList())
    val aiChats = MutableStateFlow<List<AIChatEntity>>(emptyList())

    // Active Chapter Editor state
    val activeChapter = MutableStateFlow<ChapterEntity?>(null)
    val activeChapterText = MutableStateFlow("")

    // AI loading states
    val isAiLoading = MutableStateFlow(false)
    val aiResultText = MutableStateFlow("")
    val consistencyIssues = MutableStateFlow<List<String>>(emptyList())

    // Received Shared Content from other apps
    val sharedIncomingText = MutableStateFlow<String?>(null)

    init {
        val database = AppDatabase.getDatabase(application)
        repository = NovelRepository(database.novelDao())
        novels = repository.allNovels.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        viewModelScope.launch {
            novels.collect { list ->
                if (selectedNovel.value == null && list.isNotEmpty()) {
                    selectNovel(list.first())
                }
            }
        }
    }

    fun toggleLanguage() {
        appLanguage.value = if (appLanguage.value == AppLanguage.ENGLISH) AppLanguage.ARABIC else AppLanguage.ENGLISH
    }

    fun selectNovel(novel: NovelEntity) {
        selectedNovel.value = novel
        // Automatically switch language matching novel default if needed
        if (novel.language == "ar") {
            appLanguage.value = AppLanguage.ARABIC
        } else {
            appLanguage.value = AppLanguage.ENGLISH
        }

        viewModelScope.launch {
            repository.getChaptersForNovel(novel.id).collect { list ->
                chapters.value = list
                if (activeChapter.value == null && list.isNotEmpty()) {
                    setActiveChapter(list.first())
                }
            }
        }
        viewModelScope.launch {
            repository.getCharactersForNovel(novel.id).collect { characters.value = it }
        }
        viewModelScope.launch {
            repository.getCodexForNovel(novel.id).collect { codexEntries.value = it }
        }
        viewModelScope.launch {
            repository.getPlotEventsForNovel(novel.id).collect { plotEvents.value = it }
        }
        viewModelScope.launch {
            repository.getAIChatsForNovel(novel.id).collect { aiChats.value = it }
        }
    }

    fun setActiveChapter(chapter: ChapterEntity) {
        activeChapter.value = chapter
        activeChapterText.value = chapter.content
    }

    fun updateActiveChapterContent(newContent: String) {
        activeChapterText.value = newContent
        val chapter = activeChapter.value ?: return
        val wordCount = if (newContent.isBlank()) 0 else newContent.trim().split("\\s+".toRegex()).size
        val updated = chapter.copy(
            content = newContent,
            wordCount = wordCount,
            updatedAt = System.currentTimeMillis()
        )
        activeChapter.value = updated
        viewModelScope.launch {
            repository.updateChapter(updated)
        }
    }

    // --- CRUD Operations ---
    fun createNovel(title: String, author: String, genre: String, synopsis: String, language: String, targetWords: Int) {
        viewModelScope.launch {
            val id = repository.insertNovel(
                NovelEntity(
                    title = title.ifBlank { "Untitled Novel" },
                    author = author.ifBlank { "Author" },
                    genre = genre.ifBlank { "Fiction" },
                    synopsis = synopsis,
                    language = language,
                    targetWordCount = targetWords
                )
            )
            // Add Chapter 1 default
            repository.insertChapter(
                ChapterEntity(
                    novelId = id,
                    title = if (language == "ar") "الفصل الأول" else "Chapter 1",
                    orderIndex = 1
                )
            )
            val newNovel = repository.getNovelById(id)
            if (newNovel != null) {
                selectNovel(newNovel)
            }
        }
    }

    fun addChapter(title: String) {
        val novel = selectedNovel.value ?: return
        viewModelScope.launch {
            val nextIndex = (chapters.value.maxOfOrNull { it.orderIndex } ?: 0) + 1
            val chId = repository.insertChapter(
                ChapterEntity(
                    novelId = novel.id,
                    title = title.ifBlank { "Chapter $nextIndex" },
                    orderIndex = nextIndex
                )
            )
            val newCh = repository.getChapterById(chId)
            if (newCh != null) {
                setActiveChapter(newCh)
            }
        }
    }

    fun deleteNovel(novel: NovelEntity) {
        viewModelScope.launch {
            repository.deleteNovel(novel)
            if (selectedNovel.value?.id == novel.id) {
                val remaining = novels.value.filter { it.id != novel.id }
                if (remaining.isNotEmpty()) {
                    selectNovel(remaining.first())
                } else {
                    selectedNovel.value = null
                    chapters.value = emptyList()
                    activeChapter.value = null
                    activeChapterText.value = ""
                }
            }
        }
    }

    fun deleteChapter(chapter: ChapterEntity) {
        viewModelScope.launch {
            repository.deleteChapter(chapter)
            if (activeChapter.value?.id == chapter.id) {
                val remaining = chapters.value.filter { it.id != chapter.id }
                if (remaining.isNotEmpty()) {
                    setActiveChapter(remaining.first())
                } else {
                    activeChapter.value = null
                    activeChapterText.value = ""
                }
            }
        }
    }

    fun deleteCharacter(character: CharacterEntity) {
        viewModelScope.launch {
            repository.deleteCharacter(character)
        }
    }

    fun deleteCodex(codex: CodexEntity) {
        viewModelScope.launch {
            repository.deleteCodex(codex)
        }
    }

    fun deletePlotEvent(event: PlotEventEntity) {
        viewModelScope.launch {
            repository.deletePlotEvent(event)
        }
    }

    fun addCharacter(name: String, role: String, description: String, traits: String, backstory: String) {
        val novel = selectedNovel.value ?: return
        viewModelScope.launch {
            repository.insertCharacter(
                CharacterEntity(
                    novelId = novel.id,
                    name = name,
                    role = role,
                    description = description,
                    personalityTraits = traits,
                    backstory = backstory
                )
            )
        }
    }

    fun addCodex(title: String, category: String, description: String, rules: String) {
        val novel = selectedNovel.value ?: return
        viewModelScope.launch {
            repository.insertCodex(
                CodexEntity(
                    novelId = novel.id,
                    title = title,
                    category = category,
                    description = description,
                    rulesAndNotes = rules
                )
            )
        }
    }

    fun addPlotEvent(title: String, chapterNum: Int, phase: String, description: String, charactersInvolved: String) {
        val novel = selectedNovel.value ?: return
        viewModelScope.launch {
            repository.insertPlotEvent(
                PlotEventEntity(
                    novelId = novel.id,
                    title = title,
                    chapterNumber = chapterNum,
                    timelinePhase = phase,
                    description = description,
                    charactersInvolved = charactersInvolved
                )
            )
        }
    }

    // --- AI ACTIONS ---
    fun runAiActionOnActiveChapter(actionType: String) {
        val novel = selectedNovel.value ?: return
        val chapter = activeChapter.value ?: return
        val text = activeChapterText.value
        val isAr = appLanguage.value == AppLanguage.ARABIC

        isAiLoading.value = true
        viewModelScope.launch {
            val systemPrompt = "You are an elite creative co-author helping write the novel '${novel.title}'. Writing style should be vivid, engaging, and in ${if (isAr) "Arabic" else "English"}."
            val userPrompt = when (actionType) {
                "continue" -> "Continue writing the next paragraphs naturally following this text:\n\n$text"
                "polish" -> "Polish and enrich the literary style of this passage without altering plot events:\n\n$text"
                "expand" -> "Expand scene descriptions, character sensory details, and world immersion for this section:\n\n$text"
                "summarize" -> "Provide a concise 2-sentence summary of what occurs in this chapter passage:\n\n$text"
                "translate" -> if (isAr) "Translate this chapter section into polished English:\n\n$text" else "ترجم هذا الجزء من الفصل إلى اللغة العربية الفصحى الأنيقة:\n\n$text"
                else -> "Help brainstorm creative ideas to advance this chapter:\n\n$text"
            }

            val result = geminiService.generateText(userPrompt, systemPrompt)
            isAiLoading.value = false
            aiResultText.value = result

            if (actionType == "continue" || actionType == "polish" || actionType == "expand") {
                val appended = if (actionType == "continue") "$text\n\n$result" else result
                updateActiveChapterContent(appended)
            }

            repository.insertAIChat(
                AIChatEntity(
                    novelId = novel.id,
                    prompt = "$actionType on '${chapter.title}'",
                    response = result,
                    aiEngine = "Gemini"
                )
            )
        }
    }

    fun runCloudConsistencyCheck() {
        val novel = selectedNovel.value ?: return
        val isAr = appLanguage.value == AppLanguage.ARABIC
        val issues = ExternalAIToolHelper.runLocalConsistencyCheck(
            chapters.value, characters.value, codexEntries.value, plotEvents.value, isAr
        )
        consistencyIssues.value = issues

        // Also run Gemini smart consistency check if API key is present
        viewModelScope.launch {
            val prompt = "Analyze consistency for the novel '${novel.title}'. Synopsis: ${novel.synopsis}. Characters: ${characters.value.map { it.name }}. Chapters total word count: ${chapters.value.sumOf { it.wordCount }}. Identify any potential plot holes, timeline errors, or unaligned character traits."
            val aiAnalysis = geminiService.generateText(prompt)
            if (!aiAnalysis.startsWith("API Key Notice") && !aiAnalysis.startsWith("Error")) {
                consistencyIssues.value = issues + listOf("🤖 AI Deep Consistency Insight:\n$aiAnalysis")
            }
        }
    }

    fun getObsidianVaultExport(): String {
        val novel = selectedNovel.value ?: return ""
        var result = ""
        viewModelScope.launch {
            result = repository.exportToObsidianMarkdown(novel, chapters.value, characters.value, codexEntries.value)
        }
        return ExternalAIToolHelper.buildObsidianChapterMarkdown(novel, activeChapter.value ?: ChapterEntity(novelId = novel.id, title = "Overview"), characters.value)
    }

    fun getNotebookLMSourceExport(): String {
        val novel = selectedNovel.value ?: return ""
        return ExternalAIToolHelper.buildNotebookLMPrompt(novel, chapters.value, characters.value)
    }

    fun getChatGPTStudioPrompt(action: String): String {
        val novel = selectedNovel.value ?: return ""
        return ExternalAIToolHelper.buildChatGPTRationalePrompt(
            action, activeChapterText.value, novel, appLanguage.value == AppLanguage.ARABIC
        )
    }

    fun getDeepSeekScriptingPrompt(): String {
        val ch = activeChapter.value
        return ExternalAIToolHelper.buildDeepSeekScriptingPrompt(
            ch?.title ?: "Chapter", activeChapterText.value, appLanguage.value == AppLanguage.ARABIC
        )
    }

    fun importSharedTextAsChapter(title: String, text: String) {
        val novel = selectedNovel.value ?: return
        viewModelScope.launch {
            val nextIndex = (chapters.value.maxOfOrNull { it.orderIndex } ?: 0) + 1
            val chId = repository.insertChapter(
                ChapterEntity(
                    novelId = novel.id,
                    title = title.ifBlank { "Imported Chapter $nextIndex" },
                    content = text,
                    orderIndex = nextIndex,
                    wordCount = text.trim().split("\\s+".toRegex()).size
                )
            )
            val ch = repository.getChapterById(chId)
            if (ch != null) setActiveChapter(ch)
            sharedIncomingText.value = null
        }
    }
}
