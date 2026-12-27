package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.KaosElectricCyan
import com.example.ui.theme.KaosEmerald
import com.example.ui.theme.KaosGold
import com.example.ui.theme.KaosGoldBright
import com.example.ui.theme.KaosRoyalBlue
import com.example.ui.theme.KaosTigerYellow
import com.example.ui.theme.RarityCommon
import com.example.ui.theme.RarityEpic
import com.example.ui.theme.RarityLegendary
import com.example.ui.theme.RarityRare
import com.example.ui.theme.RarityUncommon

enum class AppScreen {
    LOGIN,
    LOBBY,
    PLAYING,
    GAME_OVER
}

enum class CameraMode(val labelAr: String) {
    FIRST_PERSON("منظور أول"),
    THIRD_PERSON("منظور ثالث"),
    TOP_DOWN("منظور علوي"),
}

enum class MatchPhase(val labelAr: String) {
    PRE_MATCH_LOBBY("ساحة الإحماء"),
    AIRCRAFT_DROP("طائرة Sibertron"),
    SKYDIVING("هبوط بالمظلة"),
    PLAYING("المعركة"),
}

enum class GameMode(val labelAr: String, val descAr: String) {
    BATTLE_ROYALE("باتل رويال", "طائرة Sibertron، مظلة، عاصفة وبقاء الأخير"),
    TEAM_ARENA("فريق ضد فريق", "حلبة مقفلة 5 ضد 5 — الأزرق ضد الأحمر"),
}

enum class TeamId(val labelAr: String, val color: Color) {
    NONE("منفرد", Color(0xFFFFFFFF)),
    BLUE("الأزرق", Color(0xFF38BDF8)),
    RED("الأحمر", Color(0xFFEF4444)),
}

enum class KaosSkin(
    val id: String,
    val labelAr: String,
    val descAr: String,
    val costOrbx: Int,
    val accentColor: Color,
    val bodyTint: Color,
) {
    DEFAULT("default", "الأساسي", "المظهر الرسمي للبطل", 0, Color(0xFF38BDF8), Color(0xFF1D4ED8)),
    BLACK_TIGER("black_tiger", "النمر الأسود", "هيبة سوداء مع توهج ذهبي نادر", 15, Color(0xFFFBBF24), Color(0xFF111827)),
    BLUE_CYBER("blue_cyber", "الأزرق المعدّل", "دروع سيبرانية زرقاء فائقة", 10, Color(0xFF22D3EE), Color(0xFF0284C7)),
    CRIMSON_BOT("crimson_bot", "البوت القرمزي", "نسخة بوت أحمر معدّل نادرة", 12, Color(0xFFEF4444), Color(0xFF991B1B)),
}

data class PlayerSettings(
    val lookSensitivity: Float = 1.0f,
    val invertLookX: Boolean = false,
    val invertLookY: Boolean = false,
    val smoothLook: Boolean = true,
)

data class OrbxEconomyState(
    val balance: Int = 3,
    val luckBoostCharges: Int = 0,
    val xrayBonusSeconds: Float = 0f,
    val doubleFireBonusSeconds: Float = 0f,
    val ownedSkinIds: Set<String> = setOf(KaosSkin.DEFAULT.id),
    val equippedSkin: KaosSkin = KaosSkin.DEFAULT,
)

enum class BackAccessory(
    val id: String,
    val labelAr: String,
    val descAr: String,
    val accentColor: Color,
) {
    ROYAL_CAPE("cape", "وشاح ملكي", "يتدفق مع الرياح خلفك", KaosElectricCyan),
    ENERGY_WINGS("wings", "أجنحة طاقة", "تخفق وتضيء مع الحركة", KaosGoldBright),
    WAR_BANNER("banner", "راية الأبطال", "علم مرفرف خلف البطل", Color(0xFFF97316)),
    JET_THRUSTERS("jetpack", "حقيبة نفاثة", "دفع لهب وشرارات أثناء الجري", Color(0xFF38BDF8)),
}

enum class PickaxeStyle(
    val id: String,
    val labelAr: String,
    val descAr: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color,
) {
    DEFAULT_STEEL(
        id = "default_steel",
        labelAr = "الفأس الفولاذي",
        descAr = "مكسر أحجار كلاسيكي متين وسريع",
        primaryColor = Color(0xFF94A3B8),
        secondaryColor = Color(0xFF334155),
        accentColor = Color(0xFFE2E8F0),
    ),
    CANDY_STAR(
        id = "candy_star",
        labelAr = "فأس النجوم الحلوى",
        descAr = "مطرقة حلوى مبهجة مع شرارات نجوم وردية",
        primaryColor = Color(0xFFF472B6),
        secondaryColor = Color(0xFF38BDF8),
        accentColor = Color(0xFFFDE047),
    ),
    GALAXY_SCYTHE(
        id = "galaxy_scythe",
        labelAr = "فأس المجرة البنفسجي",
        descAr = "شفرة كونية متوهجة بطاقة السديم",
        primaryColor = Color(0xFFA855F7),
        secondaryColor = Color(0xFF1E1B4B),
        accentColor = Color(0xFF22D3EE),
    ),
    GOLDEN_BLADE(
        id = "golden_blade",
        labelAr = "الفأس الذهبي الأسطوري",
        descAr = "نصل ملكي مطلي بالذهب الخالص",
        primaryColor = Color(0xFFFACC15),
        secondaryColor = Color(0xFFB45309),
        accentColor = Color(0xFFFFFFFF),
    ),
}

enum class GliderStyle(
    val id: String,
    val labelAr: String,
    val descAr: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color,
) {
    CLASSIC_BLUE(
        id = "classic_blue",
        labelAr = "مظلة الموج الأزرق",
        descAr = "مظلة شراعية خفيفة بانسياب هوائي عالٍ",
        primaryColor = Color(0xFF0EA5E9),
        secondaryColor = Color(0xFF0369A1),
        accentColor = Color(0xFFE0F2FE),
    ),
    DRAGON_FIRE(
        id = "dragon_fire",
        labelAr = "مظلة جناح اللهب",
        descAr = "أجنحة نارية مهيبة تخترق السحب",
        primaryColor = Color(0xFFEF4444),
        secondaryColor = Color(0xFF991B1B),
        accentColor = Color(0xFFFACC15),
    ),
    RAINBOW_CLOUD(
        id = "rainbow_cloud",
        labelAr = "مظلة قوس الألوان",
        descAr = "سحابة مبهجة بألوان قوس قزح المشرقة",
        primaryColor = Color(0xFFEC4899),
        secondaryColor = Color(0xFF38BDF8),
        accentColor = Color(0xFFFDE047),
    ),
    CYBER_JET(
        id = "cyber_jet",
        labelAr = "مظلة الطيف السيبراني",
        descAr = "أجنحة تقنية مضيئة بخطوط النيون",
        primaryColor = Color(0xFF22D3EE),
        secondaryColor = Color(0xFF0F172A),
        accentColor = Color(0xFFA855F7),
    ),
}

enum class ContrailStyle(
    val id: String,
    val labelAr: String,
    val descAr: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color,
) {
    LIGHTNING_TRAIL(
        id = "lightning_trail",
        labelAr = "شرارات البرق",
        descAr = "صواعق كهربائية تشتعل من اليدين أثناء الهبوط",
        primaryColor = Color(0xFF22D3EE),
        secondaryColor = Color(0xFF3B82F6),
        accentColor = Color(0xFFFFFFFF),
    ),
    FIRE_COMET(
        id = "fire_comet",
        labelAr = "لهب النيزك",
        descAr = "ذيل لهب متوهج وجمر يندفع من الكفين",
        primaryColor = Color(0xFFF97316),
        secondaryColor = Color(0xFFEF4444),
        accentColor = Color(0xFFFDE047),
    ),
    GALAXY_STARS(
        id = "galaxy_stars",
        labelAr = "نجوم المجرة",
        descAr = "بريق سديمي ونجوم كونية متلألئة خلف يديك",
        primaryColor = Color(0xFFA855F7),
        secondaryColor = Color(0xFF6366F1),
        accentColor = Color(0xFFE0F2FE),
    ),
    RAINBOW_RIBBONS(
        id = "rainbow_ribbons",
        labelAr = "شرائط القوس قزح",
        descAr = "أشرطة لونية متموجة تملأ السماء خلفك",
        primaryColor = Color(0xFFEC4899),
        secondaryColor = Color(0xFF22C55E),
        accentColor = Color(0xFFFACC15),
    ),
}

enum class Subject(val labelAr: String, val accentColor: Color) {
    ARABIC("لغتي", Color(0xFF0EA5E9)),
    MATH("رياضيات", Color(0xFFA855F7)),
    SCIENCE("علوم", Color(0xFF14B8A6)),
    CRITICAL_THINKING("تفكير ناقد", Color(0xFFF97316)),
    LIFE_SKILLS("حياتية", Color(0xFF22C55E)),
    ISLAMIC_EDU("تربية إسلامية", Color(0xFFF59E0B)),
    SOCIAL_STUDIES("اجتماعية", Color(0xFFEAB308)),
    ENGLISH("إنجليزي", Color(0xFFEC4899));

    companion object {
        fun fromStorage(raw: String?): Subject = when (raw) {
            "TAWHEED", "TAFSEER", "HADITH" -> ISLAMIC_EDU
            else -> entries.firstOrNull { it.name == raw } ?: SCIENCE
        }
    }
}

enum class Semester(val labelAr: String) {
    FIRST("الترم الأول"),
    SECOND("الترم الثاني");

    companion object {
        fun fromStorage(raw: String?): Semester =
            entries.firstOrNull { it.name == raw } ?: FIRST
    }
}

enum class Difficulty(
    val labelAr: String,
    val descAr: String,
    val botSpeedMult: Float,
    val botDamageMult: Float,
    val quizBonusSeconds: Float,
    val accentColor: Color,
) {
    EASY(
        labelAr = "سهل",
        descAr = "أعداء أبطأ وأسئلة علوم مبسطة وممتعة",
        botSpeedMult = 0.72f,
        botDamageMult = 0.65f,
        quizBonusSeconds = 6f,
        accentColor = Color(0xFF22C55E),
    ),
    MEDIUM(
        labelAr = "متوسط",
        descAr = "توازن ممتع وأسئلة نافس قياسية",
        botSpeedMult = 1.0f,
        botDamageMult = 1.0f,
        quizBonusSeconds = 0f,
        accentColor = Color(0xFFF59E0B),
    ),
    HARD(
        labelAr = "صعب",
        descAr = "أعداء أسرع وتحدي نافس متقدم",
        botSpeedMult = 1.28f,
        botDamageMult = 1.25f,
        quizBonusSeconds = -2f,
        accentColor = Color(0xFFEF4444),
    ),
}

enum class HeroClass(
    val id: String,
    val titleAr: String,
    val abilityAr: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val bonusQuizSeconds: Float = 0f,
    val chestRadar: Boolean = false,
    val speedMultiplier: Float = 1f,
    val healOnAnswer: Float = 0f,
    val bonusShield: Float = 0f,
    val stealthSecondsOnAnswer: Float = 0f,
    val teamShieldBoost: Float = 0f,
) {
    SCIENTIST(
        id = "scientist",
        titleAr = "العالِم الميداني",
        abilityAr = "+3 ثوانٍ للأسئلة وكشف الصناديق",
        primaryColor = KaosElectricCyan,
        secondaryColor = Color(0xFF0E7490),
        bonusQuizSeconds = 3f,
        chestRadar = true,
    ),
    DESERT_KNIGHT(
        id = "desert_knight",
        titleAr = "فارس الصحراء",
        abilityAr = "سرعة فائقة وتعبئة دم عند الإجابة",
        primaryColor = KaosGold,
        secondaryColor = Color(0xFFB45309),
        speedMultiplier = 1.16f,
        healOnAnswer = 25f,
    ),
    FORTRESS_GUARD(
        id = "fortress_guard",
        titleAr = "حارس الحصن",
        abilityAr = "درع إضافي +45 ومقاومة عالية",
        primaryColor = KaosRoyalBlue,
        secondaryColor = Color(0xFF1E3A8A),
        bonusShield = 45f,
    ),
    SHADOW_NINJA(
        id = "shadow_ninja",
        titleAr = "النينجا الخفي",
        abilityAr = "اختفاء 4 ثوانٍ بعد الإجابة الصحيحة",
        primaryColor = Color(0xFF6366F1),
        secondaryColor = Color(0xFF1E1B4B),
        speedMultiplier = 1.10f,
        stealthSecondsOnAnswer = 4f,
    ),
    LEGEND_TEACHER(
        id = "legend_teacher",
        titleAr = "المُعلّم الأسطوري",
        abilityAr = "دعم دائم بالدرع وبطاقة فزعة إضافية",
        primaryColor = KaosEmerald,
        secondaryColor = Color(0xFF065F46),
        bonusShield = 25f,
        teamShieldBoost = 25f,
    ),
    PHANTOM_GHOST(
        id = "phantom_ghost",
        titleAr = "شبح الظلام",
        abilityAr = "سرعة +12% واختفاء 3ث عند الإجابة",
        primaryColor = Color(0xFF38BDF8),
        secondaryColor = Color(0xFF0F172A),
        speedMultiplier = 1.12f,
        stealthSecondsOnAnswer = 3f,
    ),
    CAPTAIN_FALCON(
        id = "captain_falcon",
        titleAr = "القائد صقر",
        abilityAr = "درع قيادي +35 ودعم الفريق",
        primaryColor = Color(0xFF65A30D),
        secondaryColor = Color(0xFF1A2E05),
        bonusShield = 35f,
        teamShieldBoost = 20f,
    ),
    BANANA_HERO(
        id = "banana_hero",
        titleAr = "الموزة المرحة",
        abilityAr = "خفة حركة +18% وشفاء سريع",
        primaryColor = Color(0xFFFACC15),
        secondaryColor = Color(0xFF0284C7),
        speedMultiplier = 1.18f,
        healOnAnswer = 20f,
    ),
    AGENT_RAMI(
        id = "agent_rami",
        titleAr = "العميل رامي",
        abilityAr = "+25 درع و+2 ثوانٍ للأسئلة",
        primaryColor = Color(0xFF3B82F6),
        secondaryColor = Color(0xFFF59E0B),
        bonusShield = 25f,
        bonusQuizSeconds = 2f,
    ),
}

enum class ArenaMap(
    val id: String,
    val labelAr: String,
    val descAr: String,
    val accentColor: Color,
    val floorWestColor: Color,
    val floorMidColor: Color,
    val floorEastColor: Color,
    val ceilingGlowA: Color,
    val ceilingGlowB: Color,
) {
    SYMMETRIC_TOWN(
        id = "symmetric_town",
        labelAr = "الساحة المتماثلة",
        descAr = "بيتان متقابلان وحافلات في الوسط",
        accentColor = Color(0xFF38BDF8),
        floorWestColor = Color(0xFF14532D),
        floorMidColor = Color(0xFF334155),
        floorEastColor = Color(0xFF7C2D12),
        ceilingGlowA = Color(0xFF38BDF8),
        ceilingGlowB = Color(0xFFF59E0B),
    ),
    CARGO_YARD(
        id = "cargo_yard",
        labelAr = "ساحة الحاويات",
        descAr = "حاويات شحن متقاربة وقتال سريع جداً",
        accentColor = Color(0xFFEF4444),
        floorWestColor = Color(0xFF1E293B),
        floorMidColor = Color(0xFF0F172A),
        floorEastColor = Color(0xFF334155),
        ceilingGlowA = Color(0xFF0EA5E9),
        ceilingGlowB = Color(0xFFEF4444),
    ),
    DESERT_TOWER(
        id = "desert_tower",
        labelAr = "برج الصحراء",
        descAr = "مصفاة صحراوية وبرج مراقبة في الوسط",
        accentColor = Color(0xFFF59E0B),
        floorWestColor = Color(0xFF78350F),
        floorMidColor = Color(0xFFB45309),
        floorEastColor = Color(0xFF7C2D12),
        ceilingGlowA = Color(0xFFF59E0B),
        ceilingGlowB = Color(0xFF38BDF8),
    ),
    TRAINING_HOUSE(
        id = "training_house",
        labelAr = "ميدان التدريب",
        descAr = "ثلاثة ممرات عسكرية سريعة ومنظمة",
        accentColor = Color(0xFF22C55E),
        floorWestColor = Color(0xFF3F3A2F),
        floorMidColor = Color(0xFF57534E),
        floorEastColor = Color(0xFF44403C),
        ceilingGlowA = Color(0xFF22C55E),
        ceilingGlowB = Color(0xFFFACC15),
    ),
}

enum class WeaponRarity(
    val level: Int,
    val labelAr: String,
    val color: Color,
    val damageMultiplier: Float,
) {
    COMMON(0, "رمادي", RarityCommon, 1.0f),
    UNCOMMON(1, "أخضر", RarityUncommon, 1.22f),
    RARE(2, "أزرق", RarityRare, 1.48f),
    EPIC(3, "بنفسجي", RarityEpic, 1.78f),
    LEGENDARY(4, "ذهبي", RarityLegendary, 2.2f);

    fun next(): WeaponRarity = entries.getOrElse(ordinal + 1) { this }
}

enum class WeaponType(
    val labelAr: String,
    val baseDamage: Float,
    val fireRate: Float, // shots per second
    val range: Float,
    val projectileSpeed: Float,
    val spreadDeg: Float,
    val pellets: Int,
    val maxAmmo: Int, // -1 = infinite; for consumables = charges
    val isExplosive: Boolean = false,
    val isMine: Boolean = false,
    val isConsumable: Boolean = false,
    val burstCount: Int = 1,
    val shieldRestore: Float = 0f,
    val hpRestore: Float = 0f,
    val grantsEnergyShieldSec: Float = 0f,
    val shortLabelAr: String = labelAr.split(" ").first(),
) {
    FAST_SMG("رشاش سريع (SMG)", 13f, 13.5f, 560f, 1180f, 6.2f, 1, 42, shortLabelAr = "رشاش"),
    ELECTRIC_AR("بندقية هجومية كهربائية", 21f, 7.6f, 820f, 1380f, 2.4f, 1, 32, shortLabelAr = "كهربائية"),
    CLOSE_SHOTGUN("شوتقن للمسافات القريبة", 14f, 1.65f, 360f, 940f, 26f, 8, 8, shortLabelAr = "شوتقن"),
    LEGENDARY_MINIGUN("رشاش ثقيل أسطوري (Minigun)", 17f, 18.0f, 760f, 1340f, 5.2f, 1, 120, shortLabelAr = "ميني جن"),
    LAST_BREATH_PISTOL("مسدس اللحظات الأخيرة", 34f, 3.2f, 760f, 1480f, 0.25f, 1, -1, shortLabelAr = "لحظات"),
    TACTICAL_SMG("رشاش تكتيكي", 14f, 9.2f, 510f, 980f, 5.5f, 1, 32, shortLabelAr = "تكتيكي"),
    DRUM_GUN("الرشاش الأسطواني", 17f, 8.8f, 560f, 990f, 6.5f, 1, 40, shortLabelAr = "أسطواني"),
    MYTHIC_SMG("الرشاش الأسطوري السريع", 22f, 11.2f, 620f, 1120f, 3.5f, 1, 45, shortLabelAr = "أسطوري"),
    PUMP_SHOTGUN("شوزن السحب الثقيل", 13f, 1.3f, 320f, 860f, 22f, 6, 8, shortLabelAr = "بامب"),
    TACTICAL_SHOTGUN("شوزن تكتيكي", 11f, 2.3f, 300f, 850f, 24f, 5, 10, shortLabelAr = "شوزن"),
    BURST_AR("سلاح الـ 3-4 طلقات", 21f, 2.2f, 700f, 1120f, 2.8f, 1, 24, burstCount = 3, shortLabelAr = "بيرست"),
    STRIKER_AR("رشاش سريع ثقيل", 22f, 5.8f, 690f, 1100f, 3.8f, 1, 30, shortLabelAr = "هيفى"),
    GRENADE_LAUNCHER("قاذف القنابل", 56f, 1.1f, 520f, 520f, 4f, 1, 6, isExplosive = true, shortLabelAr = "قنابل"),
    SILENT_SNIPER("قناصة الموت الصامت", 68f, 0.85f, 950f, 1650f, 0.5f, 1, 5, shortLabelAr = "قناصة"),
    MINES("الألغام", 75f, 1.2f, 40f, 0f, 0f, 1, 4, isMine = true, shortLabelAr = "ألغام"),
    MINI_SHIELD("درع صغير", 0f, 1f, 0f, 0f, 0f, 0, 3, isConsumable = true, shieldRestore = 30f, shortLabelAr = "درع ص"),
    BIG_SHIELD("درع كبير", 0f, 1f, 0f, 0f, 0f, 0, 2, isConsumable = true, shieldRestore = 60f, shortLabelAr = "درع ك"),
    INFINITY_SHIELD("درع إنفينيتي", 0f, 1f, 0f, 0f, 0f, 0, 1, isConsumable = true, shieldRestore = 120f, grantsEnergyShieldSec = 6f, shortLabelAr = "إنفينيتي"),
    MEDKIT("حقيبة إسعاف", 0f, 1f, 0f, 0f, 0f, 0, 2, isConsumable = true, hpRestore = 100f, shortLabelAr = "إسعاف"),
    UNARMED("بلا سلاح", 0f, 1.0f, 0f, 0f, 0f, 0, -1, shortLabelAr = "فارغ"),
    LASER_BOW("قوس الليزر", 64f, 1.9f, 1250f, 1950f, 0.15f, 1, 14, shortLabelAr = "قوس ليزر"),
    PLASMA_CANNON("مدفع البلازما", 88f, 0.95f, 960f, 780f, 1.0f, 1, 8, isExplosive = true, shortLabelAr = "بلازما"),
}

data class WeaponInstance(
    val type: WeaponType,
    val rarity: WeaponRarity,
    var ammo: Int = type.maxAmmo,
) {
    val effectiveDamage: Float get() = type.baseDamage * rarity.damageMultiplier
}

enum class SupportCardType(
    val labelAr: String,
    val shortAr: String,
    val color: Color,
) {
    ELIMINATE_TWO("حذف إجابتين", "حذف ٢", Color(0xFF38BDF8)),
    FREEZE_ENEMY("تجميد الخصم بسؤال", "تجميد", Color(0xFF60A5FA)),
    DOUBLE_REWARD("مضاعفة المكافأة", "×2", KaosGold),
}

enum class MapZone(
    val labelAr: String,
    val color: Color,
) {
    BLUE_WAVE_CASTLE("قلعة الموج الأزرق", KaosRoyalBlue),
    WAVE_STADIUM("استاد الموج", Color(0xFF16A34A)),
    BLUE_ENERGY_STATIONS("محطات الطاقة الزرقاء", KaosElectricCyan),
    TIGER_STRONGHOLD("معقل النمور", KaosTigerYellow),
    GREEN_FOREST("الغابة الخضراء", Color(0xFF10B981)),
    DESERT_DUNES("المنطقة الصحراوية", Color(0xFFF59E0B)),
    ANCIENT_RUINS("الأطلال الأثرية", Color(0xFF38BDF8)),
}

data class Question(
    val id: String,
    val subject: Subject,
    val semester: Semester,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val closeIndex: Int = (correctIndex + 1) % 4,
)

enum class QuizPurpose {
    UPGRADE_BENCH,
    FREEZE_ENEMY,
    MYTHIC_FUSION,
    CHEST_SCIENCE,
    LOBBY_WARMUP,
    TEAM_ARENA_WEAPON,
}

data class ActiveQuiz(
    val purpose: QuizPurpose,
    val question: Question,
    val timeTotal: Float,
    val timeRemaining: Float,
    val correctCount: Int = 0,
    val requiredCount: Int = 1,
    val eliminatedIndices: Set<Int> = emptySet(),
    val targetEnemyId: String? = null,
    val activeChestId: String? = null,
    val doubleRewardActive: Boolean = false,
)

enum class EntityKind {
    PLAYER,
    BOT,
    TIGER_BOSS,
}

data class Combatant(
    val id: String,
    val name: String,
    val kind: EntityKind,
    val heroClass: HeroClass,
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var angle: Float = 0f,
    var radius: Float = 24f,
    var hp: Float = 100f,
    var maxHp: Float = 100f,
    var shield: Float = 0f,
    var maxShield: Float = 100f,
    var alive: Boolean = true,
    var kills: Int = 0,
    var weapons: MutableList<WeaponInstance> = mutableListOf(),
    var activeWeaponIndex: Int = 0,
    var fireCooldown: Float = 0f,
    var stealthTimer: Float = 0f,
    var freezeTimer: Float = 0f,
    var speedBoostTimer: Float = 0f,
    var energyShieldTimer: Float = 0f,      // 100% block
    var reductionShieldTimer: Float = 0f,   // 75% block
    var hasBlueHammer: Boolean = false,
    var hasBlackHammer: Boolean = false,
    var hasMythicHammer: Boolean = false,
    var mythicPowerTimer: Float = 0f,
    var hasGoldenSkin: Boolean = false,
    var doubleRewardCharges: Int = 0,
    var hitFlashTimer: Float = 0f,
    var swingAnimTimer: Float = 0f,
    var jumpTimer: Float = 0f,
    var jumpDuration: Float = 0.55f,
    var jumpHeight: Float = 0f,
    var jumpCooldown: Float = 0f,
    var isCrouching: Boolean = false,
    var dashTimer: Float = 0f,
    var dashCooldown: Float = 0f,
    var dashDirX: Float = 1f,
    var dashDirY: Float = 0f,
    var reloadTimer: Float = 0f,
    var reloadDuration: Float = 1.2f,
    var equippedSkin: KaosSkin = KaosSkin.DEFAULT,
    var focusEnergy: Float = 40f,
    var isChargingFocus: Boolean = false,
    var xrayTimer: Float = 0f,
    var doubleFireTimer: Float = 0f,
    var burstRemaining: Int = 0,
    var burstTimer: Float = 0f,
    var aiTargetX: Float = x,
    var aiTargetY: Float = y,
    var aiThinkTimer: Float = 0f,
    var aiStrafeDir: Float = 1f,
    var backAccessory: BackAccessory = BackAccessory.ROYAL_CAPE,
    var teamId: TeamId = TeamId.NONE,
    var respawnTimer: Float = 0f,
    var dropAltitude: Float = 0f,
    var dropParachuteOpen: Boolean = false,
) {
    val activeWeapon: WeaponInstance
        get() = weapons.getOrElse(activeWeaponIndex) {
            WeaponInstance(WeaponType.UNARMED, WeaponRarity.COMMON)
        }
}

data class LootChest(
    val id: String,
    val x: Float,
    val y: Float,
    val zone: MapZone,
    var opened: Boolean = false,
    var glowPhase: Float = 0f,
    val isSupplyDrop: Boolean = false,
)

enum class MapPropKind {
    FOREST_TREE,
    PINE_TREE,
    BOULDER_ROCK,
    WATER_LAKE,
    WOOD_BRIDGE_H,
    WOOD_BRIDGE_V,
    DESERT_DUNE,
    OASIS_POOL,
    RUIN_PILLAR,
}

data class MapProp(
    val x: Float,
    val y: Float,
    val radius: Float,
    val kind: MapPropKind,
    val variant: Int = 0,
)

data class UpgradeBench(
    val id: String,
    val x: Float,
    val y: Float,
    val zone: MapZone,
    var cooldownTimer: Float = 0f,
)

data class DroppedHammer(
    val isBlue: Boolean,
    val x: Float,
    val y: Float,
    var available: Boolean = false,
)

data class MinigunPickup(
    val x: Float,
    val y: Float,
    var available: Boolean = true,
)

data class Projectile(
    val id: Long,
    val ownerId: String,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val damage: Float,
    var life: Float,
    val color: Color,
    val radius: Float = 5f,
    val isExplosive: Boolean = false,
    val isGolden: Boolean = false,
    val isMythicLightning: Boolean = false,
    val isPlasma: Boolean = false,
    val isLaserArrow: Boolean = false,
    val isElectricBullet: Boolean = false,
    val isMinigunBullet: Boolean = false,
    val isShotgunPellet: Boolean = false,
    val isSmgBullet: Boolean = false,
)

data class PlacedMine(
    val id: Long,
    val ownerId: String,
    val x: Float,
    val y: Float,
    val damage: Float,
    var armedTimer: Float = 0.6f,
    var life: Float = 28f,
)

data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    val maxLife: Float,
    val size: Float,
    val color: Color,
    val glow: Boolean = true,
)

data class LightningBolt(
    val points: List<Pair<Float, Float>>,
    var life: Float,
    val maxLife: Float,
    val color: Color,
    val width: Float = 4f,
)

data class FireworkBurst(
    val x: Float,
    val y: Float,
    var life: Float,
    val maxLife: Float,
    val color: Color,
    val radius: Float,
)

data class ShockwaveRing(
    val x: Float,
    val y: Float,
    var radius: Float,
    val maxRadius: Float,
    var life: Float,
    val maxLife: Float,
    val color: Color,
)

enum class ReticleMode {
    SCOPE,
    SHOTGUN,
    SMG,
    CLUTCH_PISTOL,
    MINIGUN,
    ELECTRIC_AR,
}

data class FloatingText(
    var x: Float,
    var y: Float,
    val text: String,
    val color: Color,
    var life: Float,
    val maxLife: Float = 1.0f,
    val scale: Float = 1f,
)

data class WallRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val color: Color,
    val borderColor: Color,
    val isCastle: Boolean = false,
    val isTiger: Boolean = false,
)

data class EnergyTower(
    val x: Float,
    val y: Float,
    val radius: Float,
)

data class PlayerProfile(
    val identifier: String = "",
    val name: String = "",
    val wins: Int = 0,
    val matchesPlayed: Int = 0,
    val unlockedGoldenSkin: Boolean = false,
    val equipGoldenSkin: Boolean = false,
    val selectedHero: HeroClass = HeroClass.SCIENTIST,
    val selectedSubject: Subject = Subject.SCIENCE,
    val selectedSubjects: Set<Subject> = setOf(Subject.SCIENCE),
    val selectedSemester: Semester = Semester.FIRST,
)

sealed interface AuthResult {
    data class Success(val profile: PlayerProfile) : AuthResult
    data class Error(val messageAr: String) : AuthResult
}

data class BannerMessage(
    val text: String,
    val accentColor: Color,
    val id: Long,
)

data class MatchResult(
    val isVictory: Boolean,
    val rank: Int,
    val totalPlayers: Int,
    val kills: Int,
    val correctAnswers: Int,
    val mythicFused: Boolean,
    val goldenSkinWonThisMatch: Boolean,
    val orbxEarned: Int = 0,
    val gameMode: GameMode = GameMode.BATTLE_ROYALE,
    val blueScore: Int = 0,
    val redScore: Int = 0,
    val arenaMap: ArenaMap = ArenaMap.SYMMETRIC_TOWN,
)

data class GameHudState(
    val aliveCount: Int = 10,
    val kills: Int = 0,
    val hp: Float = 100f,
    val maxHp: Float = 100f,
    val shield: Float = 0f,
    val maxShield: Float = 100f,
    val currentZone: MapZone = MapZone.BLUE_WAVE_CASTLE,
    val activeWeaponName: String = "",
    val activeWeaponRarity: WeaponRarity = WeaponRarity.COMMON,
    val activeWeaponAmmo: Int = -1,
    val weaponSlots: List<WeaponInstance> = emptyList(),
    val activeWeaponIndex: Int = 0,
    val cards: Map<SupportCardType, Int> = emptyMap(),
    val hasBlueHammer: Boolean = false,
    val hasBlackHammer: Boolean = false,
    val hasMythicHammer: Boolean = false,
    val pitBarrierOpen: Boolean = false,
    val bossAlive: Boolean = true,
    val bossHpFraction: Float = 1f,
    val isFusing: Boolean = false,
    val fusionTimeRemaining: Float = 0f,
    val mythicPowerRemaining: Float = 0f,
    val energyShieldActive: Boolean = false,
    val reductionShieldActive: Boolean = false,
    val stealthRemaining: Float = 0f,
    val speedBoostRemaining: Float = 0f,
    val isJumping: Boolean = false,
    val jumpCooldownFraction: Float = 0f,
    val isCrouching: Boolean = false,
    val isDashing: Boolean = false,
    val dashCooldownFraction: Float = 0f,
    val canPickupMinigun: Boolean = false,
    val focusEnergy: Float = 0f,
    val isChargingFocus: Boolean = false,
    val xrayActive: Boolean = false,
    val xrayRemaining: Float = 0f,
    val doubleFireActive: Boolean = false,
    val doubleFireRemaining: Float = 0f,
    val clutchModeActive: Boolean = false,
    val activeReticleMode: ReticleMode = ReticleMode.SMG,
    val hasGoldenSkinActive: Boolean = false,
    val canOpenChest: Boolean = false,
    val canUseUpgradeBench: Boolean = false,
    val canPickupHammer: Boolean = false,
    val canStartFusion: Boolean = false,
    val hasNearbyEnemyForFreeze: Boolean = false,
    val activeQuiz: ActiveQuiz? = null,
    val pendingLootOffer: WeaponInstance? = null,
    val pendingWeaponSwap: WeaponInstance? = null,
    val banner: BannerMessage? = null,
    val stormRadius: Float = 1500f,
    val stormCenterX: Float = 1400f,
    val stormCenterY: Float = 1400f,
    val inStorm: Boolean = false,
    val doubleRewardActive: Boolean = false,
    val feedbackFlashText: String? = null,
    val cameraMode: CameraMode = CameraMode.FIRST_PERSON,
    val backAccessory: BackAccessory = BackAccessory.ROYAL_CAPE,
    val difficulty: Difficulty = Difficulty.EASY,
    val matchPhase: MatchPhase = MatchPhase.PLAYING,
    val lobbyCountdown: Float = 0f,
    val lobbyWarmupBonusShield: Int = 0,
    val aircraftTimeRemaining: Float = 20f,
    val altitudeMeters: Float = 0f,
    val parachuteDeployed: Boolean = false,
    val parachuteHeld: Boolean = false,
    val isReloading: Boolean = false,
    val reloadProgress: Float = 0f,
    val activeAmmoMax: Int = -1,
    val isUnarmed: Boolean = false,
    val orbxBalance: Int = 0,
    val orbxThisMatch: Int = 0,
    val orbxSpawnedInMap: Int = 0,
    val orbxMaxInMap: Int = 10,
    val orbxFlashText: String? = null,
    val luckBoostActive: Boolean = false,
    val equippedSkin: KaosSkin = KaosSkin.DEFAULT,
    val sibertronLine: String = "",
    val gameMode: GameMode = GameMode.BATTLE_ROYALE,
    val blueScore: Int = 0,
    val redScore: Int = 0,
    val teamTargetScore: Int = 20,
    val teamMatchTimeRemaining: Float = 180f,
    val playerRespawnRemaining: Float = 0f,
    val isSkydivingTopView: Boolean = false,
    val arenaMap: ArenaMap = ArenaMap.SYMMETRIC_TOWN,
    val pickaxeStyle: PickaxeStyle = PickaxeStyle.DEFAULT_STEEL,
    val gliderStyle: GliderStyle = GliderStyle.CLASSIC_BLUE,
    val contrailStyle: ContrailStyle = ContrailStyle.LIGHTNING_TRAIL,
    val isSwingingPickaxe: Boolean = false,
)
