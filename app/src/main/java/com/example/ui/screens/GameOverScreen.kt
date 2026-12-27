package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.GameMode
import com.example.model.MatchResult
import com.example.ui.components.OrbxCoinIcon
import com.example.ui.theme.KaosDangerRed
import com.example.ui.theme.KaosElectricCyan
import com.example.ui.theme.KaosGold
import com.example.ui.theme.KaosGoldBright
import com.example.ui.theme.KaosIceWhite
import com.example.ui.theme.KaosNavy
import com.example.ui.theme.KaosNavyDeep

@Composable
fun GameOverScreen(
    result: MatchResult,
    totalWins: Int,
    onRematch: () -> Unit,
    onReturnLobby: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onReturnLobby() }
    val accent = if (result.isVictory) KaosGoldBright else KaosDangerRed

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.25f), KaosNavyDeep),
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(KaosNavy.copy(alpha = 0.94f))
                .border(2.5.dp, accent, RoundedCornerShape(26.dp))
                .padding(horizontal = 32.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = if (result.isVictory) Icons.Rounded.EmojiEvents else Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = accent,
            )
            val isTeamMode = result.gameMode == GameMode.TEAM_ARENA
            Text(
                text = when {
                    isTeamMode && result.isVictory -> "انتصار الفريق الأزرق!"
                    isTeamMode -> "فاز الفريق الأحمر"
                    result.isVictory -> "انتصار أسطوري!"
                    else -> "انتهت الجولة — المركز #${result.rank}"
                },
                style = MaterialTheme.typography.displayMedium,
                color = accent,
                fontWeight = FontWeight.Bold,
            )

            if (isTeamMode) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xDD071120))
                        .border(1.5.dp, KaosElectricCyan.copy(alpha = 0.8f), RoundedCornerShape(50))
                        .padding(horizontal = 18.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "الأزرق ${result.blueScore}",
                        color = Color(0xFF38BDF8),
                        fontWeight = FontWeight.Black,
                    )
                    Text(
                        text = "—",
                        color = KaosIceWhite.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${result.redScore} الأحمر",
                        color = Color(0xFFF87171),
                        fontWeight = FontWeight.Black,
                    )
                    Text(
                        text = "• ${result.arenaMap.labelAr}",
                        color = result.arenaMap.accentColor,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            if (result.isVictory) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(listOf(Color(0xFF7F1D1D), Color(0xFF0369A1))),
                        )
                        .border(2.dp, KaosElectricCyan, RoundedCornerShape(50))
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OrbxCoinIcon(size = 24.dp)
                    Text(
                        text = "VICTORY! YOU EARNED +10 ORBX",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatBox("الإقصاءات", "${result.kills}", KaosElectricCyan)
                StatBox("الإجابات الصحيحة", "${result.correctAnswers}", KaosGold)
                StatBox("ORBX المكتسبة", "+${result.orbxEarned}", Color(0xFF38BDF8))
                StatBox("مجموع الانتصارات", "$totalWins", KaosGoldBright)
            }

            if (result.goldenSkinWonThisMatch) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(KaosGold.copy(alpha = 0.25f))
                        .border(1.5.dp, KaosGoldBright, RoundedCornerShape(50))
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = "حصلت على السكن الذهبي الأسطوري!",
                        style = MaterialTheme.typography.labelLarge,
                        color = KaosGoldBright,
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Button(
                    onClick = onRematch,
                    colors = ButtonDefaults.buttonColors(containerColor = KaosGold, contentColor = KaosNavyDeep),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(50.dp)
                        .width(170.dp)
                        .testTag("rematch_button"),
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Text("جولة جديدة", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onReturnLobby,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(50.dp)
                        .width(150.dp)
                        .testTag("return_lobby_button"),
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = null, tint = KaosIceWhite)
                    Text("اللوبي", color = KaosIceWhite)
                }
            }
        }
    }
}

@Composable
private fun StatBox(label: String, value: String, color: Color) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(KaosNavyDeep)
            .border(1.dp, color.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = KaosIceWhite.copy(alpha = 0.8f))
    }
}
