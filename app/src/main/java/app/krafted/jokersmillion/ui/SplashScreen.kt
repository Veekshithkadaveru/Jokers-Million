package app.krafted.jokersmillion.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.krafted.jokersmillion.ui.theme.JesterDark
import app.krafted.jokersmillion.ui.theme.JesterGold
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onTimeout: () -> Unit,
    timeoutMs: Long = 2500L
) {
    val context = LocalContext.current

    val infiniteTransition = rememberInfiniteTransition(label = "splash")

    val iconFloat by infiniteTransition.animateFloat(
        initialValue = -7f, targetValue = 7f,
        animationSpec = infiniteRepeatable(
            tween(2800, easing = FastOutSlowInEasing), RepeatMode.Reverse
        ),
        label = "iconFloat"
    )

    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(
            tween(7000, easing = LinearEasing), RepeatMode.Restart
        ),
        label = "ringRotation"
    )

    val pulse1 by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(2000, easing = LinearEasing), RepeatMode.Restart
        ),
        label = "pulse1"
    )
    val pulse2 by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(2000, delayMillis = 1000, easing = LinearEasing), RepeatMode.Restart
        ),
        label = "pulse2"
    )

    val titleShimmer by infiniteTransition.animateFloat(
        initialValue = -400f, targetValue = 800f,
        animationSpec = infiniteRepeatable(
            tween(3200, delayMillis = 800, easing = LinearEasing), RepeatMode.Restart
        ),
        label = "titleShimmer"
    )

    val bgResId = remember {
        context.resources.getIdentifier("bg_home", "drawable", context.packageName)
    }
    val appIconResId = remember {
        val round = context.resources.getIdentifier("ic_launcher_round", "drawable", context.packageName)
        if (round != 0) round
        else context.resources.getIdentifier("ic_launcher", "drawable", context.packageName)
    }

    LaunchedEffect(Unit) {
        delay(timeoutMs)
        onTimeout()
    }

    Box(modifier = Modifier.fillMaxSize()) {

        if (bgResId != 0) {
            Image(
                painter = painterResource(id = bgResId),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to JesterDark.copy(alpha = 0.88f),
                            0.45f to JesterDark.copy(alpha = 0.65f),
                            1.0f to JesterDark.copy(alpha = 0.97f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.weight(1f))

            Box(contentAlignment = Alignment.Center) {

                Box(
                    modifier = Modifier
                        .size(210.dp)
                        .graphicsLayer {
                            val s = 1f + pulse1 * 0.5f
                            scaleX = s; scaleY = s
                            alpha = (1f - pulse1) * 0.55f
                        }
                        .border(1.5.dp, JesterGold.copy(0.7f), CircleShape)
                )

                Box(
                    modifier = Modifier
                        .size(210.dp)
                        .graphicsLayer {
                            val s = 1f + pulse2 * 0.5f
                            scaleX = s; scaleY = s
                            alpha = (1f - pulse2) * 0.55f
                        }
                        .border(1.5.dp, JesterGold.copy(0.7f), CircleShape)
                )

                Box(
                    modifier = Modifier
                        .size(204.dp)
                        .graphicsLayer { rotationZ = ringRotation }
                        .border(
                            width = 2.5.dp,
                            brush = Brush.sweepGradient(
                                listOf(
                                    Color.Transparent,
                                    Color.Transparent,
                                    JesterGold.copy(0.5f),
                                    JesterGold,
                                    JesterGold.copy(0.5f),
                                    Color.Transparent,
                                    Color.Transparent
                                )
                            ),
                            shape = CircleShape
                        )
                )

                Box(
                    modifier = Modifier
                        .size(184.dp)
                        .border(1.dp, JesterGold.copy(0.25f), CircleShape)
                )

                Box(
                    modifier = Modifier
                        .graphicsLayer { translationY = iconFloat }
                        .size(205.dp)
                        .shadow(
                            elevation = 32.dp,
                            shape = CircleShape,
                            ambientColor = JesterGold.copy(0.6f),
                            spotColor = JesterGold.copy(0.5f)
                        )
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    JesterGold.copy(0.35f),
                                    JesterDark.copy(0.80f),
                                    JesterDark
                                )
                            )
                        )
                        .border(2.dp, JesterGold.copy(0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (appIconResId != 0) {
                        Image(
                            painter = painterResource(id = appIconResId),
                            contentDescription = "Jokers Million",
                            modifier = Modifier
                                .size(168.dp)
                                .clip(CircleShape)
                                .graphicsLayer { translationY = iconFloat * 0.35f },
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = "JOKERS MILLION",
                style = TextStyle(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(0.75f),
                            Color.White,
                            JesterGold,
                            Color.White,
                            Color.White.copy(0.75f)
                        ),
                        start = Offset(titleShimmer, 0f),
                        end = Offset(titleShimmer + 380f, 0f)
                    ),
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                ),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.weight(1.5f))
        }
    }
}
