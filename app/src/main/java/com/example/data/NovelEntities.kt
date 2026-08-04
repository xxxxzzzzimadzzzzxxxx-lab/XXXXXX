package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "novels")
data class NovelEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val author: String = "Author",
    val genre: String = "Fantasy",
    val synopsis: String = "",
    val language: String = "en", // "en" or "ar"
    val targetWordCount: Int = 50000,
    val coverImageUri: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "chapters",
    foreignKeys = [
        ForeignKey(
            entity = NovelEntity::class,
            parentColumns = ["id"],
            childColumns = ["novelId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("novelId")]
)
data class ChapterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val novelId: Long,
    val title: String,
    val content: String = "",
    val orderIndex: Int = 0,
    val wordCount: Int = 0,
    val status: String = "Draft", // "Draft", "Revised", "Final"
    val summary: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "characters",
    foreignKeys = [
        ForeignKey(
            entity = NovelEntity::class,
            parentColumns = ["id"],
            childColumns = ["novelId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("novelId")]
)
data class CharacterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val novelId: Long,
    val name: String,
    val role: String = "Protagonist", // "Protagonist", "Antagonist", "Supporting"
    val description: String = "",
    val personalityTraits: String = "",
    val backstory: String = "",
    val goalAndMotivation: String = ""
)

@Entity(
    tableName = "codex_entries",
    foreignKeys = [
        ForeignKey(
            entity = NovelEntity::class,
            parentColumns = ["id"],
            childColumns = ["novelId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("novelId")]
)
data class CodexEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val novelId: Long,
    val title: String,
    val category: String = "Location", // "Location", "Magic System", "Technology", "Faction", "History"
    val description: String = "",
    val rulesAndNotes: String = ""
)

@Entity(
    tableName = "plot_events",
    foreignKeys = [
        ForeignKey(
            entity = NovelEntity::class,
            parentColumns = ["id"],
            childColumns = ["novelId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("novelId")]
)
data class PlotEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val novelId: Long,
    val title: String,
    val chapterNumber: Int = 1,
    val timelinePhase: String = "Beginning", // "Beginning", "Middle", "Climax", "Resolution"
    val description: String = "",
    val charactersInvolved: String = ""
)

@Entity(
    tableName = "ai_chats",
    foreignKeys = [
        ForeignKey(
            entity = NovelEntity::class,
            parentColumns = ["id"],
            childColumns = ["novelId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("novelId")]
)
data class AIChatEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val novelId: Long,
    val prompt: String,
    val response: String,
    val aiEngine: String = "Gemini", // "Gemini", "ChatGPT", "NotebookLM", "Cloud Consistency", "DeepSeek"
    val timestamp: Long = System.currentTimeMillis()
)
