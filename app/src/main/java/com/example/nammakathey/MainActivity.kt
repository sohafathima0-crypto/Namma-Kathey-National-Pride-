package com.example.nammakathey

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// ─────────────────────────────────────────────────────────────────────────────
// COLOR PALETTE
// ─────────────────────────────────────────────────────────────────────────────
val BgPrimary    = Color(0xFF0D0500)
val BgSurface    = Color(0xFF1A0A00)
val BgCard       = Color(0xFF2A1200)
val Saffron      = Color(0xFFBF360C)
val SaffronLight = Color(0xFFFF7043)
val Gold         = Color(0xFFFFD54F)
val GoldLight    = Color(0xFFFFF8E1)
val GreenOk      = Color(0xFF2E7D32)
val RedWrong     = Color(0xFFC62828)
val TextPrim     = Color(0xFFFFF8E1)
val TextSec      = Color(0xFFFFCC80)
val TextMuted    = Color(0xFF8D6E63)
val Divider      = Color(0xFF3E2000)

// ─────────────────────────────────────────────────────────────────────────────
// DATA MODELS
// ─────────────────────────────────────────────────────────────────────────────
enum class HeroCategory(val emoji: String, val label: String, val labelKn: String) {
    FREEDOM_FIGHTER("⚔️", "Freedom Fighter", "ಸ್ವಾತಂತ್ರ್ಯ ಹೋರಾಟಗಾರ"),
    POET("📜", "Poet", "ಕವಿ"),
    SOCIAL_REFORMER("🌟", "Social Reformer", "ಸಮಾಜ ಸುಧಾರಕ"),
    WARRIOR("🛡️", "Warrior", "ವೀರ"),
    SAINT("🪔", "Saint", "ಸಂತ")
}

data class QuizQuestion(
    val question: String,
    val questionKn: String,
    val options: List<String>,
    val optionsKn: List<String>,
    val correctIndex: Int
)

data class Hero(
    val id: Int,
    val name: String,
    val nameKn: String,
    val district: String,
    val era: String,
    val category: HeroCategory,
    val shortBio: String,
    val shortBioKn: String,
    val fullStory: String,
    val fullStoryKn: String,
    val achievements: List<String>,
    val achievementsKn: List<String>,
    val statueAddress: String,
    val quizQuestions: List<QuizQuestion>,
    val badge: String
)

// ─────────────────────────────────────────────────────────────────────────────
// NAVIGATION
// ─────────────────────────────────────────────────────────────────────────────
sealed class Screen {
    object Home   : Screen()
    object Badges : Screen()
    data class HeroDetail(val hero: Hero) : Screen()
    data class HeroQuiz(val hero: Hero)   : Screen()
}

// ─────────────────────────────────────────────────────────────────────────────
// HERO DATA — 8 Karnataka Heroes
// ─────────────────────────────────────────────────────────────────────────────
val allHeroes: List<Hero> = listOf(

    Hero(
        id = 1,
        name = "Sangolli Rayanna",
        nameKn = "ಸಂಗೊಳ್ಳಿ ರಾಯಣ್ಣ",
        district = "Belagavi",
        era = "1798 – 1831",
        category = HeroCategory.FREEDOM_FIGHTER,
        shortBio = "Brave military chief of Kittur Kingdom who fought fearlessly against British rule.",
        shortBioKn = "ಕಿತ್ತೂರು ಸಾಮ್ರಾಜ್ಯದ ಧೀರ ಸೇನಾಧಿಪತಿ, ಬ್ರಿಟಿಷ್ ಆಳ್ವಿಕೆಯ ವಿರುದ್ಧ ನಿರ್ಭಯವಾಗಿ ಹೋರಾಡಿದರು.",
        fullStory = "Sangolli Rayanna was born in 1798 in Sangolli village, Belagavi district. He rose to become the military chief of the Kittur Kingdom under Queen Kittur Chennamma. When the British tried to crush the Kittur uprising, Rayanna refused to surrender and continued the resistance long after the queen was imprisoned. He organized guerrilla attacks on British supply lines and administrative camps across Karnataka. His fierce loyalty and courage made him a symbol of resistance. He was eventually captured through betrayal and hanged by the British on January 26, 1831, at Nandagad. Today, Karnataka celebrates him as a great freedom fighter.",
        fullStoryKn = "ಸಂಗೊಳ್ಳಿ ರಾಯಣ್ಣ 1798 ರಲ್ಲಿ ಬೆಳಗಾವಿ ಜಿಲ್ಲೆಯ ಸಂಗೊಳ್ಳಿ ಗ್ರಾಮದಲ್ಲಿ ಜನಿಸಿದರು. ಅವರು ಕಿತ್ತೂರು ರಾಣಿ ಚೆನ್ನಮ್ಮ ಅಡಿಯಲ್ಲಿ ಸೇನಾಧಿಪತಿಯಾದರು. ಬ್ರಿಟಿಷರು ಕಿತ್ತೂರು ದಂಗೆಯನ್ನು ಹತ್ತಿಕ್ಕಲು ಪ್ರಯತ್ನಿಸಿದಾಗ, ರಾಯಣ್ಣ ಶರಣಾಗಲು ನಿರಾಕರಿಸಿದರು. ಅವರು ಬ್ರಿಟಿಷ್ ಶಿಬಿರಗಳ ಮೇಲೆ ಗೆರಿಲ್ಲಾ ದಾಳಿಗಳನ್ನು ಆಯೋಜಿಸಿದರು. ಅವರ ನಿಷ್ಠೆ ಮತ್ತು ಧೈರ್ಯ ಅವರನ್ನು ಪ್ರತಿರೋಧದ ಸಂಕೇತವನ್ನಾಗಿಸಿತು. 1831 ರ ಜನವರಿ 26 ರಂದು ಅವರನ್ನು ನೇಣು ಹಾಕಲಾಯಿತು.",
        achievements = listOf(
            "Military chief of Kittur Kingdom under Queen Chennamma",
            "Organized guerrilla warfare against the British East India Company",
            "Continued resistance even after Queen Chennamma was imprisoned",
            "Hanged on January 26, 1831 — considered a martyr for Karnataka"
        ),
        achievementsKn = listOf(
            "ರಾಣಿ ಚೆನ್ನಮ್ಮ ಅಡಿಯಲ್ಲಿ ಕಿತ್ತೂರು ಸಾಮ್ರಾಜ್ಯದ ಸೇನಾಧಿಪತಿ",
            "ಬ್ರಿಟಿಷ್ ಈಸ್ಟ್ ಇಂಡಿಯಾ ಕಂಪನಿ ವಿರುದ್ಧ ಗೆರಿಲ್ಲಾ ಯುದ್ಧ ಆಯೋಜಿಸಿದರು",
            "ರಾಣಿ ಚೆನ್ನಮ್ಮ ಬಂಧಿತರಾದ ನಂತರವೂ ಹೋರಾಟ ಮುಂದುವರಿಸಿದರು",
            "1831 ರ ಜನವರಿ 26 ರಂದು ನೇಣು ಹಾಕಲ್ಪಟ್ಟರು — ಕರ್ನಾಟಕದ ಹುತಾತ್ಮರು"
        ),
        statueAddress = "Sangolli Rayanna Statue, Kittur Fort, Belagavi, Karnataka",
        quizQuestions = listOf(
            QuizQuestion(
                question = "Which kingdom did Sangolli Rayanna serve as military chief?",
                questionKn = "ಸಂಗೊಳ್ಳಿ ರಾಯಣ್ಣ ಯಾವ ಸಾಮ್ರಾಜ್ಯದ ಸೇನಾಧಿಪತಿಯಾಗಿ ಸೇವೆ ಸಲ್ಲಿಸಿದರು?",
                options = listOf("Mysuru Kingdom", "Kittur Kingdom", "Bijapur Kingdom", "Vijayanagara Empire"),
                optionsKn = listOf("ಮೈಸೂರು ಸಾಮ್ರಾಜ್ಯ", "ಕಿತ್ತೂರು ಸಾಮ್ರಾಜ್ಯ", "ಬಿಜಾಪುರ ಸಾಮ್ರಾಜ್ಯ", "ವಿಜಯನಗರ ಸಾಮ್ರಾಜ್ಯ"),
                correctIndex = 1
            ),
            QuizQuestion(
                question = "What type of warfare did Rayanna use against the British?",
                questionKn = "ರಾಯಣ್ಣ ಬ್ರಿಟಿಷರ ವಿರುದ್ಧ ಯಾವ ರೀತಿಯ ಯುದ್ಧ ಬಳಸಿದರು?",
                options = listOf("Sea warfare", "Guerrilla warfare", "Air warfare", "Siege warfare"),
                optionsKn = listOf("ಸಮುದ್ರ ಯುದ್ಧ", "ಗೆರಿಲ್ಲಾ ಯುದ್ಧ", "ವಾಯು ಯುದ್ಧ", "ಮುತ್ತಿಗೆ ಯುದ್ಧ"),
                correctIndex = 1
            ),
            QuizQuestion(
                question = "In which year was Sangolli Rayanna hanged?",
                questionKn = "ಸಂಗೊಳ್ಳಿ ರಾಯಣ್ಣನನ್ನು ಯಾವ ವರ್ಷ ನೇಣು ಹಾಕಲಾಯಿತು?",
                options = listOf("1820", "1825", "1831", "1840"),
                optionsKn = listOf("1820", "1825", "1831", "1840"),
                correctIndex = 2
            )
        ),
        badge = "🗡️ Warrior of Kittur"
    ),

    Hero(
        id = 2,
        name = "Kittur Chennamma",
        nameKn = "ಕಿತ್ತೂರು ಚೆನ್ನಮ್ಮ",
        district = "Belagavi",
        era = "1778 – 1829",
        category = HeroCategory.WARRIOR,
        shortBio = "Queen of Kittur who led the first armed revolt against the British in 1824.",
        shortBioKn = "1824 ರಲ್ಲಿ ಬ್ರಿಟಿಷರ ವಿರುದ್ಧ ಮೊದಲ ಸಶಸ್ತ್ರ ದಂಗೆ ನಡೆಸಿದ ಕಿತ್ತೂರು ರಾಣಿ.",
        fullStory = "Kittur Chennamma was the Queen of the Kittur Kingdom in present-day Belagavi. Born in 1778, she became queen after marriage and later ruled the kingdom as a regent. When her adopted son's right to the throne was denied by the British using the Doctrine of Lapse, she boldly refused to accept it. In October 1824, she led an armed revolt and defeated the British forces, even capturing Collector St. John Thackeray and causing his death in battle. This made her the first ruler to defeat the British in battle in Karnataka. She was eventually arrested and imprisoned at Bailhongal Fort, where she passed away in 1829.",
        fullStoryKn = "ಕಿತ್ತೂರು ಚೆನ್ನಮ್ಮ ಇಂದಿನ ಬೆಳಗಾವಿಯ ಕಿತ್ತೂರು ಸಾಮ್ರಾಜ್ಯದ ರಾಣಿಯಾಗಿದ್ದಳು. 1778 ರಲ್ಲಿ ಜನಿಸಿದ ಅವಳು ವಿವಾಹದ ನಂತರ ರಾಣಿಯಾದಳು. ಡಾಕ್ಟ್ರಿನ್ ಆಫ್ ಲ್ಯಾಪ್ಸ್ ಮೂಲಕ ಬ್ರಿಟಿಷರು ಅವಳ ದತ್ತು ಮಗನ ಹಕ್ಕನ್ನು ನಿರಾಕರಿಸಿದಾಗ, ಅವಳು ಧೈರ್ಯದಿಂದ ನಿರಾಕರಿಸಿದಳು. 1824 ರ ಅಕ್ಟೋಬರ್‌ನಲ್ಲಿ ಅವಳು ಬ್ರಿಟಿಷ್ ಪಡೆಗಳನ್ನು ಸೋಲಿಸಿ ಕಲೆಕ್ಟರ್ ಅನ್ನು ಬಂಧಿಸಿದಳು. ಅಂತಿಮವಾಗಿ ಅವಳನ್ನು ಬೈಲಹೊಂಗಲ ಕೋಟೆಯಲ್ಲಿ ಸೆರೆಹಿಡಿದು 1829 ರಲ್ಲಿ ನಿಧನರಾದರು.",
        achievements = listOf(
            "Led the first armed revolt against British in Karnataka in 1824",
            "Defeated British forces and captured Collector St. John Thackeray",
            "First woman ruler in India to resist the Doctrine of Lapse",
            "Symbol of women's courage and power across India"
        ),
        achievementsKn = listOf(
            "1824 ರಲ್ಲಿ ಕರ್ನಾಟಕದಲ್ಲಿ ಬ್ರಿಟಿಷರ ವಿರುದ್ಧ ಮೊದಲ ಸಶಸ್ತ್ರ ದಂಗೆ ನಡೆಸಿದಳು",
            "ಬ್ರಿಟಿಷ್ ಪಡೆಗಳನ್ನು ಸೋಲಿಸಿ ಕಲೆಕ್ಟರ್ ಅನ್ನು ಬಂಧಿಸಿದಳು",
            "ಡಾಕ್ಟ್ರಿನ್ ಆಫ್ ಲ್ಯಾಪ್ಸ್ ವಿರೋಧಿಸಿದ ಭಾರತದ ಮೊದಲ ಮಹಿಳಾ ಆಡಳಿತಗಾರ",
            "ಭಾರತದಾದ್ಯಂತ ಮಹಿಳಾ ಧೈರ್ಯ ಮತ್ತು ಶಕ್ತಿಯ ಸಂಕೇತ"
        ),
        statueAddress = "Kittur Chennamma Statue, Kittur, Belagavi, Karnataka",
        quizQuestions = listOf(
            QuizQuestion(
                question = "What was Kittur Chennamma's role in the kingdom?",
                questionKn = "ಕಿತ್ತೂರು ಚೆನ್ನಮ್ಮನ ಸಾಮ್ರಾಜ್ಯದಲ್ಲಿ ಪಾತ್ರ ಏನಾಗಿತ್ತು?",
                options = listOf("Poet", "Queen", "Minister", "Dancer"),
                optionsKn = listOf("ಕವಿ", "ರಾಣಿ", "ಮಂತ್ರಿ", "ನರ್ತಕಿ"),
                correctIndex = 1
            ),
            QuizQuestion(
                question = "In which year did Chennamma revolt against the British?",
                questionKn = "ಚೆನ್ನಮ್ಮ ಬ್ರಿಟಿಷರ ವಿರುದ್ಧ ಯಾವ ವರ್ಷ ದಂಗೆ ಎದ್ದರು?",
                options = listOf("1800", "1810", "1824", "1830"),
                optionsKn = listOf("1800", "1810", "1824", "1830"),
                correctIndex = 2
            ),
            QuizQuestion(
                question = "Where was Chennamma imprisoned by the British?",
                questionKn = "ಬ್ರಿಟಿಷರು ಚೆನ್ನಮ್ಮನನ್ನು ಎಲ್ಲಿ ಸೆರೆಯಲ್ಲಿಟ್ಟರು?",
                options = listOf("Mysuru Fort", "Bailhongal Fort", "Chitradurga Fort", "Belagavi Fort"),
                optionsKn = listOf("ಮೈಸೂರು ಕೋಟೆ", "ಬೈಲಹೊಂಗಲ ಕೋಟೆ", "ಚಿತ್ರದುರ್ಗ ಕೋಟೆ", "ಬೆಳಗಾವಿ ಕೋಟೆ"),
                correctIndex = 1
            )
        ),
        badge = "👑 Queen of Courage"
    ),

    Hero(
        id = 3,
        name = "Basaveshwara",
        nameKn = "ಬಸವೇಶ್ವರ",
        district = "Bidar",
        era = "1134 – 1196",
        category = HeroCategory.SOCIAL_REFORMER,
        shortBio = "12th century saint-philosopher who fought against caste discrimination and promoted equality.",
        shortBioKn = "ಜಾತಿ ತಾರತಮ್ಯದ ವಿರುದ್ಧ ಹೋರಾಡಿ ಸಮಾನತೆ ಪ್ರತಿಪಾದಿಸಿದ 12ನೇ ಶತಮಾನದ ಸಂತ-ತತ್ವಜ್ಞಾನಿ.",
        fullStory = "Basaveshwara, also known as Basavanna, was a 12th century philosopher, statesman, and social reformer born in Bagewadi, Bidar district. He served as the Prime Minister of the Kalachuri dynasty under King Bijjala. He founded the Lingayat movement and the Anubhava Mantapa — a spiritual parliament — where people of all castes, including women and untouchables, could freely discuss religion and philosophy. He wrote hundreds of Vachanas (free-verse poems) that spoke against caste, superstition, and religious hypocrisy. His teachings of Kayaka (work is worship) and Dasoha (community service) are timeless values that shaped Karnataka's culture deeply.",
        fullStoryKn = "ಬಸವೇಶ್ವರ, ಬಸವಣ್ಣ ಎಂದೂ ಕರೆಯಲ್ಪಡುವರು, ಬಿದರ ಜಿಲ್ಲೆಯ ಬಾಗೇವಾಡಿಯಲ್ಲಿ ಜನಿಸಿದ 12ನೇ ಶತಮಾನದ ತತ್ವಜ್ಞಾನಿ ಮತ್ತು ಸಮಾಜ ಸುಧಾರಕ. ಅವರು ಲಿಂಗಾಯತ ಚಳವಳಿ ಮತ್ತು ಅನುಭವ ಮಂಟಪ ಸ್ಥಾಪಿಸಿದರು — ಎಲ್ಲ ಜಾತಿಗಳ ಜನರು ಧರ್ಮ ಮತ್ತು ತತ್ವಶಾಸ್ತ್ರ ಚರ್ಚಿಸಬಹುದಾದ ಆಧ್ಯಾತ್ಮಿಕ ಸಂಸತ್ತು. ಅವರ ಕಾಯಕ ಮತ್ತು ದಾಸೋಹ ತತ್ವಗಳು ಕರ್ನಾಟಕದ ಸಂಸ್ಕೃತಿಯನ್ನು ಆಳವಾಗಿ ರೂಪಿಸಿವೆ.",
        achievements = listOf(
            "Founded the Lingayat movement promoting equality for all",
            "Established Anubhava Mantapa — the world's first spiritual parliament",
            "Wrote hundreds of Vachanas against caste and superstition",
            "Introduced Kayaka (dignity of labour) and Dasoha (community sharing)"
        ),
        achievementsKn = listOf(
            "ಎಲ್ಲರಿಗೂ ಸಮಾನತೆ ಪ್ರತಿಪಾದಿಸುವ ಲಿಂಗಾಯತ ಚಳವಳಿ ಸ್ಥಾಪಿಸಿದರು",
            "ಅನುಭವ ಮಂಟಪ — ವಿಶ್ವದ ಮೊದಲ ಆಧ್ಯಾತ್ಮಿಕ ಸಂಸತ್ತು ಸ್ಥಾಪಿಸಿದರು",
            "ಜಾತಿ ಮತ್ತು ಮೂಢನಂಬಿಕೆ ವಿರುದ್ಧ ನೂರಾರು ವಚನಗಳನ್ನು ಬರೆದರು",
            "ಕಾಯಕ ಮತ್ತು ದಾಸೋಹ ತತ್ವಗಳನ್ನು ಪರಿಚಯಿಸಿದರು"
        ),
        statueAddress = "Basaveshwara Statue, Basava Kalyana, Bidar, Karnataka",
        quizQuestions = listOf(
            QuizQuestion(
                question = "What was Basaveshwara's spiritual parliament called?",
                questionKn = "ಬಸವೇಶ್ವರರ ಆಧ್ಯಾತ್ಮಿಕ ಸಂಸತ್ತಿನ ಹೆಸರೇನು?",
                options = listOf("Vachana Sabha", "Anubhava Mantapa", "Lingayat Ashram", "Basava Samiti"),
                optionsKn = listOf("ವಚನ ಸಭೆ", "ಅನುಭವ ಮಂಟಪ", "ಲಿಂಗಾಯತ ಆಶ್ರಮ", "ಬಸವ ಸಮಿತಿ"),
                correctIndex = 1
            ),
            QuizQuestion(
                question = "What does 'Kayaka' mean in Basaveshwara's philosophy?",
                questionKn = "ಬಸವೇಶ್ವರರ ತತ್ವದಲ್ಲಿ 'ಕಾಯಕ' ಎಂದರೇನು?",
                options = listOf("Meditation", "Work is worship", "Caste system", "Temple prayer"),
                optionsKn = listOf("ಧ್ಯಾನ", "ಕಾಯಕವೇ ಕೈಲಾಸ", "ಜಾತಿ ಪದ್ಧತಿ", "ದೇವಸ್ಥಾನ ಪ್ರಾರ್ಥನೆ"),
                correctIndex = 1
            ),
            QuizQuestion(
                question = "Which movement did Basaveshwara found?",
                questionKn = "ಬಸವೇಶ್ವರ ಯಾವ ಚಳವಳಿ ಸ್ಥಾಪಿಸಿದರು?",
                options = listOf("Bhakti Movement", "Lingayat Movement", "Veerashaiva Movement", "Reform Movement"),
                optionsKn = listOf("ಭಕ್ತಿ ಚಳವಳಿ", "ಲಿಂಗಾಯತ ಚಳವಳಿ", "ವೀರಶೈವ ಚಳವಳಿ", "ಸುಧಾರಣಾ ಚಳವಳಿ"),
                correctIndex = 1
            )
        ),
        badge = "🌟 Vachana Saint"
    ),

    Hero(
        id = 4,
        name = "Kuvempu",
        nameKn = "ಕುವೆಂಪು",
        district = "Shivamogga",
        era = "1904 – 1994",
        category = HeroCategory.POET,
        shortBio = "Karnataka's national poet, Jnanpith Award winner, author of Ramayana Darshanam.",
        shortBioKn = "ಕರ್ನಾಟಕದ ರಾಷ್ಟ್ರಕವಿ, ಜ್ಞಾನಪೀಠ ಪ್ರಶಸ್ತಿ ವಿಜೇತ, ರಾಮಾಯಣ ದರ್ಶನಂ ಕೃತಿಕಾರ.",
        fullStory = "Kuvempu, born Kuppali Venkatappa Puttappa, was born in 1904 in the village of Kuppali in Shivamogga district. He is revered as the Rashtrakavi (National Poet) of Karnataka. His most celebrated work is Ramayana Darshanam, a Kannada epic retelling of the Ramayana, for which he won the Jnanpith Award in 1967 — Karnataka's first Jnanpith laureate. He was also a passionate educator and served as Vice Chancellor of Mysuru University. His concept of Vishwa Manava (Universal Human) called for breaking barriers of religion, caste, and creed. He also composed Jana Gana Mana Adhinayaka — the Kannada prayer. He passed away in 1994, leaving behind an enormous literary legacy.",
        fullStoryKn = "ಕುವೆಂಪು, ಪೂರ್ಣ ಹೆಸರು ಕುಪ್ಪಳಿ ವೆಂಕಟಪ್ಪ ಪುಟ್ಟಪ್ಪ, 1904 ರಲ್ಲಿ ಶಿವಮೊಗ್ಗ ಜಿಲ್ಲೆಯ ಕುಪ್ಪಳಿಯಲ್ಲಿ ಜನಿಸಿದರು. ಅವರು ಕರ್ನಾಟಕದ ರಾಷ್ಟ್ರಕವಿಯಾಗಿ ಗೌರವಿಸಲ್ಪಡುತ್ತಾರೆ. ರಾಮಾಯಣ ದರ್ಶನಂ ಕೃತಿಗೆ 1967 ರಲ್ಲಿ ಜ್ಞಾನಪೀಠ ಪ್ರಶಸ್ತಿ ಪಡೆದ ಕರ್ನಾಟಕದ ಮೊದಲ ಸಾಹಿತಿ. ವಿಶ್ವಮಾನವ ತತ್ವ ಮತ್ತು ಮೈಸೂರು ವಿಶ್ವವಿದ್ಯಾಲಯದ ಕುಲಪತಿಯಾಗಿ ಸೇವೆ ಸಲ್ಲಿಸಿದರು.",
        achievements = listOf(
            "Jnanpith Award winner in 1967 for Ramayana Darshanam",
            "Declared Rashtrakavi (National Poet) of Karnataka",
            "Vice Chancellor of Mysuru University",
            "Proposed the concept of Vishwa Manava (Universal Human)"
        ),
        achievementsKn = listOf(
            "ರಾಮಾಯಣ ದರ್ಶನಂಗೆ 1967 ರಲ್ಲಿ ಜ್ಞಾನಪೀಠ ಪ್ರಶಸ್ತಿ",
            "ಕರ್ನಾಟಕದ ರಾಷ್ಟ್ರಕವಿ ಎಂದು ಘೋಷಿಸಲ್ಪಟ್ಟರು",
            "ಮೈಸೂರು ವಿಶ್ವವಿದ್ಯಾಲಯದ ಕುಲಪತಿ",
            "ವಿಶ್ವಮಾನವ ತತ್ವ ಪ್ರತಿಪಾದಿಸಿದರು"
        ),
        statueAddress = "Kuvempu Memorial, Kuppali, Shivamogga, Karnataka",
        quizQuestions = listOf(
            QuizQuestion(
                question = "What is Kuvempu's most famous literary work?",
                questionKn = "ಕುವೆಂಪು ಅವರ ಅತ್ಯಂತ ಪ್ರಸಿದ್ಧ ಸಾಹಿತ್ಯ ಕೃತಿ ಯಾವುದು?",
                options = listOf("Malegalalli Madumagalu", "Ramayana Darshanam", "Kanooru Heggadithi", "Bereyavaru"),
                optionsKn = listOf("ಮಲೆಗಳಲ್ಲಿ ಮದುಮಗಳು", "ರಾಮಾಯಣ ದರ್ಶನಂ", "ಕಾನೂರು ಹೆಗ್ಗಡತಿ", "ಬೇರೆಯವರು"),
                correctIndex = 1
            ),
            QuizQuestion(
                question = "What national title was given to Kuvempu?",
                questionKn = "ಕುವೆಂಪು ಅವರಿಗೆ ಯಾವ ರಾಷ್ಟ್ರೀಯ ಪ್ರಶಸ್ತಿ ನೀಡಲಾಯಿತು?",
                options = listOf("Rashtrakavi", "Jnanpith", "Sahitya Ratna", "Padma Vibhushan"),
                optionsKn = listOf("ರಾಷ್ಟ್ರಕವಿ", "ಜ್ಞಾನಪೀಠ", "ಸಾಹಿತ್ಯ ರತ್ನ", "ಪದ್ಮ ವಿಭೂಷಣ"),
                correctIndex = 0
            ),
            QuizQuestion(
                question = "What concept did Kuvempu promote through his writings?",
                questionKn = "ಕುವೆಂಪು ತಮ್ಮ ಬರಹಗಳ ಮೂಲಕ ಯಾವ ತತ್ವ ಪ್ರಚಾರ ಮಾಡಿದರು?",
                options = listOf("Caste Unity", "Vishwa Manava", "Religious Separation", "Royal Power"),
                optionsKn = listOf("ಜಾತಿ ಐಕ್ಯ", "ವಿಶ್ವಮಾನವ", "ಧಾರ್ಮಿಕ ವಿಭಜನೆ", "ರಾಜ ಶಕ್ತಿ"),
                correctIndex = 1
            )
        ),
        badge = "📜 Rashtrakavi"
    ),

    Hero(
        id = 5,
        name = "Kempe Gowda I",
        nameKn = "ಕೆಂಪೇಗೌಡ",
        district = "Bangalore Rural",
        era = "1510 – 1570",
        category = HeroCategory.WARRIOR,
        shortBio = "The visionary chieftain who founded the city of Bengaluru in 1537.",
        shortBioKn = "1537 ರಲ್ಲಿ ಬೆಂಗಳೂರು ನಗರವನ್ನು ಸ್ಥಾಪಿಸಿದ ದೂರದೃಷ್ಟಿಯ ಮುಖ್ಯಸ್ಥ.",
        fullStory = "Kempe Gowda I was a chieftain under the Vijayanagara Empire who founded the city of Bengaluru in 1537 AD. He was born in Yelahanka and governed the region with great vision and wisdom. He built a mud fort at the centre of the city and constructed four watchtowers at the four corners of what would become the original Bengaluru. He laid the foundations of what is today one of India's most important cities. He also built many lakes, temples, and choultries to serve the people. He is remembered as Nadaprabhu (Master of the land) Kempe Gowda and is honoured with a massive statue at the Kempegowda International Airport in Bengaluru.",
        fullStoryKn = "ಕೆಂಪೇಗೌಡ ವಿಜಯನಗರ ಸಾಮ್ರಾಜ್ಯದ ಅಡಿಯಲ್ಲಿ ಮುಖ್ಯಸ್ಥರಾಗಿದ್ದರು ಮತ್ತು 1537 ರಲ್ಲಿ ಬೆಂಗಳೂರು ನಗರವನ್ನು ಸ್ಥಾಪಿಸಿದರು. ಯಲಹಂಕದಲ್ಲಿ ಜನಿಸಿದ ಅವರು ನಗರದ ಮಧ್ಯದಲ್ಲಿ ಮಣ್ಣಿನ ಕೋಟೆ ನಿರ್ಮಿಸಿದರು ಮತ್ತು ನಾಲ್ಕು ದಿಕ್ಕಿನಲ್ಲಿ ನಾಲ್ಕು ಗೋಪುರಗಳನ್ನು ನಿರ್ಮಿಸಿದರು. ಅನೇಕ ಕೆರೆಗಳು, ದೇವಸ್ಥಾನಗಳು ಮತ್ತು ಛತ್ರಗಳನ್ನು ನಿರ್ಮಿಸಿ ಜನರ ಸೇವೆ ಮಾಡಿದರು.",
        achievements = listOf(
            "Founded the city of Bengaluru in 1537 AD",
            "Built a mud fort and four iconic watchtowers",
            "Constructed numerous lakes that still supply water to parts of Bengaluru",
            "Honoured with a statue at Kempegowda International Airport"
        ),
        achievementsKn = listOf(
            "1537 ರಲ್ಲಿ ಬೆಂಗಳೂರು ನಗರ ಸ್ಥಾಪಿಸಿದರು",
            "ಮಣ್ಣಿನ ಕೋಟೆ ಮತ್ತು ನಾಲ್ಕು ಗೋಪುರಗಳನ್ನು ನಿರ್ಮಿಸಿದರು",
            "ಬೆಂಗಳೂರಿಗೆ ಇಂದಿಗೂ ನೀರು ಒದಗಿಸುವ ಅನೇಕ ಕೆರೆಗಳನ್ನು ನಿರ್ಮಿಸಿದರು",
            "ಕೆಂಪೇಗೌಡ ಅಂತಾರಾಷ್ಟ್ರೀಯ ವಿಮಾನ ನಿಲ್ದಾಣದಲ್ಲಿ ಪ್ರತಿಮೆಯಿಂದ ಗೌರವಿಸಲ್ಪಟ್ಟರು"
        ),
        statueAddress = "Kempe Gowda Statue, Kempegowda Bus Stand, Bengaluru, Karnataka",
        quizQuestions = listOf(
            QuizQuestion(
                question = "Which city did Kempe Gowda I found?",
                questionKn = "ಕೆಂಪೇಗೌಡ ಯಾವ ನಗರ ಸ್ಥಾಪಿಸಿದರು?",
                options = listOf("Mysuru", "Mangaluru", "Bengaluru", "Hubli"),
                optionsKn = listOf("ಮೈಸೂರು", "ಮಂಗಳೂರು", "ಬೆಂಗಳೂರು", "ಹುಬ್ಬಳ್ಳಿ"),
                correctIndex = 2
            ),
            QuizQuestion(
                question = "In which year was Bengaluru founded by Kempe Gowda?",
                questionKn = "ಕೆಂಪೇಗೌಡ ಬೆಂಗಳೂರನ್ನು ಯಾವ ವರ್ಷ ಸ್ಥಾಪಿಸಿದರು?",
                options = listOf("1499", "1537", "1565", "1600"),
                optionsKn = listOf("1499", "1537", "1565", "1600"),
                correctIndex = 1
            ),
            QuizQuestion(
                question = "What structures did Kempe Gowda build at four corners of the city?",
                questionKn = "ಕೆಂಪೇಗೌಡ ನಗರದ ನಾಲ್ಕು ಮೂಲೆಗಳಲ್ಲಿ ಯಾವ ರಚನೆಗಳನ್ನು ನಿರ್ಮಿಸಿದರು?",
                options = listOf("Palaces", "Temples", "Watchtowers", "Markets"),
                optionsKn = listOf("ಅರಮನೆಗಳು", "ದೇವಸ್ಥಾನಗಳು", "ಗೋಪುರಗಳು", "ಮಾರುಕಟ್ಟೆಗಳು"),
                correctIndex = 2
            )
        ),
        badge = "🏰 Founder of Bengaluru"
    ),

    Hero(
        id = 6,
        name = "Onake Obavva",
        nameKn = "ಒನಕೆ ಒಬ್ಬವ್ವ",
        district = "Chitradurga",
        era = "18th century",
        category = HeroCategory.WARRIOR,
        shortBio = "Brave woman who single-handedly fought Hyder Ali's soldiers using a pestle.",
        shortBioKn = "ಒಂಟಿಯಾಗಿ ಹೈದರ್ ಅಲಿ ಸೈನಿಕರ ವಿರುದ್ಧ ಒನಕೆ ಬಳಸಿ ಹೋರಾಡಿದ ಧೀರ ಮಹಿಳೆ.",
        fullStory = "Onake Obavva was a brave woman who lived during the time of Chitradurga Nayaka Kingdom in the 18th century. She was the wife of a guard at the Chitradurga Fort. One day, while her husband was resting, she discovered that soldiers of Hyder Ali were sneaking into the fort through a narrow crevice in the wall. Without alerting anyone, she picked up an onake (a heavy wooden pestle used to pound grains) and killed every soldier that tried to enter, one by one, through the narrow gap. She fought until she collapsed from exhaustion and died. Her act of supreme courage saved the fort. Chitradurga Fort is visited today in her memory and a statue stands there in her honour.",
        fullStoryKn = "ಒನಕೆ ಒಬ್ಬವ್ವ 18ನೇ ಶತಮಾನದ ಚಿತ್ರದುರ್ಗ ನಾಯಕ ಸಾಮ್ರಾಜ್ಯದ ಕಾಲದಲ್ಲಿ ಜೀವಿಸಿದ ಧೀರ ಮಹಿಳೆ. ತನ್ನ ಪತಿ ವಿಶ್ರಮಿಸುತ್ತಿರುವಾಗ, ಹೈದರ್ ಅಲಿ ಸೈನಿಕರು ಕೋಟೆ ಗೋಡೆಯ ಕಿಂಡಿಯ ಮೂಲಕ ಒಳನುಗ್ಗುತ್ತಿರುವುದನ್ನು ಕಂಡು, ಒನಕೆ ತೆಗೆದುಕೊಂಡು ಒಬ್ಬರ ಹಿಂದೆ ಒಬ್ಬರನ್ನು ಕೊಂದಳು. ಆಯಾಸದಿಂದ ಬಿದ್ದು ಪ್ರಾಣ ತ್ಯಜಿಸಿದರೂ ಕೋಟೆ ಉಳಿಸಿದಳು.",
        achievements = listOf(
            "Single-handedly stopped Hyder Ali's soldiers from entering Chitradurga Fort",
            "Used a pestle (onake) as her only weapon against trained soldiers",
            "Became a symbol of extraordinary courage for women across Karnataka",
            "Honoured with a statue at Chitradurga Fort"
        ),
        achievementsKn = listOf(
            "ಒಂಟಿಯಾಗಿ ಹೈದರ್ ಅಲಿ ಸೈನಿಕರನ್ನು ಚಿತ್ರದುರ್ಗ ಕೋಟೆ ಪ್ರವೇಶಿಸದಂತೆ ತಡೆದಳು",
            "ತರಬೇತಿ ಪಡೆದ ಸೈನಿಕರ ವಿರುದ್ಧ ಒನಕೆ ಮಾತ್ರ ಆಯುಧವಾಗಿ ಬಳಸಿದಳು",
            "ಕರ್ನಾಟಕದ ಮಹಿಳೆಯರಿಗೆ ಅಸಾಧಾರಣ ಧೈರ್ಯದ ಸಂಕೇತ",
            "ಚಿತ್ರದುರ್ಗ ಕೋಟೆಯಲ್ಲಿ ಪ್ರತಿಮೆಯಿಂದ ಗೌರವಿಸಲ್ಪಟ್ಟಿದ್ದಾರೆ"
        ),
        statueAddress = "Onake Obavva Statue, Chitradurga Fort, Chitradurga, Karnataka",
        quizQuestions = listOf(
            QuizQuestion(
                question = "What weapon did Onake Obavva use to fight soldiers?",
                questionKn = "ಒನಕೆ ಒಬ್ಬವ್ವ ಸೈನಿಕರ ವಿರುದ್ಧ ಯಾವ ಆಯುಧ ಬಳಸಿದರು?",
                options = listOf("Sword", "Spear", "Pestle (Onake)", "Bow and Arrow"),
                optionsKn = listOf("ಕತ್ತಿ", "ಈಟಿ", "ಒನಕೆ", "ಬಿಲ್ಲು ಬಾಣ"),
                correctIndex = 2
            ),
            QuizQuestion(
                question = "Whose soldiers did Onake Obavva fight against?",
                questionKn = "ಒನಕೆ ಒಬ್ಬವ್ವ ಯಾರ ಸೈನಿಕರ ವಿರುದ್ಧ ಹೋರಾಡಿದರು?",
                options = listOf("Tipu Sultan", "Hyder Ali", "British", "Maratha"),
                optionsKn = listOf("ಟಿಪ್ಪು ಸುಲ್ತಾನ", "ಹೈದರ್ ಅಲಿ", "ಬ್ರಿಟಿಷ್", "ಮರಾಠಾ"),
                correctIndex = 1
            ),
            QuizQuestion(
                question = "At which fort did Onake Obavva's brave fight happen?",
                questionKn = "ಒನಕೆ ಒಬ್ಬವ್ವ ಅವರ ವೀರ ಹೋರಾಟ ಯಾವ ಕೋಟೆಯಲ್ಲಿ ನಡೆಯಿತು?",
                options = listOf("Belagavi Fort", "Mysuru Fort", "Chitradurga Fort", "Bidar Fort"),
                optionsKn = listOf("ಬೆಳಗಾವಿ ಕೋಟೆ", "ಮೈಸೂರು ಕೋಟೆ", "ಚಿತ್ರದುರ್ಗ ಕೋಟೆ", "ಬಿದರ ಕೋಟೆ"),
                correctIndex = 2
            )
        ),
        badge = "🪨 Pestle Hero"
    ),

    Hero(
        id = 7,
        name = "Akkamahadevi",
        nameKn = "ಅಕ್ಕಮಹಾದೇವಿ",
        district = "Shivamogga",
        era = "12th century",
        category = HeroCategory.SAINT,
        shortBio = "12th century mystic poet-saint who renounced worldly life and wrote powerful Vachanas.",
        shortBioKn = "ಲೌಕಿಕ ಜೀವನ ತ್ಯಜಿಸಿ ಶಕ್ತಿಶಾಲಿ ವಚನಗಳನ್ನು ಬರೆದ 12ನೇ ಶತಮಾನದ ರಹಸ್ಯ ಕವಿ-ಸಂತೆ.",
        fullStory = "Akkamahadevi (also called Akka Mahadevi or Mahadevi Akka) was a 12th century mystic poet-saint of the Lingayat tradition from Udutadi village in Shivamogga district. She is one of the earliest and most celebrated women saints of Karnataka. She was a great devotee of Lord Shiva (Chennimallikarjuna) and wrote over 430 Vachanas expressing her deep spiritual longing. She rejected conventional social norms, including a forced marriage to a local king, and chose a life of spiritual freedom. She is depicted in legends as roaming forests wearing only her long hair. She participated in the Anubhava Mantapa and debated with male philosophers as an equal.",
        fullStoryKn = "ಅಕ್ಕಮಹಾದೇವಿ ಶಿವಮೊಗ್ಗ ಜಿಲ್ಲೆಯ ಉಡುತಡಿ ಗ್ರಾಮದ 12ನೇ ಶತಮಾನದ ರಹಸ್ಯ ಕವಿ-ಸಂತೆ. ಚೆನ್ನಮಲ್ಲಿಕಾರ್ಜುನನ ಮಹಾ ಭಕ್ತೆ. 430ಕ್ಕೂ ಹೆಚ್ಚು ವಚನಗಳನ್ನು ಬರೆದಿದ್ದಾರೆ. ಸಾಂಪ್ರದಾಯಿಕ ಸಾಮಾಜಿಕ ನಿಯಮಗಳನ್ನು ತಿರಸ್ಕರಿಸಿ, ಬಲವಂತದ ವಿವಾಹ ನಿರಾಕರಿಸಿ ಆಧ್ಯಾತ್ಮಿಕ ಸ್ವಾತಂತ್ರ್ಯ ಆಯ್ದುಕೊಂಡರು. ಅನುಭವ ಮಂಟಪದಲ್ಲಿ ಪುರುಷ ತತ್ವಜ್ಞಾನಿಗಳ ಜೊತೆ ಸಮಾನ ಮಟ್ಟದಲ್ಲಿ ಚರ್ಚಿಸಿದರು.",
        achievements = listOf(
            "Wrote over 430 Vachanas dedicated to Lord Shiva",
            "One of the earliest woman mystic poets of Karnataka",
            "Challenged gender norms in 12th century society",
            "Participated as an equal in the Anubhava Mantapa"
        ),
        achievementsKn = listOf(
            "ಶಿವನ ಮೇಲೆ 430ಕ್ಕೂ ಹೆಚ್ಚು ವಚನಗಳನ್ನು ಬರೆದರು",
            "ಕರ್ನಾಟಕದ ಮೊದಲ ಮಹಿಳಾ ರಹಸ್ಯ ಕವಿಗಳಲ್ಲಿ ಒಬ್ಬರು",
            "12ನೇ ಶತಮಾನದ ಸಮಾಜದಲ್ಲಿ ಲಿಂಗ ನಿಯಮಗಳನ್ನು ಸವಾಲು ಮಾಡಿದರು",
            "ಅನುಭವ ಮಂಟಪದಲ್ಲಿ ಸಮಾನ ಮಟ್ಟದಲ್ಲಿ ಭಾಗವಹಿಸಿದರು"
        ),
        statueAddress = "Akkamahadevi Temple, Udutadi, Shivamogga, Karnataka",
        quizQuestions = listOf(
            QuizQuestion(
                question = "How many Vachanas did Akkamahadevi write?",
                questionKn = "ಅಕ್ಕಮಹಾದೇವಿ ಎಷ್ಟು ವಚನಗಳನ್ನು ಬರೆದರು?",
                options = listOf("Over 100", "Over 200", "Over 430", "Over 1000"),
                optionsKn = listOf("100ಕ್ಕೂ ಹೆಚ್ಚು", "200ಕ್ಕೂ ಹೆಚ್ಚು", "430ಕ್ಕೂ ಹೆಚ್ಚು", "1000ಕ್ಕೂ ಹೆಚ್ಚು"),
                correctIndex = 2
            ),
            QuizQuestion(
                question = "Which lord is Akkamahadevi devoted to in her Vachanas?",
                questionKn = "ಅಕ್ಕಮಹಾದೇವಿ ತಮ್ಮ ವಚನಗಳಲ್ಲಿ ಯಾವ ದೇವರಿಗೆ ಭಕ್ತಿ ಸಲ್ಲಿಸಿದ್ದಾರೆ?",
                options = listOf("Lord Vishnu", "Lord Rama", "Lord Shiva", "Lord Ganesha"),
                optionsKn = listOf("ಭಗವಾನ್ ವಿಷ್ಣು", "ಭಗವಾನ್ ರಾಮ", "ಭಗವಾನ್ ಶಿವ", "ಭಗವಾನ್ ಗಣೇಶ"),
                correctIndex = 2
            ),
            QuizQuestion(
                question = "What assembly did Akkamahadevi participate in as an equal?",
                questionKn = "ಅಕ್ಕಮಹಾದೇವಿ ಸಮಾನ ಮಟ್ಟದಲ್ಲಿ ಯಾವ ಸಭೆಯಲ್ಲಿ ಭಾಗವಹಿಸಿದರು?",
                options = listOf("Royal Court", "Anubhava Mantapa", "Vachana Sabha", "Village Council"),
                optionsKn = listOf("ರಾಜ ಆಸ್ಥಾನ", "ಅನುಭವ ಮಂಟಪ", "ವಚನ ಸಭೆ", "ಗ್ರಾಮ ಸಭೆ"),
                correctIndex = 1
            )
        ),
        badge = "🌸 Shiva Sharana"
    ),

    Hero(
        id = 8,
        name = "Nalwadi Krishnaraja Wadiyar",
        nameKn = "ನಾಲ್ವಡಿ ಕೃಷ್ಣರಾಜ ವಡಿಯರ್",
        district = "Mysuru",
        era = "1884 – 1940",
        category = HeroCategory.SOCIAL_REFORMER,
        shortBio = "Visionary Maharaja of Mysuru who transformed it into one of India's most progressive states.",
        shortBioKn = "ಮೈಸೂರನ್ನು ಭಾರತದ ಅತ್ಯಂತ ಪ್ರಗತಿಶೀಲ ರಾಜ್ಯಗಳಲ್ಲಿ ಒಂದನ್ನಾಗಿ ಪರಿವರ್ತಿಸಿದ ದ್ರಷ್ಟಾ ಮಹಾರಾಜ.",
        fullStory = "Nalwadi Krishnaraja Wadiyar was the Maharaja of Mysuru from 1902 to 1940. He is known as Rajarshi — the saintly king — for his extraordinary wisdom, compassion, and commitment to the welfare of his people. He transformed Mysuru into one of the most progressive and prosperous princely states in British India. He built the famous Krishnarajasagara (KRS) Dam on the Cauvery River, which irrigated vast farmlands. He established schools, hospitals, and the University of Mysore. Mahatma Gandhi called him one of the greatest kings in the world. His reign is celebrated as the Golden Age of Mysuru. He also promoted the arts, including the world-famous Mysuru Dasara festival.",
        fullStoryKn = "ನಾಲ್ವಡಿ ಕೃಷ್ಣರಾಜ ವಡಿಯರ್ 1902 ರಿಂದ 1940 ರವರೆಗೆ ಮೈಸೂರಿನ ಮಹಾರಾಜರಾಗಿದ್ದರು. ಅವರನ್ನು ರಾಜರ್ಷಿ ಎಂದು ಕರೆಯಲಾಗುತ್ತದೆ. ಕೃಷ್ಣರಾಜಸಾಗರ ಅಣೆಕಟ್ಟು, ಮೈಸೂರು ವಿಶ್ವವಿದ್ಯಾಲಯ, ಶಾಲೆಗಳು ಮತ್ತು ಆಸ್ಪತ್ರೆಗಳನ್ನು ನಿರ್ಮಿಸಿದರು. ಮಹಾತ್ಮ ಗಾಂಧಿ ಅವರನ್ನು ಜಗತ್ತಿನ ಅತ್ಯುತ್ತಮ ರಾಜರಲ್ಲಿ ಒಬ್ಬರೆಂದರು. ಅವರ ಆಳ್ವಿಕೆ ಮೈಸೂರಿನ ಸುವರ್ಣ ಯುಗ ಎಂದು ಗೌರವಿಸಲ್ಪಟ್ಟಿದೆ.",
        achievements = listOf(
            "Built the Krishnarajasagara (KRS) Dam on Cauvery River",
            "Founded the University of Mysore in 1916",
            "Called 'Rajarshi' (saintly king) for his people-centred rule",
            "Mahatma Gandhi praised him as one of the greatest kings in the world"
        ),
        achievementsKn = listOf(
            "ಕಾವೇರಿ ನದಿಯ ಮೇಲೆ ಕೃಷ್ಣರಾಜಸಾಗರ ಅಣೆಕಟ್ಟು ನಿರ್ಮಿಸಿದರು",
            "1916 ರಲ್ಲಿ ಮೈಸೂರು ವಿಶ್ವವಿದ್ಯಾಲಯ ಸ್ಥಾಪಿಸಿದರು",
            "ಜನ ಕೇಂದ್ರಿತ ಆಳ್ವಿಕೆಗಾಗಿ 'ರಾಜರ್ಷಿ' ಎಂದು ಕರೆಯಲ್ಪಟ್ಟರು",
            "ಮಹಾತ್ಮ ಗಾಂಧಿ ಜಗತ್ತಿನ ಅತ್ಯುತ್ತಮ ರಾಜರಲ್ಲಿ ಒಬ್ಬರೆಂದು ಹೊಗಳಿದರು"
        ),
        statueAddress = "Krishnaraja Wadiyar Statue, Mysuru Palace, Mysuru, Karnataka",
        quizQuestions = listOf(
            QuizQuestion(
                question = "What dam did Krishnaraja Wadiyar build on the Cauvery River?",
                questionKn = "ಕೃಷ್ಣರಾಜ ವಡಿಯರ್ ಕಾವೇರಿ ನದಿಯ ಮೇಲೆ ಯಾವ ಅಣೆಕಟ್ಟು ನಿರ್ಮಿಸಿದರು?",
                options = listOf("Tungabhadra Dam", "Almatti Dam", "KRS Dam", "Kabini Dam"),
                optionsKn = listOf("ತುಂಗಭದ್ರಾ ಅಣೆಕಟ್ಟು", "ಆಲಮಟ್ಟಿ ಅಣೆಕಟ್ಟು", "ಕೆಆರ್ಎಸ್ ಅಣೆಕಟ್ಟು", "ಕಬಿನಿ ಅಣೆಕಟ್ಟು"),
                correctIndex = 2
            ),
            QuizQuestion(
                question = "What title was given to Krishnaraja Wadiyar for his wise rule?",
                questionKn = "ಜ್ಞಾನಿ ಆಳ್ವಿಕೆಗಾಗಿ ಕೃಷ್ಣರಾಜ ವಡಿಯರ್‌ಗೆ ಯಾವ ಬಿರುದು ನೀಡಲಾಯಿತು?",
                options = listOf("Chakravarthy", "Rajarshi", "Maharishi", "Loknayak"),
                optionsKn = listOf("ಚಕ್ರವರ್ತಿ", "ರಾಜರ್ಷಿ", "ಮಹರ್ಷಿ", "ಲೋಕನಾಯಕ"),
                correctIndex = 1
            ),
            QuizQuestion(
                question = "Which university did Krishnaraja Wadiyar found?",
                questionKn = "ಕೃಷ್ಣರಾಜ ವಡಿಯರ್ ಯಾವ ವಿಶ್ವವಿದ್ಯಾಲಯ ಸ್ಥಾಪಿಸಿದರು?",
                options = listOf("Bangalore University", "University of Mysore", "Hampi University", "Dharwad University"),
                optionsKn = listOf("ಬೆಂಗಳೂರು ವಿಶ್ವವಿದ್ಯಾಲಯ", "ಮೈಸೂರು ವಿಶ್ವವಿದ್ಯಾಲಯ", "ಹಂಪಿ ವಿಶ್ವವಿದ್ಯಾಲಯ", "ಧಾರವಾಡ ವಿಶ್ವವಿದ್ಯಾಲಯ"),
                correctIndex = 1
            )
        ),
        badge = "👑 Rajarshi of Mysore"
    )
)

// ─────────────────────────────────────────────────────────────────────────────
// MAIN ACTIVITY
// ─────────────────────────────────────────────────────────────────────────────
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NammaKatheyApp() }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// ROOT APP COMPOSABLE — holds global state
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun NammaKatheyApp() {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
    var isKannada by remember { mutableStateOf(false) }
    val earnedBadges = remember { mutableStateListOf<Int>() }

    MaterialTheme {
        Box(modifier = Modifier.fillMaxSize().background(BgPrimary)) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    (slideInHorizontally { it } + fadeIn()) togetherWith
                            (slideOutHorizontally { -it } + fadeOut())
                },
                label = "screen"
            ) { screen ->
                when (screen) {
                    is Screen.Home -> HomeScreen(
                        isKannada = isKannada,
                        earnedBadges = earnedBadges,
                        onToggleLanguage = { isKannada = !isKannada },
                        onHeroClick = { currentScreen = Screen.HeroDetail(it) },
                        onBadgesClick = { currentScreen = Screen.Badges }
                    )
                    is Screen.HeroDetail -> HeroDetailScreen(
                        hero = screen.hero,
                        isKannada = isKannada,
                        onBack = { currentScreen = Screen.Home },
                        onQuizClick = { currentScreen = Screen.HeroQuiz(screen.hero) }
                    )
                    is Screen.HeroQuiz -> QuizScreen(
                        hero = screen.hero,
                        isKannada = isKannada,
                        onBack = { currentScreen = Screen.HeroDetail(screen.hero) },
                        onBadgeEarned = { id -> if (id !in earnedBadges) earnedBadges.add(id) }
                    )
                    is Screen.Badges -> BadgeScreen(
                        isKannada = isKannada,
                        earnedBadges = earnedBadges,
                        onBack = { currentScreen = Screen.Home }
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SCREEN 1 — HOME SCREEN
// ─────────────────────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    isKannada: Boolean,
    earnedBadges: List<Int>,
    onToggleLanguage: () -> Unit,
    onHeroClick: (Hero) -> Unit,
    onBadgesClick: () -> Unit
) {
    var searchText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<HeroCategory?>(null) }

    val filtered = allHeroes.filter { h ->
        (searchText.isEmpty() || h.district.contains(searchText, true) || h.name.contains(searchText, true) || h.nameKn.contains(searchText)) &&
                (selectedCategory == null || h.category == selectedCategory)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Bar
        Box(modifier = Modifier.fillMaxWidth().background(BgSurface).padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("📖 Namma-Kathey", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Gold)
                    Text(if (isKannada) "ನಮ್ಮ ಕಥೆ" else "Karnataka Heroes", fontSize = 13.sp, color = TextSec)
                }
                OutlinedButton(
                    onClick = onToggleLanguage,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Gold),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Gold),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(if (isKannada) "English" else "ಕನ್ನಡ", fontSize = 13.sp, color = Gold)
                }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = onBadgesClick,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SaffronLight),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SaffronLight),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text("🏅 ${earnedBadges.size}", fontSize = 13.sp, color = SaffronLight)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Stat cards
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard(Modifier.weight(1f), "8", if (isKannada) "ವೀರರು" else "Heroes", Gold)
                    StatCard(Modifier.weight(1f), "8", if (isKannada) "ಜಿಲ್ಲೆಗಳು" else "Districts", SaffronLight)
                    StatCard(Modifier.weight(1f), "${earnedBadges.size}/8", if (isKannada) "ಬ್ಯಾಡ್ಜ್" else "Badges", GreenOk)
                }
            }
            // Search
            item {
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(if (isKannada) "ಹೆಸರು ಅಥವಾ ಜಿಲ್ಲೆ ಹುಡುಕಿ..." else "Search hero or district...", color = TextMuted, fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TextMuted) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SaffronLight, unfocusedBorderColor = Divider,
                        focusedTextColor = TextPrim, unfocusedTextColor = TextPrim, cursorColor = SaffronLight
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }
            // Category filter chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text(if (isKannada) "ಎಲ್ಲಾ" else "All", fontSize = 13.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Saffron,
                                selectedLabelColor = GoldLight,
                                containerColor = BgCard,
                                labelColor = TextSec
                            )
                        )
                    }
                    items(HeroCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                            label = { Text("${cat.emoji} ${if (isKannada) cat.labelKn else cat.label}", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Saffron, selectedLabelColor = GoldLight,
                                containerColor = BgCard, labelColor = TextSec
                            )
                        )
                    }
                }
            }
            // Hero list
            items(filtered) { hero ->
                HeroCard(hero = hero, isKannada = isKannada, onClick = { onHeroClick(hero) })
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SCREEN 2 — HERO DETAIL SCREEN
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun HeroDetailScreen(
    hero: Hero,
    isKannada: Boolean,
    onBack: () -> Unit,
    onQuizClick: () -> Unit
) {
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Box(modifier = Modifier.fillMaxWidth().background(BgSurface).padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Gold)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(if (isKannada) hero.nameKn else hero.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Gold)
                    Text(if (isKannada) hero.name else hero.nameKn, fontSize = 13.sp, color = TextMuted)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero banner
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().background(BgCard, RoundedCornerShape(16.dp)).padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(hero.category.emoji, fontSize = 56.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(if (isKannada) hero.nameKn else hero.name, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Gold, textAlign = TextAlign.Center)
                        Text("${hero.district} • ${hero.era}", fontSize = 13.sp, color = TextSec, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            InfoChip("${hero.category.emoji} ${if (isKannada) hero.category.labelKn else hero.category.label}")
                            InfoChip(hero.badge)
                        }
                    }
                }
            }
            // Full Story
            item { SectionTitle(if (isKannada) "📖 ಸಂಪೂರ್ಣ ಕಥೆ" else "📖 Full Story") }
            item {
                Box(modifier = Modifier.fillMaxWidth().background(BgCard, RoundedCornerShape(12.dp)).padding(16.dp)) {
                    Text(if (isKannada) hero.fullStoryKn else hero.fullStory, fontSize = 15.sp, color = TextPrim, lineHeight = 24.sp)
                }
            }
            // Achievements
            item { SectionTitle(if (isKannada) "🏆 ಸಾಧನೆಗಳು" else "🏆 Achievements") }
            items(if (isKannada) hero.achievementsKn else hero.achievements) { ach ->
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    Text("• ", fontSize = 16.sp, color = Gold, fontWeight = FontWeight.Bold)
                    Text(ach, fontSize = 14.sp, color = TextPrim, lineHeight = 22.sp)
                }
            }
            // Statue Finder
            item { SectionTitle(if (isKannada) "🗺️ ಪ್ರತಿಮೆ ಹುಡುಕಿ" else "🗺️ Find the Statue") }
            item {
                Box(modifier = Modifier.fillMaxWidth().background(BgCard, RoundedCornerShape(12.dp)).padding(16.dp)) {
                    Column {
                        Text("📍 ${hero.statueAddress}", fontSize = 14.sp, color = TextSec, lineHeight = 20.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                val uri = Uri.parse("geo:0,0?q=${Uri.encode(hero.statueAddress)}")
                                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Saffron),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(if (isKannada) "📍 ನಕ್ಷೆಯಲ್ಲಿ ತೋರಿಸಿ" else "📍 Open in Maps", color = GoldLight)
                        }
                    }
                }
            }
            // Quiz button
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onQuizClick,
                    colors = ButtonDefaults.buttonColors(containerColor = GreenOk),
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(if (isKannada) "🧠 ರಸಪ್ರಶ್ನೆ ತೆಗೆದುಕೊಳ್ಳಿ" else "🧠 Take Quiz & Earn Badge", fontSize = 16.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SCREEN 3 — QUIZ SCREEN
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun QuizScreen(
    hero: Hero,
    isKannada: Boolean,
    onBack: () -> Unit,
    onBadgeEarned: (Int) -> Unit
) {
    var currentQ by remember { mutableStateOf(0) }
    var score by remember { mutableStateOf(0) }
    var selectedIndex by remember { mutableStateOf(-1) }
    var showResult by remember { mutableStateOf(false) }

    val question = hero.quizQuestions[currentQ]

    LaunchedEffect(selectedIndex) {
        if (selectedIndex >= 0) {
            delay(900L)
            if (currentQ < hero.quizQuestions.size - 1) {
                currentQ++
                selectedIndex = -1
            } else {
                showResult = true
                if (score >= 2) onBadgeEarned(hero.id)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxWidth().background(BgSurface).padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Gold) }
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isKannada) "🧠 ರಸಪ್ರಶ್ನೆ — ${hero.nameKn}" else "🧠 Quiz — ${hero.name}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Gold)
            }
        }

        if (showResult) {
            // Result Screen
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                val (emoji, msg, col) = when {
                    score == 3 -> Triple("🏅", if (isKannada) "ಬ್ಯಾಡ್ಜ್ ಗೆದ್ದಿರಿ!" else "Badge Earned!", GreenOk)
                    score == 2 -> Triple("⭐", if (isKannada) "ಬಹುತೇಕ ಸರಿಯಾಗಿದೆ!" else "Almost There!", Gold)
                    else       -> Triple("📚", if (isKannada) "ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ" else "Try Again!", RedWrong)
                }
                Text(emoji, fontSize = 64.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Text(msg, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = col)
                Text("$score / 3", fontSize = 18.sp, color = TextSec)
                if (score >= 2) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(modifier = Modifier.background(BgCard, RoundedCornerShape(12.dp)).padding(16.dp)) {
                        Text("${hero.badge}", fontSize = 18.sp, color = Gold, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                Button(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = Saffron), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Text(if (isKannada) "ಕಥೆಗೆ ಹಿಂತಿರುಗಿ" else "Back to Story", color = GoldLight)
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                // Progress
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(hero.quizQuestions.size) { i ->
                        Box(modifier = Modifier.weight(1f).height(4.dp).background(
                            if (i <= currentQ) Saffron else Divider, RoundedCornerShape(2.dp)
                        ))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(if (isKannada) "ಪ್ರಶ್ನೆ ${currentQ + 1} / ${hero.quizQuestions.size}" else "Question ${currentQ + 1} of ${hero.quizQuestions.size}", fontSize = 13.sp, color = TextMuted)
                Spacer(modifier = Modifier.height(20.dp))

                // Question
                Box(modifier = Modifier.fillMaxWidth().background(BgCard, RoundedCornerShape(14.dp)).padding(20.dp)) {
                    Text(
                        text = if (isKannada) question.questionKn else question.question,
                        fontSize = 17.sp, color = TextPrim, fontWeight = FontWeight.Medium, lineHeight = 26.sp
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))

                // Options
                val opts = if (isKannada) question.optionsKn else question.options
                opts.forEachIndexed { idx, opt ->
                    val bgColor = when {
                        selectedIndex < 0 -> BgCard
                        idx == question.correctIndex -> GreenOk.copy(alpha = 0.25f)
                        idx == selectedIndex -> RedWrong.copy(alpha = 0.25f)
                        else -> BgCard
                    }
                    val borderColor = when {
                        selectedIndex < 0 -> Divider
                        idx == question.correctIndex -> GreenOk
                        idx == selectedIndex -> RedWrong
                        else -> Divider
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .background(bgColor, RoundedCornerShape(12.dp))
                            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                            .clickable(enabled = selectedIndex < 0) {
                                selectedIndex = idx
                                if (idx == question.correctIndex) score++
                            }
                            .padding(16.dp)
                    ) {
                        Text(opt, fontSize = 15.sp, color = TextPrim)
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SCREEN 4 — BADGE GALLERY
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun BadgeScreen(
    isKannada: Boolean,
    earnedBadges: List<Int>,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxWidth().background(BgSurface).padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Gold) }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(if (isKannada) "🏅 ನನ್ನ ಬ್ಯಾಡ್ಜ್‌ಗಳು" else "🏅 My Heritage Badges", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Gold)
                    Text("${earnedBadges.size} / ${allHeroes.size} ${if (isKannada) "ಗಳಿಸಲಾಗಿದೆ" else "earned"}", fontSize = 13.sp, color = TextSec)
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(allHeroes) { hero ->
                val earned = hero.id in earnedBadges
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BgCard, RoundedCornerShape(14.dp))
                        .border(1.5.dp, if (earned) Gold else Divider, RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(hero.badge.take(2), fontSize = 36.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            hero.badge.drop(3),
                            fontSize = 12.sp, color = if (earned) Gold else TextMuted,
                            fontWeight = if (earned) FontWeight.Bold else FontWeight.Normal,
                            textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            if (isKannada) hero.nameKn else hero.name,
                            fontSize = 11.sp, color = TextMuted, textAlign = TextAlign.Center,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier.background(
                                if (earned) GreenOk.copy(alpha = 0.2f) else Divider,
                                RoundedCornerShape(20.dp)
                            ).padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                if (earned) "✅ ${if (isKannada) "ಗಳಿಸಲಾಗಿದೆ" else "Earned"}"
                                else "🔒 ${if (isKannada) "ಲಾಕ್" else "Locked"}",
                                fontSize = 11.sp,
                                color = if (earned) GreenOk else TextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// REUSABLE COMPOSABLES
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun HeroCard(hero: Hero, isKannada: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgCard, RoundedCornerShape(16.dp))
            .border(1.dp, Divider, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.Top) {
                Text(hero.category.emoji, fontSize = 32.sp, modifier = Modifier.padding(end = 12.dp, top = 2.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(if (isKannada) hero.nameKn else hero.name, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Gold)
                    Text(if (isKannada) hero.name else hero.nameKn, fontSize = 12.sp, color = TextMuted)
                    Text("${hero.district} • ${hero.era}", fontSize = 12.sp, color = TextSec)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(if (isKannada) hero.shortBioKn else hero.shortBio, fontSize = 13.sp, color = TextPrim, lineHeight = 20.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                InfoChip(if (isKannada) hero.category.labelKn else hero.category.label)
                Button(
                    onClick = onClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Saffron),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(if (isKannada) "ಕಥೆ ಓದಿ →" else "Read Story →", fontSize = 13.sp, color = GoldLight)
                }
            }
        }
    }
}

@Composable
fun StatCard(modifier: Modifier, value: String, label: String, color: Color) {
    Box(modifier = modifier.background(BgCard, RoundedCornerShape(12.dp)).border(1.dp, Divider, RoundedCornerShape(12.dp)).padding(12.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = color)
            Text(label, fontSize = 11.sp, color = TextMuted, textAlign = TextAlign.Center)
        }
    }
}
@Composable
fun SectionTitle(text: String) {
    Text(text, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SaffronLight, modifier = Modifier.padding(vertical = 4.dp))
}

@Composable
fun InfoChip(text: String) {
    Box(modifier = Modifier.background(BgSurface, RoundedCornerShape(20.dp)).border(1.dp, Divider, RoundedCornerShape(20.dp)).padding(horizontal = 10.dp, vertical = 4.dp)) {
        Text(text, fontSize = 12.sp, color = TextSec)
    }
}