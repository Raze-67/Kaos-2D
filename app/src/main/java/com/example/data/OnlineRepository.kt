package com.example.data

import android.content.Context
import com.example.R
import com.example.model.HeroClass
import com.example.model.PlayerProfile
import com.example.model.Semester
import com.example.model.Subject
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.SecureRandom

class OnlineRepository(
    context: Context,
) {
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
        context.applicationContext.getString(R.string.firestore_database_id)
    )

    private val usersCol get() = db.collection("users")
    private val leaderboardCol get() = db.collection("leaderboard")
    private val lobbiesCol get() = db.collection("lobbies")

    private fun requireUserId(): String =
        Firebase.auth.currentUser?.uid
            ?: throw IllegalStateException("المستخدم غير مسجّل الدخول")

    private fun defaultDisplayName(): String {
        val raw = Firebase.auth.currentUser?.displayName?.trim().orEmpty()
        return raw.ifBlank { "البطل" }.take(24)
    }

    fun observeUserProfile(uid: String): Flow<PlayerProfile> =
        usersCol.document(uid).snapshots()
            .map { snap -> snap.toPlayerProfile() }
            .catch { error ->
                handleFirestoreError(error, OperationType.GET, "users/$uid")
                emit(PlayerProfile(identifier = uid, name = defaultDisplayName()))
            }

    suspend fun ensureProfileInitialized(uid: String): Result<Unit> = runCatchingFirestore(
        OperationType.WRITE,
        "users/$uid",
    ) {
        val ref = usersCol.document(uid)
        val snap = ref.get().await()
        if (!snap.exists()) {
            val name = defaultDisplayName()
            val payload = hashMapOf<String, Any>(
                "userId" to uid,
                "name" to name,
                "wins" to 0,
                "matchesPlayed" to 0,
                "unlockedGoldenSkin" to false,
                "equipGoldenSkin" to false,
                "selectedHero" to HeroClass.SCIENTIST.id,
                "selectedSubject" to Subject.SCIENCE.name,
                "selectedSemester" to Semester.FIRST.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            ref.set(payload).await()
            leaderboardCol.document(uid).set(
                hashMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to name,
                    "heroClass" to HeroClass.SCIENTIST.id,
                    "wins" to 0,
                    "matchesPlayed" to 0,
                    "hasGoldenSkin" to false,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }
    }

    suspend fun saveLobbySelections(
        hero: HeroClass,
        subject: Subject,
        semester: Semester,
        equipGolden: Boolean,
    ): Result<Unit> {
        val uid = Firebase.auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return runCatchingFirestore(OperationType.UPDATE, "users/$uid") {
            ensureProfileInitialized(uid).getOrThrow()
            usersCol.document(uid).update(
                mapOf(
                    "selectedHero" to hero.id,
                    "selectedSubject" to subject.name,
                    "selectedSemester" to semester.name,
                    "equipGoldenSkin" to equipGolden,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            leaderboardCol.document(uid).update(
                mapOf(
                    "heroClass" to hero.id,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }
    }

    suspend fun recordMatchResult(
        won: Boolean,
        unlockedGoldenThisMatch: Boolean,
        hero: HeroClass,
    ): Result<Unit> {
        val uid = Firebase.auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return runCatchingFirestore(OperationType.WRITE, "users/$uid") {
            ensureProfileInitialized(uid).getOrThrow()
            val userRef = usersCol.document(uid)
            val boardRef = leaderboardCol.document(uid)
            db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val data = snap.data.orEmpty()
                val curWins = (data["wins"] as? Number)?.toInt() ?: 0
                val curMatches = (data["matchesPlayed"] as? Number)?.toInt() ?: 0
                val curGolden = (data["unlockedGoldenSkin"] as? Boolean) ?: false
                val curEquip = (data["equipGoldenSkin"] as? Boolean) ?: false
                val name = (data["name"] as? String)?.take(24)?.ifBlank { defaultDisplayName() } ?: defaultDisplayName()

                val newWins = (curWins + if (won) 1 else 0).coerceAtMost(1_000_000)
                val newMatches = (curMatches + 1).coerceAtMost(1_000_000)
                val newGolden = curGolden || unlockedGoldenThisMatch
                val newEquip = if (unlockedGoldenThisMatch) true else curEquip

                tx.update(
                    userRef,
                    mapOf(
                        "wins" to newWins,
                        "matchesPlayed" to newMatches,
                        "unlockedGoldenSkin" to newGolden,
                        "equipGoldenSkin" to newEquip,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                tx.set(
                    boardRef,
                    hashMapOf<String, Any>(
                        "userId" to uid,
                        "displayName" to name,
                        "heroClass" to hero.id,
                        "wins" to newWins,
                        "matchesPlayed" to newMatches,
                        "hasGoldenSkin" to newGolden,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }.await()
        }
    }

    fun observeLeaderboard(): Flow<List<LeaderboardEntry>> =
        leaderboardCol
            .orderBy("wins", Query.Direction.DESCENDING)
            .limit(20)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { it.toLeaderboardEntry() }
            }

    fun observeWaitingLobbies(): Flow<List<LobbyRoom>> =
        lobbiesCol
            .whereEqualTo("status", "waiting")
            .snapshots()
            .map { snapshot ->
                snapshot.documents
                    .mapNotNull { it.toLobbyRoom() }
                    .sortedByDescending { it.updatedAtMillis }
            }

    fun observeLobby(lobbyId: String): Flow<LobbyRoom?> =
        lobbiesCol.document(lobbyId)
            .snapshots()
            .map { it.toLobbyRoom() }

    suspend fun createLobby(
        subject: Subject,
        semester: Semester,
    ): Result<LobbyRoom> = runCatchingFirestore(OperationType.CREATE, "lobbies") {
        val uid = requireUserId()
        val hostName = defaultDisplayName()
        val code = generateRoomCode()
        val docRef = lobbiesCol.document("room_$code")
        val payload = hashMapOf<String, Any>(
            "hostId" to uid,
            "hostName" to hostName,
            "code" to code,
            "subject" to subject.name,
            "semester" to semester.name,
            "status" to "waiting",
            "maxPlayers" to 10,
            "memberUids" to listOf(uid),
            "memberNames" to listOf(hostName),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        docRef.set(payload).await()
        LobbyRoom(
            id = docRef.id,
            hostId = uid,
            hostName = hostName,
            code = code,
            subject = subject.name,
            semester = semester.name,
            status = "waiting",
            maxPlayers = 10,
            memberUids = listOf(uid),
            memberNames = listOf(hostName),
        )
    }

    suspend fun joinLobbyByCode(rawCode: String): Result<LobbyRoom> {
        val code = rawCode.trim().uppercase().filter { it.isLetterOrDigit() }.take(8)
        if (code.length < 4) {
            return Result.failure(IllegalArgumentException("أدخل رمز غرفة صحيح (4 أحرف أو أرقام على الأقل)"))
        }
        val lobbyId = "room_$code"
        return joinLobby(lobbyId, expectedCode = code)
    }

    suspend fun joinLobby(lobbyId: String, expectedCode: String = ""): Result<LobbyRoom> =
        runCatchingFirestore(OperationType.UPDATE, "lobbies/$lobbyId") {
            val uid = requireUserId()
            val playerName = defaultDisplayName()
            val normalizedExpected = expectedCode.trim().uppercase().filter { it.isLetterOrDigit() }
            if (normalizedExpected.length < 4) {
                throw IllegalArgumentException("يجب إدخال رمز الغرفة للانضمام")
            }
            val ref = lobbiesCol.document(lobbyId)
            db.runTransaction { tx ->
                val snap = tx.get(ref)
                if (!snap.exists()) {
                    throw IllegalStateException("الغرفة غير موجودة أو الرمز غير صحيح")
                }
                val room = snap.toLobbyRoom() ?: throw IllegalStateException("بيانات الغرفة غير صالحة")
                if (room.status != "waiting") {
                    throw IllegalStateException("بدأت المعركة بالفعل في هذه الغرفة")
                }
                if (uid in room.memberUids) {
                    return@runTransaction room
                }
                if (room.code.uppercase() != normalizedExpected) {
                    throw IllegalStateException("رمز الغرفة غير صحيح")
                }
                if (room.memberUids.size >= room.maxPlayers) {
                    throw IllegalStateException("الغرفة ممتلئة")
                }
                val newUids = room.memberUids + uid
                val newNames = room.memberNames + playerName
                tx.update(
                    ref,
                    mapOf(
                        "memberUids" to newUids,
                        "memberNames" to newNames,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                room.copy(memberUids = newUids, memberNames = newNames)
            }.await()
        }

    suspend fun leaveLobby(lobbyId: String): Result<Unit> =
        runCatchingFirestore(OperationType.UPDATE, "lobbies/$lobbyId") {
            val uid = requireUserId()
            val ref = lobbiesCol.document(lobbyId)
            db.runTransaction { tx ->
                val snap = tx.get(ref)
                if (!snap.exists()) return@runTransaction
                val room = snap.toLobbyRoom() ?: return@runTransaction
                if (room.hostId == uid) {
                    tx.delete(ref)
                    return@runTransaction
                }
                val idx = room.memberUids.indexOf(uid)
                if (idx >= 0) {
                    val newUids = room.memberUids.toMutableList().apply { removeAt(idx) }
                    val newNames = room.memberNames.toMutableList().apply {
                        if (idx < size) removeAt(idx)
                    }
                    if (newUids.isEmpty()) {
                        tx.delete(ref)
                    } else {
                        tx.update(
                            ref,
                            mapOf(
                                "memberUids" to newUids,
                                "memberNames" to newNames,
                                "updatedAt" to FieldValue.serverTimestamp(),
                            )
                        )
                    }
                }
            }.await()
        }

    suspend fun updateLobbySettings(
        lobbyId: String,
        subject: Subject,
        semester: Semester,
    ): Result<Unit> = runCatchingFirestore(OperationType.UPDATE, "lobbies/$lobbyId") {
        lobbiesCol.document(lobbyId).update(
            mapOf(
                "subject" to subject.name,
                "semester" to semester.name,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
    }

    suspend fun startLobbyMatch(lobbyId: String): Result<Unit> =
        runCatchingFirestore(OperationType.UPDATE, "lobbies/$lobbyId") {
            lobbiesCol.document(lobbyId).update(
                mapOf(
                    "status" to "started",
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }

    private fun generateRoomCode(): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val random = SecureRandom()
        return buildString(6) {
            repeat(6) { append(alphabet[random.nextInt(alphabet.length)]) }
        }
    }

    private fun DocumentSnapshot.toPlayerProfile(): PlayerProfile {
        val uid = Firebase.auth.currentUser?.uid ?: id
        val data = data ?: return PlayerProfile(identifier = uid, name = defaultDisplayName())
        return PlayerProfile(
            identifier = uid,
            name = (data["name"] as? String)?.ifBlank { defaultDisplayName() } ?: defaultDisplayName(),
            wins = (data["wins"] as? Number)?.toInt() ?: 0,
            matchesPlayed = (data["matchesPlayed"] as? Number)?.toInt() ?: 0,
            unlockedGoldenSkin = (data["unlockedGoldenSkin"] as? Boolean) ?: false,
            equipGoldenSkin = (data["equipGoldenSkin"] as? Boolean) ?: false,
            selectedHero = HeroClass.entries.firstOrNull { it.id == (data["selectedHero"] as? String) }
                ?: HeroClass.SCIENTIST,
            selectedSubject = Subject.fromStorage(data["selectedSubject"] as? String),
            selectedSemester = Semester.fromStorage(data["selectedSemester"] as? String),
        )
    }

    private fun DocumentSnapshot.toLeaderboardEntry(): LeaderboardEntry? {
        val data = data ?: return null
        return LeaderboardEntry(
            id = id,
            userId = (data["userId"] as? String) ?: id,
            displayName = (data["displayName"] as? String)?.ifBlank { "بطل" } ?: "بطل",
            heroClass = (data["heroClass"] as? String) ?: HeroClass.SCIENTIST.id,
            wins = (data["wins"] as? Number)?.toInt() ?: 0,
            matchesPlayed = (data["matchesPlayed"] as? Number)?.toInt() ?: 0,
            hasGoldenSkin = (data["hasGoldenSkin"] as? Boolean) ?: false,
            updatedAtMillis = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?.toDate()?.time ?: 0L,
        )
    }

    private fun DocumentSnapshot.toLobbyRoom(): LobbyRoom? {
        val data = data ?: return null
        val uids = (data["memberUids"] as? List<*>)?.mapNotNull { it as? String } ?: return null
        val names = (data["memberNames"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
        return LobbyRoom(
            id = id,
            hostId = (data["hostId"] as? String) ?: "",
            hostName = (data["hostName"] as? String)?.ifBlank { "المضيف" } ?: "المضيف",
            code = (data["code"] as? String) ?: "",
            subject = (data["subject"] as? String) ?: Subject.SCIENCE.name,
            semester = (data["semester"] as? String) ?: Semester.FIRST.name,
            status = (data["status"] as? String) ?: "waiting",
            maxPlayers = (data["maxPlayers"] as? Number)?.toInt() ?: 10,
            memberUids = uids,
            memberNames = names,
            createdAtMillis = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?.toDate()?.time ?: 0L,
            updatedAtMillis = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?.toDate()?.time ?: 0L,
        )
    }

    private suspend inline fun <T> runCatchingFirestore(
        op: OperationType,
        path: String,
        crossinline block: suspend () -> T,
    ): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, op, path)
        Result.failure(e)
    }
}
