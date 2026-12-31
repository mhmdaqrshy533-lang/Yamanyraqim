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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.GlassBackdrop
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.EmeraldTeal
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassFillStrong
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MidnightElevated
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftGold
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    dbReady: Boolean,
    schoolName: String,
    schoolCount: Int,
    onFinished: () -> Unit
) {
    val scale = remember { Animatable(0.84f) }
    val alpha = remember { Animatable(0f) }
    val progress = remember { Animatable(0.08f) }
    var stageText by remember { mutableStateOf("جارٍ فحص التخزين المحلي دون اتصال...") }

    LaunchedEffect(Unit) {
        scale.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
        alpha.animateTo(1f, tween(500))
    }

    LaunchedEffect(dbReady) {
        progress.animateTo(0.45f, tween(450))
        stageText = "التحقق من قاعدة المدارس والسجلات..."
        delay(420)
        if (dbReady) {
            progress.animateTo(0.85f, tween(400))
            stageText = "جاهز: $schoolName ($schoolCount مدارس)"
            delay(360)
            progress.animateTo(1f, tween(260))
            delay(180)
            onFinished()
        }
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_raqim_crest_1798755466017)
    } else null

    GlassBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 32.dp)
                .alpha(alpha.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.weight(1f))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .scale(scale.value)
                    .size(164.dp)
                    .clip(CircleShape)
                    .border(2.dp, AntiqueGold.copy(alpha = 0.65f), CircleShape)
                    .background(MidnightElevated)
                    .padding(6.dp)
            ) {
                AsyncImage(
                    model = R.drawable.img_raqim_crest_1798755466017,
                    contentDescription = "شعار محرر الرقيم التربوي",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }

            Spacer(Modifier.height(26.dp))

            Text(
                text = "محرر الرَّقيم التربوي",
                fontFamily = AmiriFontFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.displaySmall,
                color = SoftGold,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "المنظومة التربوية والإدارية المتكاملة",
                style = MaterialTheme.typography.bodyLarge,
                color = IvoryText.copy(alpha = 0.9f),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(14.dp))

            Surface(
                color = GlassFillStrong,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, GlassBorder)
            ) {
                Text(
                    text = "برمجة وتطوير: المهندس / سهيل الهزبري",
                    style = MaterialTheme.typography.labelLarge,
                    color = AntiqueGold,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                )
            }

            Spacer(Modifier.weight(1f))

            // Offline Storage Verification Bar
            Column(
                modifier = Modifier.fillMaxWidth(0.9f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = if (dbReady) EmeraldTeal else AntiqueGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stageText,
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateText,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { progress.value },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(50)),
                    color = AntiqueGold,
                    trackColor = IvoryText.copy(alpha = 0.14f),
                    strokeCap = StrokeCap.Round
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "يعمل دون اتصال بالإنترنت • حفظ محلي آمن • ١٥ أداة تربوية",
                    style = MaterialTheme.typography.labelSmall,
                    color = SlateText.copy(alpha = 0.78f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
