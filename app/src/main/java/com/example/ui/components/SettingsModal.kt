package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PlayerSettings
import com.example.ui.theme.KaosElectricCyan
import com.example.ui.theme.KaosIceWhite

@Composable
fun SettingsModal(
    settings: PlayerSettings,
    onUpdateSettings: (PlayerSettings) -> Unit,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB8020617))
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xF50B1628))
                .border(1.5.dp, KaosElectricCyan.copy(alpha = 0.7f), RoundedCornerShape(22.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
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
                    Icon(Icons.Rounded.Tune, contentDescription = null, tint = KaosElectricCyan)
                    Text(
                        text = "إعدادات التحكم والدوران",
                        color = KaosIceWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("settings_close_button"),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "إغلاق الإعدادات", tint = KaosIceWhite)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "حساسية اللف والنظر",
                        color = KaosIceWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${"%.1f".format(settings.lookSensitivity)}×",
                        color = KaosElectricCyan,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                    )
                }
                Slider(
                    value = settings.lookSensitivity,
                    onValueChange = { onUpdateSettings(settings.copy(lookSensitivity = it)) },
                    valueRange = 0.4f..2.5f,
                    modifier = Modifier.testTag("settings_sensitivity_slider"),
                    colors = SliderDefaults.colors(
                        thumbColor = KaosElectricCyan,
                        activeTrackColor = KaosElectricCyan,
                    ),
                )
            }

            SettingSwitchRow(
                title = "عكس الدوران الأفقي (يمين / يسار)",
                checked = settings.invertLookX,
                testTag = "settings_invert_x_switch",
                onCheckedChange = { onUpdateSettings(settings.copy(invertLookX = it)) },
            )
            SettingSwitchRow(
                title = "عكس النظر العمودي (أعلى / أسفل)",
                checked = settings.invertLookY,
                testTag = "settings_invert_y_switch",
                onCheckedChange = { onUpdateSettings(settings.copy(invertLookY = it)) },
            )
            SettingSwitchRow(
                title = "تنعيم حركة الكاميرا",
                checked = settings.smoothLook,
                testTag = "settings_smooth_look_switch",
                onCheckedChange = { onUpdateSettings(settings.copy(smoothLook = it)) },
            )

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("settings_save_button"),
                colors = ButtonDefaults.buttonColors(containerColor = KaosElectricCyan),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("حفظ والعودة", color = Color(0xFF041221), fontWeight = FontWeight.Black, fontSize = 15.sp)
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF132238))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            color = KaosIceWhite,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF041221),
                checkedTrackColor = KaosElectricCyan,
            ),
        )
    }
}
