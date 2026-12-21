package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CloudUiState
import com.example.data.LeaderboardEntry
import com.example.data.LobbyRoom
import com.example.model.BackAccessory
import com.example.model.Difficulty
import com.example.model.HeroClass
import com.example.model.PlayerProfile
import com.example.model.Semester
import com.example.model.Subject
import com.example.ui.components.LeaderboardModal
import com.example.ui.components.OnlineLobbiesModal
import com.example.ui.components.OrbxBadgePill
import com.example.ui.portraitRes
import com.example.ui.theme.KaosElectricCyan
import com.example.ui.theme.KaosGold
import com.example.ui.theme.KaosGoldBright
import com.example.ui.theme.KaosIceWhite
import com.example.ui.theme.KaosNavy
import com.example.ui.theme.KaosNavyDeep
import com.example.ui.theme.KaosRoyalBlue

@Composable
fun LobbyScreen(
    profile: PlayerProfile,
    currentUid: String,
    leaderboardState: CloudUiState<List<LeaderboardEntry>>,
    waitingLobbiesState: CloudUiState<List<LobbyRoom>>,
    activeLobby: LobbyRoom?,
    onlineBusy: Boolean,
    onlineError: String?,
    onCreateLobby: (Subject, Semester) -> Unit,
    onJoinLobbyByCode: (String) -> Unit,
    onJoinLobby: (String) -> Unit,
    onLeaveLobby: () -> Unit,
    onStartLobbyMatch: () -> Unit,
    onClearOnlineError: () -> Unit,
    onLogout: () -> Unit,
    onStartBattle: (HeroClass, Subject, Semester, Boolean, Difficulty) -> Unit,
    selectedBackAccessory: BackAccessory = BackAccessory.ROYAL_CAPE,
    onSelectBackAccessory: (BackAccessory) -> Unit = {},
    orbxBalance: Int = 0,
    onOpenOrbxShop: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var showLeaderboard by remember { mutableStateOf(false) }
    var showLobbies by remember { mutableStateOf(false) }

    BackHandler {
        when {
            showLeaderboard -> showLeaderboard = false
            showLobbies -> showLobbies = false
            else -> onLogout()
        }
    }

    var selectedHero by remember(profile.selectedHero) { mutableStateOf(profile.selectedHero) }
    var selectedSubject by remember(profile.selectedSubject) { mutableStateOf(profile.selectedSubject) }
    var selectedSemester by remember(profile.selectedSemester) { mutableStateOf(profile.selectedSemester) }
    var equipGolden by remember(profile.equipGoldenSkin, profile.unlockedGoldenSkin) {
        mutableStateOf(profile.unlockedGoldenSkin && profile.equipGoldenSkin)
    }
    var selectedDifficulty by remember { mutableStateOf(Difficulty.EASY) }
    var chosenAccessory by remember(selectedBackAccessory) { mutableStateOf(selectedBackAccessory) }

    val openRoomsCount = (waitingLobbiesState as? CloudUiState.Success)?.data?.size ?: 0

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_kaos_hero_1797731778964),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xDD071120), Color(0xC20B1C36), Color(0xEC071120)),
                    )
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    IconButton(
                        onClick = onLogout,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(KaosNavy.copy(alpha = 0.85f))
                            .testTag("logout_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = "تسجيل الخروج",
                            tint = KaosIceWhite,
                        )
                    }
                    Column {
                        Text(
                            text = "غرفة الانتظار — ${profile.name.ifBlank { "البطل" }}",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                        )
                        Text(
                            text = "حساب Google متصل • سحابي • 10 لاعبين",
                            style = MaterialTheme.typography.labelSmall,
                            color = KaosElectricCyan,
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // Online Lobbies Pill
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(50))
                            .background(KaosNavy)
                            .border(1.5.dp, KaosElectricCyan, RoundedCornerShape(50))
                            .clickable { showLobbies = true }
                            .padding(horizontal = 12.dp)
                            .testTag("open_lobbies_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(Icons.Rounded.Public, contentDescription = "الغرف الأونلاين", tint = KaosElectricCyan, modifier = Modifier.size(18.dp))
                        Text(
                            text = if (openRoomsCount > 0) "الغرف ($openRoomsCount)" else "الغرف",
                            style = MaterialTheme.typography.labelLarge,
                            color = KaosElectricCyan,
                        )
                    }
                    // Global Leaderboard Pill
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(50))
                            .background(KaosNavy)
                            .border(1.5.dp, KaosGold, RoundedCornerShape(50))
                            .clickable { showLeaderboard = true }
                            .padding(horizontal = 12.dp)
                            .testTag("open_leaderboard_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(Icons.Rounded.Leaderboard, contentDescription = "المتصدرون", tint = KaosGold, modifier = Modifier.size(18.dp))
                        Text("المتصدرون", style = MaterialTheme.typography.labelLarge, color = KaosGold)
                    }
                    if (profile.unlockedGoldenSkin) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(KaosGold.copy(alpha = 0.2f))
                                .border(1.dp, KaosGoldBright, RoundedCornerShape(50))
                                .padding(horizontal = 10.dp, vertical = 2.dp),
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = KaosGoldBright, modifier = Modifier.size(16.dp))
                            Switch(
                                checked = equipGolden,
                                onCheckedChange = { equipGolden = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = KaosNavyDeep, checkedTrackColor = KaosGoldBright),
                            )
                        }
                    }
                    OrbxBadgePill(
                        balance = orbxBalance,
                        onClick = onOpenOrbxShop,
                    )
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(KaosNavy)
                            .border(1.dp, KaosElectricCyan.copy(alpha = 0.65f), CircleShape)
                            .testTag("lobby_settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "إعدادات التحكم",
                            tint = KaosElectricCyan,
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(KaosNavy)
                            .border(1.dp, KaosGold, RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = "الانتصارات", tint = KaosGold, modifier = Modifier.size(16.dp))
                        Text("${profile.wins}", style = MaterialTheme.typography.labelLarge, color = KaosGold)
                    }
                }
            }

            // Middle: Full Illustrated Hero Portrait Cards + Subject/Semester (compact so all rows fit!)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.SpaceEvenly,
            ) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp),
                ) {
                    items(HeroClass.entries) { hero ->
                        val selected = hero == selectedHero
                        Box(
                            modifier = Modifier
                                .width(138.dp)
                                .height(106.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(KaosNavyDeep)
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) hero.primaryColor else Color(0x44FFFFFF),
                                    shape = RoundedCornerShape(18.dp),
                                )
                                .clickable { selectedHero = hero }
                                .testTag("hero_card_${hero.id}"),
                        ) {
                            Image(
                                painter = painterResource(id = hero.portraitRes()),
                                contentDescription = hero.titleAr,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, Color(0x22000000), Color(0xEE071120)),
                                        )
                                    ),
                            )
                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(hero.primaryColor)
                                        .padding(horizontal = 8.dp, vertical = 2.dp),
                                ) {
                                    Text("مختار", style = MaterialTheme.typography.labelSmall, color = KaosNavyDeep, fontSize = 9.sp)
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = hero.titleAr,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = hero.abilityAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = hero.primaryColor,
                                    fontSize = 9.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                // Subjects & Semesters row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LazyRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        items(Subject.entries) { subj ->
                            val selected = subj == selectedSubject
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) subj.accentColor else KaosNavyDeep.copy(alpha = 0.88f))
                                    .border(1.dp, if (selected) Color.White else subj.accentColor.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                                    .clickable { selectedSubject = subj }
                                    .padding(horizontal = 13.dp, vertical = 12.dp)
                                    .testTag("subject_${subj.name.lowercase()}"),
                            ) {
                                Text(
                                    text = subj.labelAr,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) KaosNavyDeep else Color.White,
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Semester.entries.forEach { sem ->
                            val selected = sem == selectedSemester
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) KaosRoyalBlue else KaosNavyDeep.copy(alpha = 0.88f))
                                    .border(1.dp, if (selected) KaosElectricCyan else Color(0x44FFFFFF), RoundedCornerShape(12.dp))
                                    .clickable { selectedSemester = sem }
                                    .padding(horizontal = 10.dp, vertical = 12.dp)
                                    .testTag("semester_${sem.name.lowercase()}"),
                            ) {
                                Text(
                                    text = sem.labelAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }
            }

            // Difficulty Level + Back Accessory row (compact for landscape)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "المستوى:",
                        style = MaterialTheme.typography.labelLarge,
                        color = KaosGoldBright,
                        fontWeight = FontWeight.Bold,
                    )
                    Difficulty.entries.forEach { diff ->
                        val active = diff == selectedDifficulty
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) diff.accentColor else KaosNavyDeep.copy(alpha = 0.88f))
                                .border(
                                    width = if (active) 2.5.dp else 1.dp,
                                    color = if (active) Color.White else diff.accentColor.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .clickable { selectedDifficulty = diff }
                                .padding(horizontal = 14.dp)
                                .testTag("difficulty_${diff.name.lowercase()}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = diff.labelAr,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) KaosNavyDeep else Color.White,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    text = "خلفية:",
                    style = MaterialTheme.typography.labelLarge,
                    color = KaosElectricCyan,
                    fontWeight = FontWeight.Bold,
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    items(BackAccessory.entries) { acc ->
                        val active = acc == chosenAccessory
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) acc.accentColor else KaosNavyDeep.copy(alpha = 0.88f))
                                .border(
                                    width = if (active) 2.dp else 1.dp,
                                    color = if (active) Color.White else acc.accentColor.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .clickable {
                                    chosenAccessory = acc
                                    onSelectBackAccessory(acc)
                                }
                                .padding(horizontal = 11.dp)
                                .testTag("back_accessory_${acc.id}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = acc.labelAr,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) KaosNavyDeep else Color.White,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            // Bottom Start Battle Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Groups, contentDescription = null, tint = KaosElectricCyan, modifier = Modifier.size(20.dp))
                    val roomHint = if (activeLobby != null) " • غرفة ${activeLobby.code}" else ""
                    Column {
                        Text(
                            text = "${selectedHero.titleAr} • ${selectedSubject.labelAr} • ${selectedDifficulty.labelAr}$roomHint",
                            style = MaterialTheme.typography.titleMedium,
                            color = KaosIceWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = selectedDifficulty.descAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = selectedDifficulty.accentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Button(
                    onClick = { onStartBattle(selectedHero, selectedSubject, selectedSemester, equipGolden, selectedDifficulty) },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KaosGold,
                        contentColor = KaosNavyDeep,
                    ),
                    modifier = Modifier
                        .height(52.dp)
                        .width(220.dp)
                        .testTag("start_battle_button"),
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(26.dp))
                    Text(
                        text = "بدء المعركة",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        if (showLeaderboard) {
            LeaderboardModal(
                state = leaderboardState,
                currentUid = currentUid,
                onDismiss = { showLeaderboard = false },
            )
        }
        if (showLobbies) {
            OnlineLobbiesModal(
                lobbiesState = waitingLobbiesState,
                activeLobby = activeLobby,
                currentUid = currentUid,
                actionError = onlineError,
                isBusy = onlineBusy,
                selectedSubject = selectedSubject,
                selectedSemester = selectedSemester,
                onCreateLobby = { onCreateLobby(selectedSubject, selectedSemester) },
                onJoinLobbyByCode = onJoinLobbyByCode,
                onJoinLobby = onJoinLobby,
                onLeaveLobby = onLeaveLobby,
                onStartLobbyMatch = onStartLobbyMatch,
                onClearError = onClearOnlineError,
                onDismiss = { showLobbies = false },
            )
        }
    }
}
