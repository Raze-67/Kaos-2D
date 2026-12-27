package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameHudState
import com.example.ui.theme.KaosDangerRed
import com.example.ui.theme.KaosElectricCyan
import com.example.ui.theme.KaosGoldBright
import com.example.ui.theme.KaosIceWhite

@Composable
fun WarmupLobbyOverlay(
    hud: GameHudState,
    onStartWarmupQuiz: () -> Unit,
    onLaunchNow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xE007182B))
                .border(1.5.dp, KaosElectricCyan.copy(alpha = 0.8f), RoundedCornerShape(18.dp))
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(Icons.Rounded.Shield, contentDescription = null, tint = KaosElectricCyan)
            Column {
                Text(
                    text = "ساحة الإحماء • الإقلاع بعد ${hud.lobbyCountdown.toInt().coerceAtLeast(0)} ثانية",
                    color = KaosIceWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                )
                Text(
                    text = "درع زائد مكتسب من الأسئلة: +${hud.lobbyWarmupBonusShield} (بدون حد أقصى!)",
                    color = Color(0xFF7DD3FC),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = onStartWarmupQuiz,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("warmup_quiz_button"),
                colors = ButtonDefaults.buttonColors(containerColor = KaosElectricCyan),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Rounded.Quiz, contentDescription = null, tint = Color(0xFF041221))
                Text(
                    text = "  سؤال (+5 درع زائد)",
                    color = Color(0xFF041221),
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                )
            }

            Button(
                onClick = onLaunchNow,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("host_launch_aircraft_button"),
                colors = ButtonDefaults.buttonColors(containerColor = KaosGoldBright),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Rounded.AirplanemodeActive, contentDescription = null, tint = Color(0xFF1F1600))
                Text(
                    text = "  إقلاع طائرة Sibertron الآن",
                    color = Color(0xFF1F1600),
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                )
            }
        }
    }
}

@Composable
fun SibertronAircraftOverlay(
    hud: GameHudState,
    onJump: () -> Unit,
    onToggleView: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Cartoon robot Sibertron speech bubble + mini illustration
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.horizontalGradient(listOf(Color(0xE80F172A), Color(0xE81E3A8A))),
                )
                .border(2.dp, KaosGoldBright, RoundedCornerShape(20.dp))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SibertronRobotIcon(modifier = Modifier.size(56.dp, 40.dp))
            Column {
                Text(
                    text = "Sibertron: \"${hud.sibertronLine.ifBlank { "لتبدأ اللعبة ههههههه!" }}\"",
                    color = KaosGoldBright,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                )
                Text(
                    text = "الزمن المتبقي: ${hud.aircraftTimeRemaining.toInt().coerceAtLeast(0)}ث • إنزال إجباري في آخر ثانية!",
                    color = KaosIceWhite,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        LinearProgressIndicator(
            progress = { (hud.aircraftTimeRemaining / 20f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth(0.55f)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = if (hud.aircraftTimeRemaining <= 4f) KaosDangerRed else KaosElectricCyan,
            trackColor = Color(0x660F172A),
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onJump,
                modifier = Modifier
                    .heightIn(min = 52.dp)
                    .testTag("aircraft_jump_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(
                    text = "اقفز من الطائرة الآن!",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                )
            }
            Button(
                onClick = onToggleView,
                modifier = Modifier
                    .heightIn(min = 52.dp)
                    .testTag("aircraft_toggle_view_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xE00F172A)),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(Icons.Rounded.Visibility, contentDescription = null, tint = KaosElectricCyan)
                Text(
                    text = if (hud.isSkydivingTopView) "  من داخل الشخصية" else "  منظور من الأعلى",
                    color = KaosElectricCyan,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
fun ParachuteOverlay(
    hud: GameHudState,
    onToggleParachute: () -> Unit,
    onToggleView: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val isFreefallDamage = hud.parachuteDeployed && !hud.parachuteHeld
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .background(if (isFreefallDamage) Color(0xE6450A0A) else Color(0xE007182B))
                .border(
                    width = 1.8.dp,
                    color = if (isFreefallDamage) KaosDangerRed else KaosElectricCyan,
                    shape = RoundedCornerShape(18.dp),
                )
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (isFreefallDamage) {
                Icon(Icons.Rounded.Warning, contentDescription = null, tint = KaosDangerRed)
            }
            Column {
                Text(
                    text = "الارتفاع: ${hud.altitudeMeters.toInt()} متر",
                    color = KaosIceWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                )
                Text(
                    text = when {
                        !hud.parachuteDeployed -> "تُفتح المظلة تلقائياً عند 100 متر"
                        hud.parachuteHeld -> "أنت ممسك بالمظلة • هبوط آمن (بدون سلاح)"
                        else -> "تحذير! كل متر سقوط يخصم 1 من الصحة!"
                    },
                    color = if (isFreefallDamage) Color(0xFFFCA5A5) else Color(0xFF7DD3FC),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )

                Text(
                    text = "حرّك عصا الحركة للنزول بأي اتجاه",
                    color = KaosGoldBright,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onToggleParachute,
                modifier = Modifier
                    .heightIn(min = 50.dp)
                    .testTag("toggle_parachute_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        !hud.parachuteDeployed -> KaosElectricCyan
                        hud.parachuteHeld -> Color(0xFFEF4444)
                        else -> Color(0xFF22C55E)
                    },
                ),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(
                    text = when {
                        !hud.parachuteDeployed -> "فتح المظلة الآن"
                        hud.parachuteHeld -> "إفلات المظلة (سقوط حر)"
                        else -> "التمسك بالمظلة فوراً!"
                    },
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                )
            }

            Button(
                onClick = onToggleView,
                modifier = Modifier
                    .heightIn(min = 50.dp)
                    .testTag("skydiving_toggle_view_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xE00F172A)),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Rounded.Visibility, contentDescription = null, tint = KaosElectricCyan)
                Text(
                    text = if (hud.isSkydivingTopView) "  من داخل الشخصية" else "  منظور من الأعلى",
                    color = KaosElectricCyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                )
            }
        }
    }
}

@Composable
private fun SibertronRobotIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Wings
        val wingPath = Path().apply {
            moveTo(w * 0.25f, h * 0.5f)
            lineTo(w * 0.05f, h * 0.2f)
            lineTo(w * 0.55f, h * 0.35f)
            close()
        }
        drawPath(wingPath, color = Color(0xFF38BDF8))
        // Robot plane body
        drawRoundRect(
            color = Color(0xFFCBD5E1),
            topLeft = Offset(w * 0.16f, h * 0.30f),
            size = Size(w * 0.68f, h * 0.44f),
            cornerRadius = CornerRadius(16f, 16f),
        )
        // Cartoon glowing visor eyes
        drawRoundRect(
            color = Color(0xFF0F172A),
            topLeft = Offset(w * 0.52f, h * 0.38f),
            size = Size(w * 0.26f, h * 0.18f),
            cornerRadius = CornerRadius(6f, 6f),
        )
        drawCircle(Color(0xFFEF4444), radius = h * 0.05f, center = Offset(w * 0.60f, h * 0.47f))
        drawCircle(Color(0xFFEF4444), radius = h * 0.05f, center = Offset(w * 0.71f, h * 0.47f))
        // Laughing robot smile
        drawLine(
            color = Color(0xFF0284C7),
            start = Offset(w * 0.54f, h * 0.63f),
            end = Offset(w * 0.74f, h * 0.63f),
            strokeWidth = 3f,
        )
        // Jet flame
        drawCircle(Color(0xFFF59E0B), radius = h * 0.14f, center = Offset(w * 0.12f, h * 0.52f))
    }
}
