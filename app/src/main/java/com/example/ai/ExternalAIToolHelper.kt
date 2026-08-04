package com.example.ai

import com.example.data.ChapterEntity
import com.example.data.CharacterEntity
import com.example.data.CodexEntity
import com.example.data.NovelEntity
import com.example.data.PlotEventEntity

object ExternalAIToolHelper {

    // --- Obsidian Vault Generator ---
    fun buildObsidianChapterMarkdown(novel: NovelEntity, chapter: ChapterEntity, characters: List<CharacterEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("---")
        sb.appendLine("novel: \"${novel.title}\"")
        sb.appendLine("chapter: ${chapter.orderIndex}")
        sb.appendLine("title: \"${chapter.title}\"")
        sb.appendLine("status: \"${chapter.status}\"")
        sb.appendLine("words: ${chapter.wordCount}")
        sb.appendLine("tags: [obsidian, novel_chapter]")
        sb.appendLine("---")
        sb.appendLine()
        sb.appendLine("# ${chapter.title}")
        sb.appendLine()

        // Insert Wikilinks for characters found in text
        var text = chapter.content
        for (c in characters) {
            if (c.name.isNotBlank() && text.contains(c.name) && !text.contains("[[${c.name}]]")) {
                text = text.replace(c.name, "[[${c.name}]]")
            }
        }

        sb.appendLine(text)
        return sb.toString()
    }

    // --- NotebookLM Prompt Builder ---
    fun buildNotebookLMPrompt(novel: NovelEntity, chapters: List<ChapterEntity>, characters: List<CharacterEntity>): String {
        return """
        # NOTEBOOKLM STUDY & SUMMARY PROMPT
        Please read and analyze the following novel material for '${novel.title}'.
        
        SYNOPSIS:
        ${novel.synopsis}
        
        KEY CHARACTERS:
        ${characters.joinToString("\n") { "- ${it.name} (${it.role}): ${it.description}" }}
        
        CHAPTER SUMMARIES:
        ${chapters.joinToString("\n") { "Ch ${it.orderIndex} (${it.title}): ${it.summary.ifBlank { "Draft chapter with " + it.wordCount + " words." }}" }}
        
        INSTRUCTIONS FOR NOTEBOOKLM:
        1. Summarize the central narrative tension.
        2. Identify any unresolved character arcs.
        3. Suggest 3 key study questions or thematic deep-dives for the author.
        """.trimIndent()
    }

    // --- ChatGPT Outliner & Revision Studio Prompt Builder ---
    fun buildChatGPTRationalePrompt(action: String, textContext: String, novel: NovelEntity, isArabic: Boolean): String {
        val lang = if (isArabic) "العربية" else "English"
        return when (action) {
            "Outline" -> if (isArabic) {
                "بصفتك خبيراً في تخطيط الروايات وصياغة الحبكة بلغة $lang، يرجى إنشاء مخطط تفصيلي متسلسل من 5 أجزاء بناءً على الملخص التالي:\n\nعنوان الرواية: ${novel.title}\nالملخص: ${novel.synopsis}\nالسياق الحالي:\n$textContext"
            } else {
                "As an expert novel architect writing in $lang, create a detailed 5-act plot outline with story beats, tension arcs, and character turns based on this synopsis:\n\nTitle: ${novel.title}\nSynopsis: ${novel.synopsis}\nCurrent Context:\n$textContext"
            }
            "Revision" -> if (isArabic) {
                "بصفتك محرراً أدبياً محترفاً بلغة $lang، أعد مراجعة وتحسين النص التالي من حيث الإيقاع، الصورة البلاغية، وعمق الوصف دون تغيير أحداث القصة:\n\n$textContext"
            } else {
                "As a senior literary editor in $lang, revise and polish the following chapter draft. Enhance sensory details, dialogue tags, and narrative pacing while preserving character voice:\n\n$textContext"
            }
            else -> "Act as a creative writing co-pilot for the novel '${novel.title}'. Help brainstorm next developments in $lang based on:\n\n$textContext"
        }
    }

    // --- Cloud Consistency & Plot Hole Detector ---
    fun runLocalConsistencyCheck(
        chapters: List<ChapterEntity>,
        characters: List<CharacterEntity>,
        codex: List<CodexEntity>,
        plotEvents: List<PlotEventEntity>,
        isArabic: Boolean
    ): List<String> {
        val issues = mutableListOf<String>()

        if (chapters.isEmpty()) {
            issues.add(if (isArabic) "لم يتم إنشاء أي فصول بعد لمراجعة الاتساق." else "No chapters found yet to review for consistency.")
            return issues
        }

        // Check 1: Characters mentioned in timeline vs registered characters
        for (event in plotEvents) {
            if (event.charactersInvolved.isNotBlank()) {
                val names = event.charactersInvolved.split(",").map { it.trim() }
                for (n in names) {
                    if (n.isNotBlank() && characters.none { it.name.contains(n, ignoreCase = true) }) {
                        issues.add(
                            if (isArabic)
                                "تنبيه اتساق: الشخصية '$n' مذكورة في أحداث الحبكة ولكن ليس لها ملف تعريف في سجل الشخصيات."
                            else
                                "Consistency Alert: Character '$n' is mentioned in plot event '${event.title}' but has no character dossier."
                        )
                    }
                }
            }
        }

        // Check 2: Word count milestones
        val totalWords = chapters.sumOf { it.wordCount }
        if (totalWords < 500) {
            issues.add(
                if (isArabic)
                    "تنبيه الطول: إجمالي عدد الكلمات ($totalWords) منخفض جداً، يوصى بالتوسع في التفاصيل الوصفية والحوارات."
                else
                    "Length Alert: Total manuscript word count ($totalWords) is low. Consider expanding descriptive scenes and dialogue."
            )
        }

        // Check 3: Worldbuilding lore rules check in chapter text
        for (entry in codex) {
            if (entry.title.isNotBlank()) {
                val mentionedInChapters = chapters.any { it.content.contains(entry.title, ignoreCase = true) }
                if (!mentionedInChapters) {
                    issues.add(
                        if (isArabic)
                            "ملاحظة عالم الرواية: العنصر '${entry.title}' (${entry.category}) لم يتم ذكره بعد في أي فصل من الفصول."
                        else
                            "Lore Integration Note: Codex item '${entry.title}' (${entry.category}) is defined but not yet referenced in any chapter text."
                    )
                }
            }
        }

        if (issues.isEmpty()) {
            issues.add(
                if (isArabic)
                    "✔ ممتاز! لم يتم العثور على أي تناقضات بارزة بين الفصول وسجل الشخصيات وعالم الرواية."
                else
                    "✔ Excellent! No glaring inconsistency found between chapter drafts, character dossiers, and codex entries."
            )
        }

        return issues
    }

    // --- DeepSeek Dialogue & Scripting Studio Prompt ---
    fun buildDeepSeekScriptingPrompt(chapterTitle: String, textContext: String, isArabic: Boolean): String {
        return if (isArabic) {
            """
            # مساعد ديـب سـيـك (DeepSeek) لكتابة الحوار والسيناريو
            الفصل: $chapterTitle
            
            النص الحالي:
            $textContext
            
            المطلوب:
            1. صياغة حوار ذكي وحاد بين الشخصيات يعكس دوافعها المستترة.
            2. إضافة توجيهات الحركة والتعبير لرفع الجودة الدرامية.
            3. ضبط إيقاع المشهد (Pacing) ليكون مشوقاً.
            """.trimIndent()
        } else {
            """
            # DEEPSEEK DIALOGUE & NARRATIVE SCRIPTING ASSISTANT
            Chapter: $chapterTitle
            
            Current Draft:
            $textContext
            
            TASK:
            1. Write sharp, subtext-rich dialogue between the characters that advances the plot.
            2. Add vivid action beats and sensory micro-expressions between dialogue lines.
            3. Tighten scene structure for maximum dramatic impact.
            """.trimIndent()
        }
    }
}
