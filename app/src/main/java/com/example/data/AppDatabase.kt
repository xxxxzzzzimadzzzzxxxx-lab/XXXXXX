package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        NovelEntity::class,
        ChapterEntity::class,
        CharacterEntity::class,
        CodexEntity::class,
        PlotEventEntity::class,
        AIChatEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun novelDao(): NovelDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "novel_craft_db"
                )
                .addCallback(DatabaseCallback())
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateSampleData(database.novelDao())
                    }
                }
            }
        }

        private suspend fun populateSampleData(dao: NovelDao) {
            // English Novel Sample
            val novelEnId = dao.insertNovel(
                NovelEntity(
                    title = "The Celestial Codex",
                    author = "A.I. Weaver",
                    genre = "Sci-Fi / Fantasy",
                    synopsis = "In a cosmos where star maps dictate destiny, an archivist discovers an unrecorded constellation that foretells the restart of civilization.",
                    language = "en",
                    targetWordCount = 60000
                )
            )

            val ch1Id = dao.insertChapter(
                ChapterEntity(
                    novelId = novelEnId,
                    title = "Chapter 1: Whispers of the Astral Vault",
                    content = """# Chapter 1: Whispers of the Astral Vault

The brass armillary sphere ticked with precision in the grand observatory of Lumina. Tariq adjusted his glass eyepiece, peering into the obsidian depths of the nocturnal sky.

"It shouldn't be there," Tariq whispered, his breath fogging the brass casing.

Beneath the constellation of the Phoenix, a crimson aperture pulsed slowly—a silent pulse echoing across light-years.

## The Starless Scroll

Beside him, Lyra unrolled an ancient parchment bound in starlight silk. "The starless scroll warned of this cycle. If the sixth star ignites, the vault seal shatters."

Tariq reached for his quill, dipping it in stardust ink to record the coordinates. The story of mankind was about to be rewritten.
""",
                    orderIndex = 1,
                    wordCount = 135,
                    status = "Revised",
                    summary = "Tariq discovers an unmapped pulsating red anomaly in the sky."
                )
            )

            dao.insertChapter(
                ChapterEntity(
                    novelId = novelEnId,
                    title = "Chapter 2: The Starlight Cipher",
                    content = """# Chapter 2: The Starlight Cipher

The library of Lumina was quiet, save for the flickering luminescence of bioluminescent fungi lining the high arches.

Lyra deciphered the ancient symbols line by line. "This isn't an astronomical phenomenon, Tariq. It's a beacon."

"A beacon for whom?" Tariq asked, stepping closer to the drafting table.
""",
                    orderIndex = 2,
                    wordCount = 58,
                    status = "Draft",
                    summary = "Lyra decodes the ancient glyphs and realizes the cosmic event is a distress beacon."
                )
            )

            dao.insertCharacter(
                CharacterEntity(
                    novelId = novelEnId,
                    name = "Tariq Vance",
                    role = "Protagonist",
                    description = "Chief Astronomer and Archivist of Lumina Observatory.",
                    personalityTraits = "Analytical, inquisitive, quiet, dedicated.",
                    backstory = "Raised in the upper spires of the Celestial Guild after losing his parents in the Void Flare."
                )
            )

            dao.insertCharacter(
                CharacterEntity(
                    novelId = novelEnId,
                    name = "Lyra Kaelen",
                    role = "Supporting",
                    description = "Master Cryptographer and keeper of ancient scrolls.",
                    personalityTraits = "Brave, sharp-witted, skeptical of guild dogma.",
                    backstory = "Decoded the Lost Vault of Arcadion at age seventeen."
                )
            )

            dao.insertCodex(
                CodexEntity(
                    novelId = novelEnId,
                    title = "Lumina Observatory",
                    category = "Location",
                    description = "A massive brass tower built atop Mount Aethelgard, housing quantum armillary spheres.",
                    rulesAndNotes = "Operates strictly on stardust chronometers. Unsanctioned stargazing carries guild exile."
                )
            )

            dao.insertCodex(
                CodexEntity(
                    novelId = novelEnId,
                    title = "Stardust Weaving",
                    category = "Magic System",
                    description = "The art of capturing ambient cosmic radiation onto enchanted parchment to write fate-binding manuscripts.",
                    rulesAndNotes = "Requires absolute darkness and pure quartz ink wells."
                )
            )

            dao.insertPlotEvent(
                PlotEventEntity(
                    novelId = novelEnId,
                    title = "Discovery of the Crimson Anomaly",
                    chapterNumber = 1,
                    timelinePhase = "Beginning",
                    description = "Tariq spots the 6th star pulsating in the Phoenix constellation.",
                    charactersInvolved = "Tariq Vance, Lyra Kaelen"
                )
            )

            // Arabic Novel Sample
            val novelArId = dao.insertNovel(
                NovelEntity(
                    title = "مخطوطة النجوم الخالدة",
                    author = "إياد الساهر",
                    genre = "خيال علمي وسحر",
                    synopsis = "في عالم تُكتب فيه الأقدار عبر خرائط الأبراج السماوية، يكتشف فلكي شاب برجاً مجهولاً يعيد صياغة التاريخ البشري.",
                    language = "ar",
                    targetWordCount = 50000
                )
            )

            dao.insertChapter(
                ChapterEntity(
                    novelId = novelArId,
                    title = "الفصل الأول: همسات المرصد القديم",
                    content = """# الفصل الأول: همسات المرصد القديم

كانت الأسطرلابات النحاسية تدور بدقة متناهية في قبة مرصد "لومينا" السامق. عدّل طارق عدسته الزجاجية وهو يحدق في أعماق الليل الساحر.

"لا ينبغي لهذه النجمة أن تكون هنا..." زمزم طارق بصوت خافت.

تحت كوكبة العنقاء، كانت هنالك بؤرة حمراء تنبض ببطء شديد—نبض صامت يتردد عبر آلاف السنين الضوئية.

## المخطوطة النجمية

إلى جواره، فتحت ليرة درعاً أثرياً ملفوفاً بحرير النجوم: "المخطوطة القديمة حذرت من هذه الدورة الفلكية. إذا اشتعلت النجمة السادسة، سيفتح ختم البوابة."
""",
                    orderIndex = 1,
                    wordCount = 95,
                    status = "Revised",
                    summary = "يكتشف طارق ظاهرة فلكية حمراء تنبض في كوكبة العنقاء."
                )
            )

            dao.insertCharacter(
                CharacterEntity(
                    novelId = novelArId,
                    name = "طارق الفلكي",
                    role = "البطل الرئيسي",
                    description = "كبير فلكيي مرصد لومينا وحافظ المخطوطات القديمة.",
                    personalityTraits = "تحليلي، شغوف، هادئ ولطيف.",
                    backstory = "نشأ في أبراج النقابة السماوية منذ صغره."
                )
            )
        }
    }
}
