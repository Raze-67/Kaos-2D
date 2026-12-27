package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ContrailStyle
import com.example.model.GliderStyle
import com.example.model.KaosSkin
import com.example.model.OrbxEconomyState
import com.example.model.PickaxeStyle
import com.example.model.PlayerSettings
import com.example.model.Semester
import com.example.model.Subject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.kaosPrefsStore by preferencesDataStore(name = "kaos_game_prefs")

class GamePrefsStore(private val context: Context) {
    private object Keys {
        val LOOK_SENSITIVITY = floatPreferencesKey("look_sensitivity")
        val INVERT_LOOK_X = booleanPreferencesKey("invert_look_x")
        val INVERT_LOOK_Y = booleanPreferencesKey("invert_look_y")
        val SMOOTH_LOOK = booleanPreferencesKey("smooth_look")

        val ORBX_BALANCE = intPreferencesKey("orbx_balance")
        val LUCK_BOOST_CHARGES = intPreferencesKey("luck_boost_charges")
        val XRAY_BONUS_SEC = floatPreferencesKey("xray_bonus_sec")
        val DOUBLE_FIRE_BONUS_SEC = floatPreferencesKey("double_fire_bonus_sec")
        val OWNED_SKIN_IDS = stringSetPreferencesKey("owned_skin_ids")
        val EQUIPPED_SKIN_ID = stringPreferencesKey("equipped_skin_id")
        val SELECTED_SUBJECT_NAMES = stringSetPreferencesKey("selected_subject_names")
        val SELECTED_SEMESTER_NAME = stringPreferencesKey("selected_semester_name")
        val PICKAXE_STYLE_ID = stringPreferencesKey("pickaxe_style_id")
        val GLIDER_STYLE_ID = stringPreferencesKey("glider_style_id")
        val CONTRAIL_STYLE_ID = stringPreferencesKey("contrail_style_id")
    }

    val settingsFlow: Flow<PlayerSettings> = context.kaosPrefsStore.data.map { prefs ->
        PlayerSettings(
            lookSensitivity = (prefs[Keys.LOOK_SENSITIVITY] ?: 1.0f).coerceIn(0.4f, 2.5f),
            invertLookX = prefs[Keys.INVERT_LOOK_X] ?: false,
            invertLookY = prefs[Keys.INVERT_LOOK_Y] ?: false,
            smoothLook = prefs[Keys.SMOOTH_LOOK] ?: true,
        )
    }

    val economyFlow: Flow<OrbxEconomyState> = context.kaosPrefsStore.data.map { prefs ->
        val owned = (prefs[Keys.OWNED_SKIN_IDS] ?: setOf(KaosSkin.DEFAULT.id)) + KaosSkin.DEFAULT.id
        val equippedId = prefs[Keys.EQUIPPED_SKIN_ID] ?: KaosSkin.DEFAULT.id
        val equipped = KaosSkin.entries.firstOrNull { it.id == equippedId && it.id in owned }
            ?: KaosSkin.DEFAULT
        OrbxEconomyState(
            balance = (prefs[Keys.ORBX_BALANCE] ?: 3).coerceAtLeast(0),
            luckBoostCharges = (prefs[Keys.LUCK_BOOST_CHARGES] ?: 0).coerceAtLeast(0),
            xrayBonusSeconds = (prefs[Keys.XRAY_BONUS_SEC] ?: 0f).coerceIn(0f, 16f),
            doubleFireBonusSeconds = (prefs[Keys.DOUBLE_FIRE_BONUS_SEC] ?: 0f).coerceIn(0f, 16f),
            ownedSkinIds = owned,
            equippedSkin = equipped,
        )
    }

    val selectedSubjectsFlow: Flow<Set<Subject>> = context.kaosPrefsStore.data.map { prefs ->
        val raw = prefs[Keys.SELECTED_SUBJECT_NAMES]
        val parsed = raw?.mapNotNull { name ->
            when (name) {
                "TAWHEED", "TAFSEER", "HADITH" -> Subject.ISLAMIC_EDU
                else -> Subject.entries.firstOrNull { it.name == name }
            }
        }?.toSet()
        if (!parsed.isNullOrEmpty()) parsed else setOf(Subject.SCIENCE)
    }

    val selectedSemesterFlow: Flow<Semester> = context.kaosPrefsStore.data.map { prefs ->
        Semester.fromStorage(prefs[Keys.SELECTED_SEMESTER_NAME])
    }

    val pickaxeStyleFlow: Flow<PickaxeStyle> = context.kaosPrefsStore.data.map { prefs ->
        val raw = prefs[Keys.PICKAXE_STYLE_ID]
        PickaxeStyle.entries.firstOrNull { it.id == raw } ?: PickaxeStyle.DEFAULT_STEEL
    }

    val gliderStyleFlow: Flow<GliderStyle> = context.kaosPrefsStore.data.map { prefs ->
        val raw = prefs[Keys.GLIDER_STYLE_ID]
        GliderStyle.entries.firstOrNull { it.id == raw } ?: GliderStyle.CLASSIC_BLUE
    }

    val contrailStyleFlow: Flow<ContrailStyle> = context.kaosPrefsStore.data.map { prefs ->
        val raw = prefs[Keys.CONTRAIL_STYLE_ID]
        ContrailStyle.entries.firstOrNull { it.id == raw } ?: ContrailStyle.LIGHTNING_TRAIL
    }

    suspend fun savePickaxeStyle(style: PickaxeStyle) {
        context.kaosPrefsStore.edit { prefs ->
            prefs[Keys.PICKAXE_STYLE_ID] = style.id
        }
    }

    suspend fun saveGliderStyle(style: GliderStyle) {
        context.kaosPrefsStore.edit { prefs ->
            prefs[Keys.GLIDER_STYLE_ID] = style.id
        }
    }

    suspend fun saveContrailStyle(style: ContrailStyle) {
        context.kaosPrefsStore.edit { prefs ->
            prefs[Keys.CONTRAIL_STYLE_ID] = style.id
        }
    }

    suspend fun saveStudySelection(subjects: Set<Subject>, semester: Semester) {
        val safe = subjects.ifEmpty { setOf(Subject.SCIENCE) }
        context.kaosPrefsStore.edit { prefs ->
            prefs[Keys.SELECTED_SUBJECT_NAMES] = safe.map { it.name }.toSet()
            prefs[Keys.SELECTED_SEMESTER_NAME] = semester.name
        }
    }

    suspend fun saveSettings(settings: PlayerSettings) {
        context.kaosPrefsStore.edit { prefs ->
            prefs[Keys.LOOK_SENSITIVITY] = settings.lookSensitivity.coerceIn(0.4f, 2.5f)
            prefs[Keys.INVERT_LOOK_X] = settings.invertLookX
            prefs[Keys.INVERT_LOOK_Y] = settings.invertLookY
            prefs[Keys.SMOOTH_LOOK] = settings.smoothLook
        }
    }

    suspend fun addOrbx(amount: Int) {
        if (amount <= 0) return
        context.kaosPrefsStore.edit { prefs ->
            val current = prefs[Keys.ORBX_BALANCE] ?: 3
            prefs[Keys.ORBX_BALANCE] = (current + amount).coerceAtLeast(0)
        }
    }

    suspend fun buyLuckBoost(costOrbx: Int = 3): Boolean {
        var success = false
        context.kaosPrefsStore.edit { prefs ->
            val balance = prefs[Keys.ORBX_BALANCE] ?: 3
            if (balance >= costOrbx) {
                prefs[Keys.ORBX_BALANCE] = balance - costOrbx
                prefs[Keys.LUCK_BOOST_CHARGES] = (prefs[Keys.LUCK_BOOST_CHARGES] ?: 0) + 1
                success = true
            }
        }
        return success
    }

    suspend fun consumeLuckBoost(): Boolean {
        var consumed = false
        context.kaosPrefsStore.edit { prefs ->
            val charges = prefs[Keys.LUCK_BOOST_CHARGES] ?: 0
            if (charges > 0) {
                prefs[Keys.LUCK_BOOST_CHARGES] = charges - 1
                consumed = true
            }
        }
        return consumed
    }

    suspend fun upgradeXrayFocus(costOrbx: Int = 5): Boolean {
        var success = false
        context.kaosPrefsStore.edit { prefs ->
            val balance = prefs[Keys.ORBX_BALANCE] ?: 3
            val bonus = prefs[Keys.XRAY_BONUS_SEC] ?: 0f
            if (balance >= costOrbx && bonus < 16f) {
                prefs[Keys.ORBX_BALANCE] = balance - costOrbx
                prefs[Keys.XRAY_BONUS_SEC] = (bonus + 4f).coerceAtMost(16f)
                success = true
            }
        }
        return success
    }

    suspend fun upgradeDoubleFireFocus(costOrbx: Int = 6): Boolean {
        var success = false
        context.kaosPrefsStore.edit { prefs ->
            val balance = prefs[Keys.ORBX_BALANCE] ?: 3
            val bonus = prefs[Keys.DOUBLE_FIRE_BONUS_SEC] ?: 0f
            if (balance >= costOrbx && bonus < 16f) {
                prefs[Keys.ORBX_BALANCE] = balance - costOrbx
                prefs[Keys.DOUBLE_FIRE_BONUS_SEC] = (bonus + 4f).coerceAtMost(16f)
                success = true
            }
        }
        return success
    }

    suspend fun buyOrEquipSkin(skin: KaosSkin): Boolean {
        var ok = false
        context.kaosPrefsStore.edit { prefs ->
            val owned = (prefs[Keys.OWNED_SKIN_IDS] ?: setOf(KaosSkin.DEFAULT.id)) + KaosSkin.DEFAULT.id
            if (skin.id in owned) {
                prefs[Keys.EQUIPPED_SKIN_ID] = skin.id
                ok = true
            } else {
                val balance = prefs[Keys.ORBX_BALANCE] ?: 3
                if (balance >= skin.costOrbx) {
                    prefs[Keys.ORBX_BALANCE] = balance - skin.costOrbx
                    prefs[Keys.OWNED_SKIN_IDS] = owned + skin.id
                    prefs[Keys.EQUIPPED_SKIN_ID] = skin.id
                    ok = true
                }
            }
        }
        return ok
    }
}
