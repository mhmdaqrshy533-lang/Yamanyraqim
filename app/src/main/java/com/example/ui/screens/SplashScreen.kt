package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.RaqimNebulaBackdrop
import com.example.ui.components.RaqimStarEmblem
import com.example.ui.components.RefCyanGlow
import com.example.ui.components.RefEmerald
import com.example.ui.components.RefGold
import com.example.ui.theme.CairoFontFamily
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    dbReady: Boolean,
    schoolName: String,
    schoolCount: Int,
    onFinished: () -> Unit
) {
    val scale = remember { Animatable(0.86f) }
    val alpha = remember { Animatable(0f) }
    val progress = remember { Animatable(0.12f) }
    var stageText by remember { mutableStateOf("جاري تحميل الأدوات...") }

    LaunchedEffect(Unit) {
        scale.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
        alpha.animateTo(1f, tween(500))
    }

    LaunchedEffect(dbReady) {
        progress.animateTo(0.48f, tween(450))
        delay(350)
        if (dbReady) {
            progress.animateTo(0.76f, tween(420))
            delay(320)
            progress.animateTo(1f, tween(280))
            stageText = "تم تجهيز $schoolCount مدارس"
            delay(180)
            onFinished()
        }
    }

    RaqimNebulaBackdrop(showSparkles = false) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp)
                .alpha(alpha.value),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(1.35f))

            // Glowing Islamic 8-point star emblem enclosing open book & fountain pen
            RaqimStarEmblem(
                size = 198.dp,
                modifier = Modifier.scale(scale.value)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Main Title (exact match to screenshot)
            Text(
                text = "محرّر الرَّقيم التَّربوي",
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                lineHeight = 42.sp,
                color = Color(0xFFF8FAFC),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Gold Developer Subtitle
            Text(
                text = "برمجة وتطوير: المهندس سهيل الهزبري",
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.5.sp,
                color = RefGold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Translucent Pill Badge (School name + glowing green dot + Offline-First PWA)
            Surface(
                color = Color(0x701B2F3D),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, Color(0x557C98AD))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .shadow(6.dp, CircleShape, ambientColor = RefEmerald, spotColor = RefEmerald)
                            .clip(CircleShape)
                            .background(RefEmerald)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = schoolName.ifBlank { "مدرسة اليرموك النموذجية" },
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.5.sp,
                        color = Color(0xFFEAF2F8)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(3.5.dp)
                            .background(Color(0xFFB5C7D6), CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Offline-First PWA",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = Color(0xFFE2ECF4)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1.1f))

            // Loading label
            Text(
                text = stageText,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.5.sp,
                color = Color(0xFFF1F5F9),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Custom Glowing Cyan-to-Gold Capsule Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.90f)
                    .height(11.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xAA0C1924))
                    .border(1.dp, Color(0x668DA3B5), RoundedCornerShape(50))
                    .padding(1.5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progress.value.coerceIn(0.05f, 1f))
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    RefCyanGlow,
                                    Color(0xFF7CE0D3),
                                    RefGold
                                )
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2-line Footer Info (exact match to screenshot)
            Text(
                text = "الإصدار v1.0  •  OMR Ready  •  نسخة الكنترول",
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp,
                color = Color(0xFFB5C4D0),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "الجمهورية اليمنية  •  وزارة التربية والتعليم",
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 10.5.sp,
                color = Color(0xFF8EA1B0),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
