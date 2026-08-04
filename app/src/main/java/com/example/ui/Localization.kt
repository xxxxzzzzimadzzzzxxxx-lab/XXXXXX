package com.example.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

enum class AppLanguage {
    ENGLISH, ARABIC
}

object Localization {

    fun getString(key: String, lang: AppLanguage): String {
        val isAr = lang == AppLanguage.ARABIC
        return when (key) {
            "app_title" -> if (isAr) "استوديو الروايات AI" else "NovelCraft AI"
            "library" -> if (isAr) "المكتبة" else "Library"
            "editor" -> if (isAr) "المحرر" else "Editor"
            "characters" -> if (isAr) "الشخصيات" else "Characters"
            "codex" -> if (isAr) "العالم والرموز" else "World Codex"
            "timeline" -> if (isAr) "خط الحبكة" else "Plot Timeline"
            "ai_hub" -> if (isAr) "مركز الذكاء الاصطناعي" else "AI Studio Hub"
            "settings" -> if (isAr) "الإعدادات والربط" else "Settings & Integration"

            "create_novel" -> if (isAr) "إنشاء رواية جديدة" else "Create New Novel"
            "edit_novel" -> if (isAr) "تعديل الرواية" else "Edit Novel"
            "novel_title" -> if (isAr) "عنوان الرواية" else "Novel Title"
            "author_name" -> if (isAr) "اسم الكاتب" else "Author Name"
            "genre" -> if (isAr) "التصنيف / النوع" else "Genre"
            "synopsis" -> if (isAr) "الملخص العام" else "Synopsis"
            "target_words" -> if (isAr) "عدد الكلمات المستهدف" else "Target Word Count"
            "language" -> if (isAr) "لغة الرواية" else "Novel Language"
            "save" -> if (isAr) "حفظ" else "Save"
            "cancel" -> if (isAr) "إلغاء" else "Cancel"
            "delete" -> if (isAr) "حذف" else "Delete"

            "add_chapter" -> if (isAr) "إضافة فصل جديد" else "Add Chapter"
            "chapter_title" -> if (isAr) "عنوان الفصل" else "Chapter Title"
            "word_count" -> if (isAr) "عدد الكلمات" else "Word Count"
            "status" -> if (isAr) "الحالة" else "Status"
            "draft" -> if (isAr) "مسودة" else "Draft"
            "revised" -> if (isAr) "مراجعة" else "Revised"
            "final" -> if (isAr) "نهائي" else "Final"

            "ai_continue" -> if (isAr) "إكمال النص بالذكاء" else "Continue Writing"
            "ai_polish" -> if (isAr) "تحسين الأسلوب" else "Polish & Enrich"
            "ai_expand" -> if (isAr) "توسيع الوصف" else "Expand Scene"
            "ai_summarize" -> if (isAr) "تلخيص الفصل" else "Summarize Chapter"
            "ai_translate" -> if (isAr) "ترجمة (عربي ↔ إنكليزي)" else "Translate (EN ↔ AR)"

            "add_character" -> if (isAr) "إضافة شخصية" else "Add Character"
            "character_name" -> if (isAr) "اسم الشخصية" else "Character Name"
            "role" -> if (isAr) "الدور" else "Role"
            "protagonist" -> if (isAr) "بطل رئيسي" else "Protagonist"
            "antagonist" -> if (isAr) "خصم / شرير" else "Antagonist"
            "supporting" -> if (isAr) "شخصية مساعدة" else "Supporting"

            "add_codex" -> if (isAr) "إضافة عنصر جديد للعالم" else "Add Lore/Codex"
            "add_event" -> if (isAr) "إضافة حدث في الحبكة" else "Add Plot Event"

            "obsidian_sync" -> if (isAr) "مزامنة Obsidian" else "Obsidian Vault"
            "notebooklm_export" -> if (isAr) "تصدير NotebookLM" else "NotebookLM Source"
            "chatgpt_studio" -> if (isAr) "استوديو ChatGPT" else "ChatGPT Studio"
            "gemini_assistant" -> if (isAr) "مساعد Gemini" else "Gemini Co-Author"
            "cloud_consistency" -> if (isAr) "فحص الاتساق (Cloud)" else "Cloud Consistency"
            "deepseek_assistant" -> if (isAr) "مساعد DeepSeek" else "DeepSeek Scripting"

            "copy_to_clipboard" -> if (isAr) "نسخ إلى الحافظة" else "Copy to Clipboard"
            "share_to_apps" -> if (isAr) "مشاركة مع التطبيقات" else "Share to Other Apps"
            "export_markdown" -> if (isAr) "تصدير بصيغة Markdown" else "Export as Markdown (.md)"

            "switch_language" -> if (isAr) "English" else "العربية"
            else -> key
        }
    }
}

@Composable
fun AppLanguageProvider(
    language: AppLanguage,
    content: @Composable () -> Unit
) {
    val layoutDirection = if (language == AppLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        content()
    }
}
