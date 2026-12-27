package com.example.data

import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AuthResult
import com.example.model.HeroClass
import com.example.model.PlayerProfile
import com.example.model.Semester
import com.example.model.Subject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom

private val Context.kaosDataStore by preferencesDataStore(name = "kaos_player_profile")

/**
 * Cloud-sync ready abstraction. Swap or attach a Firebase Auth/Firestore implementation
 * without altering UI or game engine code.
 */
interface CloudSyncAdapter {
    suspend fun pushProfile(profile: PlayerProfile)
    suspend fun pullProfile(identifier: String): PlayerProfile?
}

class LocalNoOpCloudSyncAdapter : CloudSyncAdapter {
    override suspend fun pushProfile(profile: PlayerProfile) {
        // Ready to connect to cloud backend when online multiplayer is enabled.
    }

    override suspend fun pullProfile(identifier: String): PlayerProfile? = null
}

class PlayerRepository(
    private val context: Context,
    private val cloudSyncAdapter: CloudSyncAdapter = LocalNoOpCloudSyncAdapter(),
) {
    private object Keys {
        val ACCOUNTS_JSON = stringPreferencesKey("accounts_json")
        val ACTIVE_IDENTIFIER = stringPreferencesKey("active_identifier")
    }

    val profileFlow: Flow<PlayerProfile> = context.kaosDataStore.data.map { prefs ->
        val activeId = prefs[Keys.ACTIVE_IDENTIFIER] ?: ""
        val accounts = parseAccounts(prefs[Keys.ACCOUNTS_JSON])
        if (activeId.isNotBlank() && accounts.has(activeId)) {
            accountJsonToProfile(activeId, accounts.getJSONObject(activeId))
        } else {
            PlayerProfile()
        }
    }

    suspend fun registerAccount(
        identifierRaw: String,
        displayNameRaw: String,
        password: String,
    ): AuthResult {
        val id = normalizeIdentifier(identifierRaw)
        if (id.length < 3 || (id.contains("@") && !isValidEmail(id))) {
            return AuthResult.Error("أدخل بريداً إلكترونياً صحيحاً (مثال: name@mail.com)")
        }
        if (password.length < 4) {
            return AuthResult.Error("الرمز السري يجب أن يكون 4 أحرف أو أرقام على الأقل")
        }
        val displayName = displayNameRaw.trim().ifBlank {
            if (id.contains("@")) id.substringBefore("@").take(16) else identifierRaw.trim().take(16)
        }

        val prefs = context.kaosDataStore.data.first()
        val accounts = parseAccounts(prefs[Keys.ACCOUNTS_JSON])
        if (accounts.has(id)) {
            return AuthResult.Error("هذا الحساب مسجّل مسبقاً، انتقل إلى تسجيل الدخول")
        }

        val saltBytes = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val salt = Base64.encodeToString(saltBytes, Base64.NO_WRAP)
        val hash = hashPassword(password, salt)

        val newAcc = JSONObject().apply {
            put("name", displayName)
            put("salt", salt)
            put("hash", hash)
            put("wins", 0)
            put("matchesPlayed", 0)
            put("unlockedGoldenSkin", false)
            put("equipGoldenSkin", false)
            put("selectedHero", HeroClass.SCIENTIST.id)
            put("selectedSubject", Subject.SCIENCE.name)
            put("selectedSubjects", JSONArray(listOf(Subject.SCIENCE.name)))
            put("selectedSemester", Semester.FIRST.name)
        }
        accounts.put(id, newAcc)

        context.kaosDataStore.edit { editable ->
            editable[Keys.ACCOUNTS_JSON] = accounts.toString()
            editable[Keys.ACTIVE_IDENTIFIER] = id
        }

        val profile = accountJsonToProfile(id, newAcc)
        cloudSyncAdapter.pushProfile(profile)
        return AuthResult.Success(profile)
    }

    suspend fun loginAccount(identifierRaw: String, password: String): AuthResult {
        val id = normalizeIdentifier(identifierRaw)
        if (id.isBlank()) {
            return AuthResult.Error("أدخل اسم المستخدم أو البريد الإلكتروني")
        }
        if (password.isBlank()) {
            return AuthResult.Error("أدخل الرمز السري")
        }

        val prefs = context.kaosDataStore.data.first()
        val accounts = parseAccounts(prefs[Keys.ACCOUNTS_JSON])
        if (!accounts.has(id)) {
            return AuthResult.Error("الحساب غير موجود، أنشئ حساباً جديداً أولاً")
        }

        val acc = accounts.getJSONObject(id)
        val salt = acc.optString("salt", "")
        val expectedHash = acc.optString("hash", "")
        val actualHash = hashPassword(password, salt)
        if (!constantTimeEquals(expectedHash, actualHash)) {
            return AuthResult.Error("الرمز السري غير صحيح")
        }

        context.kaosDataStore.edit { editable ->
            editable[Keys.ACTIVE_IDENTIFIER] = id
        }

        return AuthResult.Success(accountJsonToProfile(id, acc))
    }

    suspend fun enterQuickGuest(displayNameRaw: String): AuthResult {
        val displayName = displayNameRaw.trim().take(20)
        if (displayName.length < 2) {
            return AuthResult.Error("اكتب اسمك أولاً (حرفين على الأقل)")
        }

        val prefs = context.kaosDataStore.data.first()
        val accounts = parseAccounts(prefs[Keys.ACCOUNTS_JSON])
        val currentActive = prefs[Keys.ACTIVE_IDENTIFIER] ?: ""

        val id = if (currentActive.startsWith("guest_") && accounts.has(currentActive)) {
            currentActive
        } else {
            val bytes = ByteArray(4).also { SecureRandom().nextBytes(it) }
            val code = bytes.joinToString("") { "%02x".format(it) }.take(6)
            "guest_$code"
        }

        val acc = if (accounts.has(id)) {
            accounts.getJSONObject(id).apply {
                put("name", displayName)
            }
        } else {
            JSONObject().apply {
                put("name", displayName)
                put("salt", "")
                put("hash", "")
                put("wins", 0)
                put("matchesPlayed", 0)
                put("unlockedGoldenSkin", false)
                put("equipGoldenSkin", false)
                put("selectedHero", HeroClass.SCIENTIST.id)
                put("selectedSubject", Subject.SCIENCE.name)
                put("selectedSubjects", JSONArray(listOf(Subject.SCIENCE.name)))
                put("selectedSemester", Semester.FIRST.name)
            }
        }
        accounts.put(id, acc)

        context.kaosDataStore.edit { editable ->
            editable[Keys.ACCOUNTS_JSON] = accounts.toString()
            editable[Keys.ACTIVE_IDENTIFIER] = id
        }

        return AuthResult.Success(accountJsonToProfile(id, acc))
    }

    suspend fun logout() {
        context.kaosDataStore.edit { editable ->
            editable[Keys.ACTIVE_IDENTIFIER] = ""
        }
    }

    suspend fun saveLobbySelections(
        hero: HeroClass,
        subject: Subject,
        semester: Semester,
        equipGolden: Boolean,
        subjects: Set<Subject> = setOf(subject),
    ) {
        val safeSubjects = subjects.ifEmpty { setOf(subject) }
        updateActiveAccount { acc ->
            acc.put("selectedHero", hero.id)
            acc.put("selectedSubject", safeSubjects.first().name)
            acc.put("selectedSubjects", JSONArray(safeSubjects.map { it.name }))
            acc.put("selectedSemester", semester.name)
            acc.put("equipGoldenSkin", equipGolden)
        }
    }

    suspend fun recordMatchResult(won: Boolean, unlockedGoldenThisMatch: Boolean) {
        val updated = updateActiveAccount { acc ->
            val wins = acc.optInt("wins", 0) + if (won) 1 else 0
            val played = acc.optInt("matchesPlayed", 0) + 1
            val hasGolden = acc.optBoolean("unlockedGoldenSkin", false) || unlockedGoldenThisMatch
            acc.put("wins", wins)
            acc.put("matchesPlayed", played)
            acc.put("unlockedGoldenSkin", hasGolden)
            if (unlockedGoldenThisMatch) {
                acc.put("equipGoldenSkin", true)
            }
        }
        updated?.let { cloudSyncAdapter.pushProfile(it) }
    }

    private suspend fun updateActiveAccount(mutate: (JSONObject) -> Unit): PlayerProfile? {
        var resultProfile: PlayerProfile? = null
        context.kaosDataStore.edit { prefs ->
            val activeId = prefs[Keys.ACTIVE_IDENTIFIER] ?: return@edit
            if (activeId.isBlank()) return@edit
            val accounts = parseAccounts(prefs[Keys.ACCOUNTS_JSON])
            if (!accounts.has(activeId)) return@edit
            val acc = accounts.getJSONObject(activeId)
            mutate(acc)
            accounts.put(activeId, acc)
            prefs[Keys.ACCOUNTS_JSON] = accounts.toString()
            resultProfile = accountJsonToProfile(activeId, acc)
        }
        return resultProfile
    }

    private fun parseAccounts(raw: String?): JSONObject {
        if (raw.isNullOrBlank()) return JSONObject()
        return try {
            JSONObject(raw)
        } catch (_: Exception) {
            JSONObject()
        }
    }

    private fun accountJsonToProfile(id: String, json: JSONObject): PlayerProfile {
        val primarySubject = Subject.fromStorage(json.optString("selectedSubject"))
        val subjectsArr = json.optJSONArray("selectedSubjects")
        val parsedSubjects = buildSet {
            if (subjectsArr != null) {
                for (i in 0 until subjectsArr.length()) {
                    add(Subject.fromStorage(subjectsArr.optString(i)))
                }
            }
        }.ifEmpty { setOf(primarySubject) }
        return PlayerProfile(
            identifier = id,
            name = json.optString("name", id),
            wins = json.optInt("wins", 0),
            matchesPlayed = json.optInt("matchesPlayed", 0),
            unlockedGoldenSkin = json.optBoolean("unlockedGoldenSkin", false),
            equipGoldenSkin = json.optBoolean("equipGoldenSkin", false),
            selectedHero = HeroClass.entries.firstOrNull { it.id == json.optString("selectedHero") }
                ?: HeroClass.SCIENTIST,
            selectedSubject = primarySubject,
            selectedSubjects = parsedSubjects,
            selectedSemester = Semester.fromStorage(json.optString("selectedSemester")),
        )
    }

    private fun isValidEmail(email: String): Boolean {
        val at = email.indexOf('@')
        val dot = email.lastIndexOf('.')
        return at >= 1 && dot > at + 1 && dot < email.length - 1
    }

    private fun normalizeIdentifier(raw: String): String = raw.trim().lowercase()

    private fun hashPassword(password: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest("$salt:$password".toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    private fun constantTimeEquals(a: String, b: String): Boolean {
        if (a.length != b.length) return false
        var diff = 0
        for (i in a.indices) {
            diff = diff or (a[i].code xor b[i].code)
        }
        return diff == 0
    }
}
