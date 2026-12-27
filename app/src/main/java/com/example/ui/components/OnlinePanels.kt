package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MeetingRoom
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CloudUiState
import com.example.data.LeaderboardEntry
import com.example.data.LobbyRoom
import com.example.model.HeroClass
import com.example.model.Semester
import com.example.model.Subject
import com.example.ui.portraitRes
import com.example.ui.theme.KaosDangerRed
import com.example.ui.theme.KaosElectricCyan
import com.example.ui.theme.KaosEmerald
import com.example.ui.theme.KaosGold
import com.example.ui.theme.KaosGoldBright
import com.example.ui.theme.KaosIceWhite
import com.example.ui.theme.KaosNavy
import com.example.ui.theme.KaosNavyDeep
import com.example.ui.theme.KaosRoyalBlue

@Composable
fun LeaderboardModal(
    state: CloudUiState<List<LeaderboardEntry>>,
    currentUid: String,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xAA020612))
            .clickable(onClick = onDismiss)
            .padding(horizontal = 28.dp, vertical = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(24.dp))
                .background(KaosNavyDeep)
                .border(2.dp, KaosGold, RoundedCornerShape(24.dp))
                .clickable(enabled = false) {}
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.Leaderboard, contentDescription = null, tint = KaosGold, modifier = Modifier.size(26.dp))
                    Text(
                        text = "لوحة المتصدرين العالمية",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_leaderboard_button"),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = KaosIceWhite)
                }
            }

            when (state) {
                CloudUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = KaosGold)
                    }
                }
                is CloudUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(state.messageAr, color = KaosDangerRed, style = MaterialTheme.typography.titleMedium)
                    }
                }
                is CloudUiState.Success -> {
                    val entries = state.data
                    if (entries.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "كن أول بطل يتصدر القائمة! العب الآن وسجّل انتصارك",
                                color = KaosIceWhite.copy(alpha = 0.8f),
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            itemsIndexed(entries, key = { _, e -> e.userId }) { index, entry ->
                                val isMe = entry.userId == currentUid
                                val hero = HeroClass.entries.firstOrNull { it.id == entry.heroClass } ?: HeroClass.SCIENTIST
                                val rankColor = when (index) {
                                    0 -> KaosGoldBright
                                    1 -> Color(0xFFCBD5E1)
                                    2 -> Color(0xFFD97706)
                                    else -> KaosElectricCyan
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (isMe) KaosRoyalBlue.copy(alpha = 0.45f) else KaosNavy)
                                        .border(
                                            width = if (isMe) 2.dp else 1.dp,
                                            color = if (isMe) KaosElectricCyan else Color(0x33FFFFFF),
                                            shape = RoundedCornerShape(14.dp),
                                        )
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(rankColor.copy(alpha = 0.2f))
                                            .border(1.5.dp, rankColor, CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "${index + 1}",
                                            color = rankColor,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp,
                                        )
                                    }
                                    Image(
                                        painter = painterResource(id = hero.portraitRes()),
                                        contentDescription = hero.titleAr,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .border(1.5.dp, if (entry.hasGoldenSkin) KaosGoldBright else hero.primaryColor, CircleShape),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Text(
                                                text = if (isMe) "${entry.displayName} (أنت)" else entry.displayName,
                                                color = Color.White,
                                                style = MaterialTheme.typography.titleMedium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            if (entry.hasGoldenSkin) {
                                                Icon(
                                                    Icons.Rounded.AutoAwesome,
                                                    contentDescription = "السكن الذهبي",
                                                    tint = KaosGoldBright,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${hero.titleAr} • ${entry.matchesPlayed} مباراة",
                                            color = KaosIceWhite.copy(alpha = 0.7f),
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(KaosGold.copy(alpha = 0.16f))
                                            .padding(horizontal = 10.dp, vertical = 4.dp),
                                    ) {
                                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = KaosGold, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = "${entry.wins}",
                                            color = KaosGoldBright,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.labelLarge,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OnlineLobbiesModal(
    lobbiesState: CloudUiState<List<LobbyRoom>>,
    activeLobby: LobbyRoom?,
    currentUid: String,
    actionError: String?,
    isBusy: Boolean,
    selectedSubject: Subject,
    selectedSemester: Semester,
    onCreateLobby: () -> Unit,
    onJoinLobbyByCode: (String) -> Unit,
    onJoinLobby: (lobbyId: String, enteredCode: String) -> Unit,
    onLeaveLobby: () -> Unit,
    onStartLobbyMatch: () -> Unit,
    onClearError: () -> Unit,
    onDismiss: () -> Unit,
    isCloudSignedIn: Boolean = true,
    lanHostIp: String? = null,
    onJoinLanByCodeAndIp: (code: String, hostIp: String) -> Unit = { c, _ -> onJoinLobbyByCode(c) },
) {
    var codeInput by remember { mutableStateOf("") }
    var hostIpInput by remember { mutableStateOf("") }
    var targetRoomForCode by remember { mutableStateOf<LobbyRoom?>(null) }
    var promptCodeInput by remember { mutableStateOf("") }
    var promptCodeError by remember { mutableStateOf<String?>(null) }
    var copiedCode by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xAA020612))
            .clickable(onClick = onDismiss)
            .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .fillMaxHeight(0.94f)
                .clip(RoundedCornerShape(24.dp))
                .background(KaosNavyDeep)
                .border(2.dp, KaosElectricCyan, RoundedCornerShape(24.dp))
                .clickable(enabled = false) {}
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = if (isCloudSignedIn) Icons.Rounded.Public else Icons.Rounded.Wifi,
                        contentDescription = null,
                        tint = KaosElectricCyan,
                        modifier = Modifier.size(26.dp),
                    )
                    Text(
                        text = if (isCloudSignedIn) {
                            "الغرف الأونلاين (تجمع الأصدقاء)"
                        } else {
                            "غرف الأصدقاء (Wi-Fi / محلي — بدون Google)"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_lobbies_button"),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = KaosIceWhite)
                }
            }

            if (actionError != null) {
                Text(
                    text = actionError,
                    color = KaosDangerRed,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(KaosDangerRed.copy(alpha = 0.14f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Active room panel OR Create/Join panel
                Column(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(18.dp))
                        .background(KaosNavy)
                        .border(1.dp, KaosRoyalBlue, RoundedCornerShape(18.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (activeLobby != null) {
                        val isHost = activeLobby.hostId == currentUid
                        val roomSubject = Subject.fromStorage(activeLobby.subject)
                        val roomSem = Semester.fromStorage(activeLobby.semester)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text("رمز الغرفة السري", color = KaosIceWhite.copy(alpha = 0.75f), style = MaterialTheme.typography.labelSmall)
                                Text(
                                    text = activeLobby.code,
                                    color = KaosGoldBright,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                if (!isCloudSignedIn && !lanHostIp.isNullOrBlank()) {
                                    Text(
                                        text = "IP: $lanHostIp",
                                        color = KaosElectricCyan,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(KaosNavyDeep)
                                    .border(1.dp, KaosElectricCyan, RoundedCornerShape(12.dp))
                                    .clickable {
                                        val shareText = if (!isCloudSignedIn && !lanHostIp.isNullOrBlank()) {
                                            "${activeLobby.code}@$lanHostIp"
                                        } else {
                                            activeLobby.code
                                        }
                                        clipboard.setText(AnnotatedString(shareText))
                                        copiedCode = true
                                    }
                                    .padding(horizontal = 10.dp)
                                    .testTag("copy_room_code_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = if (copiedCode) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                    contentDescription = "نسخ الرمز",
                                    tint = if (copiedCode) KaosEmerald else KaosElectricCyan,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = if (copiedCode) "تم النسخ" else if (!isCloudSignedIn && !lanHostIp.isNullOrBlank()) "نسخ الرمز@IP" else "نسخ الرمز",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (copiedCode) KaosEmerald else KaosElectricCyan,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                        if (!isCloudSignedIn) {
                            Text(
                                text = "أرسل الرمز وعنوان IP لأصدقائك على نفس الـ Wi-Fi أو نقطة الاتصال، أو اضغط ابدأ المعركة للعب مع البوتات.",
                                color = KaosIceWhite.copy(alpha = 0.78f),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                        Text(
                            text = "${roomSubject.labelAr} • ${roomSem.labelAr} • ${activeLobby.memberUids.size}/${activeLobby.maxPlayers}",
                            color = KaosElectricCyan,
                            style = MaterialTheme.typography.labelLarge,
                        )
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            itemsIndexed(activeLobby.memberNames) { idx, name ->
                                val memberIsHost = activeLobby.memberUids.getOrNull(idx) == activeLobby.hostId
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(KaosNavyDeep)
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(name, color = Color.White, style = MaterialTheme.typography.labelLarge)
                                    if (memberIsHost) {
                                        Text("المضيف", color = KaosGold, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = onLeaveLobby,
                                enabled = !isBusy,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("leave_lobby_button"),
                            ) {
                                Text("مغادرة", color = KaosDangerRed)
                            }
                            if (isHost) {
                                Button(
                                    onClick = onStartLobbyMatch,
                                    enabled = !isBusy,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = KaosGold,
                                        contentColor = KaosNavyDeep,
                                    ),
                                    modifier = Modifier
                                        .weight(1.4f)
                                        .height(48.dp)
                                        .testTag("start_online_lobby_button"),
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("ابدأ المعركة", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        Text(
                            text = "إنشاء غرفة جديدة",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "المادة: ${selectedSubject.labelAr} • ${selectedSemester.labelAr}",
                            color = KaosElectricCyan,
                            style = MaterialTheme.typography.labelSmall,
                        )
                        Button(
                            onClick = onCreateLobby,
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = KaosGold,
                                contentColor = KaosNavyDeep,
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("create_lobby_button"),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("إنشاء غرفة ومشاركة الرمز", fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "أو انضم برمز الغرفة",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        if (!isCloudSignedIn) {
                            OutlinedTextField(
                                value = hostIpInput,
                                onValueChange = {
                                    hostIpInput = it.trim().take(24)
                                    onClearError()
                                },
                                singleLine = true,
                                label = { Text("عنوان IP للمضيف") },
                                placeholder = { Text("مثال: 192.168.1.5") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = KaosElectricCyan,
                                    unfocusedBorderColor = KaosRoyalBlue,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("lan_host_ip_input"),
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedTextField(
                                value = codeInput,
                                onValueChange = { raw ->
                                    if (!isCloudSignedIn && raw.contains("@")) {
                                        val parts = raw.split("@", limit = 2)
                                        codeInput = parts[0].trim().uppercase().filter { it.isLetterOrDigit() }.take(8)
                                        if (parts.getOrNull(1)?.isNotBlank() == true) {
                                            hostIpInput = parts[1].trim().take(24)
                                        }
                                    } else {
                                        codeInput = if (isCloudSignedIn) {
                                            raw.uppercase().take(8)
                                        } else {
                                            raw.trim().uppercase().take(32)
                                        }
                                    }
                                    onClearError()
                                },
                                singleLine = true,
                                placeholder = { Text(if (isCloudSignedIn) "AB12CD" else "AB12CD أو الرمز@IP") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = KaosElectricCyan,
                                    unfocusedBorderColor = KaosRoyalBlue,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("lobby_code_input"),
                            )
                            Button(
                                onClick = {
                                    if (isCloudSignedIn) {
                                        onJoinLobbyByCode(codeInput)
                                    } else {
                                        onJoinLanByCodeAndIp(codeInput, hostIpInput)
                                    }
                                },
                                enabled = !isBusy && codeInput.trim().length >= 4,
                                colors = ButtonDefaults.buttonColors(containerColor = KaosEmerald, contentColor = KaosNavyDeep),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("join_by_code_button"),
                            ) {
                                Text("دخول", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Live open rooms list OR Wi-Fi room guide (when not signed in with Google)
                Column(
                    modifier = Modifier
                        .weight(1.05f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(18.dp))
                        .background(KaosNavy)
                        .border(1.dp, KaosRoyalBlue, RoundedCornerShape(18.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = if (isCloudSignedIn) Icons.Rounded.MeetingRoom else Icons.Rounded.Wifi,
                            contentDescription = null,
                            tint = KaosGold,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = if (isCloudSignedIn) "الغرف المتاحة الآن" else "طريقة اللعب بدون حساب Google",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    if (!isCloudSignedIn) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(14.dp))
                                .background(KaosNavyDeep)
                                .border(1.dp, KaosElectricCyan.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "1) اضغط \"إنشاء غرفة ومشاركة الرمز\" لإنشاء غرفة خاصة فوراً بدون Google.",
                                color = KaosIceWhite,
                                style = MaterialTheme.typography.labelLarge,
                            )
                            Text(
                                text = "2) انسخ (الرمز@IP) وأرسله لأصدقائك المتصلين بنفس الـ Wi-Fi أو نقطة الاتصال.",
                                color = KaosIceWhite,
                                style = MaterialTheme.typography.labelLarge,
                            )
                            Text(
                                text = "3) يلصق الصديق الصيغة في خانة الرمز ويضغط \"دخول\" ثم يبدأ المضيف المعركة للجميع!",
                                color = KaosIceWhite,
                                style = MaterialTheme.typography.labelLarge,
                            )
                            Spacer(Modifier.weight(1f))
                            Text(
                                text = "ملاحظة: الغرف عبر الإنترنت بين شبكات مختلفة تتطلب تسجيل الدخول بحساب Google.",
                                color = KaosGoldBright,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    } else when (lobbiesState) {
                        CloudUiState.Loading -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = KaosElectricCyan)
                            }
                        }
                        is CloudUiState.Error -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(lobbiesState.messageAr, color = KaosDangerRed, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                        is CloudUiState.Success -> {
                            if (lobbiesState.data.isEmpty()) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "لا توجد غرف مفتوحة حالياً — أنشئ غرفة جديدة!",
                                        color = KaosIceWhite.copy(alpha = 0.72f),
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    items(lobbiesState.data, key = { it.id }) { room ->
                                        val subj = Subject.fromStorage(room.subject)
                                        val isMember = currentUid in room.memberUids
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(KaosNavyDeep)
                                                .border(1.dp, if (isMember) KaosGold else Color(0x33FFFFFF), RoundedCornerShape(12.dp))
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Lock,
                                                        contentDescription = null,
                                                        tint = if (isMember) KaosGoldBright else KaosElectricCyan,
                                                        modifier = Modifier.size(15.dp),
                                                    )
                                                    Text(
                                                        text = if (isMember) "${room.hostName} • ${room.code}" else "${room.hostName} • غرفة برمز",
                                                        color = Color.White,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                }
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                ) {
                                                    Icon(Icons.Rounded.Groups, contentDescription = null, tint = KaosElectricCyan, modifier = Modifier.size(14.dp))
                                                    Text(
                                                        text = "${room.memberUids.size}/${room.maxPlayers} • ${subj.labelAr}",
                                                        color = KaosIceWhite.copy(alpha = 0.75f),
                                                        style = MaterialTheme.typography.labelSmall,
                                                    )
                                                }
                                            }
                                            Button(
                                                onClick = {
                                                    promptCodeInput = ""
                                                    promptCodeError = null
                                                    targetRoomForCode = room
                                                },
                                                enabled = !isBusy && !isMember,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (isMember) KaosRoyalBlue else KaosElectricCyan,
                                                    contentColor = KaosNavyDeep,
                                                ),
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .testTag("open_room_code_prompt_${room.id}"),
                                            ) {
                                                Text(if (isMember) "منضم" else "أدخل الرمز", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Required Room Code Prompt Overlay (prevents direct entry without knowing the room code!)
        val roomPrompt = targetRoomForCode
        if (roomPrompt != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xBB020612))
                    .clickable { targetRoomForCode = null },
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 380.dp)
                        .fillMaxWidth(0.9f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(KaosNavyDeep)
                        .border(2.dp, KaosGold, RoundedCornerShape(20.dp))
                        .clickable(enabled = false) {}
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = KaosGoldBright)
                        Text(
                            text = "غرفة ${roomPrompt.hostName} — أدخل الرمز",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    OutlinedTextField(
                        value = promptCodeInput,
                        onValueChange = {
                            promptCodeInput = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(8)
                            promptCodeError = null
                        },
                        label = { Text("رمز الغرفة") },
                        placeholder = { Text("مثال: AB12CD") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = KaosGoldBright,
                            unfocusedBorderColor = KaosRoyalBlue,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("room_code_dialog_input"),
                    )
                    if (promptCodeError != null) {
                        Text(
                            text = promptCodeError!!,
                            color = KaosDangerRed,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = { targetRoomForCode = null },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("room_code_dialog_cancel"),
                        ) {
                            Text("إلغاء", color = KaosIceWhite)
                        }
                        Button(
                            onClick = {
                                val entered = promptCodeInput.trim().uppercase()
                                if (entered.length < 4) {
                                    promptCodeError = "أدخل رمز الغرفة كاملاً"
                                } else if (entered != roomPrompt.code.uppercase()) {
                                    promptCodeError = "رمز الغرفة غير صحيح"
                                } else {
                                    val rid = roomPrompt.id
                                    targetRoomForCode = null
                                    onJoinLobby(rid, entered)
                                }
                            },
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = KaosGold, contentColor = KaosNavyDeep),
                            modifier = Modifier
                                .weight(1.3f)
                                .height(48.dp)
                                .testTag("room_code_dialog_confirm"),
                        ) {
                            Text("دخول للغرفة", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
