package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.PlayerProfile
import com.example.ui.theme.KaosDangerRed
import com.example.ui.theme.KaosElectricCyan
import com.example.ui.theme.KaosGold
import com.example.ui.theme.KaosGoldBright
import com.example.ui.theme.KaosIceWhite
import com.example.ui.theme.KaosNavyDeep
import com.example.ui.theme.KaosRoyalBlue

private enum class LoginOption {
    QUICK_GUEST,
    EMAIL_GOOGLE,
}

@Composable
fun LoginScreen(
    savedLocalProfile: PlayerProfile,
    isLoading: Boolean,
    authError: String?,
    onGoogleSignIn: () -> Unit,
    onQuickGuestEnter: (name: String) -> Unit,
    onLocalLogin: (name: String, passcode: String) -> Unit,
    onLocalRegister: (name: String, passcode: String) -> Unit,
    onResumeLocal: () -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var option by remember { mutableStateOf(LoginOption.EMAIL_GOOGLE) }
    var usePasscode by remember { mutableStateOf(false) }
    var isRegisterMode by remember(savedLocalProfile.identifier) {
        mutableStateOf(savedLocalProfile.identifier.isBlank())
    }
    var nameInput by remember(savedLocalProfile.identifier) {
        mutableStateOf(savedLocalProfile.name)
    }
    var codeInput by remember { mutableStateOf("") }
    var codeVisible by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_kaos_hero_1797731778964),
            contentDescription = "ساحة معركة KAOS",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xE0071120), Color(0x99071120), Color(0xE6071120)),
                    )
                ),
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Hero Brand Showcase
            Column(
                modifier = Modifier.weight(0.9f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_kaos_emblem_1797731777001),
                    contentDescription = "شعار KAOS",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .border(3.dp, KaosGoldBright, CircleShape),
                )
                Text(
                    text = "KAOS",
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 42.sp),
                    color = Color.White,
                )
                Text(
                    text = "باتل رويال الأبطال والمعرفة",
                    style = MaterialTheme.typography.titleMedium,
                    color = KaosElectricCyan,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy((-10).dp),
                    modifier = Modifier.padding(top = 2.dp),
                ) {
                    MiniAvatar(R.drawable.img_hero_scientist_1797732744414, KaosElectricCyan)
                    MiniAvatar(R.drawable.img_hero_knight_1797732745220, KaosGold)
                    MiniAvatar(R.drawable.img_hero_ninja_1797732762606, Color(0xFF818CF8))
                    MiniAvatar(R.drawable.img_boss_tiger_1797732745378, KaosGoldBright)
                }

                if (savedLocalProfile.identifier.isNotBlank()) {
                    OutlinedButton(
                        onClick = onResumeLocal,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .height(48.dp)
                            .testTag("resume_local_button"),
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = KaosGoldBright)
                        Text(
                            text = "متابعة: ${savedLocalProfile.name}",
                            color = KaosGoldBright,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            // Dual Auth Card: Option 1 (Name + Passcode) OR Option 2 (Email / Google)
            Column(
                modifier = Modifier
                    .weight(1.1f)
                    .widthIn(max = 430.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(KaosNavyDeep.copy(alpha = 0.93f))
                    .border(2.dp, KaosRoyalBlue, RoundedCornerShape(22.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Two Main Options Switcher
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF0A1931))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    OptionTab(
                        text = "دخول سريع",
                        icon = Icons.Rounded.Person,
                        selected = option == LoginOption.QUICK_GUEST,
                        testTag = "option_quick_guest",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            option = LoginOption.QUICK_GUEST
                            onClearError()
                        },
                    )
                    OptionTab(
                        text = "أونلاين (Google)",
                        icon = Icons.Rounded.Email,
                        selected = option == LoginOption.EMAIL_GOOGLE,
                        testTag = "option_email_google",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            option = LoginOption.EMAIL_GOOGLE
                            onClearError()
                        },
                    )
                }

                if (option == LoginOption.QUICK_GUEST) {
                    if (usePasscode) {
                        // Login / Register sub-toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            SubModeChip(
                                text = "حساب جديد",
                                selected = isRegisterMode,
                                modifier = Modifier.weight(1f),
                                testTag = "tab_register",
                                onClick = {
                                    isRegisterMode = true
                                    onClearError()
                                },
                            )
                            SubModeChip(
                                text = "تسجيل الدخول",
                                selected = !isRegisterMode,
                                modifier = Modifier.weight(1f),
                                testTag = "tab_login",
                                onClick = {
                                    isRegisterMode = false
                                    onClearError()
                                },
                            )
                        }
                    }

                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = {
                            nameInput = it.take(20)
                            onClearError()
                        },
                        label = { Text(if (usePasscode) "اسم اللاعب" else "اكتب اسمك فقط") },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = KaosElectricCyan) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = KaosElectricCyan,
                            unfocusedBorderColor = KaosRoyalBlue,
                            focusedLabelColor = KaosElectricCyan,
                            cursorColor = KaosElectricCyan,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("local_name_input"),
                    )

                    if (usePasscode) {
                        OutlinedTextField(
                            value = codeInput,
                            onValueChange = {
                                codeInput = it.take(20)
                                onClearError()
                            },
                            label = { Text("الرمز السري") },
                            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = KaosElectricCyan) },
                            trailingIcon = {
                                IconButton(onClick = { codeVisible = !codeVisible }) {
                                    Icon(
                                        imageVector = if (codeVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = if (codeVisible) "إخفاء الرمز" else "إظهار الرمز",
                                        tint = KaosIceWhite,
                                    )
                                }
                            },
                            visualTransformation = if (codeVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = KaosElectricCyan,
                                unfocusedBorderColor = KaosRoyalBlue,
                                focusedLabelColor = KaosElectricCyan,
                                cursorColor = KaosElectricCyan,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("local_code_input"),
                        )
                    } else {
                        Text(
                            text = "يحصل حسابك على معرّف فريد تلقائياً للعب الفوري. الغرف الجماعية أونلاين تتطلب Google.",
                            style = MaterialTheme.typography.labelSmall,
                            color = KaosIceWhite.copy(alpha = 0.78f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    if (authError != null) {
                        Text(
                            text = authError,
                            style = MaterialTheme.typography.labelSmall,
                            color = KaosDangerRed,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    Button(
                        onClick = {
                            if (!usePasscode) {
                                onQuickGuestEnter(nameInput)
                            } else if (isRegisterMode) {
                                onLocalRegister(nameInput, codeInput)
                            } else {
                                onLocalLogin(nameInput, codeInput)
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KaosGold,
                            contentColor = KaosNavyDeep,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("local_submit_button"),
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = when {
                                !usePasscode -> "ابدأ اللعب فوراً"
                                isRegisterMode -> "إنشاء حساب واللعب"
                                else -> "دخول واللعب"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                usePasscode = !usePasscode
                                onClearError()
                            }
                            .testTag("toggle_passcode_mode"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (usePasscode) "رجوع للدخول السريع بالاسم فقط" else "أو دخول / تسجيل باسم ورمز",
                            style = MaterialTheme.typography.labelSmall,
                            color = KaosElectricCyan,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                } else {
                    // Email / Google Sign-In option
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        OnlineFeatureRow(Icons.Rounded.CloudDone, "حفظ انتصاراتك والسكن الذهبي في السحابة")
                        OnlineFeatureRow(Icons.Rounded.EmojiEvents, "لوحة متصدرين عالمية مباشرة")
                        OnlineFeatureRow(Icons.Rounded.Groups, "غرف لعب مشتركة مع الأصدقاء برمز")
                    }

                    if (authError != null) {
                        Text(
                            text = authError,
                            style = MaterialTheme.typography.labelSmall,
                            color = KaosDangerRed,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    Button(
                        onClick = onGoogleSignIn,
                        enabled = !isLoading,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KaosGold,
                            contentColor = KaosNavyDeep,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("google_sign_in_button"),
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = KaosNavyDeep,
                                strokeWidth = 2.5.dp,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("جاري تسجيل الدخول...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Rounded.AccountCircle, contentDescription = null, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "الدخول بالإيميل (Google)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionTab(
    text: String,
    icon: ImageVector,
    selected: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) KaosRoyalBlue else Color.Transparent)
            .clickable { onClick() }
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) KaosGoldBright else KaosIceWhite.copy(alpha = 0.65f),
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else KaosIceWhite.copy(alpha = 0.7f),
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun SubModeChip(
    text: String,
    selected: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) KaosElectricCyan.copy(alpha = 0.22f) else Color.Transparent)
            .border(
                width = 1.dp,
                color = if (selected) KaosElectricCyan else Color(0x44FFFFFF),
                shape = RoundedCornerShape(10.dp),
            )
            .clickable { onClick() }
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) KaosElectricCyan else KaosIceWhite.copy(alpha = 0.7f),
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun OnlineFeatureRow(icon: ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(icon, contentDescription = null, tint = KaosElectricCyan, modifier = Modifier.size(16.dp))
        Text(text, style = MaterialTheme.typography.labelLarge, color = KaosIceWhite, fontSize = 12.sp)
    }
}

@Composable
private fun MiniAvatar(resId: Int, borderColor: Color) {
    Image(
        painter = painterResource(id = resId),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .border(2.dp, borderColor, CircleShape),
    )
}
