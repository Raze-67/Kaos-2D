package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.ActiveQuiz
import com.example.model.QuizPurpose
import com.example.model.SupportCardType
import com.example.ui.theme.KaosElectricCyan
import com.example.ui.theme.KaosGold
import com.example.ui.theme.KaosGoldBright
import com.example.ui.theme.KaosIceWhite
import com.example.ui.theme.KaosNavy
import com.example.ui.theme.KaosNavyDeep
import com.example.ui.theme.KaosRoyalBlue

@Composable
fun QuizOverlay(
    quiz: ActiveQuiz,
    eliminateCardCount: Int,
    onAnswer: (Int) -> Unit,
    onUseEliminateTwo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val headerColor = when (quiz.purpose) {
        QuizPurpose.UPGRADE_BENCH -> KaosRoyalBlue
        QuizPurpose.FREEZE_ENEMY -> KaosElectricCyan
        QuizPurpose.MYTHIC_FUSION -> KaosGold
        QuizPurpose.CHEST_SCIENCE -> quiz.question.subject.accentColor
        QuizPurpose.LOBBY_WARMUP -> KaosElectricCyan
        QuizPurpose.TEAM_ARENA_WEAPON -> KaosGoldBright
    }
    val headerText = when (quiz.purpose) {
        QuizPurpose.UPGRADE_BENCH -> "طاولة التطوير (${quiz.question.subject.labelAr}) ${quiz.correctCount}/${quiz.requiredCount}"
        QuizPurpose.FREEZE_ENEMY -> "سؤال تجميد الخصم • ${quiz.question.subject.labelAr}"
        QuizPurpose.MYTHIC_FUSION -> "سلسلة الدمج الأسطوري • ${quiz.question.subject.labelAr}"
        QuizPurpose.CHEST_SCIENCE -> "صندوق ${quiz.question.subject.labelAr} — أجب لفتح الغنيمة!"
        QuizPurpose.LOBBY_WARMUP -> "ساحة الإحماء (${quiz.question.subject.labelAr}) — +5 درع!"
        QuizPurpose.TEAM_ARENA_WEAPON -> "سؤال (${quiz.question.subject.labelAr}) — +20 ORBX وسلاح!"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0x88040B16)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth(0.86f)
                .clip(RoundedCornerShape(22.dp))
                .background(KaosNavy.copy(alpha = 0.96f))
                .border(2.dp, headerColor, RoundedCornerShape(22.dp))
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = headerText,
                    style = MaterialTheme.typography.titleMedium,
                    color = headerColor,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${quiz.timeRemaining.toInt()}ث",
                    style = MaterialTheme.typography.titleLarge,
                    color = if (quiz.timeRemaining <= 4f) KaosGoldBright else KaosIceWhite,
                )
            }

            // Timer progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0x44FFFFFF)),
            ) {
                val frac = (quiz.timeRemaining / quiz.timeTotal.coerceAtLeast(1f)).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth(frac)
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(headerColor),
                )
            }

            Text(
                text = quiz.question.prompt,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                textAlign = TextAlign.Center,
            )

            // 2×2 options grid for landscape thumb comfort
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (row in 0..1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        for (col in 0..1) {
                            val idx = row * 2 + col
                            val eliminated = idx in quiz.eliminatedIndices
                            val text = quiz.question.options.getOrElse(idx) { "" }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (eliminated) Color(0x22FFFFFF) else KaosNavyDeep)
                                    .border(
                                        width = 1.5.dp,
                                        color = if (eliminated) Color(0x22FFFFFF) else headerColor.copy(alpha = 0.7f),
                                        shape = RoundedCornerShape(14.dp),
                                    )
                                    .clickable(enabled = !eliminated) { onAnswer(idx) }
                                    .padding(horizontal = 12.dp, vertical = 12.dp)
                                    .testTag("quiz_option_$idx"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = if (eliminated) "—" else text,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (eliminated) Color.White.copy(alpha = 0.25f) else Color.White,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }

            if (eliminateCardCount > 0 && quiz.eliminatedIndices.isEmpty()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(SupportCardType.ELIMINATE_TWO.color.copy(alpha = 0.25f))
                        .border(1.5.dp, SupportCardType.ELIMINATE_TWO.color, RoundedCornerShape(50))
                        .clickable { onUseEliminateTwo() }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("quiz_eliminate_two_button"),
                ) {
                    Text(
                        text = "استخدم بطاقة حذف إجابتين (x$eliminateCardCount)",
                        style = MaterialTheme.typography.labelLarge,
                        color = SupportCardType.ELIMINATE_TWO.color,
                    )
                }
            }
        }
    }
}
