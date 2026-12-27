package com.example.engine

import androidx.compose.ui.graphics.Color
import com.example.audio.SoundEffects
import com.example.data.QuestionBank
import com.example.model.ActiveQuiz
import com.example.model.ArenaMap
import com.example.model.BackAccessory
import com.example.model.BannerMessage
import com.example.model.CameraMode
import com.example.model.Combatant
import com.example.model.ContrailStyle
import com.example.model.Difficulty
import com.example.model.DroppedHammer
import com.example.model.EnergyTower
import com.example.model.EntityKind
import com.example.model.FireworkBurst
import com.example.model.FloatingText
import com.example.model.GameHudState
import com.example.model.GameMode
import com.example.model.GliderStyle
import com.example.model.HeroClass
import com.example.model.KaosSkin
import com.example.model.LightningBolt
import com.example.model.LootChest
import com.example.model.MapProp
import com.example.model.MapPropKind
import com.example.model.MapZone
import com.example.model.MatchPhase
import com.example.model.MatchResult
import com.example.model.MinigunPickup
import com.example.model.Particle
import com.example.model.PickaxeStyle
import com.example.model.PlacedMine
import com.example.model.PlayerSettings
import com.example.model.Projectile
import com.example.model.Question
import com.example.model.QuizPurpose
import com.example.model.ReticleMode
import com.example.model.ShockwaveRing
import com.example.model.Semester
import com.example.model.Subject
import com.example.model.SupportCardType
import com.example.model.TeamId
import com.example.model.UpgradeBench
import com.example.model.WallRect
import com.example.model.WeaponInstance
import com.example.model.WeaponRarity
import com.example.model.WeaponType
import com.example.ui.theme.KaosDangerRed
import com.example.ui.theme.KaosElectricCyan
import com.example.ui.theme.KaosEmerald
import com.example.ui.theme.KaosGold
import com.example.ui.theme.KaosGoldBright
import com.example.ui.theme.KaosIceWhite
import com.example.ui.theme.KaosRoyalBlue
import com.example.ui.theme.KaosTigerBlack
import com.example.ui.theme.KaosTigerYellow
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

class GameEngine {
    companion object {
        const val WORLD_SIZE = 5800f
        const val ISLAND_MARGIN = 180f
        const val PIT_CENTER_X = 2900f
        const val PIT_CENTER_Y = 2900f
        const val PIT_RADIUS = 120f
        const val STADIUM_CENTER_X = 2900f
        const val STADIUM_CENTER_Y = 4080f
        const val ENERGY_CENTER_X = 2900f
        const val ENERGY_CENTER_Y = 1720f
        const val TIGER_CENTER_X = 4150f
        const val TIGER_CENTER_Y = 2900f
        const val MAX_WEAPON_SLOTS = 5
        // Central painted landmark rect inside the massive 5x world
        const val CORE_MAP_OFFSET = 1600f
        const val CORE_MAP_SIZE = 2600f
        // Sealed Enclosed Indoor Arena bounds for Team vs Team mode
        const val ARENA_LEFT = 1900f
        const val ARENA_RIGHT = 3900f
        const val ARENA_TOP = 2200f
        const val ARENA_BOTTOM = 3600f
        const val ARENA_CENTER_X = (ARENA_LEFT + ARENA_RIGHT) * 0.5f
        const val ARENA_CENTER_Y = (ARENA_TOP + ARENA_BOTTOM) * 0.5f
    }

    // World entities
    val combatants = mutableListOf<Combatant>()
    val chests = mutableListOf<LootChest>()
    val benches = mutableListOf<UpgradeBench>()
    val walls = mutableListOf<WallRect>()
    val energyTowers = mutableListOf<EnergyTower>()
    val mapProps = mutableListOf<MapProp>()
    val projectiles = mutableListOf<Projectile>()
    val mines = mutableListOf<PlacedMine>()
    val particles = mutableListOf<Particle>()
    val lightningBolts = mutableListOf<LightningBolt>()
    val fireworks = mutableListOf<FireworkBurst>()
    val shockwaves = mutableListOf<ShockwaveRing>()
    val floatingTexts = mutableListOf<FloatingText>()
    val droppedHammers = mutableListOf<DroppedHammer>()
    var centerMinigun = MinigunPickup(PIT_CENTER_X, PIT_CENTER_Y, available = true)

    // Match config & state
    var playerId = "player"
    var gameMode: GameMode = GameMode.BATTLE_ROYALE
    var arenaMap: ArenaMap = ArenaMap.SYMMETRIC_TOWN
    var blueScore = 0
    var redScore = 0
    val teamTargetScore = 20
    var teamMatchTimeRemaining = 180f
    var isSkydivingTopView = true
    var subject: Subject = Subject.SCIENCE
    var selectedSubjects: Set<Subject> = setOf(Subject.SCIENCE)
    var semester: Semester = Semester.FIRST
    var difficulty: Difficulty = Difficulty.EASY
    var matchActive = false
    var worldTime = 0f
    var cameraX = PIT_CENTER_X
    var cameraY = PIT_CENTER_Y
    var screenShake = 0f
    var skyBeamFlash = 0f
    var pitBarrierOpen = false
    var stormCenterX = PIT_CENTER_X
    var stormCenterY = PIT_CENTER_Y
    var stormRadius = 3100f
    var stormTickTimer = 0f
    var fireworkCooldown = 0f
    private var supplyDropTimer = 28f
    private val chestRespawnTimers = mutableMapOf<String, Float>()
    private val teamArenaFirearms = listOf(
        WeaponType.LAST_BREATH_PISTOL,
        WeaponType.FAST_SMG,
        WeaponType.TACTICAL_SMG,
        WeaponType.DRUM_GUN,
        WeaponType.MYTHIC_SMG,
        WeaponType.ELECTRIC_AR,
        WeaponType.BURST_AR,
        WeaponType.STRIKER_AR,
        WeaponType.CLOSE_SHOTGUN,
        WeaponType.PUMP_SHOTGUN,
        WeaponType.TACTICAL_SHOTGUN,
        WeaponType.SILENT_SNIPER,
        WeaponType.LEGENDARY_MINIGUN,
    )
    private val teamArenaRareFirearms = listOf(
        WeaponType.ELECTRIC_AR,
        WeaponType.MYTHIC_SMG,
        WeaponType.BURST_AR,
        WeaponType.STRIKER_AR,
        WeaponType.CLOSE_SHOTGUN,
        WeaponType.SILENT_SNIPER,
        WeaponType.LEGENDARY_MINIGUN,
        WeaponType.LAST_BREATH_PISTOL,
    )

    // Player stats & cards
    val cards = mutableMapOf<SupportCardType, Int>()
    var activeQuiz: ActiveQuiz? = null
    var pendingLootOffer: WeaponInstance? = null
    private var pendingLootX = 0f
    private var pendingLootY = 0f
    var pendingWeaponSwap: WeaponInstance? = null
    var usedQuestionIds = mutableSetOf<String>()
    var correctAnswersCount = 0
    var goldenSkinWonThisMatch = false
    var mythicFusedThisMatch = false

    // Fusion sequence state
    var isFusing = false
    var fusionTimeRemaining = 0f
    var fusionTotalTime = 20f

    // Banners & feedback
    private var nextId = 1L
    var banner: BannerMessage? = null
    var bannerTimer = 0f
    var feedbackFlashText: String? = null
    var feedbackFlashTimer = 0f

    // Match phase, Sibertron aircraft & parachute skydiving state
    var matchPhase: MatchPhase = MatchPhase.PRE_MATCH_LOBBY
    var lobbyCountdown = 18f
    var lobbyWarmupBonusShield = 0
    var aircraftStartX = 400f
    var aircraftStartY = PIT_CENTER_Y
    var aircraftEndX = WORLD_SIZE - 400f
    var aircraftEndY = PIT_CENTER_Y
    var aircraftX = 400f
    var aircraftY = PIT_CENTER_Y
    var aircraftAngle = 0f
    var aircraftTimeRemaining = 20f
    private val aircraftTotalDuration = 20f
    var altitudeMeters = 180f
    var parachuteDeployed = false
    var parachuteHeld = false
    private var fallDamageAccum = 0f
    var sibertronLine = ""

    // ORBX Economy & Settings state
    var orbxBalance = 0
    var orbxThisMatch = 0
    var orbxSpawnedInMap = 0
    val orbxMaxInMap = 10
    var orbxFlashText: String? = null
    var orbxFlashTimer = 0f
    var luckBoostActive = false
    var xrayBonusSec = 0f
    var doubleFireBonusSec = 0f
    var equippedSkin: KaosSkin = KaosSkin.DEFAULT
        private set
    var playerSettings: PlayerSettings = PlayerSettings()

    // Inputs & Camera Mode
    var cameraMode: CameraMode = CameraMode.FIRST_PERSON
    var cameraPitch = 0f
    var playerBackAccessory: BackAccessory = BackAccessory.ROYAL_CAPE
    var pickaxeStyle: PickaxeStyle = PickaxeStyle.DEFAULT_STEEL
    var gliderStyle: GliderStyle = GliderStyle.CLASSIC_BLUE
    var contrailStyle: ContrailStyle = ContrailStyle.LIGHTNING_TRAIL
    var pickaxeSwingTimer = 0f
    var pickaxeCooldown = 0f
    var moveInputX = 0f
    var moveInputY = 0f
    var aimInputX = 0f
    var aimInputY = 0f
    var isFiring = false
    var manualAimActive = false
    var fpvRecoilKick = 0f
    var fpvMuzzleFlashTimer = 0f
    var fpvTurnVelocity = 0f
    private var dustEmitTimer = 0f

    // Result & economy callbacks
    var onMatchEnded: ((MatchResult) -> Unit)? = null
    var onOrbxEarned: ((Int) -> Unit)? = null
    var onConsumeLuckBoost: (() -> Unit)? = null
    var renderVersion = 0L

    private val botNames = listOf(
        "سيف البرق", "فهد الموج", "عاصفة نجد", "صقر السماء",
        "ظل النمر", "بطل القلعة", "رامي القمة", "نجم التحدي", "ريان الذهبي"
    )

    val player: Combatant?
        get() = combatants.firstOrNull { it.id == playerId }

    val boss: Combatant?
        get() = combatants.firstOrNull { it.kind == EntityKind.TIGER_BOSS }

    fun startMatch(
        playerName: String,
        hero: HeroClass,
        subject: Subject,
        semester: Semester,
        equipGoldenSkin: Boolean,
        difficulty: Difficulty = Difficulty.EASY,
        equippedSkin: KaosSkin = this.equippedSkin,
        luckBoostActive: Boolean = false,
        xrayBonusSec: Float = 0f,
        doubleFireBonusSec: Float = 0f,
        settings: PlayerSettings = this.playerSettings,
        currentOrbxBalance: Int = this.orbxBalance,
        skipWarmup: Boolean = false,
        subjects: Set<Subject> = setOf(subject),
        gameMode: GameMode = GameMode.BATTLE_ROYALE,
        arenaMap: ArenaMap = ArenaMap.SYMMETRIC_TOWN,
    ) {
        val safeSubjects = subjects.ifEmpty { setOf(subject) }
        this.gameMode = gameMode
        this.arenaMap = arenaMap
        this.blueScore = 0
        this.redScore = 0
        this.teamMatchTimeRemaining = 180f
        this.isSkydivingTopView = true
        this.selectedSubjects = safeSubjects
        this.subject = safeSubjects.first()
        this.semester = semester
        this.difficulty = difficulty
        this.equippedSkin = equippedSkin
        this.luckBoostActive = luckBoostActive
        this.xrayBonusSec = xrayBonusSec
        this.doubleFireBonusSec = doubleFireBonusSec
        this.playerSettings = settings
        this.orbxBalance = currentOrbxBalance
        this.orbxThisMatch = 0
        this.orbxSpawnedInMap = 0
        this.orbxFlashText = null
        this.orbxFlashTimer = 0f
        this.sibertronLine = ""
        this.cameraPitch = 0f
        this.matchActive = true
        this.worldTime = 0f
        this.pitBarrierOpen = false
        this.stormCenterX = PIT_CENTER_X
        this.stormCenterY = PIT_CENTER_Y
        this.stormRadius = if (gameMode == GameMode.TEAM_ARENA) 9999f else 3100f
        this.stormTickTimer = 0f
        this.supplyDropTimer = 28f
        this.screenShake = 0f
        this.skyBeamFlash = 0f
        this.isFusing = false
        this.fusionTimeRemaining = 0f
        this.activeQuiz = null
        this.pendingLootOffer = null
        this.pendingWeaponSwap = null
        this.usedQuestionIds.clear()
        this.correctAnswersCount = 0
        this.goldenSkinWonThisMatch = false
        this.mythicFusedThisMatch = false
        this.banner = null
        this.bannerTimer = 0f
        this.feedbackFlashText = null
        this.feedbackFlashTimer = 0f
        this.fireworkCooldown = 0f
        this.lobbyCountdown = 18f
        this.lobbyWarmupBonusShield = 0
        this.aircraftTimeRemaining = aircraftTotalDuration
        this.altitudeMeters = 180f
        this.parachuteDeployed = false
        this.parachuteHeld = false
        this.fallDamageAccum = 0f
        this.matchPhase = if (skipWarmup || gameMode == GameMode.TEAM_ARENA) MatchPhase.PLAYING else MatchPhase.PRE_MATCH_LOBBY

        combatants.clear()
        chests.clear()
        benches.clear()
        walls.clear()
        energyTowers.clear()
        mapProps.clear()
        projectiles.clear()
        mines.clear()
        particles.clear()
        lightningBolts.clear()
        fireworks.clear()
        shockwaves.clear()
        floatingTexts.clear()
        droppedHammers.clear()
        chestRespawnTimers.clear()
        centerMinigun = MinigunPickup(PIT_CENTER_X, PIT_CENTER_Y, available = gameMode != GameMode.TEAM_ARENA)

        // Starting support cards (Legend Teacher starts with an extra card!)
        cards.clear()
        cards[SupportCardType.ELIMINATE_TWO] = if (hero == HeroClass.LEGEND_TEACHER) 2 else 1
        cards[SupportCardType.FREEZE_ENEMY] = 1
        cards[SupportCardType.DOUBLE_REWARD] = 1

        if (gameMode == GameMode.TEAM_ARENA) {
            buildTeamArenaMap()
            val playerSpawnX = ARENA_LEFT + 170f
            val playerSpawnY = ARENA_CENTER_Y
            val p = Combatant(
                id = playerId,
                name = playerName.ifBlank { "البطل" },
                kind = EntityKind.PLAYER,
                heroClass = hero,
                x = playerSpawnX,
                y = playerSpawnY,
                angle = 0f,
                hp = 100f,
                maxHp = 100f,
                shield = 40f + hero.bonusShield * 0.5f,
                maxShield = max(120f, hero.bonusShield + hero.teamShieldBoost),
                hasGoldenSkin = equipGoldenSkin,
                equippedSkin = equippedSkin,
                weapons = mutableListOf(),
                activeWeaponIndex = 0,
                backAccessory = playerBackAccessory,
                teamId = TeamId.BLUE,
                energyShieldTimer = 1.6f,
            )
            combatants.add(p)
            fpvRecoilKick = 0f
            fpvMuzzleFlashTimer = 0f
            fpvTurnVelocity = 0f
            cameraX = p.x
            cameraY = p.y

            // Spawn 4 Blue Teammates inside West Blue Base (firearms only, no hammers!)
            val blueNames = listOf("فهد الموج", "نجم التحدي", "بطل القلعة", "ريان الذهبي")
            val blueSpawns = listOf(
                Pair(ARENA_LEFT + 180f, ARENA_CENTER_Y - 260f),
                Pair(ARENA_LEFT + 180f, ARENA_CENTER_Y + 260f),
                Pair(ARENA_LEFT + 320f, ARENA_CENTER_Y - 140f),
                Pair(ARENA_LEFT + 320f, ARENA_CENTER_Y + 140f),
            )
            blueSpawns.forEachIndexed { idx, (bx, by) ->
                val botGun = teamArenaFirearms[idx % teamArenaFirearms.size]
                combatants.add(
                    Combatant(
                        id = "blue_$idx",
                        name = blueNames[idx],
                        kind = EntityKind.BOT,
                        heroClass = HeroClass.entries[idx % HeroClass.entries.size],
                        x = bx,
                        y = by,
                        angle = 0f,
                        hp = 95f,
                        maxHp = 95f,
                        shield = 30f,
                        maxShield = 100f,
                        backAccessory = BackAccessory.entries[idx % BackAccessory.entries.size],
                        weapons = mutableListOf(WeaponInstance(botGun, WeaponRarity.UNCOMMON)),
                        teamId = TeamId.BLUE,
                    )
                )
            }

            // Spawn 5 Red Enemies inside East Red Base (firearms only, no hammers!)
            val redNames = listOf("سيف البرق", "عاصفة نجد", "ظل النمر", "صقر السماء", "رامي القمة")
            val redSpawns = listOf(
                Pair(ARENA_RIGHT - 170f, ARENA_CENTER_Y),
                Pair(ARENA_RIGHT - 180f, ARENA_CENTER_Y - 260f),
                Pair(ARENA_RIGHT - 180f, ARENA_CENTER_Y + 260f),
                Pair(ARENA_RIGHT - 320f, ARENA_CENTER_Y - 140f),
                Pair(ARENA_RIGHT - 320f, ARENA_CENTER_Y + 140f),
            )
            redSpawns.forEachIndexed { idx, (rx, ry) ->
                val botGun = teamArenaFirearms[(idx + 3) % teamArenaFirearms.size]
                combatants.add(
                    Combatant(
                        id = "red_$idx",
                        name = redNames[idx],
                        kind = EntityKind.BOT,
                        heroClass = HeroClass.entries[(idx + 1) % HeroClass.entries.size],
                        x = rx,
                        y = ry,
                        angle = PI.toFloat(),
                        hp = 95f,
                        maxHp = 95f,
                        shield = 30f,
                        maxShield = 100f,
                        backAccessory = BackAccessory.entries[(idx + 2) % BackAccessory.entries.size],
                        weapons = mutableListOf(WeaponInstance(botGun, WeaponRarity.UNCOMMON)),
                        teamId = TeamId.RED,
                    )
                )
            }

            showBanner("${arenaMap.labelAr} (5×5)! اضغط (سؤال) لتحصل على +20 ORBX وسلاح!", arenaMap.accentColor)
            return
        }

        buildMap()
        spawnHammers()
        spawnChestsAndBenches()

        // Spawn player inside the warm-up courtyard; drops empty-handed unless skipWarmup is used
        val playerSpawnX = PIT_CENTER_X - 180f
        val playerSpawnY = PIT_CENTER_Y + 230f
        val startingWeapons = if (skipWarmup) {
            mutableListOf(
                WeaponInstance(WeaponType.FAST_SMG, WeaponRarity.RARE),
                WeaponInstance(WeaponType.ELECTRIC_AR, WeaponRarity.EPIC),
            )
        } else {
            mutableListOf()
        }
        val p = Combatant(
            id = playerId,
            name = playerName.ifBlank { "البطل" },
            kind = EntityKind.PLAYER,
            heroClass = hero,
            x = playerSpawnX,
            y = playerSpawnY,
            hp = 100f,
            maxHp = 100f,
            shield = hero.bonusShield + hero.teamShieldBoost,
            maxShield = max(120f, hero.bonusShield + hero.teamShieldBoost),
            hasGoldenSkin = equipGoldenSkin,
            equippedSkin = equippedSkin,
            weapons = startingWeapons,
            activeWeaponIndex = 0,
            backAccessory = playerBackAccessory,
            teamId = TeamId.NONE,
        )
        combatants.add(p)
        fpvRecoilKick = 0f
        fpvMuzzleFlashTimer = 0f
        fpvTurnVelocity = 0f
        cameraX = p.x
        cameraY = p.y

        if (matchPhase == MatchPhase.PRE_MATCH_LOBBY) {
            showBanner("ساحة الإحماء! حل الأسئلة لرفع الدرع (+5 فوق الحد الأقصى) قبل إقلاع Sibertron!", KaosElectricCyan)
        }

        // Spawn 12 smart AI bots spread across ALL 7 biomes (Forest, Desert, Ruins, Castle, Stadium, Energy, Stronghold!)
        val botSpawns = listOf(
            Pair(PIT_CENTER_X - 240f, PIT_CENTER_Y - 220f),
            Pair(PIT_CENTER_X + 240f, PIT_CENTER_Y - 220f),
            Pair(PIT_CENTER_X + 260f, PIT_CENTER_Y + 230f),
            Pair(1180f, 2400f), // Green Forest
            Pair(920f, 3400f),  // Green Forest
            Pair(1450f, 1250f), // Green Forest NW
            Pair(4650f, 4550f), // Desert Dunes
            Pair(3850f, 4950f), // Desert Dunes
            Pair(4550f, 1250f), // Ancient Ruins
            Pair(3650f, 920f),  // Ancient Ruins
            Pair(2680f, 4050f), // Wave Stadium
            Pair(3220f, 1680f), // Energy Stations
        )
        val heroes = HeroClass.entries
        val extendedNames = botNames + listOf("ذئب الغابة", "صقر الرمال", "حارس الأطلال")
        botSpawns.forEachIndexed { idx, (bx, by) ->
            val botHero = heroes[idx % heroes.size]
            val starterWeapon = when (idx % 6) {
                0 -> WeaponType.FAST_SMG
                1 -> WeaponType.ELECTRIC_AR
                2 -> WeaponType.CLOSE_SHOTGUN
                3 -> WeaponType.LASER_BOW
                4 -> WeaponType.DRUM_GUN
                else -> WeaponType.LAST_BREATH_PISTOL
            }
            combatants.add(
                Combatant(
                    id = "bot_$idx",
                    name = extendedNames[idx % extendedNames.size],
                    kind = EntityKind.BOT,
                    heroClass = botHero,
                    x = bx,
                    y = by,
                    backAccessory = BackAccessory.entries[idx % BackAccessory.entries.size],
                    hp = 90f,
                    maxHp = 90f,
                    shield = 25f,
                    maxShield = 100f,
                    weapons = mutableListOf(
                        WeaponInstance(starterWeapon, WeaponRarity.COMMON),
                        WeaponInstance(WeaponType.LAST_BREATH_PISTOL, WeaponRarity.COMMON),
                    ),
                )
            )
        }

        // Spawn armored Tiger Stronghold Boss holding the Black Hammer!
        combatants.add(
            Combatant(
                id = "tiger_boss",
                name = "زعيم معقل النمور",
                kind = EntityKind.TIGER_BOSS,
                heroClass = HeroClass.FORTRESS_GUARD,
                x = TIGER_CENTER_X,
                y = TIGER_CENTER_Y,
                radius = 38f,
                hp = 360f,
                maxHp = 360f,
                shield = 120f,
                maxShield = 120f,
                hasBlackHammer = true,
                weapons = mutableListOf(
                    WeaponInstance(WeaponType.GRENADE_LAUNCHER, WeaponRarity.EPIC),
                ),
            )
        )

        showBanner("انطلقت المعركة! اجمع الأسلحة وتحدى معقل النمور!", KaosElectricCyan)
    }

    private fun buildTeamArenaMap() {
        val l = ARENA_LEFT
        val r = ARENA_RIGHT
        val t = ARENA_TOP
        val b = ARENA_BOTTOM
        val cx = ARENA_CENTER_X
        val cy = ARENA_CENTER_Y
        val thick = 48f

        // Sealed Outer Perimeter Walls (impossible to leave the enclosed indoor arena!)
        val outerCol = Color(0xFF0F172A)
        val outerTrim = arenaMap.accentColor
        walls += WallRect(l - thick, t - thick, r + thick, t, outerCol, outerTrim, isCastle = true)
        walls += WallRect(l - thick, b, r + thick, b + thick, outerCol, outerTrim, isCastle = true)
        walls += WallRect(l - thick, t, l, b, arenaMap.floorWestColor, KaosElectricCyan, isCastle = true)
        walls += WallRect(r, t, r + thick, b, arenaMap.floorEastColor, KaosDangerRed, isCastle = true)

        when (arenaMap) {
            ArenaMap.SYMMETRIC_TOWN -> {
                // Mirrored West & East houses with doorway gaps
                val blueHouse = Color(0xFF0284C7)
                val redHouse = Color(0xFFEA580C)
                walls += WallRect(l + 360f, cy - 310f, l + 410f, cy - 90f, blueHouse, Color(0xFFE0F2FE), isCastle = true)
                walls += WallRect(l + 360f, cy + 90f, l + 410f, cy + 310f, blueHouse, Color(0xFFE0F2FE), isCastle = true)
                walls += WallRect(l + 190f, t + 165f, l + 440f, t + 215f, blueHouse, Color(0xFFE0F2FE), isCastle = true)
                walls += WallRect(l + 190f, b - 215f, l + 440f, b - 165f, blueHouse, Color(0xFFE0F2FE), isCastle = true)

                walls += WallRect(r - 410f, cy - 310f, r - 360f, cy - 90f, redHouse, Color(0xFFFFEDD5), isTiger = true)
                walls += WallRect(r - 410f, cy + 90f, r - 360f, cy + 310f, redHouse, Color(0xFFFFEDD5), isTiger = true)
                walls += WallRect(r - 440f, t + 165f, r - 190f, t + 215f, redHouse, Color(0xFFFFEDD5), isTiger = true)
                walls += WallRect(r - 440f, b - 215f, r - 190f, b - 165f, redHouse, Color(0xFFFFEDD5), isTiger = true)

                // Iconic central parked buses & side sedan covers
                walls += WallRect(cx - 210f, cy - 290f, cx - 90f, cy - 40f, Color(0xFFFACC15), Color(0xFF1E293B), isTiger = true)
                walls += WallRect(cx + 90f, cy + 40f, cx + 210f, cy + 290f, Color(0xFF38BDF8), Color(0xFF0F172A), isCastle = true)
                walls += WallRect(cx - 490f, t + 330f, cx - 410f, t + 450f, Color(0xFF475569), Color(0xFFE2E8F0))
                walls += WallRect(cx + 410f, b - 450f, cx + 490f, b - 330f, Color(0xFF475569), Color(0xFFE2E8F0))
            }

            ArenaMap.CARGO_YARD -> {
                // Tight steel shipping container grid for high-speed CQC action!
                val cBlue = Color(0xFF1D4ED8)
                val cRed = Color(0xFFDC2626)
                val cGold = Color(0xFFD97706)
                val cSlate = Color(0xFF334155)
                walls += WallRect(cx - 120f, cy - 60f, cx + 120f, cy + 60f, cGold, Color(0xFFFEF08A), isTiger = true)
                walls += WallRect(cx - 500f, cy - 290f, cx - 260f, cy - 190f, cBlue, Color(0xFF93C5FD), isCastle = true)
                walls += WallRect(cx + 260f, cy - 290f, cx + 500f, cy - 190f, cRed, Color(0xFFFCA5A5), isTiger = true)
                walls += WallRect(cx - 500f, cy + 190f, cx - 260f, cy + 290f, cRed, Color(0xFFFCA5A5), isTiger = true)
                walls += WallRect(cx + 260f, cy + 190f, cx + 500f, cy + 290f, cBlue, Color(0xFF93C5FD), isCastle = true)
                walls += WallRect(l + 290f, t + 260f, l + 390f, t + 500f, cSlate, Color(0xFFCBD5E1))
                walls += WallRect(l + 290f, b - 500f, l + 390f, b - 260f, cGold, Color(0xFFFEF08A))
                walls += WallRect(r - 390f, t + 260f, r - 290f, t + 500f, cGold, Color(0xFFFEF08A))
                walls += WallRect(r - 390f, b - 500f, r - 290f, b - 260f, cSlate, Color(0xFFCBD5E1))
                walls += WallRect(cx - 140f, t + 180f, cx + 140f, t + 260f, cSlate, Color(0xFFE2E8F0))
                walls += WallRect(cx - 140f, b - 260f, cx + 140f, b - 180f, cSlate, Color(0xFFE2E8F0))
            }

            ArenaMap.DESERT_TOWER -> {
                // Fortified central refinery tower surrounded by oil pipes & desert barriers
                val rustSteel = Color(0xFF92400E)
                val pipeTrim = Color(0xFFFCD34D)
                val darkSteel = Color(0xFF292524)
                walls += WallRect(cx - 125f, cy - 125f, cx + 125f, cy + 125f, rustSteel, pipeTrim, isTiger = true)
                walls += WallRect(cx - 460f, cy - 310f, cx - 395f, cy - 110f, darkSteel, pipeTrim)
                walls += WallRect(cx + 395f, cy - 310f, cx + 460f, cy - 110f, darkSteel, pipeTrim)
                walls += WallRect(cx - 460f, cy + 110f, cx - 395f, cy + 310f, darkSteel, pipeTrim)
                walls += WallRect(cx + 395f, cy + 110f, cx + 460f, cy + 310f, darkSteel, pipeTrim)
                walls += WallRect(l + 300f, t + 200f, l + 560f, t + 260f, rustSteel, pipeTrim)
                walls += WallRect(l + 300f, b - 260f, l + 560f, b - 200f, rustSteel, pipeTrim)
                walls += WallRect(r - 560f, t + 200f, r - 300f, t + 260f, rustSteel, pipeTrim)
                walls += WallRect(r - 560f, b - 260f, r - 300f, b - 200f, rustSteel, pipeTrim)
            }

            ArenaMap.TRAINING_HOUSE -> {
                // Clean 3-lane desert tactical shoot-house with plywood walls & central sightline
                val ply = Color(0xFF78716C)
                val trim = Color(0xFF86EFAC)
                val concrete = Color(0xFF44403C)
                // Upper lane divider wall
                walls += WallRect(cx - 430f, t + 410f, cx - 120f, t + 455f, ply, trim, isCastle = true)
                walls += WallRect(cx + 120f, t + 410f, cx + 430f, t + 455f, ply, trim, isCastle = true)
                // Lower lane divider wall
                walls += WallRect(cx - 430f, b - 455f, cx - 120f, b - 410f, ply, trim, isCastle = true)
                walls += WallRect(cx + 120f, b - 455f, cx + 430f, b - 410f, ply, trim, isCastle = true)
                // Center chest-high barricades
                walls += WallRect(cx - 210f, cy - 45f, cx - 165f, cy + 45f, concrete, Color(0xFFFDE047))
                walls += WallRect(cx + 165f, cy - 45f, cx + 210f, cy + 45f, concrete, Color(0xFFFDE047))
                // Base entry shoothouse partitions
                walls += WallRect(l + 320f, cy - 230f, l + 365f, cy - 70f, concrete, trim)
                walls += WallRect(l + 320f, cy + 70f, l + 365f, cy + 230f, concrete, trim)
                walls += WallRect(r - 365f, cy - 230f, r - 320f, cy - 70f, concrete, trim)
                walls += WallRect(r - 365f, cy + 70f, r - 320f, cy + 230f, concrete, trim)
            }
        }

        // No free walk-over minigun and NO chests in Team Arena — players earn +20 ORBX & firearms directly from questions!
        centerMinigun = MinigunPickup(cx, cy, available = false)

        // 2 Upgrade Benches (one near each side's corridor)
        benches += UpgradeBench("arena_bench_blue", l + 520f, cy - 260f, MapZone.BLUE_WAVE_CASTLE)
        benches += UpgradeBench("arena_bench_red", r - 520f, cy + 260f, MapZone.TIGER_STRONGHOLD)
    }

    private fun isFriendly(a: Combatant, b: Combatant): Boolean {
        if (gameMode != GameMode.TEAM_ARENA) return false
        return a.teamId != TeamId.NONE && a.teamId == b.teamId
    }

    private fun respawnTeamCombatant(c: Combatant) {
        val isBlue = c.teamId == TeamId.BLUE
        val baseX = if (isBlue) ARENA_LEFT + 170f else ARENA_RIGHT - 170f
        val offsetY = (Random.nextFloat() - 0.5f) * 460f
        c.x = baseX
        c.y = (ARENA_CENTER_Y + offsetY).coerceIn(ARENA_TOP + 120f, ARENA_BOTTOM - 120f)
        c.vx = 0f
        c.vy = 0f
        c.angle = if (isBlue) 0f else PI.toFloat()
        c.hp = c.maxHp
        c.shield = if (c.kind == EntityKind.PLAYER) 45f else 30f
        c.alive = true
        c.respawnTimer = 0f
        c.energyShieldTimer = 1.6f
        c.freezeTimer = 0f
        c.reloadTimer = 0f
        spawnBurst(c.x, c.y, 18, c.teamId.color, 180f)
        if (c.kind == EntityKind.PLAYER) {
            flashFeedback("عدت إلى المعركة! هيا للفريق الأزرق!")
        }
    }

    private fun buildMap() {
        val ox = CORE_MAP_OFFSET
        val oy = CORE_MAP_OFFSET

        // 1. Blue Wave Castle (Center) — 4 dramatic corner walls with wide gates
        val cLeft = ox + 1010f; val cRight = ox + 1590f
        val cTop = oy + 1010f; val cBottom = oy + 1590f
        val wThick = 34f
        val gate = 150f
        walls += WallRect(cLeft, cTop, PIT_CENTER_X - gate / 2f, cTop + wThick, KaosRoyalBlue, KaosIceWhite, isCastle = true)
        walls += WallRect(PIT_CENTER_X + gate / 2f, cTop, cRight, cTop + wThick, KaosRoyalBlue, KaosIceWhite, isCastle = true)
        walls += WallRect(cLeft, cBottom - wThick, PIT_CENTER_X - gate / 2f, cBottom, KaosRoyalBlue, KaosIceWhite, isCastle = true)
        walls += WallRect(PIT_CENTER_X + gate / 2f, cBottom - wThick, cRight, cBottom, KaosRoyalBlue, KaosIceWhite, isCastle = true)
        walls += WallRect(cLeft, cTop, cLeft + wThick, PIT_CENTER_Y - gate / 2f, KaosRoyalBlue, KaosIceWhite, isCastle = true)
        walls += WallRect(cLeft, PIT_CENTER_Y + gate / 2f, cLeft + wThick, cBottom, KaosRoyalBlue, KaosIceWhite, isCastle = true)
        walls += WallRect(cRight - wThick, cTop, cRight, PIT_CENTER_Y - gate / 2f, KaosRoyalBlue, KaosIceWhite, isCastle = true)
        walls += WallRect(cRight - wThick, PIT_CENTER_Y + gate / 2f, cRight, cBottom, KaosRoyalBlue, KaosIceWhite, isCastle = true)

        // 2. Tiger Stronghold (East Core) — Yellow & Black fortress walls
        val tLeft = 3920f; val tRight = 4440f
        val tTop = 2640f; val tBottom = 3160f
        walls += WallRect(tLeft, tTop, tLeft + 30f, 2810f, KaosTigerBlack, KaosTigerYellow, isTiger = true)
        walls += WallRect(tLeft, 2990f, tLeft + 30f, tBottom, KaosTigerBlack, KaosTigerYellow, isTiger = true)
        walls += WallRect(tLeft, tTop, tRight, tTop + 30f, KaosTigerBlack, KaosTigerYellow, isTiger = true)
        walls += WallRect(tLeft, tBottom - 30f, tRight, tBottom, KaosTigerBlack, KaosTigerYellow, isTiger = true)
        walls += WallRect(tRight - 30f, tTop, tRight, tBottom, KaosTigerBlack, KaosTigerYellow, isTiger = true)

        // 3. Wave Stadium (South Core)
        walls += WallRect(2580f, 3860f, 2790f, 3894f, KaosRoyalBlue, KaosIceWhite, isCastle = true)
        walls += WallRect(3010f, 3860f, 3220f, 3894f, KaosRoyalBlue, KaosIceWhite, isCastle = true)
        walls += WallRect(2580f, 4290f, 3220f, 4326f, KaosRoyalBlue, KaosIceWhite, isCastle = true)

        // 4. Blue Energy Stations (North Core) — 3 crackling towers that boost speed!
        energyTowers += EnergyTower(2680f, 1720f, 42f)
        energyTowers += EnergyTower(2900f, 1610f, 48f)
        energyTowers += EnergyTower(3120f, 1720f, 42f)

        // 5. Lush Green Meadow Lakes & Wooden Plank Bridges (open wide arenas for smooth movement!)
        val lakes = listOf(
            // (x, y, radius, variant) — scenic shimmering blue lakes placed cleanly between combat lanes
            MapProp(2180f, 3420f, 220f, MapPropKind.WATER_LAKE, 0),   // SW Castle meadow lake (with H bridge!)
            MapProp(2180f, 2280f, 200f, MapPropKind.WATER_LAKE, 1),   // NW Castle meadow lake (with V bridge!)
            MapProp(3620f, 3420f, 215f, MapPropKind.WATER_LAKE, 2),   // SE Meadow lake (with H bridge!)
            MapProp(3620f, 2180f, 205f, MapPropKind.WATER_LAKE, 3),   // NE Meadow lake (with V bridge!)
            MapProp(1420f, 2900f, 230f, MapPropKind.WATER_LAKE, 4),   // West Forest river pond (with H bridge!)
            MapProp(1420f, 1860f, 185f, MapPropKind.WATER_LAKE, 5),   // Upper West lake
            MapProp(2900f, 4760f, 240f, MapPropKind.WATER_LAKE, 6),   // South Stadium lagoon (with V bridge!)
            MapProp(4920f, 2900f, 225f, MapPropKind.WATER_LAKE, 7),   // Far East tranquil lake (with H bridge!)
        )
        mapProps += lakes

        // Wooden plank bridges spanning straight across the blue lakes so heroes walk cleanly over water
        mapProps += MapProp(2180f, 3420f, 245f, MapPropKind.WOOD_BRIDGE_H, 0)
        mapProps += MapProp(2180f, 2280f, 225f, MapPropKind.WOOD_BRIDGE_V, 1)
        mapProps += MapProp(3620f, 3420f, 240f, MapPropKind.WOOD_BRIDGE_H, 2)
        mapProps += MapProp(3620f, 2180f, 230f, MapPropKind.WOOD_BRIDGE_V, 3)
        mapProps += MapProp(1420f, 2900f, 255f, MapPropKind.WOOD_BRIDGE_H, 4)
        mapProps += MapProp(2900f, 4760f, 265f, MapPropKind.WOOD_BRIDGE_V, 5)
        mapProps += MapProp(4920f, 2900f, 250f, MapPropKind.WOOD_BRIDGE_H, 6)

        // 6. Green Forest (West) — well-spaced oak & pine trees + cover boulders leaving wide lanes
        val forestCol = Color(0xFF15803D)
        val forestTrim = Color(0xFF86EFAC)
        walls += WallRect(980f, 2400f, 1140f, 2445f, forestCol, forestTrim)
        walls += WallRect(1320f, 3260f, 1370f, 3460f, forestCol, forestTrim)
        walls += WallRect(740f, 1480f, 940f, 1525f, forestCol, forestTrim)
        val lushTreeCoords = listOf(
            // West forest perimeter & meadow groves
            Pair(560f, 920f), Pair(960f, 820f), Pair(1420f, 980f), Pair(680f, 1280f), Pair(1180f, 1340f),
            Pair(620f, 1880f), Pair(980f, 2020f), Pair(540f, 2520f), Pair(880f, 2760f), Pair(620f, 3160f),
            Pair(1040f, 3560f), Pair(720f, 3960f), Pair(1180f, 4240f), Pair(1660f, 4120f), Pair(820f, 4660f),
            Pair(1320f, 4920f), Pair(1780f, 4560f), Pair(460f, 4280f), Pair(1840f, 1180f),
            // Sunny central-ring park trees (kept clear of gates, lakes & fighting lanes!)
            Pair(2280f, 2880f), Pair(1880f, 3740f), Pair(2420f, 3680f), Pair(3420f, 3740f),
            Pair(3860f, 3740f), Pair(2420f, 2020f), Pair(3380f, 2020f), Pair(1960f, 1820f),
            Pair(3820f, 1820f), Pair(4560f, 2240f), Pair(4620f, 3560f), Pair(5220f, 2280f),
            Pair(5260f, 3540f), Pair(2160f, 4460f), Pair(3520f, 4420f), Pair(1920f, 2540f),
            Pair(2120f, 1440f), Pair(3480f, 1420f),
        )
        lushTreeCoords.forEachIndexed { idx, (tx, ty) ->
            val kind = if (idx % 3 == 1) MapPropKind.PINE_TREE else MapPropKind.FOREST_TREE
            mapProps += MapProp(tx, ty, 58f + (idx % 3) * 14f, kind, idx)
        }

        // Smooth natural boulders arranged neatly for tactical peek cover without cluttering lanes
        val boulderCoords = listOf(
            Pair(2490f, 3160f), Pair(3310f, 3160f), Pair(2490f, 2640f), Pair(3310f, 2640f),
            Pair(1820f, 3120f), Pair(1120f, 2220f), Pair(820f, 3440f), Pair(1580f, 3920f),
            Pair(2460f, 4280f), Pair(3380f, 4280f), Pair(3660f, 2900f), Pair(4540f, 2540f),
            Pair(4540f, 3260f), Pair(3980f, 1980f), Pair(2240f, 1820f), Pair(1640f, 1380f),
            Pair(4220f, 3780f), Pair(5060f, 3920f),
        )
        boulderCoords.forEachIndexed { idx, (bx, by) ->
            mapProps += MapProp(bx, by, 38f + (idx % 3) * 10f, MapPropKind.BOULDER_ROCK, idx)
        }

        // 7. Desert Dunes & Oasis (South & Southeast)
        val desertCol = Color(0xFFD97706)
        val desertTrim = Color(0xFFFDE68A)
        walls += WallRect(3980f, 4340f, 4280f, 4385f, desertCol, desertTrim)
        walls += WallRect(4580f, 4340f, 4630f, 4620f, desertCol, desertTrim)
        walls += WallRect(3480f, 4940f, 3780f, 4985f, desertCol, desertTrim)
        val desertProps = listOf(
            MapProp(4250f, 4660f, 108f, MapPropKind.OASIS_POOL, 0),
            MapProp(3120f, 5140f, 96f, MapPropKind.OASIS_POOL, 1),
            MapProp(3680f, 4480f, 76f, MapPropKind.DESERT_DUNE, 0),
            MapProp(4180f, 5120f, 88f, MapPropKind.DESERT_DUNE, 1),
            MapProp(4920f, 4880f, 92f, MapPropKind.DESERT_DUNE, 2),
            MapProp(5120f, 4260f, 82f, MapPropKind.DESERT_DUNE, 0),
            MapProp(4880f, 3780f, 74f, MapPropKind.DESERT_DUNE, 1),
            MapProp(2680f, 4980f, 86f, MapPropKind.DESERT_DUNE, 2),
            MapProp(2280f, 5220f, 90f, MapPropKind.DESERT_DUNE, 0),
            MapProp(3380f, 5360f, 78f, MapPropKind.DESERT_DUNE, 1),
            MapProp(4620f, 5280f, 88f, MapPropKind.DESERT_DUNE, 2),
            MapProp(5240f, 5040f, 84f, MapPropKind.DESERT_DUNE, 0),
        )
        mapProps += desertProps

        // 8. Ancient Ruins (Northeast & Far North)
        val ruinCol = Color(0xFF1E3A5F)
        val ruinTrim = Color(0xFF38BDF8)
        walls += WallRect(3980f, 1020f, 4260f, 1068f, ruinCol, ruinTrim)
        walls += WallRect(4520f, 1020f, 4568f, 1320f, ruinCol, ruinTrim)
        walls += WallRect(4080f, 1480f, 4340f, 1528f, ruinCol, ruinTrim)
        walls += WallRect(2680f, 680f, 3120f, 728f, ruinCol, ruinTrim)
        val ruinPillars = listOf(
            Pair(3740f, 760f), Pair(4120f, 780f), Pair(4620f, 840f), Pair(5060f, 960f),
            Pair(3920f, 1280f), Pair(4780f, 1480f), Pair(5180f, 1620f), Pair(4420f, 1960f),
            Pair(4980f, 2140f), Pair(2460f, 520f), Pair(3340f, 520f), Pair(2900f, 980f),
            Pair(3580f, 1340f), Pair(5120f, 2680f), Pair(5220f, 3260f),
        )
        ruinPillars.forEachIndexed { idx, (rx, ry) ->
            mapProps += MapProp(rx, ry, 42f + (idx % 2) * 12f, MapPropKind.RUIN_PILLAR, idx)
        }
    }

    private fun spawnHammers() {
        // Blue Hammer sits inside the Castle Lightning Pit (locked until alive <= 5)
        droppedHammers += DroppedHammer(isBlue = true, x = PIT_CENTER_X, y = PIT_CENTER_Y, available = false)
    }

    private fun spawnChestsAndBenches() {
        val chestCoords = listOf(
            // 2 right near player spawn for instant interactive discovery!
            Triple(PIT_CENTER_X - 80f, PIT_CENTER_Y + 320f, MapZone.BLUE_WAVE_CASTLE),
            Triple(PIT_CENTER_X - 280f, PIT_CENTER_Y + 110f, MapZone.BLUE_WAVE_CASTLE),
            // Castle core
            Triple(PIT_CENTER_X + 140f, PIT_CENTER_Y - 140f, MapZone.BLUE_WAVE_CASTLE),
            Triple(PIT_CENTER_X + 140f, PIT_CENTER_Y + 140f, MapZone.BLUE_WAVE_CASTLE),
            Triple(PIT_CENTER_X - 140f, PIT_CENTER_Y - 140f, MapZone.BLUE_WAVE_CASTLE),
            // Wave Stadium
            Triple(2730f, 4040f, MapZone.WAVE_STADIUM),
            Triple(3070f, 4120f, MapZone.WAVE_STADIUM),
            Triple(2900f, 4190f, MapZone.WAVE_STADIUM),
            // Energy Stations
            Triple(2610f, 1840f, MapZone.BLUE_ENERGY_STATIONS),
            Triple(2900f, 1770f, MapZone.BLUE_ENERGY_STATIONS),
            Triple(3190f, 1840f, MapZone.BLUE_ENERGY_STATIONS),
            // Tiger Stronghold
            Triple(4040f, 2760f, MapZone.TIGER_STRONGHOLD),
            Triple(4040f, 3040f, MapZone.TIGER_STRONGHOLD),
            Triple(4290f, 2900f, MapZone.TIGER_STRONGHOLD),
            // Green Forest (West)
            Triple(1120f, 2540f, MapZone.GREEN_FOREST),
            Triple(860f, 1640f, MapZone.GREEN_FOREST),
            Triple(1380f, 3420f, MapZone.GREEN_FOREST),
            Triple(980f, 4080f, MapZone.GREEN_FOREST),
            Triple(1320f, 1140f, MapZone.GREEN_FOREST),
            Triple(680f, 2920f, MapZone.GREEN_FOREST),
            // Desert Dunes (South & SE)
            Triple(4120f, 4560f, MapZone.DESERT_DUNES),
            Triple(3620f, 4820f, MapZone.DESERT_DUNES),
            Triple(4740f, 4720f, MapZone.DESERT_DUNES),
            Triple(2560f, 5080f, MapZone.DESERT_DUNES),
            Triple(4360f, 5140f, MapZone.DESERT_DUNES),
            // Ancient Ruins (NE & Far North)
            Triple(4160f, 1220f, MapZone.ANCIENT_RUINS),
            Triple(4660f, 1180f, MapZone.ANCIENT_RUINS),
            Triple(2900f, 840f, MapZone.ANCIENT_RUINS),
            Triple(3720f, 1080f, MapZone.ANCIENT_RUINS),
            Triple(4960f, 1920f, MapZone.ANCIENT_RUINS),
        )
        chestCoords.forEachIndexed { i, (cx, cy, zone) ->
            chests += LootChest("chest_$i", cx, cy, zone, glowPhase = i * 0.7f)
        }

        // Upgrade Benches across the map
        benches += UpgradeBench("bench_castle", PIT_CENTER_X - 210f, PIT_CENTER_Y, MapZone.BLUE_WAVE_CASTLE)
        benches += UpgradeBench("bench_stadium", 2900f, 3980f, MapZone.WAVE_STADIUM)
        benches += UpgradeBench("bench_energy", 2900f, 1900f, MapZone.BLUE_ENERGY_STATIONS)
        benches += UpgradeBench("bench_tiger", 3800f, 2900f, MapZone.TIGER_STRONGHOLD)
        benches += UpgradeBench("bench_forest", 1220f, 2900f, MapZone.GREEN_FOREST)
        benches += UpgradeBench("bench_desert", 4340f, 4800f, MapZone.DESERT_DUNES)
        benches += UpgradeBench("bench_ruins", 4340f, 1340f, MapZone.ANCIENT_RUINS)
    }

    fun getZoneAt(x: Float, y: Float): MapZone {
        return when {
            x > 3780f && y in 2480f..3320f -> MapZone.TIGER_STRONGHOLD
            x in 2360f..3440f && y in 2360f..3440f -> MapZone.BLUE_WAVE_CASTLE
            x in 2380f..3420f && y in 3640f..4480f -> MapZone.WAVE_STADIUM
            x in 2360f..3440f && y in 1340f..2140f -> MapZone.BLUE_ENERGY_STATIONS
            x < 2080f -> MapZone.GREEN_FOREST
            y > 4160f -> MapZone.DESERT_DUNES
            y < 2160f || x > 4500f -> MapZone.ANCIENT_RUINS
            else -> MapZone.BLUE_WAVE_CASTLE
        }
    }

    fun alivePlayersCount(): Int = combatants.count { it.alive && it.kind != EntityKind.TIGER_BOSS }

    fun update(rawDt: Float) {
        if (!matchActive) return
        val dt = rawDt.coerceIn(0.001f, 0.05f)
        worldTime += dt
        renderVersion++

        // Decay screen shake, sky beam flash & FPV weapon kick/muzzle flash
        screenShake = max(0f, screenShake - dt * 28f)
        skyBeamFlash = max(0f, skyBeamFlash - dt * 1.1f)
        fpvRecoilKick = max(0f, fpvRecoilKick - dt * 5.8f)
        fpvMuzzleFlashTimer = max(0f, fpvMuzzleFlashTimer - dt)
        pickaxeSwingTimer = max(0f, pickaxeSwingTimer - dt)
        pickaxeCooldown = max(0f, pickaxeCooldown - dt)
        fpvTurnVelocity *= (1f - min(1f, dt * 12f))
        dustEmitTimer -= dt
        if (bannerTimer > 0f) {
            bannerTimer -= dt
            if (bannerTimer <= 0f) banner = null
        }
        if (feedbackFlashTimer > 0f) {
            feedbackFlashTimer -= dt
            if (feedbackFlashTimer <= 0f) feedbackFlashText = null
        }
        if (orbxFlashTimer > 0f) {
            orbxFlashTimer -= dt
            if (orbxFlashTimer <= 0f) orbxFlashText = null
        }
        if (fireworkCooldown > 0f) fireworkCooldown -= dt

        // Update active quiz timer (works in both warm-up lobby and match!)
        activeQuiz?.let { quiz ->
            val nextTime = quiz.timeRemaining - dt
            if (nextTime <= 0f) {
                handleQuizTimeout(quiz)
            } else {
                activeQuiz = quiz.copy(timeRemaining = nextTime)
            }
        }

        // Handle Pre-Match Warm-Up Lobby, Sibertron Plane Flight & Parachute Skydiving phases
        when (matchPhase) {
            MatchPhase.PRE_MATCH_LOBBY -> {
                lobbyCountdown -= dt
                updateWarmupLobby(dt)
                updateEffects(dt)
                if (lobbyCountdown <= 0f) {
                    launchAircraftNow()
                }
                return
            }
            MatchPhase.AIRCRAFT_DROP -> {
                updateAircraftDrop(dt)
                updateEffects(dt)
                return
            }
            MatchPhase.SKYDIVING -> {
                updateSkydiving(dt)
                updateEffects(dt)
                return
            }
            MatchPhase.PLAYING -> Unit
        }

        // Battle Royale storm & supply drops (disabled in sealed Indoor Team Arena!)
        if (gameMode == GameMode.BATTLE_ROYALE) {
            if (stormRadius > 420f) {
                stormRadius = max(420f, stormRadius - dt * 11f)
            }

            // Periodic random Science Loot Chest Supply Drops across the biomes!
            supplyDropTimer -= dt
            if (supplyDropTimer <= 0f) {
                supplyDropTimer = 32f
                val angle = Random.nextFloat() * (2f * PI.toFloat())
                val dist = Random.nextFloat() * (stormRadius * 0.65f)
                val dx = (stormCenterX + cos(angle) * dist).coerceIn(320f, WORLD_SIZE - 320f)
                val dy = (stormCenterY + sin(angle) * dist).coerceIn(320f, WORLD_SIZE - 320f)
                val dropZone = getZoneAt(dx, dy)
                chests += LootChest(
                    id = "supply_${nextId++}",
                    x = dx,
                    y = dy,
                    zone = dropZone,
                    isSupplyDrop = true,
                )
                spawnLightningRing(dx, dy, 160f, KaosElectricCyan)
                showBanner("هبط صندوق علوم نادر في ${dropZone.labelAr}!", KaosGoldBright)
            }

            // Update Mythic Hammer Fusion countdown!
            if (isFusing) {
                fusionTimeRemaining -= dt
                if (Random.nextFloat() < 0.25f) {
                    player?.let { p -> spawnParticle(p.x + Random.nextFloat() * 60 - 30, p.y + Random.nextFloat() * 60 - 30, 0f, -90f, 0.45f, 6f, KaosElectricCyan) }
                }
                if (fusionTimeRemaining <= 0f) {
                    completeMythicFusion()
                }
            }

            // Check Blue Wave Castle Lightning Pit Barrier opening when <= 5 players remain!
            if (!pitBarrierOpen && alivePlayersCount() <= 5) {
                pitBarrierOpen = true
                droppedHammers.firstOrNull { it.isBlue }?.available = true
                screenShake = 14f
                spawnLightningRing(PIT_CENTER_X, PIT_CENTER_Y, 180f, KaosElectricCyan)
                spawnBurst(PIT_CENTER_X, PIT_CENTER_Y, 32, KaosElectricCyan, 260f)
                showBanner("انفتح حاجز حفرة الصواعق! اسرع لالتقاط المطرقة الزرقاء!", KaosElectricCyan)
            }
        } else {
            // Team Arena countdown timer, respawns & quiz chest respawns
            teamMatchTimeRemaining = max(0f, teamMatchTimeRemaining - dt)
            combatants.forEach { c ->
                if (!c.alive && c.respawnTimer > 0f) {
                    c.respawnTimer = max(0f, c.respawnTimer - dt)
                    if (c.respawnTimer <= 0f) {
                        respawnTeamCombatant(c)
                    }
                }
            }
            if (chestRespawnTimers.isNotEmpty()) {
                val iterator = chestRespawnTimers.iterator()
                while (iterator.hasNext()) {
                    val entry = iterator.next()
                    val nextTime = entry.value - dt
                    if (nextTime <= 0f) {
                        chests.firstOrNull { it.id == entry.key }?.let { ch ->
                            ch.opened = false
                            spawnBurst(ch.x, ch.y, 12, if (ch.isSupplyDrop) KaosElectricCyan else KaosGoldBright, 150f)
                        }
                        iterator.remove()
                    } else {
                        entry.setValue(nextTime)
                    }
                }
            }
        }

        // Update chests glow & bench cooldowns
        chests.forEach { it.glowPhase += dt * 3f }
        benches.forEach { if (it.cooldownTimer > 0f) it.cooldownTimer -= dt }

        // Update combatants
        val p = player
        combatants.forEach { entity ->
            if (!entity.alive) return@forEach
            if (entity.fireCooldown > 0f) entity.fireCooldown -= dt
            if (entity.stealthTimer > 0f) entity.stealthTimer -= dt
            if (entity.freezeTimer > 0f) entity.freezeTimer -= dt
            if (entity.speedBoostTimer > 0f) entity.speedBoostTimer -= dt
            if (entity.energyShieldTimer > 0f) entity.energyShieldTimer -= dt
            if (entity.reductionShieldTimer > 0f) entity.reductionShieldTimer -= dt
            if (entity.hitFlashTimer > 0f) entity.hitFlashTimer -= dt
            if (entity.swingAnimTimer > 0f) entity.swingAnimTimer -= dt
            if (entity.jumpCooldown > 0f) entity.jumpCooldown = max(0f, entity.jumpCooldown - dt)
            if (entity.dashCooldown > 0f) entity.dashCooldown = max(0f, entity.dashCooldown - dt)
            if (entity.dashTimer > 0f) entity.dashTimer = max(0f, entity.dashTimer - dt)
            if (entity.xrayTimer > 0f) entity.xrayTimer = max(0f, entity.xrayTimer - dt)
            if (entity.doubleFireTimer > 0f) entity.doubleFireTimer = max(0f, entity.doubleFireTimer - dt)
            if (entity.reloadTimer > 0f) {
                entity.reloadTimer = max(0f, entity.reloadTimer - dt)
                if (entity.reloadTimer <= 0f) {
                    val w = entity.activeWeapon
                    if (w.type.maxAmmo > 0) {
                        w.ammo = w.type.maxAmmo
                        if (entity.kind == EntityKind.PLAYER) {
                            flashFeedback("تم التلقيم الكامل!")
                        }
                    }
                }
            }
            if (entity.kind == EntityKind.PLAYER) {
                if (entity.isChargingFocus && entity.xrayTimer <= 0f) {
                    entity.focusEnergy = min(100f, entity.focusEnergy + dt * 46f)
                    if (Random.nextFloat() < 0.55f) {
                        val a = Random.nextFloat() * (2f * PI).toFloat()
                        spawnParticle(
                            entity.x + cos(a) * 34f,
                            entity.y + sin(a) * 34f,
                            -cos(a) * 40f,
                            -sin(a) * 40f,
                            0.28f,
                            5f,
                            if (Random.nextBoolean()) KaosElectricCyan else KaosGoldBright,
                        )
                    }
                    if (entity.focusEnergy >= 100f) {
                        entity.isChargingFocus = false
                        activateFocusPower(entity)
                    }
                } else if (entity.doubleFireTimer <= 0f && entity.xrayTimer <= 0f) {
                    entity.focusEnergy = min(100f, entity.focusEnergy + dt * 4.5f)
                }
            }
            if (entity.jumpTimer > 0f) {
                entity.jumpTimer = max(0f, entity.jumpTimer - dt)
                val progress = 1f - (entity.jumpTimer / entity.jumpDuration.coerceAtLeast(0.01f))
                entity.jumpHeight = (4f * progress * (1f - progress)).coerceIn(0f, 1f)
                if (entity.jumpTimer <= 0f) {
                    entity.jumpHeight = 0f
                    entity.jumpCooldown = 0.35f
                    spawnBurst(entity.x, entity.y + 16f, 6, Color(0xFFD6E4F0), 95f)
                }
            }
            if (entity.burstRemaining > 0) {
                entity.burstTimer -= dt
                if (entity.burstTimer <= 0f) {
                    entity.burstRemaining -= 1
                    entity.burstTimer = 0.085f
                    fireSingleShot(entity, entity.activeWeapon, consumeCooldown = false)
                }
            }
            if (entity.mythicPowerTimer > 0f) {
                entity.mythicPowerTimer -= dt
                if (Random.nextFloat() < 0.4f) {
                    spawnParticle(
                        entity.x + (Random.nextFloat() - 0.5f) * 44f,
                        entity.y + (Random.nextFloat() - 0.5f) * 44f,
                        (Random.nextFloat() - 0.5f) * 80f,
                        -120f,
                        0.4f,
                        5f,
                        if (Random.nextBoolean()) KaosElectricCyan else KaosGoldBright,
                    )
                }
            }

            // Blue Energy Stations grant speed boost!
            for (tower in energyTowers) {
                if (hypot(entity.x - tower.x, entity.y - tower.y) < 130f) {
                    entity.speedBoostTimer = max(entity.speedBoostTimer, 2.2f)
                }
            }

            // Auto-pickup legendary center Minigun if player runs right over the pedestal!
            if (entity.kind == EntityKind.PLAYER && centerMinigun.available) {
                if (hypot(entity.x - centerMinigun.x, entity.y - centerMinigun.y) < entity.radius + 42f) {
                    grantCenterMinigun(entity)
                }
            }

            // Auto-pickup dropped hammers if entity walks near them (Battle Royale only)
            if (gameMode != GameMode.TEAM_ARENA) {
                droppedHammers.forEach { hammer ->
                    if (hammer.available && entity.kind != EntityKind.TIGER_BOSS) {
                        if (hypot(entity.x - hammer.x, entity.y - hammer.y) < entity.radius + 38f) {
                            hammer.available = false
                            if (hammer.isBlue) {
                                entity.hasBlueHammer = true
                                showBanner("${entity.name} رفع المطرقة الزرقاء!", KaosElectricCyan)
                                spawnLightningRing(entity.x, entity.y, 160f, KaosElectricCyan)
                            } else {
                                entity.hasBlackHammer = true
                                showBanner("${entity.name} حصل على المطرقة السوداء!", KaosTigerYellow)
                                spawnBurst(entity.x, entity.y, 26, KaosTigerYellow, 220f)
                            }
                            floatingTexts += FloatingText(entity.x, entity.y - 42f, if (hammer.isBlue) "المطرقة الزرقاء!" else "المطرقة السوداء!", if (hammer.isBlue) KaosElectricCyan else KaosTigerYellow, 1.6f, scale = 1.3f)
                        }
                    }
                }
            }

            if (entity.freezeTimer > 0f) {
                entity.vx = 0f
                entity.vy = 0f
                return@forEach
            }

            if (entity.kind == EntityKind.PLAYER) {
                updatePlayer(entity, dt)
            } else if (entity.kind == EntityKind.BOT) {
                updateBot(entity, dt)
            } else {
                updateBoss(entity, dt)
            }
        }

        // Storm damage tick (Battle Royale only)
        if (gameMode == GameMode.BATTLE_ROYALE) {
            stormTickTimer += dt
            if (stormTickTimer >= 0.85f) {
                stormTickTimer = 0f
                combatants.forEach { c ->
                    if (c.alive && c.kind != EntityKind.TIGER_BOSS) {
                        val d = hypot(c.x - stormCenterX, c.y - stormCenterY)
                        if (d > stormRadius) {
                            applyDamage(c, 5f, null, KaosElectricCyan)
                        }
                    }
                }
            }
        }

        updateProjectiles(dt)
        updateMines(dt)
        updateEffects(dt)

        // Smooth camera follow (with optical look-ahead when aiming Rifle Scope!)
        p?.let {
            val isScopeWeapon = it.activeWeapon.type == WeaponType.BURST_AR || it.activeWeapon.type == WeaponType.SILENT_SNIPER
            val lookAhead = if (isScopeWeapon && (manualAimActive || isFiring)) 88f else 0f
            val targetCamX = it.x + cos(it.angle) * lookAhead
            val targetCamY = it.y + sin(it.angle) * lookAhead
            cameraX += (targetCamX - cameraX) * min(1f, dt * 8.5f)
            cameraY += (targetCamY - cameraY) * min(1f, dt * 8.5f)
        }

        // Check win / lose conditions
        if (gameMode == GameMode.TEAM_ARENA) {
            if (blueScore >= teamTargetScore) {
                finishMatch(isVictory = true, rank = 1)
            } else if (redScore >= teamTargetScore) {
                finishMatch(isVictory = false, rank = 2)
            } else if (teamMatchTimeRemaining <= 0f) {
                val won = blueScore >= redScore
                finishMatch(isVictory = won, rank = if (won) 1 else 2)
            }
        } else {
            if (p != null && !p.alive) {
                finishMatch(isVictory = false, rank = alivePlayersCount() + 1)
            } else if (p != null && p.alive && alivePlayersCount() == 1) {
                finishMatch(isVictory = true, rank = 1)
            }
        }
    }

    private fun updatePlayer(p: Combatant, dt: Float) {
        val baseSpeed = 275f * p.heroClass.speedMultiplier
        val speedBoost = when {
            p.mythicPowerTimer > 0f -> 1.62f
            p.speedBoostTimer > 0f -> 1.36f
            else -> 1f
        }
        val stanceMultiplier = when {
            p.jumpTimer > 0f -> 1.18f
            p.isCrouching -> 0.64f
            else -> 1f
        }
        val speed = baseSpeed * speedBoost * stanceMultiplier
        val mag = hypot(moveInputX, moveInputY)
        if (cameraMode == CameraMode.FIRST_PERSON || cameraMode == CameraMode.THIRD_PERSON) {
            // Right stick horizontal turns camera smoothly while firing!
            val sens = playerSettings.lookSensitivity
            val signX = if (playerSettings.invertLookX) -1f else 1f
            if (manualAimActive && kotlin.math.abs(aimInputX) > 0.14f) {
                val turnSpeed = 2.65f * sens
                val delta = aimInputX * signX * turnSpeed * dt
                p.angle += delta
                fpvTurnVelocity = if (playerSettings.smoothLook) (fpvTurnVelocity * 0.6f) + (aimInputX * 0.4f) else aimInputX
            } else if (isFiring) {
                // Soft forward-cone auto-aim assist in FPS so mobile shooting feels super crisp!
                val assistRange = if (p.activeWeapon.type == WeaponType.LAST_BREATH_PISTOL) 900f else 720f
                val coneTarget = combatants.filter { it.alive && it.id != p.id && it.stealthTimer <= 0f }
                    .mapNotNull { t ->
                        val d = hypot(t.x - p.x, t.y - p.y)
                        if (d > assistRange) return@mapNotNull null
                        var diff = atan2(t.y - p.y, t.x - p.x) - p.angle
                        while (diff > PI) diff -= (2.0 * PI).toFloat()
                        while (diff < -PI) diff += (2.0 * PI).toFloat()
                        if (kotlin.math.abs(diff) < 0.42f) Pair(t, kotlin.math.abs(diff)) else null
                    }
                    .minByOrNull { it.second }?.first
                if (coneTarget != null) {
                    var diff = atan2(coneTarget.y - p.y, coneTarget.x - p.x) - p.angle
                    while (diff > PI) diff -= (2.0 * PI).toFloat()
                    while (diff < -PI) diff += (2.0 * PI).toFloat()
                    p.angle += diff * min(1f, dt * 8f)
                }
            }

            // Left stick moves forward/back (-moveInputY) and strafes left/right (moveInputX) relative to look angle!
            if (mag > 0.08f) {
                val fwdX = cos(p.angle)
                val fwdY = sin(p.angle)
                val rightX = -fwdY
                val rightY = fwdX
                val forwardAmt = -moveInputY / max(1f, mag)
                val strafeAmt = moveInputX / max(1f, mag)
                p.vx = (fwdX * forwardAmt + rightX * strafeAmt) * speed
                p.vy = (fwdY * forwardAmt + rightY * strafeAmt) * speed
            } else {
                p.vx = 0f
                p.vy = 0f
            }
        } else {
            if (mag > 0.08f) {
                val nx = moveInputX / max(1f, mag)
                val ny = moveInputY / max(1f, mag)
                p.vx = nx * speed
                p.vy = ny * speed
                if (!manualAimActive) {
                    p.angle = atan2(ny, nx)
                }
            } else {
                p.vx = 0f
                p.vy = 0f
            }

            if (manualAimActive && hypot(aimInputX, aimInputY) > 0.15f) {
                p.angle = atan2(aimInputY, aimInputX)
            } else if (isFiring) {
                val assistRange = if (p.activeWeapon.type == WeaponType.LAST_BREATH_PISTOL) 900f else 720f
                findNearestTarget(p, assistRange)?.let { target ->
                    p.angle = atan2(target.y - p.y, target.x - p.x)
                }
            }
        }

        if (p.dashTimer > 0f) {
            val dashSpeed = 920f
            p.vx = p.dashDirX * dashSpeed
            p.vy = p.dashDirY * dashSpeed
            if (Random.nextFloat() < 0.85f) {
                spawnParticle(
                    p.x + (Random.nextFloat() - 0.5f) * 18f,
                    p.y + (Random.nextFloat() - 0.5f) * 18f,
                    -p.dashDirX * 140f,
                    -p.dashDirY * 140f,
                    0.26f,
                    7.5f,
                    if (Random.nextBoolean()) KaosElectricCyan else KaosGoldBright,
                )
            }
        }

        moveWithCollisions(p, dt)

        // Emit subtle footstep dust / jetpack sparks while moving so motion always feels ultra-fluid!
        if (dustEmitTimer <= 0f && hypot(p.vx, p.vy) > 40f && p.jumpTimer <= 0f && p.dashTimer <= 0f) {
            dustEmitTimer = 0.09f
            val trailColor = if (p.backAccessory == BackAccessory.JET_THRUSTERS) KaosElectricCyan else Color(0xFFE2E8F0)
            spawnParticle(
                p.x - cos(p.angle) * 18f + (Random.nextFloat() - 0.5f) * 14f,
                p.y - sin(p.angle) * 18f + (Random.nextFloat() - 0.5f) * 14f,
                (Random.nextFloat() - 0.5f) * 35f,
                -15f - Random.nextFloat() * 20f,
                0.35f,
                if (p.backAccessory == BackAccessory.JET_THRUSTERS) 5f else 4f,
                trailColor,
            )
        }

        // Auto-clear non-blocking loot prompt if player walks far away
        if (pendingLootOffer != null && hypot(p.x - pendingLootX, p.y - pendingLootY) > 260f) {
            pendingLootOffer = null
        }

        // Shooting only when quiz or weapon swap modal isn't blocking
        if (isFiring && activeQuiz == null && pendingWeaponSwap == null && p.fireCooldown <= 0f) {
            fireWeapon(p)
        }
    }

    fun applyLookDelta(deltaYawRadians: Float, deltaPitchRadians: Float = 0f) {
        val p = player ?: return
        val sens = playerSettings.lookSensitivity
        val signX = if (playerSettings.invertLookX) -1f else 1f
        val signY = if (playerSettings.invertLookY) -1f else 1f
        val appliedYaw = deltaYawRadians * sens * signX
        val appliedPitch = deltaPitchRadians * sens * signY
        if (playerSettings.smoothLook) {
            p.angle += appliedYaw * 0.92f
            cameraPitch = (cameraPitch + appliedPitch * 0.85f).coerceIn(-0.65f, 0.65f)
            fpvTurnVelocity = (fpvTurnVelocity * 0.45f) + (appliedYaw * 12f).coerceIn(-1.4f, 1.4f) * 0.55f
        } else {
            p.angle += appliedYaw
            cameraPitch = (cameraPitch + appliedPitch).coerceIn(-0.65f, 0.65f)
            fpvTurnVelocity = (appliedYaw * 18f).coerceIn(-1.4f, 1.4f)
        }
    }

    fun updateSettings(settings: PlayerSettings) {
        this.playerSettings = settings
    }

    fun setEquippedSkin(skin: KaosSkin) {
        this.equippedSkin = skin
        player?.equippedSkin = skin
    }

    fun toggleCameraMode() {
        cameraMode = when (cameraMode) {
            CameraMode.FIRST_PERSON -> CameraMode.THIRD_PERSON
            CameraMode.THIRD_PERSON -> CameraMode.TOP_DOWN
            CameraMode.TOP_DOWN -> CameraMode.FIRST_PERSON
        }
        flashFeedback("تم التبديل إلى ${cameraMode.labelAr}!")
    }

    fun setBackAccessory(accessory: BackAccessory) {
        playerBackAccessory = accessory
        player?.backAccessory = accessory
    }

    // === WARM-UP LOBBY, SIBERTRON AIRCRAFT & PARACHUTE SKYDIVING ===

    fun startWarmupQuiz() {
        val p = player ?: return
        if (matchPhase != MatchPhase.PRE_MATCH_LOBBY || activeQuiz != null) return
        val q = nextQuestion()
        val time = (14f + p.heroClass.bonusQuizSeconds + difficulty.quizBonusSeconds).coerceAtLeast(8f)
        activeQuiz = ActiveQuiz(
            purpose = QuizPurpose.LOBBY_WARMUP,
            question = q,
            timeTotal = time,
            timeRemaining = time,
            correctCount = 0,
            requiredCount = 1,
        )
    }

    fun launchAircraftNow() {
        if (matchPhase != MatchPhase.PRE_MATCH_LOBBY) return
        activeQuiz = null
        matchPhase = MatchPhase.AIRCRAFT_DROP
        aircraftTimeRemaining = aircraftTotalDuration
        sibertronLine = "لتبدأ اللعبة ههههههه!"
        SoundEffects.playSibertronLaugh()

        // Pick a random straight flight path across the map (edge to opposite edge)
        val laneOffset = (Random.nextFloat() - 0.5f) * 1800f
        when (Random.nextInt(4)) {
            0 -> {
                aircraftStartX = 360f; aircraftStartY = (PIT_CENTER_Y + laneOffset).coerceIn(900f, WORLD_SIZE - 900f)
                aircraftEndX = WORLD_SIZE - 360f; aircraftEndY = (PIT_CENTER_Y - laneOffset * 0.6f).coerceIn(900f, WORLD_SIZE - 900f)
            }
            1 -> {
                aircraftStartX = WORLD_SIZE - 360f; aircraftStartY = (PIT_CENTER_Y + laneOffset).coerceIn(900f, WORLD_SIZE - 900f)
                aircraftEndX = 360f; aircraftEndY = (PIT_CENTER_Y - laneOffset * 0.6f).coerceIn(900f, WORLD_SIZE - 900f)
            }
            2 -> {
                aircraftStartX = (PIT_CENTER_X + laneOffset).coerceIn(900f, WORLD_SIZE - 900f); aircraftStartY = 360f
                aircraftEndX = (PIT_CENTER_X - laneOffset * 0.6f).coerceIn(900f, WORLD_SIZE - 900f); aircraftEndY = WORLD_SIZE - 360f
            }
            else -> {
                aircraftStartX = (PIT_CENTER_X + laneOffset).coerceIn(900f, WORLD_SIZE - 900f); aircraftStartY = WORLD_SIZE - 360f
                aircraftEndX = (PIT_CENTER_X - laneOffset * 0.6f).coerceIn(900f, WORLD_SIZE - 900f); aircraftEndY = 360f
            }
        }
        aircraftX = aircraftStartX
        aircraftY = aircraftStartY
        aircraftAngle = atan2(aircraftEndY - aircraftStartY, aircraftEndX - aircraftStartX)
        player?.let {
            it.x = aircraftX
            it.y = aircraftY
            it.angle = aircraftAngle
            it.weapons.clear()
        }
        cameraX = aircraftX
        cameraY = aircraftY
        showBanner("Sibertron: لتبدأ اللعبة ههههههه! اقفز متى شئت قبل آخر ثانية!", KaosGoldBright)
    }

    fun jumpFromAircraft() {
        if (matchPhase != MatchPhase.AIRCRAFT_DROP) return
        matchPhase = MatchPhase.SKYDIVING
        altitudeMeters = 180f
        parachuteDeployed = false
        parachuteHeld = false
        fallDamageAccum = 0f
        sibertronLine = ""
        player?.let {
            it.x = aircraftX
            it.y = aircraftY
            it.dropAltitude = 180f
            it.weapons.clear()
            spawnBurst(it.x, it.y, 16, KaosElectricCyan, 200f)
        }
        // Spawn other bots descending from above in the sky around the player!
        combatants.filter { it.kind == EntityKind.BOT && it.alive }.forEachIndexed { idx, bot ->
            val spreadAngle = idx * 0.88f + Random.nextFloat() * 0.4f
            val spreadDist = 110f + (idx % 4) * 140f
            bot.x = (aircraftX + cos(spreadAngle) * spreadDist).coerceIn(ISLAND_MARGIN + 120f, WORLD_SIZE - ISLAND_MARGIN - 120f)
            bot.y = (aircraftY + sin(spreadAngle) * spreadDist).coerceIn(ISLAND_MARGIN + 120f, WORLD_SIZE - ISLAND_MARGIN - 120f)
            bot.dropAltitude = 145f + Random.nextFloat() * 45f
            bot.dropParachuteOpen = false
            bot.aiTargetX = (bot.x + cos(spreadAngle) * 650f).coerceIn(ISLAND_MARGIN + 180f, WORLD_SIZE - ISLAND_MARGIN - 180f)
            bot.aiTargetY = (bot.y + sin(spreadAngle) * 650f).coerceIn(ISLAND_MARGIN + 180f, WORLD_SIZE - ISLAND_MARGIN - 180f)
        }
        SoundEffects.playParachutePop()
        showBanner("قفزت من الأعلى! وجّه بعصا الحركة للنزول في أي اتجاه!", KaosElectricCyan)
    }

    fun toggleSkydivingView() {
        isSkydivingTopView = !isSkydivingTopView
        flashFeedback(if (isSkydivingTopView) "منظور النزول: من الأعلى" else "منظور النزول: من داخل الشخصية")
    }

    fun toggleParachute() {
        if (matchPhase != MatchPhase.SKYDIVING) return
        if (!parachuteDeployed) {
            // Allow manual early opening too if player presses it
            parachuteDeployed = true
            parachuteHeld = true
            SoundEffects.playParachutePop()
            flashFeedback("تم فتح المظلة مبكراً!")
            return
        }
        parachuteHeld = !parachuteHeld
        if (parachuteHeld) {
            SoundEffects.playParachutePop()
            flashFeedback("أمسكت بالمظلة! هبوط آمن")
        } else {
            flashFeedback("تحذير! أفلتّ المظلة: كل متر يسحب 1 من الصحة!")
        }
    }

    private fun updateWarmupLobby(dt: Float) {
        val p = player ?: return
        chests.forEach { it.glowPhase += dt * 3f }
        // Player moves freely without fighting in the courtyard
        val prevFiring = isFiring
        isFiring = false
        updatePlayer(p, dt)
        isFiring = prevFiring

        // Friendly bots stroll nearby so the lobby feels alive
        combatants.forEach { bot ->
            if (!bot.alive || bot.kind != EntityKind.BOT) return@forEach
            bot.aiThinkTimer -= dt
            if (bot.aiThinkTimer <= 0f) {
                bot.aiThinkTimer = 1.6f + Random.nextFloat() * 1.4f
                val a = Random.nextFloat() * (2f * PI.toFloat())
                val d = 120f + Random.nextFloat() * 260f
                bot.aiTargetX = (PIT_CENTER_X + cos(a) * d).coerceIn(ISLAND_MARGIN + 80f, WORLD_SIZE - ISLAND_MARGIN - 80f)
                bot.aiTargetY = (PIT_CENTER_Y + sin(a) * d).coerceIn(ISLAND_MARGIN + 80f, WORLD_SIZE - ISLAND_MARGIN - 80f)
            }
            val dx = bot.aiTargetX - bot.x
            val dy = bot.aiTargetY - bot.y
            val dist = hypot(dx, dy)
            if (dist > 28f) {
                bot.vx = (dx / dist) * 105f
                bot.vy = (dy / dist) * 105f
                bot.angle = atan2(dy, dx)
                moveWithCollisions(bot, dt)
            }
        }
        cameraX += (p.x - cameraX) * min(1f, dt * 8f)
        cameraY += (p.y - cameraY) * min(1f, dt * 8f)
    }

    private fun updateAircraftDrop(dt: Float) {
        aircraftTimeRemaining = max(0f, aircraftTimeRemaining - dt)
        val progress = (1f - (aircraftTimeRemaining / aircraftTotalDuration)).coerceIn(0f, 1f)
        aircraftX = aircraftStartX + (aircraftEndX - aircraftStartX) * progress
        aircraftY = aircraftStartY + (aircraftEndY - aircraftStartY) * progress
        player?.let {
            it.x = aircraftX
            it.y = aircraftY
        }
        cameraX += (aircraftX - cameraX) * min(1f, dt * 10f)
        cameraY += (aircraftY - cameraY) * min(1f, dt * 10f)
        if (Random.nextFloat() < 0.6f) {
            spawnParticle(
                aircraftX - cos(aircraftAngle) * 44f,
                aircraftY - sin(aircraftAngle) * 44f,
                -cos(aircraftAngle) * 90f + (Random.nextFloat() - 0.5f) * 30f,
                -sin(aircraftAngle) * 90f + (Random.nextFloat() - 0.5f) * 30f,
                0.45f,
                7f,
                if (Random.nextBoolean()) KaosElectricCyan else KaosIceWhite,
            )
        }
        // Force-eject remaining passengers in the final second!
        if (aircraftTimeRemaining <= 1f) {
            flashFeedback("آخر ثانية! تم إنزال الجميع تلقائياً من Sibertron!")
            jumpFromAircraft()
        }
    }

    private fun updateSkydiving(dt: Float) {
        val p = player ?: return
        // Strong directional horizontal steering across the map while descending!
        val steerSpeed = if (parachuteDeployed && parachuteHeld) 430f else 480f
        val mag = hypot(moveInputX, moveInputY)
        if (mag > 0.08f) {
            if (!isSkydivingTopView && (cameraMode == CameraMode.FIRST_PERSON || cameraMode == CameraMode.THIRD_PERSON)) {
                val fwdX = cos(p.angle)
                val fwdY = sin(p.angle)
                val rightX = -fwdY
                val rightY = fwdX
                val f = -moveInputY / max(1f, mag)
                val r = moveInputX / max(1f, mag)
                p.vx = (fwdX * f + rightX * r) * steerSpeed
                p.vy = (fwdY * f + rightY * r) * steerSpeed
            } else {
                // Direct world-space compass steering (top-down aerial drop) so any direction flies smoothly!
                p.vx = (moveInputX / max(1f, mag)) * steerSpeed
                p.vy = (moveInputY / max(1f, mag)) * steerSpeed
                p.angle = atan2(p.vy, p.vx)
            }
        } else {
            // Gentle forward air drift so players feel genuinely moving through the sky even briefly between touches
            p.vx *= 0.90f
            p.vy *= 0.90f
        }
        p.x = (p.x + p.vx * dt).coerceIn(ISLAND_MARGIN + 40f, WORLD_SIZE - ISLAND_MARGIN - 40f)
        p.y = (p.y + p.vy * dt).coerceIn(ISLAND_MARGIN + 40f, WORLD_SIZE - ISLAND_MARGIN - 40f)
        p.dropAltitude = altitudeMeters
        cameraX += (p.x - cameraX) * min(1f, dt * 8f)
        cameraY += (p.y - cameraY) * min(1f, dt * 8f)

        // Vertical descent & auto-parachute at 100m
        val descentRate = when {
            !parachuteDeployed -> 28f
            parachuteHeld -> 14f
            else -> 40f // freefall after releasing parachute!
        }
        val deltaAlt = min(altitudeMeters, descentRate * dt)
        altitudeMeters = max(0f, altitudeMeters - deltaAlt)
        p.dropAltitude = altitudeMeters

        // Animate descending bot skydivers gliding toward their chosen directions!
        combatants.forEach { bot ->
            if (bot.kind != EntityKind.BOT || !bot.alive || bot.dropAltitude <= 0f) return@forEach
            val bRate = if (bot.dropParachuteOpen) 16f else 28f
            bot.dropAltitude = max(0f, bot.dropAltitude - bRate * dt)
            if (!bot.dropParachuteOpen && bot.dropAltitude <= 100f) {
                bot.dropParachuteOpen = true
            }
            val dx = bot.aiTargetX - bot.x
            val dy = bot.aiTargetY - bot.y
            val dist = hypot(dx, dy)
            if (dist > 20f) {
                val bSpeed = if (bot.dropParachuteOpen) 250f else 310f
                bot.vx = (dx / dist) * bSpeed
                bot.vy = (dy / dist) * bSpeed
                bot.angle = atan2(dy, dx)
                bot.x = (bot.x + bot.vx * dt).coerceIn(ISLAND_MARGIN + 60f, WORLD_SIZE - ISLAND_MARGIN - 60f)
                bot.y = (bot.y + bot.vy * dt).coerceIn(ISLAND_MARGIN + 60f, WORLD_SIZE - ISLAND_MARGIN - 60f)
            }
        }

        if (!parachuteDeployed && altitudeMeters <= 100f) {
            parachuteDeployed = true
            parachuteHeld = true
            SoundEffects.playParachutePop()
            spawnBurst(p.x, p.y, 18, KaosIceWhite, 160f)
            showBanner("فُتحت المظلة تلقائياً على ارتفاع 100م! يمكنك إفلاتها والعودة إليها!", KaosElectricCyan)
        }

        // Fall damage when player releases the parachute: 1 HP per meter fallen!
        if (parachuteDeployed && !parachuteHeld) {
            fallDamageAccum += deltaAlt
            val dmgInt = fallDamageAccum.toInt()
            if (dmgInt >= 1) {
                fallDamageAccum -= dmgInt
                p.hp = max(1f, p.hp - dmgInt.toFloat())
                p.hitFlashTimer = 0.1f
                floatingTexts += FloatingText(
                    p.x + (Random.nextFloat() - 0.5f) * 24f,
                    p.y - 36f,
                    "-$dmgInt",
                    KaosDangerRed,
                    0.55f,
                    scale = 1.05f,
                )
            }
        }

        // Touchdown: player lands completely EMPTY-HANDED (Unarmed) near Quiz Chests!
        if (altitudeMeters <= 0f) {
            matchPhase = MatchPhase.PLAYING
            parachuteDeployed = false
            parachuteHeld = false
            p.dropAltitude = 0f
            p.weapons.clear()
            p.activeWeaponIndex = 0
            combatants.forEach { it.dropAltitude = 0f; it.dropParachuteOpen = false }
            spawnBurst(p.x, p.y, 24, KaosGoldBright, 220f)
            shockwaves += ShockwaveRing(p.x, p.y, 14f, 120f, 0.45f, 0.45f, KaosElectricCyan)
            showBanner("هبطت بلا سلاح! اسرع إلى صناديق الأسئلة لتحصل على الأسلحة وORBX!", KaosGoldBright)
        }
    }

    fun reloadPlayerWeapon() {
        val p = player ?: return
        if (!p.alive || matchPhase != MatchPhase.PLAYING || activeQuiz != null) return
        val w = p.activeWeapon
        if (w.type == WeaponType.UNARMED || w.type.isConsumable || w.type.maxAmmo <= 0) return
        if (p.reloadTimer > 0f || w.ammo >= w.type.maxAmmo) return
        val duration = when (w.type) {
            WeaponType.LEGENDARY_MINIGUN -> 2.1f
            WeaponType.CLOSE_SHOTGUN, WeaponType.PUMP_SHOTGUN, WeaponType.TACTICAL_SHOTGUN -> 1.45f
            WeaponType.SILENT_SNIPER, WeaponType.PLASMA_CANNON -> 1.6f
            else -> 1.05f
        }
        p.reloadDuration = duration
        p.reloadTimer = duration
        p.burstRemaining = 0
        SoundEffects.playReloadClick()
        flashFeedback("جاري إعادة التلقيم...")
    }

    private fun updateBot(bot: Combatant, dt: Float) {
        bot.aiThinkTimer -= dt
        val distToStormEdge = hypot(bot.x - stormCenterX, bot.y - stormCenterY)
        val enemy = findNearestTarget(bot, 520f)
        val isUnarmedBot = bot.weapons.isEmpty()
        val nearbyChest = if (gameMode == GameMode.TEAM_ARENA && isUnarmedBot) {
            chests.filter { !it.opened }.minByOrNull { hypot(it.x - bot.x, it.y - bot.y) }
        } else {
            chests.firstOrNull { !it.opened && hypot(it.x - bot.x, it.y - bot.y) < 280f }
        }

        if (bot.aiThinkTimer <= 0f) {
            bot.aiThinkTimer = 0.7f + Random.nextFloat() * 0.9f
            bot.aiStrafeDir = if (Random.nextBoolean()) 1f else -1f
            when {
                gameMode == GameMode.BATTLE_ROYALE && distToStormEdge > stormRadius - 120f -> {
                    bot.aiTargetX = stormCenterX + (Random.nextFloat() - 0.5f) * 200f
                    bot.aiTargetY = stormCenterY + (Random.nextFloat() - 0.5f) * 200f
                }
                gameMode == GameMode.BATTLE_ROYALE && pitBarrierOpen && droppedHammers.any { it.isBlue && it.available } -> {
                    bot.aiTargetX = PIT_CENTER_X
                    bot.aiTargetY = PIT_CENTER_Y
                }
                nearbyChest != null && (isUnarmedBot || gameMode == GameMode.BATTLE_ROYALE || Random.nextFloat() < 0.55f) -> {
                    bot.aiTargetX = nearbyChest.x
                    bot.aiTargetY = nearbyChest.y
                }
                enemy != null -> {
                    bot.aiTargetX = enemy.x
                    bot.aiTargetY = enemy.y
                }
                gameMode == GameMode.TEAM_ARENA -> {
                    // Rally toward center atrium / enemy side inside the sealed arena
                    val pushX = if (bot.teamId == TeamId.BLUE) ARENA_CENTER_X + 260f else ARENA_CENTER_X - 260f
                    bot.aiTargetX = (pushX + (Random.nextFloat() - 0.5f) * 520f).coerceIn(ARENA_LEFT + 140f, ARENA_RIGHT - 140f)
                    bot.aiTargetY = (ARENA_CENTER_Y + (Random.nextFloat() - 0.5f) * 860f).coerceIn(ARENA_TOP + 120f, ARENA_BOTTOM - 120f)
                }
                else -> {
                    bot.aiTargetX = 550f + Random.nextFloat() * 4700f
                    bot.aiTargetY = 550f + Random.nextFloat() * 4700f
                }
            }
        }

        // Open chest automatically if reached
        if (nearbyChest != null && hypot(nearbyChest.x - bot.x, nearbyChest.y - bot.y) < 58f) {
            openChest(nearbyChest, bot)
        }

        val speed = 175f * difficulty.botSpeedMult * bot.heroClass.speedMultiplier * if (bot.speedBoostTimer > 0f) 1.3f else 1f
        if (enemy != null && !isUnarmedBot && distToStormEdge <= stormRadius - 80f) {
            val dx = enemy.x - bot.x
            val dy = enemy.y - bot.y
            val dist = hypot(dx, dy)
            bot.angle = atan2(dy, dx)
            val desiredDist = 240f
            val moveX = if (dist > desiredDist) dx / dist else -dx / dist * 0.3f
            val moveY = if (dist > desiredDist) dy / dist else -dy / dist * 0.3f
            val strafeX = -dy / max(1f, dist) * bot.aiStrafeDir * 0.6f
            val strafeY = dx / max(1f, dist) * bot.aiStrafeDir * 0.6f
            val vx = moveX + strafeX
            val vy = moveY + strafeY
            val m = max(0.01f, hypot(vx, vy))
            bot.vx = vx / m * speed
            bot.vy = vy / m * speed
            if (dist < 460f && bot.fireCooldown <= 0f) {
                fireWeapon(bot)
            }
        } else {
            val dx = bot.aiTargetX - bot.x
            val dy = bot.aiTargetY - bot.y
            val d = hypot(dx, dy)
            if (d > 24f) {
                bot.vx = dx / d * speed
                bot.vy = dy / d * speed
                bot.angle = atan2(dy, dx)
            } else {
                bot.vx = 0f
                bot.vy = 0f
            }
        }
        moveWithCollisions(bot, dt)
    }

    private fun updateBoss(b: Combatant, dt: Float) {
        val target = findNearestTarget(b, 540f)
        if (target != null) {
            val dx = target.x - b.x
            val dy = target.y - b.y
            val dist = hypot(dx, dy)
            b.angle = atan2(dy, dx)
            val speed = 135f * difficulty.botSpeedMult
            if (dist > 140f) {
                b.vx = dx / dist * speed
                b.vy = dy / dist * speed
            } else {
                b.vx = 0f
                b.vy = 0f
            }
            if (b.fireCooldown <= 0f && dist < 440f) {
                b.fireCooldown = (1.45f / difficulty.botSpeedMult).coerceIn(0.85f, 2.2f)
                val spread = if (b.hp < b.maxHp * 0.5f) 3 else 1
                for (i in 0 until spread) {
                    val offset = (i - (spread - 1) / 2f) * 0.24f
                    val a = b.angle + offset
                    projectiles += Projectile(
                        id = nextId++,
                        ownerId = b.id,
                        x = b.x + cos(a) * 38f,
                        y = b.y + sin(a) * 38f,
                        vx = cos(a) * 460f,
                        vy = sin(a) * 460f,
                        damage = 22f * difficulty.botDamageMult,
                        life = 1.25f,
                        color = KaosTigerYellow,
                        radius = 9f,
                        isExplosive = true,
                    )
                }
                spawnBurst(b.x + cos(b.angle) * 34f, b.y + sin(b.angle) * 34f, 6, KaosTigerYellow, 130f)
            }
        } else {
            // Return smoothly to Tiger Stronghold center
            val dx = TIGER_CENTER_X - b.x
            val dy = TIGER_CENTER_Y - b.y
            val d = hypot(dx, dy)
            if (d > 24f) {
                b.vx = dx / d * 95f * difficulty.botSpeedMult
                b.vy = dy / d * 95f * difficulty.botSpeedMult
                b.angle = atan2(dy, dx)
            } else {
                b.vx = 0f
                b.vy = 0f
            }
        }
        moveWithCollisions(b, dt)
        // Keep boss inside stronghold area
        b.x = b.x.coerceIn(3960f, 4400f)
        b.y = b.y.coerceIn(2680f, 3120f)
    }

    private fun moveWithCollisions(entity: Combatant, dt: Float) {
        val minX = if (gameMode == GameMode.TEAM_ARENA) ARENA_LEFT + entity.radius else ISLAND_MARGIN + entity.radius
        val maxX = if (gameMode == GameMode.TEAM_ARENA) ARENA_RIGHT - entity.radius else WORLD_SIZE - ISLAND_MARGIN - entity.radius
        val minY = if (gameMode == GameMode.TEAM_ARENA) ARENA_TOP + entity.radius else ISLAND_MARGIN + entity.radius
        val maxY = if (gameMode == GameMode.TEAM_ARENA) ARENA_BOTTOM - entity.radius else WORLD_SIZE - ISLAND_MARGIN - entity.radius
        val nextX = (entity.x + entity.vx * dt).coerceIn(minX, maxX)
        val nextY = (entity.y + entity.vy * dt).coerceIn(minY, maxY)

        var resolvedX = nextX
        var resolvedY = entity.y
        for (w in walls) {
            if (circleIntersectsRect(resolvedX, resolvedY, entity.radius, w)) {
                resolvedX = entity.x
                break
            }
        }
        resolvedY = nextY
        for (w in walls) {
            if (circleIntersectsRect(resolvedX, resolvedY, entity.radius, w)) {
                resolvedY = entity.y
                break
            }
        }
        entity.x = resolvedX
        entity.y = resolvedY
    }

    private fun circleIntersectsRect(cx: Float, cy: Float, r: Float, rect: WallRect): Boolean {
        val closestX = cx.coerceIn(rect.left, rect.right)
        val closestY = cy.coerceIn(rect.top, rect.bottom)
        val dx = cx - closestX
        val dy = cy - closestY
        return (dx * dx + dy * dy) < (r * r)
    }

    private fun fireWeapon(shooter: Combatant) {
        // Mythic Fused Hammer Superpower lightning blast!
        if (shooter.mythicPowerTimer > 0f) {
            shooter.fireCooldown = 0.28f
            val boltAngle = shooter.angle
            val endX = shooter.x + cos(boltAngle) * 620f
            val endY = shooter.y + sin(boltAngle) * 620f
            spawnLightningBolt(shooter.x, shooter.y, endX, endY, KaosElectricCyan, 6f)
            spawnLightningBolt(shooter.x, shooter.y, endX, endY, KaosGoldBright, 3f)
            projectiles += Projectile(
                id = nextId++,
                ownerId = shooter.id,
                x = shooter.x + cos(boltAngle) * 28f,
                y = shooter.y + sin(boltAngle) * 28f,
                vx = cos(boltAngle) * 1150f,
                vy = sin(boltAngle) * 1150f,
                damage = 55f,
                life = 0.65f,
                color = KaosElectricCyan,
                radius = 12f,
                isExplosive = true,
                isMythicLightning = true,
            )
            if (shooter.kind == EntityKind.PLAYER) screenShake = max(screenShake, 5f)
            triggerStadiumFireworksIfNear(shooter.x, shooter.y)
            return
        }

        val weapon = shooter.activeWeapon
        val type = weapon.type
        if (type == WeaponType.UNARMED) {
            if (shooter.kind == EntityKind.PLAYER) {
                flashFeedback("أنت بلا سلاح! افتح صندوق علوم لتحصل على سلاح!")
                shooter.fireCooldown = 0.45f
            }
            return
        }
        if (shooter.reloadTimer > 0f) {
            return
        }
        if (type.isConsumable) {
            if (shooter.kind == EntityKind.PLAYER) {
                useConsumableAtSlot(shooter, shooter.activeWeaponIndex)
            }
            return
        }

        if (type.burstCount > 1) {
            shooter.fireCooldown = 1f / type.fireRate
            shooter.burstRemaining = type.burstCount - 1
            shooter.burstTimer = 0.085f
            fireSingleShot(shooter, weapon, consumeCooldown = false)
            return
        }

        fireSingleShot(shooter, weapon, consumeCooldown = true)
    }

    private fun fireSingleShot(shooter: Combatant, weapon: WeaponInstance, consumeCooldown: Boolean) {
        val type = weapon.type
        if (type == WeaponType.UNARMED) return
        val doubleFire = shooter.doubleFireTimer > 0f
        if (consumeCooldown) {
            val baseCd = 1f / type.fireRate
            shooter.fireCooldown = if (doubleFire) baseCd * 0.55f else baseCd
        }
        if (shooter.kind == EntityKind.PLAYER) {
            fpvRecoilKick = if (type == WeaponType.PUMP_SHOTGUN || type == WeaponType.SILENT_SNIPER) 1.0f else 0.62f
            fpvMuzzleFlashTimer = 0.09f
        }

        if (type.maxAmmo != -1) {
            if (weapon.ammo <= 0) {
                if (shooter.kind == EntityKind.PLAYER) {
                    reloadPlayerWeapon()
                } else {
                    weapon.ammo = type.maxAmmo
                    shooter.fireCooldown = 0.6f
                }
                shooter.burstRemaining = 0
                return
            }
            weapon.ammo -= 1
        }

        val isGold = shooter.hasGoldenSkin || weapon.rarity == WeaponRarity.LEGENDARY
        val bulletColor = if (isGold) KaosGoldBright else weapon.rarity.color

        if (type.isMine) {
            mines += PlacedMine(
                id = nextId++,
                ownerId = shooter.id,
                x = shooter.x - cos(shooter.angle) * 18f,
                y = shooter.y - sin(shooter.angle) * 18f,
                damage = weapon.effectiveDamage,
            )
            floatingTexts += FloatingText(shooter.x, shooter.y - 30f, "تم زرع لغم!", KaosGold, 0.9f)
            return
        }

        // Crouched stance grants crisp tighter spread; Double Fire fires twin rounds at x2 damage!
        val crouchSpreadMult = if (shooter.isCrouching) 0.45f else 1f
        val isClutchPistol = type == WeaponType.LAST_BREATH_PISTOL
        val isClutchLowHp = isClutchPistol && (shooter.hp <= shooter.maxHp * 0.45f || alivePlayersCount() <= 3)
        val clutchMult = if (isClutchLowHp) 1.35f else 1f
        val doubleDmgMult = if (doubleFire) 2.0f else 1f
        val shotsToEmit = if (doubleFire && !type.isExplosive) 2 else 1
        val diffDmgMult = if (shooter.kind != EntityKind.PLAYER) difficulty.botDamageMult else 1f
        val finalDamage = weapon.effectiveDamage * clutchMult * doubleDmgMult * diffDmgMult

        val isLaserBow = type == WeaponType.LASER_BOW
        val isPlasma = type == WeaponType.PLASMA_CANNON
        val isElectric = type == WeaponType.ELECTRIC_AR
        val isMinigun = type == WeaponType.LEGENDARY_MINIGUN
        val isShotgun = type == WeaponType.CLOSE_SHOTGUN || type == WeaponType.PUMP_SHOTGUN || type == WeaponType.TACTICAL_SHOTGUN
        val isSmg = type == WeaponType.FAST_SMG || type == WeaponType.TACTICAL_SMG || type == WeaponType.MYTHIC_SMG || type == WeaponType.DRUM_GUN

        for (sIdx in 0 until shotsToEmit) {
            val sideOffset = if (shotsToEmit == 2) (sIdx - 0.5f) * 14f else 0f
            val perpX = -sin(shooter.angle) * sideOffset
            val perpY = cos(shooter.angle) * sideOffset
            for (i in 0 until type.pellets) {
                val spreadRad = ((Random.nextFloat() - 0.5f) * type.spreadDeg * crouchSpreadMult) * (PI / 180.0).toFloat()
                val a = shooter.angle + spreadRad
                val life = type.range / type.projectileSpeed
                val projColor = when {
                    isPlasma -> Color(0xFFC084FC)
                    isLaserBow -> KaosElectricCyan
                    isElectric -> Color(0xFF38BDF8)
                    isMinigun -> KaosGoldBright
                    isShotgun -> Color(0xFFF97316)
                    isSmg -> Color(0xFF22D3EE)
                    doubleFire -> KaosGoldBright
                    isClutchPistol -> Color(0xFFFFB703)
                    else -> bulletColor
                }
                projectiles += Projectile(
                    id = nextId++,
                    ownerId = shooter.id,
                    x = shooter.x + perpX + cos(a) * (shooter.radius + 8f),
                    y = shooter.y + perpY + sin(a) * (shooter.radius + 8f),
                    vx = cos(a) * type.projectileSpeed,
                    vy = sin(a) * type.projectileSpeed,
                    damage = finalDamage,
                    life = life,
                    color = projColor,
                    radius = when {
                        isPlasma -> 12f
                        type.isExplosive -> 8f
                        isMinigun -> 6.8f
                        isLaserBow || isElectric || type == WeaponType.SILENT_SNIPER || isClutchPistol -> 6.2f
                        isShotgun -> 5.2f
                        else -> 4.6f
                    },
                    isExplosive = type.isExplosive,
                    isGolden = isGold || doubleFire || isClutchPistol || isMinigun,
                    isPlasma = isPlasma,
                    isLaserArrow = isLaserBow,
                    isElectricBullet = isElectric,
                    isMinigunBullet = isMinigun,
                    isShotgunPellet = isShotgun,
                    isSmgBullet = isSmg,
                )
            }
        }
        // Distinctive muzzle flash & Electric AR barrel spark
        val muzzleX = shooter.x + cos(shooter.angle) * 32f
        val muzzleY = shooter.y + sin(shooter.angle) * 32f
        val flashCol = when {
            isElectric -> KaosElectricCyan
            isMinigun -> KaosGoldBright
            isShotgun -> Color(0xFFF97316)
            doubleFire -> KaosGoldBright
            else -> bulletColor
        }
        spawnBurst(muzzleX, muzzleY, if (isShotgun || isMinigun || doubleFire) 9 else 4, flashCol, if (isShotgun) 180f else 135f)
        if (isElectric && Random.nextFloat() < 0.45f) {
            spawnLightningBolt(
                muzzleX,
                muzzleY,
                muzzleX + cos(shooter.angle) * 65f,
                muzzleY + sin(shooter.angle) * 65f,
                KaosElectricCyan,
                3.0f,
            )
        }
        if (shooter.kind == EntityKind.PLAYER) {
            screenShake = max(
                screenShake,
                when {
                    type.isExplosive -> 5f
                    isShotgun -> 4.6f
                    isMinigun -> 3.0f
                    doubleFire -> 3.2f
                    else -> 1.8f
                },
            )
        }
        triggerStadiumFireworksIfNear(shooter.x, shooter.y)
    }

    private fun updateProjectiles(dt: Float) {
        val iterator = projectiles.iterator()
        while (iterator.hasNext()) {
            val proj = iterator.next()
            proj.x += proj.vx * dt
            proj.y += proj.vy * dt
            proj.life -= dt

            var hit = proj.life <= 0f
            // Wall hit
            if (!hit) {
                for (w in walls) {
                    if (proj.x in w.left..w.right && proj.y in w.top..w.bottom) {
                        hit = true
                        spawnBurst(proj.x, proj.y, 5, proj.color, 110f)
                        break
                    }
                }
            }

            // Combatant hit
            if (!hit) {
                val owner = combatants.firstOrNull { it.id == proj.ownerId }
                for (target in combatants) {
                    if (!target.alive || target.id == proj.ownerId) continue
                    if (owner != null && isFriendly(owner, target)) continue
                    if (target.stealthTimer > 0f) continue
                    val effectiveRadius = if (target.isCrouching) target.radius * 0.78f else target.radius
                    if (hypot(target.x - proj.x, target.y - proj.y) <= effectiveRadius + proj.radius) {
                        // Bullet-dodge invulnerability during fast Dash!
                        if (target.dashTimer > 0f) {
                            spawnBurst(proj.x, proj.y, 6, KaosElectricCyan, 140f)
                            floatingTexts += FloatingText(target.x, target.y - 36f, "تفادي!", KaosElectricCyan, 0.55f, scale = 0.95f)
                            continue
                        }
                        if (proj.isExplosive) {
                            detonateExplosion(proj.x, proj.y, 115f, proj.damage, owner, proj.color)
                        } else {
                            applyDamage(target, proj.damage, owner, proj.color)
                            if (proj.isElectricBullet) {
                                spawnLightningBolt(proj.x, proj.y, target.x, target.y, KaosElectricCyan, 3.2f)
                            }
                            if (owner?.kind == EntityKind.PLAYER) {
                                owner.focusEnergy = min(100f, owner.focusEnergy + 12f)
                                if (owner.activeWeapon.type == WeaponType.LAST_BREATH_PISTOL && proj.damage >= 42f) {
                                    floatingTexts += FloatingText(target.x, target.y - 46f, "إيم تاريخي!", KaosGoldBright, 0.9f, scale = 1.15f)
                                }
                            }
                        }
                        hit = true
                        break
                    }
                }
            } else if (proj.isExplosive) {
                val owner = combatants.firstOrNull { it.id == proj.ownerId }
                detonateExplosion(proj.x, proj.y, 110f, proj.damage * 0.85f, owner, proj.color)
            }

            if (hit) iterator.remove()
        }
    }

    private fun updateMines(dt: Float) {
        val it = mines.iterator()
        while (it.hasNext()) {
            val m = it.next()
            m.life -= dt
            if (m.armedTimer > 0f) {
                m.armedTimer -= dt
                continue
            }
            var exploded = m.life <= 0f
            if (!exploded) {
                for (c in combatants) {
                    val owner = combatants.firstOrNull { it.id == m.ownerId }
                    if (c.alive && c.id != m.ownerId && (owner == null || !isFriendly(owner, c)) && c.stealthTimer <= 0f && c.jumpTimer <= 0f) {
                        if (hypot(c.x - m.x, c.y - m.y) < c.radius + 36f) {
                            detonateExplosion(m.x, m.y, 130f, m.damage, owner, KaosDangerRed)
                            exploded = true
                            break
                        }
                    }
                }
            }
            if (exploded) it.remove()
        }
    }

    private fun detonateExplosion(x: Float, y: Float, radius: Float, damage: Float, owner: Combatant?, color: Color) {
        shockwaves += ShockwaveRing(x, y, 18f, radius * 1.3f, 0.48f, 0.48f, color)
        spawnBurst(x, y, 26, color, 280f)
        spawnBurst(x, y, 12, KaosGoldBright, 180f)
        if (player != null && hypot(player!!.x - x, player!!.y - y) < 850f) {
            screenShake = max(screenShake, 10f)
        }
        combatants.forEach { target ->
            if (target.alive && target.id != owner?.id && (owner == null || !isFriendly(owner, target))) {
                val d = hypot(target.x - x, target.y - y)
                if (d <= radius) {
                    val falloff = 1f - (d / radius) * 0.45f
                    applyDamage(target, damage * falloff, owner, color)
                }
            }
        }
    }

    private fun applyDamage(target: Combatant, rawAmount: Float, attacker: Combatant?, color: Color) {
        if (!target.alive) return
        // Energy Shield blocks 100% of bullets!
        if (target.energyShieldTimer > 0f) {
            spawnBurst(target.x, target.y, 6, KaosElectricCyan, 120f)
            floatingTexts += FloatingText(target.x, target.y - 32f, "درع كامل!", KaosElectricCyan, 0.7f)
            return
        }
        var dmg = rawAmount
        // Reduction Shield reduces damage by 75%!
        if (target.reductionShieldTimer > 0f) {
            dmg *= 0.25f
        }
        target.hitFlashTimer = 0.14f

        val absorbed = min(target.shield, dmg)
        target.shield -= absorbed
        val remaining = dmg - absorbed
        target.hp -= remaining

        spawnBurst(target.x, target.y, 6, color, 140f)
        floatingTexts += FloatingText(
            target.x + (Random.nextFloat() - 0.5f) * 20f,
            target.y - 26f,
            "-${dmg.toInt()}",
            if (target.kind == EntityKind.PLAYER) KaosDangerRed else color,
            0.75f,
        )

        if (target.hp <= 0f) {
            target.hp = 0f
            target.alive = false
            attacker?.let { it.kills += 1 }
            spawnBurst(target.x, target.y, 28, if (target.kind == EntityKind.TIGER_BOSS) KaosTigerYellow else KaosDangerRed, 280f)

            if (gameMode == GameMode.TEAM_ARENA) {
                if (target.teamId == TeamId.RED) {
                    blueScore += 1
                    floatingTexts += FloatingText(target.x, target.y - 48f, "+1 للأزرق!", KaosElectricCyan, 1.2f, scale = 1.25f)
                } else if (target.teamId == TeamId.BLUE) {
                    redScore += 1
                    floatingTexts += FloatingText(target.x, target.y - 48f, "+1 للأحمر!", KaosDangerRed, 1.2f, scale = 1.25f)
                }
                if (attacker?.kind == EntityKind.PLAYER) {
                    attacker.shield = min(attacker.maxShield, attacker.shield + 20f)
                }
                target.respawnTimer = 3.0f
                if (target.kind == EntityKind.PLAYER) {
                    showBanner("تم إقصاؤك! العودة خلال 3 ثوانٍ داخل قاعدة الفريق الأزرق", KaosDangerRed)
                }
            } else if (target.kind == EntityKind.TIGER_BOSS) {
                // Boss drops the Black Hammer!
                droppedHammers += DroppedHammer(isBlue = false, x = target.x, y = target.y, available = true)
                showBanner("سقط زعيم معقل النمور! التقط المطرقة السوداء!", KaosTigerYellow)
                screenShake = 14f
            } else {
                // Drop carried hammers on elimination
                if (target.hasBlueHammer) {
                    droppedHammers += DroppedHammer(isBlue = true, x = target.x - 20f, y = target.y, available = true)
                }
                if (target.hasBlackHammer) {
                    droppedHammers += DroppedHammer(isBlue = false, x = target.x + 20f, y = target.y, available = true)
                }
                if (attacker?.kind == EntityKind.PLAYER) {
                    floatingTexts += FloatingText(target.x, target.y - 48f, "إقصاء!", KaosGoldBright, 1.2f, scale = 1.3f)
                    attacker.shield = min(attacker.maxShield, attacker.shield + 20f)
                }
            }
        }
    }

    // === PLAYER INTERACTIONS ===

    fun tryOpenNearestChest() {
        val p = player ?: return
        if (activeQuiz != null) return
        val chest = chests.firstOrNull { !it.opened && hypot(it.x - p.x, it.y - p.y) < 105f } ?: return
        // Player answers a Science question to unlock rare weapons & shields!
        val q = QuestionBank.pickQuestion(selectedSubjects, semester, usedQuestionIds, difficulty)
        usedQuestionIds += q.id
        val time = (12f + p.heroClass.bonusQuizSeconds + difficulty.quizBonusSeconds).coerceAtLeast(6f)
        activeQuiz = ActiveQuiz(
            purpose = QuizPurpose.CHEST_SCIENCE,
            question = q,
            timeTotal = time,
            timeRemaining = time,
            correctCount = 0,
            requiredCount = 1,
            activeChestId = chest.id,
            doubleRewardActive = p.doubleRewardCharges > 0,
        )
    }

    private fun openChest(chest: LootChest, opener: Combatant, guaranteedRare: Boolean = false) {
        chest.opened = true
        if (gameMode == GameMode.TEAM_ARENA) {
            chestRespawnTimers[chest.id] = 10f
        }
        spawnBurst(chest.x, chest.y, 26, KaosGoldBright, 240f)
        shockwaves += ShockwaveRing(chest.x, chest.y, 16f, 125f, 0.42f, 0.42f, if (chest.isSupplyDrop) KaosElectricCyan else KaosGoldBright)

        val doubled = opener.kind == EntityKind.PLAYER && opener.doubleRewardCharges > 0
        if (doubled) {
            opener.doubleRewardCharges -= 1
            showBanner("تضاعفت مكافأة الصندوق! (×2)", KaosGold)
        }

        // Roll weapon or shield drop (ORBX Luck Boost greatly boosts Legendary/Mythic odds!)
        val useLuck = opener.kind == EntityKind.PLAYER && luckBoostActive
        if (useLuck) {
            luckBoostActive = false
            onConsumeLuckBoost?.invoke()
            flashFeedback("تم تفعيل حظ ORBX! فرصة مضاعفة للأسلحة الأسطورية!")
        }
        val rareLootPool = listOf(
            WeaponType.LEGENDARY_MINIGUN,
            WeaponType.ELECTRIC_AR,
            WeaponType.FAST_SMG,
            WeaponType.CLOSE_SHOTGUN,
            WeaponType.BURST_AR,
            WeaponType.LASER_BOW,
            WeaponType.PLASMA_CANNON,
            WeaponType.MYTHIC_SMG,
            WeaponType.INFINITY_SHIELD,
            WeaponType.BIG_SHIELD,
            WeaponType.SILENT_SNIPER,
            WeaponType.MEDKIT,
        )
        val pool = when {
            gameMode == GameMode.TEAM_ARENA && (guaranteedRare || chest.isSupplyDrop || useLuck) -> teamArenaRareFirearms
            gameMode == GameMode.TEAM_ARENA -> teamArenaFirearms
            opener.kind == EntityKind.PLAYER && (guaranteedRare || chest.isSupplyDrop || useLuck) -> rareLootPool
            opener.kind == EntityKind.PLAYER -> WeaponType.entries.filter { it != WeaponType.UNARMED }
            else -> WeaponType.entries.filter { !it.isConsumable && it != WeaponType.UNARMED }
        }
        val newType = pool[Random.nextInt(pool.size)]
        val roll = Random.nextFloat()
        val rarity = when {
            newType == WeaponType.INFINITY_SHIELD || newType == WeaponType.MYTHIC_SMG -> WeaponRarity.LEGENDARY
            useLuck && roll < 0.72f -> WeaponRarity.LEGENDARY
            useLuck -> WeaponRarity.EPIC
            (guaranteedRare || chest.isSupplyDrop) && roll < 0.40f -> WeaponRarity.LEGENDARY
            guaranteedRare || chest.isSupplyDrop -> WeaponRarity.EPIC
            doubled && roll < 0.45f -> WeaponRarity.LEGENDARY
            roll < 0.08f -> WeaponRarity.LEGENDARY
            roll < 0.24f -> WeaponRarity.EPIC
            roll < 0.52f -> WeaponRarity.RARE
            roll < 0.78f -> WeaponRarity.UNCOMMON
            else -> WeaponRarity.COMMON
        }
        val dropped = WeaponInstance(newType, rarity)
        if (opener.kind == EntityKind.PLAYER) {
            if (opener.weapons.isEmpty()) {
                // First weapon after unarmed landing equips immediately for crisp flow!
                opener.weapons.add(dropped)
                opener.activeWeaponIndex = 0
                flashFeedback("التقطت أول سلاح: ${newType.labelAr} (${rarity.labelAr})!")
            } else {
                // Ask player smoothly (non-blocking!) whether to take it or walk away!
                pendingLootOffer = dropped
                pendingLootX = chest.x
                pendingLootY = chest.y
            }
        } else if (opener.weapons.size < MAX_WEAPON_SLOTS) {
            opener.weapons.add(dropped)
            opener.activeWeaponIndex = opener.weapons.lastIndex
        } else {
            val weakestIdx = opener.weapons.indices.minByOrNull { opener.weapons[it].effectiveDamage } ?: 0
            if (dropped.effectiveDamage > opener.weapons[weakestIdx].effectiveDamage) {
                opener.weapons[weakestIdx] = dropped
            }
        }

        opener.shield = min(opener.maxShield, opener.shield + if (doubled) 50f else 25f)
        opener.hp = min(opener.maxHp, opener.hp + if (doubled) 40f else 18f)

        if (opener.kind == EntityKind.PLAYER) {
            floatingTexts += FloatingText(chest.x, chest.y - 36f, "${newType.labelAr} (${rarity.labelAr})", rarity.color, 1.4f, scale = 1.15f)
            // Roll Golden Mythic Skin lucky drop!
            val skinChance = if (doubled || useLuck) 0.30f else 0.14f
            if (!opener.hasGoldenSkin && Random.nextFloat() < skinChance) {
                opener.hasGoldenSkin = true
                goldenSkinWonThisMatch = true
                spawnBurst(opener.x, opener.y, 40, KaosGoldBright, 300f)
                showBanner("اللاعب ${opener.name} حصل على السكن الذهبي الأسطوري!", KaosGoldBright)
            }
            // Occasional extra support card!
            if (Random.nextFloat() < 0.4f) {
                val cardType = SupportCardType.entries[Random.nextInt(SupportCardType.entries.size)]
                cards[cardType] = (cards[cardType] ?: 0) + 1
            }
            // Drop rare ORBX coins (hard-capped at 10 per match!)
            if (guaranteedRare && orbxSpawnedInMap < orbxMaxInMap && Random.nextFloat() < 0.72f) {
                val dropCount = min(orbxMaxInMap - orbxSpawnedInMap, if (Random.nextFloat() < 0.4f) 2 else 1)
                if (dropCount > 0) {
                    grantOrbx(dropCount, chest.x, chest.y - 54f)
                }
            }
        }
    }

    private fun grantOrbx(amount: Int, fxX: Float, fxY: Float, customPrompt: String? = null) {
        if (amount <= 0) return
        orbxSpawnedInMap = min(orbxMaxInMap, orbxSpawnedInMap + amount)
        orbxThisMatch += amount
        orbxBalance += amount
        orbxFlashText = customPrompt ?: "+$amount ORBX COLLECTED!"
        orbxFlashTimer = 2.6f
        SoundEffects.playOrbxChime()
        spawnBurst(fxX, fxY, 16, Color(0xFF38BDF8), 210f)
        spawnBurst(fxX, fxY, 10, Color(0xFFEF4444), 170f)
        floatingTexts += FloatingText(fxX, fxY, "+$amount ORBX!", Color(0xFF38BDF8), 1.6f, scale = 1.3f)
        onOrbxEarned?.invoke(amount)
    }

    fun tryUseNearestUpgradeBench() {
        val p = player ?: return
        if (activeQuiz != null) return
        val bench = benches.firstOrNull { it.cooldownTimer <= 0f && hypot(it.x - p.x, it.y - p.y) < 105f } ?: return
        val q = nextQuestion()
        val time = (12f + p.heroClass.bonusQuizSeconds + difficulty.quizBonusSeconds).coerceAtLeast(6f)
        activeQuiz = ActiveQuiz(
            purpose = QuizPurpose.UPGRADE_BENCH,
            question = q,
            timeTotal = time,
            timeRemaining = time,
            correctCount = 0,
            requiredCount = 2,
            doubleRewardActive = p.doubleRewardCharges > 0,
        )
    }

    fun tryStartMythicFusion() {
        if (gameMode == GameMode.TEAM_ARENA) return
        val p = player ?: return
        if (!p.hasBlueHammer || !p.hasBlackHammer || isFusing || p.hasMythicHammer) return
        isFusing = true
        fusionTotalTime = 20f
        fusionTimeRemaining = 20f
        screenShake = 10f
        spawnLightningRing(p.x, p.y, 210f, KaosGoldBright)
        showBanner("بدأ الدمج الأسطوري! أجب بسرعة لتحصل على الدروع!", KaosGoldBright)
        launchFusionQuestion()
    }

    private fun launchFusionQuestion() {
        val p = player ?: return
        val q = nextQuestion()
        val time = (8f + p.heroClass.bonusQuizSeconds + difficulty.quizBonusSeconds).coerceAtLeast(6f)
        activeQuiz = ActiveQuiz(
            purpose = QuizPurpose.MYTHIC_FUSION,
            question = q,
            timeTotal = time,
            timeRemaining = time,
            requiredCount = 99,
        )
    }

    fun completeMythicFusion() {
        val p = player ?: return
        isFusing = false
        fusionTimeRemaining = 0f
        activeQuiz = null
        p.hasMythicHammer = true
        p.mythicPowerTimer = 30f
        p.energyShieldTimer = max(p.energyShieldTimer, 5f)
        p.shield = p.maxShield
        p.hp = p.maxHp
        p.focusEnergy = 100f
        p.xrayTimer = 14f
        p.doubleFireTimer = 14f
        mythicFusedThisMatch = true
        emitShockwave(p, maxRadius = 380f, damage = 90f, color = KaosGoldBright)

        // Dramatic sky light pillar & edge lightning strikes!
        skyBeamFlash = 1.6f
        screenShake = 22f
        val corners = listOf(
            Pair(ISLAND_MARGIN, ISLAND_MARGIN),
            Pair(WORLD_SIZE - ISLAND_MARGIN, ISLAND_MARGIN),
            Pair(ISLAND_MARGIN, WORLD_SIZE - ISLAND_MARGIN),
            Pair(WORLD_SIZE - ISLAND_MARGIN, WORLD_SIZE - ISLAND_MARGIN),
            Pair(ISLAND_MARGIN, PIT_CENTER_Y),
            Pair(WORLD_SIZE - ISLAND_MARGIN, PIT_CENTER_Y),
        )
        corners.forEach { (ex, ey) ->
            spawnLightningBolt(p.x, p.y, ex, ey, KaosElectricCyan, 8f)
            spawnLightningBolt(p.x, p.y, ex, ey, KaosGoldBright, 4f)
            spawnBurst(ex, ey, 16, KaosElectricCyan, 240f)
        }
        spawnBurst(p.x, p.y, 48, KaosGoldBright, 360f)
        showBanner("${p.name} دمج المطرقة الأسطورية! قوة الصواعق لمدة 30 ثانية!", KaosGoldBright)
    }

    fun useSupportCard(type: SupportCardType) {
        val count = cards[type] ?: 0
        if (count <= 0) return
        val p = player ?: return

        when (type) {
            SupportCardType.ELIMINATE_TWO -> {
                val quiz = activeQuiz ?: return
                if (quiz.eliminatedIndices.isNotEmpty()) return
                val wrong = (0..3).filter { it != quiz.question.correctIndex }.shuffled().take(2).toSet()
                activeQuiz = quiz.copy(eliminatedIndices = wrong)
                cards[type] = count - 1
                flashFeedback("تم حذف إجابتين!")
            }
            SupportCardType.FREEZE_ENEMY -> {
                if (activeQuiz != null) return
                val target = findNearestTarget(p, 700f) ?: run {
                    flashFeedback("لا يوجد خصم قريب!")
                    return
                }
                cards[type] = count - 1
                val q = nextQuestion()
                val time = (10f + p.heroClass.bonusQuizSeconds + difficulty.quizBonusSeconds).coerceAtLeast(6f)
                activeQuiz = ActiveQuiz(
                    purpose = QuizPurpose.FREEZE_ENEMY,
                    question = q,
                    timeTotal = time,
                    timeRemaining = time,
                    targetEnemyId = target.id,
                )
            }
            SupportCardType.DOUBLE_REWARD -> {
                p.doubleRewardCharges += 1
                cards[type] = count - 1
                floatingTexts += FloatingText(p.x, p.y - 38f, "مضاعفة المكافأة ×2!", KaosGold, 1.2f, scale = 1.2f)
                flashFeedback("بطاقة مضاعفة المكافأة مفعّلة!")
            }
        }
    }

    fun submitQuizAnswer(selectedIndex: Int) {
        val quiz = activeQuiz ?: return
        val p = player ?: return
        val isCorrect = selectedIndex == quiz.question.correctIndex
        val isClose = !isCorrect && selectedIndex == quiz.question.closeIndex

        if (isCorrect) {
            correctAnswersCount += 1
            p.focusEnergy = min(100f, p.focusEnergy + 28f)
            // Trigger Hero special quiz bonuses!
            if (p.heroClass.healOnAnswer > 0f) {
                p.hp = min(p.maxHp, p.hp + p.heroClass.healOnAnswer)
            }
            if (p.heroClass.stealthSecondsOnAnswer > 0f) {
                p.stealthTimer = p.heroClass.stealthSecondsOnAnswer
                floatingTexts += FloatingText(p.x, p.y - 46f, "اختفاء!", KaosElectricCyan, 1.2f)
            }
        }

        when (quiz.purpose) {
            QuizPurpose.UPGRADE_BENCH -> {
                if (isCorrect) {
                    val newCount = quiz.correctCount + 1
                    if (newCount >= quiz.requiredCount) {
                        val active = p.activeWeapon
                        val nextRarity = active.rarity.next()
                        val idx = p.activeWeaponIndex.coerceIn(0, p.weapons.lastIndex)
                        p.weapons[idx] = active.copy(
                            rarity = if (quiz.doubleRewardActive) nextRarity.next() else nextRarity,
                            ammo = active.type.maxAmmo,
                        )
                        if (quiz.doubleRewardActive && p.doubleRewardCharges > 0) p.doubleRewardCharges -= 1
                        benches.minByOrNull { hypot(it.x - p.x, it.y - p.y) }?.cooldownTimer = 6f
                        activeQuiz = null
                        spawnBurst(p.x, p.y, 26, p.activeWeapon.rarity.color, 240f)
                        flashFeedback("تمت الترقية إلى ${p.activeWeapon.rarity.labelAr}!")
                    } else {
                        val q = nextQuestion()
                        val time = 12f + p.heroClass.bonusQuizSeconds
                        activeQuiz = quiz.copy(
                            question = q,
                            timeTotal = time,
                            timeRemaining = time,
                            correctCount = newCount,
                            eliminatedIndices = emptySet(),
                        )
                        flashFeedback("ممتاز! بقي سؤال واحد للترقية!")
                    }
                } else {
                    activeQuiz = null
                    flashFeedback("إجابة خاطئة! حاول مجدداً")
                }
            }

            QuizPurpose.FREEZE_ENEMY -> {
                activeQuiz = null
                if (isCorrect) {
                    val enemy = combatants.firstOrNull { it.id == quiz.targetEnemyId }
                    if (enemy != null && enemy.alive) {
                        enemy.freezeTimer = 5f
                        spawnBurst(enemy.x, enemy.y, 22, KaosElectricCyan, 220f)
                        floatingTexts += FloatingText(enemy.x, enemy.y - 36f, "مجمّد!", KaosElectricCyan, 1.4f, scale = 1.25f)
                        flashFeedback("تم تجميد الخصم لمدة 5 ثوانٍ!")
                    }
                } else {
                    flashFeedback("لم ينجح التجميد!")
                }
            }

            QuizPurpose.MYTHIC_FUSION -> {
                when {
                    isCorrect -> {
                        p.energyShieldTimer = max(p.energyShieldTimer, 5.5f)
                        spawnBurst(p.x, p.y, 20, KaosElectricCyan, 200f)
                        flashFeedback("إجابة صحيحة! درع طاقة يحمي من الطلقات!")
                    }
                    isClose -> {
                        p.reductionShieldTimer = max(p.reductionShieldTimer, 5.5f)
                        fusionTimeRemaining = max(0f, fusionTimeRemaining - 5f)
                        spawnBurst(p.x, p.y, 18, KaosGold, 190f)
                        flashFeedback("إجابة قريبة! درع 75% ونقص 5 ثوانٍ!")
                    }
                    else -> {
                        flashFeedback("خطأ! استعد للسؤال التالي")
                    }
                }
                if (isFusing && fusionTimeRemaining > 0.5f) {
                    launchFusionQuestion()
                } else {
                    activeQuiz = null
                }
            }

            QuizPurpose.CHEST_SCIENCE -> {
                activeQuiz = null
                val chest = chests.firstOrNull { it.id == quiz.activeChestId && !it.opened }
                if (isCorrect && chest != null) {
                    openChest(chest, p, guaranteedRare = true)
                    p.shield = min(p.maxShield, p.shield + 35f)
                    flashFeedback("إجابة علمية صحيحة! حصلت على غنيمة نادرة ودرع!")
                } else if (isClose && chest != null) {
                    openChest(chest, p, guaranteedRare = false)
                    flashFeedback("إجابة قريبة! فُتح الصندوق!")
                } else {
                    flashFeedback("إجابة خاطئة! أعد المحاولة لفتح الصندوق")
                }
            }

            QuizPurpose.LOBBY_WARMUP -> {
                activeQuiz = null
                if (isCorrect) {
                    // +5 Shield EVEN ABOVE maxShield (stacks without clamping!)
                    p.shield += 5f
                    p.maxShield = max(p.maxShield, p.shield)
                    lobbyWarmupBonusShield += 5
                    spawnBurst(p.x, p.y, 16, KaosElectricCyan, 190f)
                    floatingTexts += FloatingText(p.x, p.y - 44f, "+5 درع إضافي!", KaosElectricCyan, 1.35f, scale = 1.25f)
                    flashFeedback("أحسنت! +5 درع زائد (الإجمالي: ${p.shield.toInt()})!")
                } else {
                    flashFeedback("إجابة غير صحيحة، حاول سؤالاً آخر قبل الإقلاع!")
                }
            }

            QuizPurpose.TEAM_ARENA_WEAPON -> {
                activeQuiz = null
                if (isCorrect || isClose) {
                    grantOrbx(20, p.x, p.y - 54f, "+20 ORBX!")
                    val pool = if (isCorrect) teamArenaRareFirearms else teamArenaFirearms
                    val gunType = pool[Random.nextInt(pool.size)]
                    val roll = Random.nextFloat()
                    val rarity = when {
                        isCorrect && roll < 0.42f -> WeaponRarity.LEGENDARY
                        isCorrect -> WeaponRarity.EPIC
                        roll < 0.55f -> WeaponRarity.RARE
                        else -> WeaponRarity.UNCOMMON
                    }
                    val weapon = WeaponInstance(gunType, rarity)
                    if (p.weapons.size < MAX_WEAPON_SLOTS) {
                        p.weapons.add(weapon)
                        p.activeWeaponIndex = p.weapons.lastIndex
                        floatingTexts += FloatingText(
                            p.x, p.y - 40f,
                            "${gunType.labelAr} (${rarity.labelAr})",
                            rarity.color,
                            1.45f,
                            scale = 1.15f,
                        )
                    } else {
                        pendingLootOffer = weapon
                        pendingLootX = p.x
                        pendingLootY = p.y
                    }
                    p.shield = min(p.maxShield, p.shield + if (isCorrect) 30f else 15f)
                    spawnBurst(p.x, p.y, 24, rarity.color, 220f)
                    flashFeedback(
                        if (isCorrect) "ممتاز! +20 ORBX وحصلت على ${gunType.labelAr}!"
                        else "قريبة! +20 ORBX وحصلت على ${gunType.labelAr}!"
                    )
                } else {
                    flashFeedback("إجابة خاطئة! اضغط (سؤال) للمحاولة مجدداً")
                }
            }
        }
    }

    fun startTeamArenaQuiz() {
        if (gameMode != GameMode.TEAM_ARENA || activeQuiz != null) return
        val p = player ?: return
        if (!p.alive || p.respawnTimer > 0f) return
        val q = QuestionBank.pickQuestion(selectedSubjects, semester, usedQuestionIds, difficulty)
        usedQuestionIds += q.id
        val time = 15f + p.heroClass.bonusQuizSeconds + difficulty.quizBonusSeconds
        activeQuiz = ActiveQuiz(
            purpose = QuizPurpose.TEAM_ARENA_WEAPON,
            question = q,
            timeTotal = time,
            timeRemaining = time,
            doubleRewardActive = p.doubleRewardCharges > 0,
        )
    }

    private fun handleQuizTimeout(quiz: ActiveQuiz) {
        if (quiz.purpose == QuizPurpose.MYTHIC_FUSION && isFusing) {
            flashFeedback("انتهى الوقت! سؤال جديد")
            launchFusionQuestion()
        } else {
            activeQuiz = null
            flashFeedback("انتهى الوقت!")
        }
    }

    fun selectWeaponSlot(index: Int) {
        val p = player ?: return
        if (index !in p.weapons.indices) return
        val item = p.weapons[index]
        if (item.type.isConsumable) {
            useConsumableAtSlot(p, index)
        } else {
            p.activeWeaponIndex = index
            p.burstRemaining = 0
        }
    }

    private fun useConsumableAtSlot(p: Combatant, index: Int) {
        if (index !in p.weapons.indices) return
        val item = p.weapons[index]
        val type = item.type
        if (!type.isConsumable) return

        val needsShield = type.shieldRestore > 0f && (p.shield < p.maxShield || type.grantsEnergyShieldSec > 0f)
        val needsHp = type.hpRestore > 0f && p.hp < p.maxHp
        if (!needsShield && !needsHp) {
            flashFeedback(if (type.hpRestore > 0f) "الصحة ممتلئة!" else "الدرع ممتلئ!")
            return
        }

        if (type.shieldRestore > 0f) {
            p.shield = min(p.maxShield, p.shield + type.shieldRestore)
        }
        if (type.hpRestore > 0f) {
            p.hp = min(p.maxHp, p.hp + type.hpRestore)
        }
        if (type.grantsEnergyShieldSec > 0f) {
            p.energyShieldTimer = max(p.energyShieldTimer, type.grantsEnergyShieldSec)
        }

        val fxColor = when {
            type.grantsEnergyShieldSec > 0f -> KaosElectricCyan
            type.hpRestore > 0f -> KaosEmerald
            else -> Color(0xFF38BDF8)
        }
        spawnBurst(p.x, p.y, 18, fxColor, 180f)
        floatingTexts += FloatingText(p.x, p.y - 42f, "تم استخدام ${type.labelAr}!", fxColor, 1.25f)
        flashFeedback("استخدمت ${type.labelAr}!")

        item.ammo -= 1
        if (item.ammo <= 0) {
            p.weapons.removeAt(index)
            if (p.weapons.isEmpty()) {
                p.weapons.add(WeaponInstance(WeaponType.LAST_BREATH_PISTOL, WeaponRarity.COMMON))
            }
            p.activeWeaponIndex = p.activeWeaponIndex.coerceIn(0, p.weapons.lastIndex)
        }
    }

    fun triggerPlayerJump() {
        val p = player ?: return
        if (!p.alive || p.freezeTimer > 0f || activeQuiz != null) return
        if (p.jumpTimer > 0f || p.jumpCooldown > 0f) return
        // Jumping automatically stands the player back up if crouched!
        p.isCrouching = false
        p.jumpDuration = 0.55f
        p.jumpTimer = p.jumpDuration
        p.jumpHeight = 0.01f
        spawnBurst(p.x, p.y + 18f, 8, KaosIceWhite, 120f)
    }

    fun triggerPlayerDash() {
        val p = player ?: return
        if (!p.alive || p.freezeTimer > 0f || activeQuiz != null) return
        if (p.dashCooldown > 0f || p.dashTimer > 0f) return
        val mag = hypot(moveInputX, moveInputY)
        if (cameraMode == CameraMode.FIRST_PERSON && mag > 0.08f) {
            val fwdX = cos(p.angle)
            val fwdY = sin(p.angle)
            val rightX = -fwdY
            val rightY = fwdX
            val f = -moveInputY / max(1f, mag)
            val r = moveInputX / max(1f, mag)
            val dx = fwdX * f + rightX * r
            val dy = fwdY * f + rightY * r
            val dm = max(0.01f, hypot(dx, dy))
            p.dashDirX = dx / dm
            p.dashDirY = dy / dm
        } else if (mag > 0.08f) {
            p.dashDirX = moveInputX / max(1f, mag)
            p.dashDirY = moveInputY / max(1f, mag)
        } else {
            p.dashDirX = cos(p.angle)
            p.dashDirY = sin(p.angle)
        }
        p.isCrouching = false
        p.dashTimer = 0.22f
        p.dashCooldown = 2.4f
        shockwaves += ShockwaveRing(p.x, p.y, 12f, 92f, 0.26f, 0.26f, KaosElectricCyan)
        spawnBurst(p.x, p.y, 14, KaosElectricCyan, 220f)
        floatingTexts += FloatingText(p.x, p.y - 34f, "اندفاع!", KaosElectricCyan, 0.65f)
    }

    fun swingPickaxe() {
        val p = player ?: return
        if (!p.alive || matchPhase != MatchPhase.PLAYING || activeQuiz != null || p.freezeTimer > 0f) return
        if (pickaxeCooldown > 0f) return
        pickaxeSwingTimer = 0.32f
        pickaxeCooldown = 0.36f
        p.swingAnimTimer = 0.32f
        screenShake = max(screenShake, 4.5f)
        val strikeX = p.x + cos(p.angle) * 58f
        val strikeY = p.y + sin(p.angle) * 58f
        spawnBurst(strikeX, strikeY, 10, pickaxeStyle.primaryColor, 180f)
        spawnBurst(strikeX, strikeY, 6, pickaxeStyle.accentColor, 130f)

        var hitAny = false
        val hitTargets = combatants.filter { c ->
            c.alive && c.id != p.id && !isFriendly(p, c) && hypot(c.x - p.x, c.y - p.y) <= 112f
        }
        hitTargets.forEach { target ->
            hitAny = true
            applyDamage(target, 32f, p, pickaxeStyle.primaryColor)
            val dx = target.x - p.x
            val dy = target.y - p.y
            val dist = max(1f, hypot(dx, dy))
            target.vx += (dx / dist) * 280f
            target.vy += (dy / dist) * 280f
            spawnBurst(target.x, target.y, 12, pickaxeStyle.accentColor, 210f)
        }
        if (hitAny) {
            floatingTexts += FloatingText(strikeX, strikeY - 22f, "كسر! -32", pickaxeStyle.accentColor, 0.72f)
            shockwaves += ShockwaveRing(strikeX, strikeY, 12f, 88f, 0.24f, 0.24f, pickaxeStyle.primaryColor)
        } else {
            floatingTexts += FloatingText(strikeX, strikeY - 20f, "بيكاكس!", pickaxeStyle.accentColor, 0.50f)
        }
    }

    fun tryPickupCenterMinigun() {
        if (gameMode == GameMode.TEAM_ARENA) return
        val p = player ?: return
        if (!centerMinigun.available) return
        if (hypot(p.x - centerMinigun.x, p.y - centerMinigun.y) < 130f) {
            grantCenterMinigun(p)
        }
    }

    private fun grantCenterMinigun(p: Combatant) {
        centerMinigun.available = false
        val minigun = WeaponInstance(WeaponType.LEGENDARY_MINIGUN, WeaponRarity.LEGENDARY)
        if (p.weapons.size < MAX_WEAPON_SLOTS) {
            p.weapons.add(minigun)
            p.activeWeaponIndex = p.weapons.lastIndex
        } else {
            p.weapons[p.activeWeaponIndex] = minigun
        }
        shockwaves += ShockwaveRing(centerMinigun.x, centerMinigun.y, 20f, 180f, 0.55f, 0.55f, KaosGoldBright)
        spawnLightningRing(centerMinigun.x, centerMinigun.y, 140f, KaosGoldBright)
        spawnBurst(centerMinigun.x, centerMinigun.y, 30, KaosGoldBright, 260f)
        showBanner("${p.name} التقط الميني جن الأسطوري من وسط الماب!", KaosGoldBright)
        screenShake = max(screenShake, 8f)
    }

    fun togglePlayerCrouch() {
        val p = player ?: return
        if (!p.alive || p.freezeTimer > 0f || activeQuiz != null) return
        if (p.jumpTimer > 0f) return
        p.isCrouching = !p.isCrouching
        flashFeedback(if (p.isCrouching) "وضعية الانحناء: حركة هادئة ودقة أعلى!" else "العودة للوقوف")
    }

    fun cycleWeapon() {
        val p = player ?: return
        val gunIndices = p.weapons.indices.filter { !p.weapons[it].type.isConsumable }
        if (gunIndices.isEmpty()) return
        val currentPos = gunIndices.indexOf(p.activeWeaponIndex)
        val nextIdx = gunIndices[(currentPos + 1) % gunIndices.size]
        p.activeWeaponIndex = nextIdx
        p.burstRemaining = 0
    }

    fun acceptLootOffer() {
        val p = player ?: return
        val offer = pendingLootOffer ?: return
        pendingLootOffer = null
        if (p.weapons.size < MAX_WEAPON_SLOTS) {
            p.weapons.add(offer)
            p.activeWeaponIndex = p.weapons.lastIndex
            floatingTexts += FloatingText(
                p.x, p.y - 40f,
                "أخذت: ${offer.type.labelAr} (${offer.rarity.labelAr})",
                offer.rarity.color,
                1.3f,
            )
            flashFeedback("تمت إضافة ${offer.type.labelAr} (${offer.rarity.labelAr}) لحقيبتك (${p.weapons.size}/$MAX_WEAPON_SLOTS)")
        } else {
            // Bag is full (5/5) -> open the 5-slot swap picker!
            pendingWeaponSwap = offer
            flashFeedback("الحقيبة ممتلئة (5/5)! اختر السلاح الذي تريد استبداله")
        }
    }

    fun declineLootOffer() {
        pendingLootOffer = null
    }

    fun confirmWeaponSwap(slotIndex: Int) {
        val p = player ?: return
        val incoming = pendingWeaponSwap ?: return
        if (slotIndex in p.weapons.indices) {
            val old = p.weapons[slotIndex]
            p.weapons[slotIndex] = incoming
            p.activeWeaponIndex = slotIndex
            floatingTexts += FloatingText(
                p.x, p.y - 40f,
                "تم التبديل: ${incoming.type.labelAr} (${incoming.rarity.labelAr})",
                incoming.rarity.color,
                1.4f,
            )
            flashFeedback("بدّلت ${old.type.labelAr} (${old.rarity.labelAr}) بـ ${incoming.type.labelAr} (${incoming.rarity.labelAr})")
        }
        pendingWeaponSwap = null
    }

    fun cancelWeaponSwap() {
        pendingWeaponSwap = null
    }

    fun tryPickupNearbyHammer() {
        if (gameMode == GameMode.TEAM_ARENA) return
        val p = player ?: return
        val hammer = droppedHammers.firstOrNull { it.available && hypot(it.x - p.x, it.y - p.y) < 110f } ?: return
        hammer.available = false
        if (hammer.isBlue) {
            p.hasBlueHammer = true
            showBanner("${p.name} رفع المطرقة الزرقاء!", KaosElectricCyan)
        } else {
            p.hasBlackHammer = true
            showBanner("${p.name} حصل على المطرقة السوداء!", KaosTigerYellow)
        }
    }

    private fun nextQuestion(): Question {
        val q = QuestionBank.pickQuestion(selectedSubjects, semester, usedQuestionIds, difficulty)
        usedQuestionIds += q.id
        if (usedQuestionIds.size > 60) usedQuestionIds.clear()
        return q
    }

    private fun findNearestTarget(source: Combatant, maxRange: Float): Combatant? {
        return combatants
            .filter { it.alive && it.id != source.id && it.stealthTimer <= 0f && !isFriendly(source, it) }
            .filter { !(source.kind == EntityKind.TIGER_BOSS && it.kind == EntityKind.TIGER_BOSS) }
            .filter { target ->
                val effectiveMax = if (source.kind != EntityKind.PLAYER && target.isCrouching) maxRange * 0.68f else maxRange
                hypot(target.x - source.x, target.y - source.y) <= effectiveMax
            }
            .minByOrNull { hypot(it.x - source.x, it.y - source.y) }
    }

    private fun triggerStadiumFireworksIfNear(x: Float, y: Float) {
        if (fireworkCooldown > 0f) return
        if (hypot(x - STADIUM_CENTER_X, y - STADIUM_CENTER_Y) < 480f) {
            fireworkCooldown = 0.65f
            repeat(2) {
                val fx = STADIUM_CENTER_X + (Random.nextFloat() - 0.5f) * 560f
                val fy = STADIUM_CENTER_Y - 180f + (Random.nextFloat() - 0.5f) * 160f
                val c = if (it % 2 == 0) KaosRoyalBlue else KaosIceWhite
                fireworks += FireworkBurst(fx, fy, 0.9f, 0.9f, c, 90f + Random.nextFloat() * 40f)
                spawnBurst(fx, fy, 14, c, 190f)
            }
        }
    }

    private fun updateEffects(dt: Float) {
        val pIt = particles.iterator()
        while (pIt.hasNext()) {
            val pt = pIt.next()
            pt.x += pt.vx * dt
            pt.y += pt.vy * dt
            pt.vx *= 0.94f
            pt.vy *= 0.94f
            pt.life -= dt
            if (pt.life <= 0f) pIt.remove()
        }

        val lIt = lightningBolts.iterator()
        while (lIt.hasNext()) {
            val l = lIt.next()
            l.life -= dt
            if (l.life <= 0f) lIt.remove()
        }

        val fIt = fireworks.iterator()
        while (fIt.hasNext()) {
            val f = fIt.next()
            f.life -= dt
            if (f.life <= 0f) fIt.remove()
        }

        val sIt = shockwaves.iterator()
        while (sIt.hasNext()) {
            val sw = sIt.next()
            sw.life -= dt
            val prog = 1f - (sw.life / sw.maxLife).coerceIn(0f, 1f)
            sw.radius = sw.maxRadius * prog
            if (sw.life <= 0f) sIt.remove()
        }

        val tIt = floatingTexts.iterator()
        while (tIt.hasNext()) {
            val t = tIt.next()
            t.y -= 36f * dt
            t.life -= dt
            if (t.life <= 0f) tIt.remove()
        }
    }

    fun setPlayerChargingFocus(charging: Boolean) {
        val p = player ?: return
        if (!p.alive || activeQuiz != null) {
            p.isChargingFocus = false
            return
        }
        if (charging && p.focusEnergy >= 100f) {
            activateFocusPower(p)
            return
        }
        p.isChargingFocus = charging
    }

    fun triggerFocusActivateOrChargeToggle() {
        val p = player ?: return
        if (!p.alive || activeQuiz != null) return
        if (p.focusEnergy >= 100f) {
            activateFocusPower(p)
        } else {
            p.isChargingFocus = !p.isChargingFocus
            if (p.isChargingFocus) {
                flashFeedback("جاري شحن الطاقة إلى 100%...")
            }
        }
    }

    private fun activateFocusPower(p: Combatant) {
        p.focusEnergy = 0f
        p.isChargingFocus = false
        val baseDur = if (p.hasMythicHammer) 12f else 9f
        p.xrayTimer = baseDur + xrayBonusSec
        p.doubleFireTimer = baseDur + doubleFireBonusSec
        val isHammerCharged = p.hasMythicHammer
        val swRadius = if (isHammerCharged) 360f else 220f
        val swDmg = if (isHammerCharged) 85f else 38f
        emitShockwave(p, swRadius, swDmg, if (isHammerCharged) KaosGoldBright else KaosElectricCyan)
        showBanner(
            if (isHammerCharged) "مطرقة مشحونة 100%! كشف الجدران + دبل طلق + موجة صادمة!"
            else "وضع التركيز 100%! إكس راي + دبل الطلق والضرر (×2)!",
            KaosElectricCyan,
        )
    }

    private fun emitShockwave(source: Combatant, maxRadius: Float, damage: Float, color: Color) {
        shockwaves += ShockwaveRing(
            x = source.x,
            y = source.y,
            radius = 24f,
            maxRadius = maxRadius,
            life = 0.65f,
            maxLife = 0.65f,
            color = color,
        )
        screenShake = max(screenShake, if (maxRadius > 300f) 18f else 10f)
        spawnLightningRing(source.x, source.y, maxRadius * 0.52f, color)
        spawnBurst(source.x, source.y, 26, color, 260f)

        // Shatter nearby enemy mines
        mines.removeAll { hypot(it.x - source.x, it.y - source.y) <= maxRadius }

        // Push back and damage enemies caught inside the Shockwave!
        combatants.forEach { target ->
            if (target.alive && target.id != source.id) {
                val dx = target.x - source.x
                val dy = target.y - source.y
                val d = hypot(dx, dy)
                if (d <= maxRadius && d > 0.1f) {
                    applyDamage(target, damage, source, color)
                    val push = 110f * (1f - d / maxRadius)
                    target.x = (target.x + (dx / d) * push).coerceIn(ISLAND_MARGIN + 30f, WORLD_SIZE - ISLAND_MARGIN - 30f)
                    target.y = (target.y + (dy / d) * push).coerceIn(ISLAND_MARGIN + 30f, WORLD_SIZE - ISLAND_MARGIN - 30f)
                }
            }
        }
    }

    private fun spawnParticle(x: Float, y: Float, vx: Float, vy: Float, life: Float, size: Float, color: Color) {
        if (particles.size > 220) return
        particles += Particle(x, y, vx, vy, life, life, size, color)
    }

    private fun spawnBurst(x: Float, y: Float, count: Int, color: Color, speed: Float) {
        repeat(count) {
            val a = Random.nextFloat() * (2f * PI).toFloat()
            val sp = (0.3f + Random.nextFloat() * 0.7f) * speed
            spawnParticle(x, y, cos(a) * sp, sin(a) * sp, 0.35f + Random.nextFloat() * 0.35f, 3.5f + Random.nextFloat() * 4.5f, color)
        }
    }

    private fun spawnLightningBolt(x1: Float, y1: Float, x2: Float, y2: Float, color: Color, width: Float) {
        val pts = mutableListOf<Pair<Float, Float>>()
        val steps = 8
        pts += Pair(x1, y1)
        for (i in 1 until steps) {
            val t = i.toFloat() / steps
            val jx = (Random.nextFloat() - 0.5f) * 38f
            val jy = (Random.nextFloat() - 0.5f) * 38f
            pts += Pair(x1 + (x2 - x1) * t + jx, y1 + (y2 - y1) * t + jy)
        }
        pts += Pair(x2, y2)
        lightningBolts += LightningBolt(pts, 0.38f, 0.38f, color, width)
    }

    private fun spawnLightningRing(cx: Float, cy: Float, radius: Float, color: Color) {
        for (i in 0 until 6) {
            val a1 = i * (PI / 3.0).toFloat()
            val a2 = (i + 1) * (PI / 3.0).toFloat()
            spawnLightningBolt(
                cx + cos(a1) * radius, cy + sin(a1) * radius,
                cx + cos(a2) * radius, cy + sin(a2) * radius,
                color, 5f
            )
        }
    }

    private fun showBanner(text: String, color: Color) {
        banner = BannerMessage(text = text, accentColor = color, id = nextId++)
        bannerTimer = 4.2f
    }

    private fun flashFeedback(text: String) {
        feedbackFlashText = text
        feedbackFlashTimer = 2.0f
    }

    private fun finishMatch(isVictory: Boolean, rank: Int) {
        if (!matchActive) return
        matchActive = false
        val p = player
        var victoryOrbx = 0
        if (isVictory) {
            victoryOrbx = 10
            orbxThisMatch += victoryOrbx
            orbxBalance += victoryOrbx
            onOrbxEarned?.invoke(victoryOrbx)
            SoundEffects.playVictoryFanfare()
            orbxFlashText = "VICTORY! YOU EARNED +10 ORBX"
            orbxFlashTimer = 4.0f
        }
        onMatchEnded?.invoke(
            MatchResult(
                isVictory = isVictory,
                rank = rank,
                totalPlayers = 10,
                kills = p?.kills ?: 0,
                correctAnswers = correctAnswersCount,
                mythicFused = mythicFusedThisMatch,
                goldenSkinWonThisMatch = goldenSkinWonThisMatch,
                orbxEarned = orbxThisMatch,
                gameMode = gameMode,
                blueScore = blueScore,
                redScore = redScore,
                arenaMap = arenaMap,
            )
        )
    }

    fun buildHudSnapshot(): GameHudState {
        val p = player
        val b = boss
        val nearChest = p != null && chests.any { !it.opened && hypot(it.x - p.x, it.y - p.y) < 95f }
        val nearBench = p != null && benches.any { it.cooldownTimer <= 0f && hypot(it.x - p.x, it.y - p.y) < 105f }
        val isTeamMode = gameMode == GameMode.TEAM_ARENA
        val nearHammer = !isTeamMode && p != null && droppedHammers.any { it.available && hypot(it.x - p.x, it.y - p.y) < 110f }
        val distToStorm = p?.let { hypot(it.x - stormCenterX, it.y - stormCenterY) } ?: 0f

        val nearMinigun = !isTeamMode && p != null && centerMinigun.available && hypot(p.x - centerMinigun.x, p.y - centerMinigun.y) < 130f
        return GameHudState(
            aliveCount = alivePlayersCount(),
            kills = p?.kills ?: 0,
            hp = p?.hp ?: 0f,
            maxHp = p?.maxHp ?: 100f,
            shield = p?.shield ?: 0f,
            maxShield = p?.maxShield ?: 100f,
            currentZone = p?.let { getZoneAt(it.x, it.y) } ?: MapZone.BLUE_WAVE_CASTLE,
            activeWeaponName = p?.activeWeapon?.type?.labelAr ?: "",
            activeWeaponRarity = p?.activeWeapon?.rarity ?: WeaponRarity.COMMON,
            activeWeaponAmmo = p?.activeWeapon?.ammo ?: -1,
            weaponSlots = p?.weapons?.toList() ?: emptyList(),
            activeWeaponIndex = p?.activeWeaponIndex ?: 0,
            cards = cards.toMap(),
            hasBlueHammer = !isTeamMode && (p?.hasBlueHammer ?: false),
            hasBlackHammer = !isTeamMode && (p?.hasBlackHammer ?: false),
            hasMythicHammer = !isTeamMode && (p?.hasMythicHammer ?: false),
            pitBarrierOpen = pitBarrierOpen,
            bossAlive = b?.alive == true,
            bossHpFraction = if (b != null && b.alive) ((b.hp + b.shield) / (b.maxHp + b.maxShield)).coerceIn(0f, 1f) else 0f,
            isFusing = isFusing,
            fusionTimeRemaining = fusionTimeRemaining,
            mythicPowerRemaining = p?.mythicPowerTimer ?: 0f,
            energyShieldActive = (p?.energyShieldTimer ?: 0f) > 0f,
            reductionShieldActive = (p?.reductionShieldTimer ?: 0f) > 0f,
            stealthRemaining = p?.stealthTimer ?: 0f,
            speedBoostRemaining = p?.speedBoostTimer ?: 0f,
            isJumping = (p?.jumpTimer ?: 0f) > 0f,
            jumpCooldownFraction = ((p?.jumpCooldown ?: 0f) / 0.35f).coerceIn(0f, 1f),
            isCrouching = p?.isCrouching ?: false,
            isDashing = (p?.dashTimer ?: 0f) > 0f,
            dashCooldownFraction = ((p?.dashCooldown ?: 0f) / 2.4f).coerceIn(0f, 1f),
            canPickupMinigun = nearMinigun,
            focusEnergy = p?.focusEnergy ?: 0f,
            isChargingFocus = p?.isChargingFocus ?: false,
            xrayActive = (p?.xrayTimer ?: 0f) > 0f,
            xrayRemaining = p?.xrayTimer ?: 0f,
            doubleFireActive = (p?.doubleFireTimer ?: 0f) > 0f,
            doubleFireRemaining = p?.doubleFireTimer ?: 0f,
            clutchModeActive = p != null && p.activeWeapon.type == WeaponType.LAST_BREATH_PISTOL && (p.hp <= p.maxHp * 0.45f || alivePlayersCount() <= 3),
            activeReticleMode = when {
                p?.activeWeapon?.type == WeaponType.LEGENDARY_MINIGUN -> ReticleMode.MINIGUN
                p?.activeWeapon?.type == WeaponType.ELECTRIC_AR -> ReticleMode.ELECTRIC_AR
                p?.activeWeapon?.type == WeaponType.BURST_AR || p?.activeWeapon?.type == WeaponType.SILENT_SNIPER -> ReticleMode.SCOPE
                p?.activeWeapon?.type == WeaponType.CLOSE_SHOTGUN || p?.activeWeapon?.type == WeaponType.PUMP_SHOTGUN || p?.activeWeapon?.type == WeaponType.TACTICAL_SHOTGUN -> ReticleMode.SHOTGUN
                p?.activeWeapon?.type == WeaponType.LAST_BREATH_PISTOL -> ReticleMode.CLUTCH_PISTOL
                else -> ReticleMode.SMG
            },
            hasGoldenSkinActive = p?.hasGoldenSkin ?: false,
            canOpenChest = nearChest,
            canUseUpgradeBench = nearBench,
            canPickupHammer = nearHammer,
            canStartFusion = !isTeamMode && (p?.hasBlueHammer == true && p.hasBlackHammer && !isFusing && !p.hasMythicHammer),
            hasNearbyEnemyForFreeze = p != null && findNearestTarget(p, 700f) != null,
            activeQuiz = activeQuiz,
            pendingLootOffer = pendingLootOffer,
            pendingWeaponSwap = pendingWeaponSwap,
            banner = banner,
            stormRadius = stormRadius,
            stormCenterX = stormCenterX,
            stormCenterY = stormCenterY,
            inStorm = distToStorm > stormRadius,
            doubleRewardActive = (p?.doubleRewardCharges ?: 0) > 0,
            feedbackFlashText = feedbackFlashText,
            cameraMode = cameraMode,
            backAccessory = playerBackAccessory,
            difficulty = difficulty,
            matchPhase = matchPhase,
            lobbyCountdown = lobbyCountdown,
            lobbyWarmupBonusShield = lobbyWarmupBonusShield,
            aircraftTimeRemaining = aircraftTimeRemaining,
            altitudeMeters = altitudeMeters,
            parachuteDeployed = parachuteDeployed,
            parachuteHeld = parachuteHeld,
            isReloading = (p?.reloadTimer ?: 0f) > 0f,
            reloadProgress = if (p != null && p.reloadTimer > 0f && p.reloadDuration > 0f) {
                (1f - p.reloadTimer / p.reloadDuration).coerceIn(0f, 1f)
            } else 0f,
            activeAmmoMax = p?.activeWeapon?.type?.maxAmmo ?: -1,
            isUnarmed = p?.activeWeapon?.type == WeaponType.UNARMED,
            orbxBalance = orbxBalance,
            orbxThisMatch = orbxThisMatch,
            orbxSpawnedInMap = orbxSpawnedInMap,
            orbxMaxInMap = orbxMaxInMap,
            orbxFlashText = orbxFlashText,
            luckBoostActive = luckBoostActive,
            equippedSkin = equippedSkin,
            sibertronLine = sibertronLine,
            gameMode = gameMode,
            blueScore = blueScore,
            redScore = redScore,
            teamTargetScore = teamTargetScore,
            teamMatchTimeRemaining = teamMatchTimeRemaining,
            playerRespawnRemaining = player?.respawnTimer ?: 0f,
            isSkydivingTopView = isSkydivingTopView,
            arenaMap = arenaMap,
            pickaxeStyle = pickaxeStyle,
            gliderStyle = gliderStyle,
            contrailStyle = contrailStyle,
            isSwingingPickaxe = pickaxeSwingTimer > 0f,
        )
    }
}
