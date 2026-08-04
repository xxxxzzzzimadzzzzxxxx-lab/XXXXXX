package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface NovelDao {
    // Novel queries
    @Query("SELECT * FROM novels ORDER BY updatedAt DESC")
    fun getAllNovels(): Flow<List<NovelEntity>>

    @Query("SELECT * FROM novels WHERE id = :id")
    suspend fun getNovelById(id: Long): NovelEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNovel(novel: NovelEntity): Long

    @Update
    suspend fun updateNovel(novel: NovelEntity)

    @Delete
    suspend fun deleteNovel(novel: NovelEntity)

    // Chapter queries
    @Query("SELECT * FROM chapters WHERE novelId = :novelId ORDER BY orderIndex ASC")
    fun getChaptersForNovel(novelId: Long): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE id = :id")
    suspend fun getChapterById(id: Long): ChapterEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapter(chapter: ChapterEntity): Long

    @Update
    suspend fun updateChapter(chapter: ChapterEntity)

    @Delete
    suspend fun deleteChapter(chapter: ChapterEntity)

    // Character queries
    @Query("SELECT * FROM characters WHERE novelId = :novelId ORDER BY name ASC")
    fun getCharactersForNovel(novelId: Long): Flow<List<CharacterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCharacter(character: CharacterEntity): Long

    @Update
    suspend fun updateCharacter(character: CharacterEntity)

    @Delete
    suspend fun deleteCharacter(character: CharacterEntity)

    // Codex queries
    @Query("SELECT * FROM codex_entries WHERE novelId = :novelId ORDER BY category ASC, title ASC")
    fun getCodexForNovel(novelId: Long): Flow<List<CodexEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCodex(codex: CodexEntity): Long

    @Update
    suspend fun updateCodex(codex: CodexEntity)

    @Delete
    suspend fun deleteCodex(codex: CodexEntity)

    // Plot Event queries
    @Query("SELECT * FROM plot_events WHERE novelId = :novelId ORDER BY chapterNumber ASC, id ASC")
    fun getPlotEventsForNovel(novelId: Long): Flow<List<PlotEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlotEvent(event: PlotEventEntity): Long

    @Update
    suspend fun updatePlotEvent(event: PlotEventEntity)

    @Delete
    suspend fun deletePlotEvent(event: PlotEventEntity)

    // AI Chat history queries
    @Query("SELECT * FROM ai_chats WHERE novelId = :novelId ORDER BY timestamp DESC")
    fun getAIChatsForNovel(novelId: Long): Flow<List<AIChatEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAIChat(chat: AIChatEntity): Long

    @Query("DELETE FROM ai_chats WHERE novelId = :novelId")
    suspend fun clearAIChatsForNovel(novelId: Long)
}
