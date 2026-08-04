package com.example.data

import kotlinx.coroutines.flow.Flow
import java.io.File

class NovelRepository(private val dao: NovelDao) {
    val allNovels: Flow<List<NovelEntity>> = dao.getAllNovels()

    suspend fun getNovelById(id: Long): NovelEntity? = dao.getNovelById(id)
    suspend fun insertNovel(novel: NovelEntity): Long = dao.insertNovel(novel)
    suspend fun updateNovel(novel: NovelEntity) = dao.updateNovel(novel)
    suspend fun deleteNovel(novel: NovelEntity) = dao.deleteNovel(novel)

    fun getChaptersForNovel(novelId: Long): Flow<List<ChapterEntity>> = dao.getChaptersForNovel(novelId)
    suspend fun getChapterById(id: Long): ChapterEntity? = dao.getChapterById(id)
    suspend fun insertChapter(chapter: ChapterEntity): Long = dao.insertChapter(chapter)
    suspend fun updateChapter(chapter: ChapterEntity) = dao.updateChapter(chapter)
    suspend fun deleteChapter(chapter: ChapterEntity) = dao.deleteChapter(chapter)

    fun getCharactersForNovel(novelId: Long): Flow<List<CharacterEntity>> = dao.getCharactersForNovel(novelId)
    suspend fun insertCharacter(character: CharacterEntity): Long = dao.insertCharacter(character)
    suspend fun updateCharacter(character: CharacterEntity) = dao.updateCharacter(character)
    suspend fun deleteCharacter(character: CharacterEntity) = dao.deleteCharacter(character)

    fun getCodexForNovel(novelId: Long): Flow<List<CodexEntity>> = dao.getCodexForNovel(novelId)
    suspend fun insertCodex(codex: CodexEntity): Long = dao.insertCodex(codex)
    suspend fun updateCodex(codex: CodexEntity) = dao.updateCodex(codex)
    suspend fun deleteCodex(codex: CodexEntity) = dao.deleteCodex(codex)

    fun getPlotEventsForNovel(novelId: Long): Flow<List<PlotEventEntity>> = dao.getPlotEventsForNovel(novelId)
    suspend fun insertPlotEvent(event: PlotEventEntity): Long = dao.insertPlotEvent(event)
    suspend fun updatePlotEvent(event: PlotEventEntity) = dao.updatePlotEvent(event)
    suspend fun deletePlotEvent(event: PlotEventEntity) = dao.deletePlotEvent(event)

    fun getAIChatsForNovel(novelId: Long): Flow<List<AIChatEntity>> = dao.getAIChatsForNovel(novelId)
    suspend fun insertAIChat(chat: AIChatEntity): Long = dao.insertAIChat(chat)
    suspend fun clearAIChatsForNovel(novelId: Long) = dao.clearAIChatsForNovel(novelId)

    // Helper: Export full novel to Obsidian Markdown format string
    suspend fun exportToObsidianMarkdown(novel: NovelEntity, chapters: List<ChapterEntity>, characters: List<CharacterEntity>, codex: List<CodexEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("---")
        sb.appendLine("title: \"${novel.title}\"")
        sb.appendLine("author: \"${novel.author}\"")
        sb.appendLine("genre: \"${novel.genre}\"")
        sb.appendLine("language: \"${novel.language}\"")
        sb.appendLine("target_words: ${novel.targetWordCount}")
        sb.appendLine("tags: [novel, obsidian_vault, AI_generated]")
        sb.appendLine("---")
        sb.appendLine()
        sb.appendLine("# ${novel.title}")
        sb.appendLine("**Author:** ${novel.author}  ")
        sb.appendLine("**Genre:** ${novel.genre}  ")
        sb.appendLine()
        sb.appendLine("## Synopsis")
        sb.appendLine(novel.synopsis)
        sb.appendLine()

        if (characters.isNotEmpty()) {
            sb.appendLine("## [[Characters]]")
            for (c in characters) {
                sb.appendLine("- **[[${c.name}]]** (${c.role}): ${c.description}")
            }
            sb.appendLine()
        }

        if (codex.isNotEmpty()) {
            sb.appendLine("## [[Worldbuilding Codex]]")
            for (cd in codex) {
                sb.appendLine("- **[[${cd.title}]]** *(${cd.category})*: ${cd.description}")
            }
            sb.appendLine()
        }

        sb.appendLine("## Table of Chapters")
        for (ch in chapters) {
            sb.appendLine("### Chapter ${ch.orderIndex}: [[${ch.title}]]")
            sb.appendLine(ch.content)
            sb.appendLine()
            sb.appendLine("---")
            sb.appendLine()
        }

        return sb.toString()
    }

    // Helper: Export to NotebookLM Source Document format
    suspend fun exportToNotebookLMSource(novel: NovelEntity, chapters: List<ChapterEntity>, characters: List<CharacterEntity>, codex: List<CodexEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("==================================================")
        sb.appendLine("NOTEBOOKLM SOURCE DOCUMENT: ${novel.title.uppercase()}")
        sb.appendLine("==================================================")
        sb.appendLine("BOOK METADATA:")
        sb.appendLine("- Title: ${novel.title}")
        sb.appendLine("- Author: ${novel.author}")
        sb.appendLine("- Genre: ${novel.genre}")
        sb.appendLine("- Language: ${novel.language}")
        sb.appendLine("- Overview: ${novel.synopsis}")
        sb.appendLine()
        sb.appendLine("--- CHARACTER DOSSIERS ---")
        for (c in characters) {
            sb.appendLine("NAME: ${c.name}")
            sb.appendLine("ROLE: ${c.role}")
            sb.appendLine("DESCRIPTION: ${c.description}")
            sb.appendLine("TRAITS: ${c.personalityTraits}")
            sb.appendLine("BACKSTORY: ${c.backstory}")
            sb.appendLine("GOAL: ${c.goalAndMotivation}")
            sb.appendLine()
        }

        sb.appendLine("--- WORLDBUILDING LORE & CODEX ---")
        for (cd in codex) {
            sb.appendLine("ENTRY: ${cd.title} (${cd.category})")
            sb.appendLine("DESCRIPTION: ${cd.description}")
            sb.appendLine("RULES: ${cd.rulesAndNotes}")
            sb.appendLine()
        }

        sb.appendLine("--- MANUSCRIPT CHAPTERS ---")
        for (ch in chapters) {
            sb.appendLine("CHAPTER: ${ch.title} (Status: ${ch.status}, Words: ${ch.wordCount})")
            sb.appendLine("SUMMARY: ${ch.summary}")
            sb.appendLine("TEXT:")
            sb.appendLine(ch.content)
            sb.appendLine("--------------------------------------------------")
            sb.appendLine()
        }

        return sb.toString()
    }
}
