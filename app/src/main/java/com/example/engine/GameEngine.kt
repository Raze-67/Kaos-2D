package com.example.engine

import androidx.compose.ui.graphics.Color
import com.example.data.QuestionBank
import com.example.model.ActiveQuiz
import com.example.model.BackAccessory
import com.example.model.BannerMessage
import com.example.model.CameraMode
import com.example.model.Combatant
import com.example.model.DroppedHammer
import com.example.model.EnergyTower
import com.example.model.EntityKind
import com.example.model.FireworkBurst
import com.example.model.FloatingText
import com.example.model.GameHudState
import com.example.model.HeroClass
import com.example.model.LightningBolt
import com.example.model.LootChest
import com.example.model.MapZone
import com.example.model.MatchResult
import com.example.model.Particle
import com.example.model.PlacedMine
import com.example.model.Projectile
import com.example.model.Question
import com.example.model.QuizPurpose
import com.example.model.ReticleMode
import com.example.model.ShockwaveRing
import com.example.model.Semester
import com.example.model.Subject
import com.example.model.SupportCardType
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
        const val WORLD_SIZE = 2600f
        const val ISLAND_MARGIN = 140f
        const val PIT_CENTER_X = 1300f
        const val PIT_CENTER_Y = 1300f
        const val PIT_RADIUS = 105f
        const val STADIUM_CENTER_X = 1300f
        const val STADIUM_CENTER_Y = 2020f
        const val ENERGY_CENTER_X = 1300f
        const val ENERGY_CENTER_Y = 560f
        const val TIGER_CENTER_X = 2080f
        const val TIGER_CENTER_Y = 1300f
        const val MAX_WEAPON_SLOTS = 5
    }

    // World entities
    val combatants = mutableListOf<Combatant>()
    val chests = mutableListOf<LootChest>()
    val benches = mutableListOf<UpgradeBench>()
    val walls = mutableListOf<WallRect>()
    val energyTowers = mutableListOf<EnergyTower>()
    val projectiles = mutableListOf<Projectile>()
    val mines = mutableListOf<PlacedMine>()
    val particles = mutableListOf<Particle>()
    val lightningBolts = mutableListOf<LightningBolt>()
    val fireworks = mutableListOf<FireworkBurst>()
    val shockwaves = mutableListOf<ShockwaveRing>()
    val floatingTexts = mutableListOf<FloatingText>()
    val droppedHammers = mutableListOf<DroppedHammer>()

    // Match config & state
    var playerId = "player"
    var subject: Subject = Subject.SCIENCE
    var semester: Semester = Semester.FIRST
    var matchActive = false
    var worldTime = 0f
    var cameraX = PIT_CENTER_X
    var cameraY = PIT_CENTER_Y
    var screenShake = 0f
    var skyBeamFlash = 0f
    var pitBarrierOpen = false
    var stormCenterX = PIT_CENTER_X
    var stormCenterY = PIT_CENTER_Y
    var stormRadius = 1400f
    var stormTickTimer = 0f
    var fireworkCooldown = 0f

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

    // Inputs & Camera Mode
    var cameraMode: CameraMode = CameraMode.FIRST_PERSON
    var playerBackAccessory: BackAccessory = BackAccessory.ROYAL_CAPE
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

    // Result callback
    var onMatchEnded: ((MatchResult) -> Unit)? = null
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
    ) {
        this.subject = subject
        this.semester = semester
        this.matchActive = true
        this.worldTime = 0f
        this.pitBarrierOpen = false
        this.stormCenterX = PIT_CENTER_X
        this.stormCenterY = PIT_CENTER_Y
        this.stormRadius = 1400f
        this.stormTickTimer = 0f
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

        combatants.clear()
        chests.clear()
        benches.clear()
        walls.clear()
        energyTowers.clear()
        projectiles.clear()
        mines.clear()
        particles.clear()
        lightningBolts.clear()
        fireworks.clear()
        shockwaves.clear()
        floatingTexts.clear()
        droppedHammers.clear()

        // Starting support cards (Legend Teacher starts with an extra card!)
        cards.clear()
        cards[SupportCardType.ELIMINATE_TWO] = if (hero == HeroClass.LEGEND_TEACHER) 2 else 1
        cards[SupportCardType.FREEZE_ENEMY] = 1
        cards[SupportCardType.DOUBLE_REWARD] = 1

        buildMap()
        spawnHammers()
        spawnChestsAndBenches()

        // Spawn player immediately inside the arena (NO sky drop!)
        val playerSpawnX = 1120f
        val playerSpawnY = 1520f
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
            maxShield = 120f,
            hasGoldenSkin = equipGoldenSkin,
            weapons = mutableListOf(
                WeaponInstance(WeaponType.BURST_AR, WeaponRarity.UNCOMMON),
                WeaponInstance(WeaponType.PUMP_SHOTGUN, WeaponRarity.COMMON),
                WeaponInstance(WeaponType.TACTICAL_SMG, WeaponRarity.COMMON),
                WeaponInstance(WeaponType.LAST_BREATH_PISTOL, WeaponRarity.RARE),
                WeaponInstance(WeaponType.MINI_SHIELD, WeaponRarity.UNCOMMON),
            ),
            activeWeaponIndex = 0,
            backAccessory = playerBackAccessory,
        )
        combatants.add(p)
        fpvRecoilKick = 0f
        fpvMuzzleFlashTimer = 0f
        fpvTurnVelocity = 0f
        cameraX = p.x
        cameraY = p.y

        // Spawn 9 smart AI bots spread across the connected zones
        val botSpawns = listOf(
            Pair(1060f, 1080f),
            Pair(1520f, 1080f),
            Pair(1540f, 1520f),
            Pair(1050f, 2000f),
            Pair(1560f, 2040f),
            Pair(980f, 640f),
            Pair(1620f, 640f),
            Pair(640f, 1300f),
            Pair(780f, 1650f),
        )
        val heroes = HeroClass.entries
        botSpawns.forEachIndexed { idx, (bx, by) ->
            val botHero = heroes[idx % heroes.size]
            val starterWeapon = when (idx % 4) {
                0 -> WeaponType.DRUM_GUN
                1 -> WeaponType.STRIKER_AR
                2 -> WeaponType.PUMP_SHOTGUN
                else -> WeaponType.LAST_BREATH_PISTOL
            }
            combatants.add(
                Combatant(
                    id = "bot_$idx",
                    name = botNames[idx],
                    kind = EntityKind.BOT,
                    heroClass = botHero,
                    x = bx,
                    y = by,
                    backAccessory = BackAccessory.entries[idx % BackAccessory.entries.size],
                    hp = 90f,
                    maxHp = 90f,
                    shield = 20f,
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

    private fun buildMap() {
        // Blue Wave Castle (Center) — 4 dramatic corner walls with wide gates
        val cLeft = 1010f; val cRight = 1590f
        val cTop = 1010f; val cBottom = 1590f
        val wThick = 34f
        val gate = 140f
        // North wall segments
        walls += WallRect(cLeft, cTop, PIT_CENTER_X - gate / 2f, cTop + wThick, KaosRoyalBlue, KaosIceWhite, isCastle = true)
        walls += WallRect(PIT_CENTER_X + gate / 2f, cTop, cRight, cTop + wThick, KaosRoyalBlue, KaosIceWhite, isCastle = true)
        // South wall segments
        walls += WallRect(cLeft, cBottom - wThick, PIT_CENTER_X - gate / 2f, cBottom, KaosRoyalBlue, KaosIceWhite, isCastle = true)
        walls += WallRect(PIT_CENTER_X + gate / 2f, cBottom - wThick, cRight, cBottom, KaosRoyalBlue, KaosIceWhite, isCastle = true)
        // West wall segments
        walls += WallRect(cLeft, cTop, cLeft + wThick, PIT_CENTER_Y - gate / 2f, KaosRoyalBlue, KaosIceWhite, isCastle = true)
        walls += WallRect(cLeft, PIT_CENTER_Y + gate / 2f, cLeft + wThick, cBottom, KaosRoyalBlue, KaosIceWhite, isCastle = true)
        // East wall segments
        walls += WallRect(cRight - wThick, cTop, cRight, PIT_CENTER_Y - gate / 2f, KaosRoyalBlue, KaosIceWhite, isCastle = true)
        walls += WallRect(cRight - wThick, PIT_CENTER_Y + gate / 2f, cRight, cBottom, KaosRoyalBlue, KaosIceWhite, isCastle = true)

        // Tiger Stronghold (East) — Yellow & Black fortress walls
        val tLeft = 1860f; val tRight = 2320f
        val tTop = 1060f; val tBottom = 1540f
        walls += WallRect(tLeft, tTop, tLeft + 30f, 1220f, KaosTigerBlack, KaosTigerYellow, isTiger = true)
        walls += WallRect(tLeft, 1380f, tLeft + 30f, tBottom, KaosTigerBlack, KaosTigerYellow, isTiger = true)
        walls += WallRect(tLeft, tTop, tRight, tTop + 30f, KaosTigerBlack, KaosTigerYellow, isTiger = true)
        walls += WallRect(tLeft, tBottom - 30f, tRight, tBottom, KaosTigerBlack, KaosTigerYellow, isTiger = true)
        walls += WallRect(tRight - 30f, tTop, tRight, tBottom, KaosTigerBlack, KaosTigerYellow, isTiger = true)

        // Wave Stadium (South) — Grandstand walls
        walls += WallRect(980f, 1820f, 1180f, 1852f, KaosRoyalBlue, KaosIceWhite, isCastle = true)
        walls += WallRect(1420f, 1820f, 1620f, 1852f, KaosRoyalBlue, KaosIceWhite, isCastle = true)
        walls += WallRect(980f, 2200f, 1620f, 2236f, KaosRoyalBlue, KaosIceWhite, isCastle = true)

        // Tactical cover crates/pillars in west courtyard
        walls += WallRect(690f, 1140f, 750f, 1260f, Color(0xFF1D4ED8), KaosIceWhite)
        walls += WallRect(690f, 1380f, 750f, 1500f, Color(0xFF1D4ED8), KaosIceWhite)

        // Blue Energy Stations (North) — 3 crackling towers that boost speed!
        energyTowers += EnergyTower(1080f, 560f, 38f)
        energyTowers += EnergyTower(1300f, 470f, 46f)
        energyTowers += EnergyTower(1520f, 560f, 38f)
    }

    private fun spawnHammers() {
        // Blue Hammer sits inside the Castle Lightning Pit (locked until alive <= 5)
        droppedHammers += DroppedHammer(isBlue = true, x = PIT_CENTER_X, y = PIT_CENTER_Y, available = false)
    }

    private fun spawnChestsAndBenches() {
        val chestCoords = listOf(
            Triple(1160f, 1160f, MapZone.BLUE_WAVE_CASTLE),
            Triple(1440f, 1160f, MapZone.BLUE_WAVE_CASTLE),
            Triple(1160f, 1440f, MapZone.BLUE_WAVE_CASTLE),
            Triple(1440f, 1440f, MapZone.BLUE_WAVE_CASTLE),
            Triple(1130f, 1980f, MapZone.WAVE_STADIUM),
            Triple(1470f, 2060f, MapZone.WAVE_STADIUM),
            Triple(1300f, 2110f, MapZone.WAVE_STADIUM),
            Triple(1010f, 680f, MapZone.BLUE_ENERGY_STATIONS),
            Triple(1300f, 610f, MapZone.BLUE_ENERGY_STATIONS),
            Triple(1590f, 680f, MapZone.BLUE_ENERGY_STATIONS),
            Triple(1960f, 1160f, MapZone.TIGER_STRONGHOLD),
            Triple(1960f, 1440f, MapZone.TIGER_STRONGHOLD),
            Triple(2200f, 1300f, MapZone.TIGER_STRONGHOLD),
            Triple(820f, 1300f, MapZone.BLUE_WAVE_CASTLE),
            Triple(560f, 1080f, MapZone.BLUE_ENERGY_STATIONS),
            Triple(580f, 1600f, MapZone.WAVE_STADIUM),
        )
        chestCoords.forEachIndexed { i, (cx, cy, zone) ->
            chests += LootChest("chest_$i", cx, cy, zone, glowPhase = i * 0.7f)
        }

        // Upgrade Benches (solve 2 correct questions to upgrade rarity!)
        benches += UpgradeBench("bench_castle", 1090f, 1300f, MapZone.BLUE_WAVE_CASTLE)
        benches += UpgradeBench("bench_stadium", 1300f, 1920f, MapZone.WAVE_STADIUM)
        benches += UpgradeBench("bench_energy", 1300f, 740f, MapZone.BLUE_ENERGY_STATIONS)
        benches += UpgradeBench("bench_tiger", 1740f, 1300f, MapZone.TIGER_STRONGHOLD)
    }

    fun getZoneAt(x: Float, y: Float): MapZone {
        return when {
            x > 1760f && y in 920f..1680f -> MapZone.TIGER_STRONGHOLD
            y > 1700f -> MapZone.WAVE_STADIUM
            y < 860f -> MapZone.BLUE_ENERGY_STATIONS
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
        if (fireworkCooldown > 0f) fireworkCooldown -= dt

        // Shrink the blue lightning storm gradually
        if (stormRadius > 320f) {
            stormRadius = max(320f, stormRadius - dt * 8.5f)
        }

        // Update active quiz timer (slow-motion pressure feels thrilling)
        activeQuiz?.let { quiz ->
            val nextTime = quiz.timeRemaining - dt
            if (nextTime <= 0f) {
                handleQuizTimeout(quiz)
            } else {
                activeQuiz = quiz.copy(timeRemaining = nextTime)
            }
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
            if (entity.xrayTimer > 0f) entity.xrayTimer = max(0f, entity.xrayTimer - dt)
            if (entity.doubleFireTimer > 0f) entity.doubleFireTimer = max(0f, entity.doubleFireTimer - dt)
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

            // Auto-pickup dropped hammers if entity walks near them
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

        // Storm damage tick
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
        if (p != null && !p.alive) {
            finishMatch(isVictory = false, rank = alivePlayersCount() + 1)
        } else if (p != null && p.alive && alivePlayersCount() == 1) {
            finishMatch(isVictory = true, rank = 1)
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
        if (cameraMode == CameraMode.FIRST_PERSON) {
            // Right stick horizontal turns camera smoothly while firing!
            if (manualAimActive && kotlin.math.abs(aimInputX) > 0.14f) {
                val turnSpeed = 2.65f
                val delta = aimInputX * turnSpeed * dt
                p.angle += delta
                fpvTurnVelocity = (fpvTurnVelocity * 0.6f) + (aimInputX * 0.4f)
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

        moveWithCollisions(p, dt)

        // Emit subtle footstep dust / jetpack sparks while moving so motion always feels ultra-fluid!
        if (dustEmitTimer <= 0f && hypot(p.vx, p.vy) > 40f && p.jumpTimer <= 0f) {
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

    fun applyLookDelta(deltaRadians: Float) {
        val p = player ?: return
        p.angle += deltaRadians
        fpvTurnVelocity = (deltaRadians * 18f).coerceIn(-1.4f, 1.4f)
    }

    fun toggleCameraMode() {
        cameraMode = if (cameraMode == CameraMode.FIRST_PERSON) CameraMode.TOP_DOWN else CameraMode.FIRST_PERSON
        flashFeedback(if (cameraMode == CameraMode.FIRST_PERSON) "تم التبديل إلى منظور الشخص الأول!" else "تم التبديل إلى المنظور العلوي!")
    }

    fun setBackAccessory(accessory: BackAccessory) {
        playerBackAccessory = accessory
        player?.backAccessory = accessory
    }

    private fun updateBot(bot: Combatant, dt: Float) {
        bot.aiThinkTimer -= dt
        val distToStormEdge = hypot(bot.x - stormCenterX, bot.y - stormCenterY)
        val enemy = findNearestTarget(bot, 520f)
        val nearbyChest = chests.firstOrNull { !it.opened && hypot(it.x - bot.x, it.y - bot.y) < 280f }

        if (bot.aiThinkTimer <= 0f) {
            bot.aiThinkTimer = 0.7f + Random.nextFloat() * 0.9f
            bot.aiStrafeDir = if (Random.nextBoolean()) 1f else -1f
            when {
                distToStormEdge > stormRadius - 120f -> {
                    bot.aiTargetX = stormCenterX + (Random.nextFloat() - 0.5f) * 200f
                    bot.aiTargetY = stormCenterY + (Random.nextFloat() - 0.5f) * 200f
                }
                pitBarrierOpen && droppedHammers.any { it.isBlue && it.available } -> {
                    bot.aiTargetX = PIT_CENTER_X
                    bot.aiTargetY = PIT_CENTER_Y
                }
                nearbyChest != null -> {
                    bot.aiTargetX = nearbyChest.x
                    bot.aiTargetY = nearbyChest.y
                }
                enemy != null -> {
                    bot.aiTargetX = enemy.x
                    bot.aiTargetY = enemy.y
                }
                else -> {
                    bot.aiTargetX = 450f + Random.nextFloat() * 1700f
                    bot.aiTargetY = 450f + Random.nextFloat() * 1700f
                }
            }
        }

        // Open chest automatically if reached
        if (nearbyChest != null && hypot(nearbyChest.x - bot.x, nearbyChest.y - bot.y) < 58f) {
            openChest(nearbyChest, bot)
        }

        val speed = 175f * bot.heroClass.speedMultiplier * if (bot.speedBoostTimer > 0f) 1.3f else 1f
        if (enemy != null && distToStormEdge <= stormRadius - 80f) {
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
            val speed = 135f
            if (dist > 140f) {
                b.vx = dx / dist * speed
                b.vy = dy / dist * speed
            } else {
                b.vx = 0f
                b.vy = 0f
            }
            if (b.fireCooldown <= 0f && dist < 440f) {
                b.fireCooldown = 1.45f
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
                        damage = 22f,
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
                b.vx = dx / d * 95f
                b.vy = dy / d * 95f
                b.angle = atan2(dy, dx)
            } else {
                b.vx = 0f
                b.vy = 0f
            }
        }
        moveWithCollisions(b, dt)
        // Keep boss inside stronghold area
        b.x = b.x.coerceIn(1840f, 2280f)
        b.y = b.y.coerceIn(1100f, 1500f)
    }

    private fun moveWithCollisions(entity: Combatant, dt: Float) {
        val nextX = (entity.x + entity.vx * dt).coerceIn(ISLAND_MARGIN + entity.radius, WORLD_SIZE - ISLAND_MARGIN - entity.radius)
        val nextY = (entity.y + entity.vy * dt).coerceIn(ISLAND_MARGIN + entity.radius, WORLD_SIZE - ISLAND_MARGIN - entity.radius)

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
                weapon.ammo = type.maxAmmo
                if (shooter.kind == EntityKind.PLAYER) {
                    floatingTexts += FloatingText(shooter.x, shooter.y - 34f, "إعادة تعبئة!", KaosIceWhite, 0.8f)
                }
                shooter.fireCooldown = 0.6f
                shooter.burstRemaining = 0
                return
            }
            weapon.ammo -= 1
        }

        val isGold = shooter.hasGoldenSkin || weapon.rarity == WeaponRarity.LEGENDARY
        val bulletColor = if (isGold) KaosGoldBright else weapon.rarity.color

        if (type.isMelee) {
            shooter.swingAnimTimer = 0.25f
            combatants.forEach { target ->
                if (target.alive && target.id != shooter.id && target.stealthTimer <= 0f) {
                    val d = hypot(target.x - shooter.x, target.y - shooter.y)
                    if (d <= type.range + target.radius) {
                        applyDamage(target, weapon.effectiveDamage, shooter, bulletColor)
                    }
                }
            }
            spawnBurst(shooter.x + cos(shooter.angle) * 48f, shooter.y + sin(shooter.angle) * 48f, 10, bulletColor, 180f)
            triggerStadiumFireworksIfNear(shooter.x, shooter.y)
            return
        }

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
        val doubleDmgMult = if (doubleFire) 1.85f else 1f
        val shotsToEmit = if (doubleFire && !type.isExplosive && !type.isMelee) 2 else 1
        val finalDamage = weapon.effectiveDamage * clutchMult * doubleDmgMult

        for (sIdx in 0 until shotsToEmit) {
            val sideOffset = if (shotsToEmit == 2) (sIdx - 0.5f) * 14f else 0f
            val perpX = -sin(shooter.angle) * sideOffset
            val perpY = cos(shooter.angle) * sideOffset
            for (i in 0 until type.pellets) {
                val spreadRad = ((Random.nextFloat() - 0.5f) * type.spreadDeg * crouchSpreadMult) * (PI / 180.0).toFloat()
                val a = shooter.angle + spreadRad
                val life = type.range / type.projectileSpeed
                projectiles += Projectile(
                    id = nextId++,
                    ownerId = shooter.id,
                    x = shooter.x + perpX + cos(a) * (shooter.radius + 8f),
                    y = shooter.y + perpY + sin(a) * (shooter.radius + 8f),
                    vx = cos(a) * type.projectileSpeed,
                    vy = sin(a) * type.projectileSpeed,
                    damage = finalDamage,
                    life = life,
                    color = if (doubleFire) KaosGoldBright else if (isClutchPistol) Color(0xFFFFB703) else bulletColor,
                    radius = if (type.isExplosive) 8f else if (type == WeaponType.SILENT_SNIPER || isClutchPistol) 6f else 4.5f,
                    isExplosive = type.isExplosive,
                    isGolden = isGold || doubleFire || isClutchPistol,
                )
            }
        }
        // Muzzle flash
        spawnBurst(shooter.x + cos(shooter.angle) * 28f, shooter.y + sin(shooter.angle) * 28f, if (doubleFire) 8 else 4, if (doubleFire) KaosGoldBright else bulletColor, 130f)
        if (shooter.kind == EntityKind.PLAYER) screenShake = max(screenShake, if (type.isExplosive) 5f else if (doubleFire) 3.2f else 2f)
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
                    if (target.stealthTimer > 0f) continue
                    val effectiveRadius = if (target.isCrouching) target.radius * 0.78f else target.radius
                    if (hypot(target.x - proj.x, target.y - proj.y) <= effectiveRadius + proj.radius) {
                        if (proj.isExplosive) {
                            detonateExplosion(proj.x, proj.y, 115f, proj.damage, owner, proj.color)
                        } else {
                            applyDamage(target, proj.damage, owner, proj.color)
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
                    if (c.alive && c.id != m.ownerId && c.stealthTimer <= 0f && c.jumpTimer <= 0f) {
                        if (hypot(c.x - m.x, c.y - m.y) < c.radius + 36f) {
                            val owner = combatants.firstOrNull { it.id == m.ownerId }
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
        spawnBurst(x, y, 22, color, 260f)
        spawnBurst(x, y, 10, KaosGoldBright, 160f)
        if (player != null && hypot(player!!.x - x, player!!.y - y) < 600f) {
            screenShake = max(screenShake, 8f)
        }
        combatants.forEach { target ->
            if (target.alive && target.id != owner?.id) {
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

            if (target.kind == EntityKind.TIGER_BOSS) {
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
        val chest = chests.firstOrNull { !it.opened && hypot(it.x - p.x, it.y - p.y) < 95f } ?: return
        openChest(chest, p)
    }

    private fun openChest(chest: LootChest, opener: Combatant) {
        chest.opened = true
        spawnBurst(chest.x, chest.y, 22, KaosGoldBright, 220f)

        val doubled = opener.kind == EntityKind.PLAYER && opener.doubleRewardCharges > 0
        if (doubled) {
            opener.doubleRewardCharges -= 1
            showBanner("تضاعفت مكافأة الصندوق! (×2)", KaosGold)
        }

        // Roll weapon or consumable drop
        val pool = if (opener.kind == EntityKind.PLAYER) {
            WeaponType.entries
        } else {
            WeaponType.entries.filter { !it.isConsumable }
        }
        val newType = pool[Random.nextInt(pool.size)]
        val roll = Random.nextFloat()
        val rarity = when {
            newType == WeaponType.INFINITY_SHIELD || newType == WeaponType.MYTHIC_SMG -> WeaponRarity.LEGENDARY
            doubled && roll < 0.45f -> WeaponRarity.LEGENDARY
            roll < 0.08f -> WeaponRarity.LEGENDARY
            roll < 0.24f -> WeaponRarity.EPIC
            roll < 0.52f -> WeaponRarity.RARE
            roll < 0.78f -> WeaponRarity.UNCOMMON
            else -> WeaponRarity.COMMON
        }
        val dropped = WeaponInstance(newType, rarity)
        if (opener.kind == EntityKind.PLAYER) {
            // Ask player smoothly (non-blocking!) whether to take it or walk away!
            pendingLootOffer = dropped
            pendingLootX = chest.x
            pendingLootY = chest.y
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
            val skinChance = if (doubled) 0.30f else 0.14f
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
        }
    }

    fun tryUseNearestUpgradeBench() {
        val p = player ?: return
        if (activeQuiz != null) return
        val bench = benches.firstOrNull { it.cooldownTimer <= 0f && hypot(it.x - p.x, it.y - p.y) < 105f } ?: return
        val q = nextQuestion()
        val time = 12f + p.heroClass.bonusQuizSeconds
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
        val time = 8f + p.heroClass.bonusQuizSeconds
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
                val time = 10f + p.heroClass.bonusQuizSeconds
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
        }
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
        val q = QuestionBank.pickQuestion(subject, semester, usedQuestionIds)
        usedQuestionIds += q.id
        if (usedQuestionIds.size > 60) usedQuestionIds.clear()
        return q
    }

    private fun findNearestTarget(source: Combatant, maxRange: Float): Combatant? {
        return combatants
            .filter { it.alive && it.id != source.id && it.stealthTimer <= 0f }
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
        p.xrayTimer = if (p.hasMythicHammer) 12f else 9f
        p.doubleFireTimer = if (p.hasMythicHammer) 12f else 9f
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
        onMatchEnded?.invoke(
            MatchResult(
                isVictory = isVictory,
                rank = rank,
                totalPlayers = 10,
                kills = p?.kills ?: 0,
                correctAnswers = correctAnswersCount,
                mythicFused = mythicFusedThisMatch,
                goldenSkinWonThisMatch = goldenSkinWonThisMatch,
            )
        )
    }

    fun buildHudSnapshot(): GameHudState {
        val p = player
        val b = boss
        val nearChest = p != null && chests.any { !it.opened && hypot(it.x - p.x, it.y - p.y) < 95f }
        val nearBench = p != null && benches.any { it.cooldownTimer <= 0f && hypot(it.x - p.x, it.y - p.y) < 105f }
        val nearHammer = p != null && droppedHammers.any { it.available && hypot(it.x - p.x, it.y - p.y) < 110f }
        val distToStorm = p?.let { hypot(it.x - stormCenterX, it.y - stormCenterY) } ?: 0f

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
            hasBlueHammer = p?.hasBlueHammer ?: false,
            hasBlackHammer = p?.hasBlackHammer ?: false,
            hasMythicHammer = p?.hasMythicHammer ?: false,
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
            focusEnergy = p?.focusEnergy ?: 0f,
            isChargingFocus = p?.isChargingFocus ?: false,
            xrayActive = (p?.xrayTimer ?: 0f) > 0f,
            xrayRemaining = p?.xrayTimer ?: 0f,
            doubleFireActive = (p?.doubleFireTimer ?: 0f) > 0f,
            doubleFireRemaining = p?.doubleFireTimer ?: 0f,
            clutchModeActive = p != null && p.activeWeapon.type == WeaponType.LAST_BREATH_PISTOL && (p.hp <= p.maxHp * 0.45f || alivePlayersCount() <= 3),
            activeReticleMode = when {
                p?.hasMythicHammer == true -> ReticleMode.HAMMER
                p?.activeWeapon?.type == WeaponType.BURST_AR || p?.activeWeapon?.type == WeaponType.SILENT_SNIPER -> ReticleMode.SCOPE
                p?.activeWeapon?.type == WeaponType.PUMP_SHOTGUN || p?.activeWeapon?.type == WeaponType.TACTICAL_SHOTGUN -> ReticleMode.SHOTGUN
                p?.activeWeapon?.type == WeaponType.LAST_BREATH_PISTOL -> ReticleMode.CLUTCH_PISTOL
                else -> ReticleMode.SMG
            },
            hasGoldenSkinActive = p?.hasGoldenSkin ?: false,
            canOpenChest = nearChest,
            canUseUpgradeBench = nearBench,
            canPickupHammer = nearHammer,
            canStartFusion = (p?.hasBlueHammer == true && p.hasBlackHammer && !isFusing && !p.hasMythicHammer),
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
        )
    }
}
