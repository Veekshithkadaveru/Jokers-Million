package app.krafted.jokersmillion.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import app.krafted.jokersmillion.data.db.AppDatabase
import app.krafted.jokersmillion.ui.theme.JesterGold
import app.krafted.jokersmillion.ui.theme.JesterPurple
import app.krafted.jokersmillion.ui.theme.JesterDark
import app.krafted.jokersmillion.ui.theme.JesterGreen
import app.krafted.jokersmillion.ui.theme.JesterRed
import app.krafted.jokersmillion.viewmodel.HomeViewModel
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    onPlayClick: () -> Unit,
    onCollectionClick: () -> Unit,
    onLeaderboardClick: () -> Unit
) {
    val context = LocalContext.current
    val db = remember { AppDatabase.getInstance(context) }
    val viewModel = remember { HomeViewModel(db.playerProgressDao()) }
    val uiState by viewModel.uiState.collectAsState()

    val infiniteTransition = rememberInfiniteTransition(label = "home")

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

    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = -600f, targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            tween(2600, delayMillis = 1200, easing = LinearEasing), RepeatMode.Restart
        ),
        label = "shimmer"
    )

    val playGlow by infiniteTransition.animateFloat(
        initialValue = 0.5f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
        label = "playGlow"
    )

    val bgResId = remember {
        context.resources.getIdentifier("bg_home", "drawable", context.packageName)
    }
    val appIconResId = remember {
        val round = context.resources.getIdentifier("ic_launcher_round", "drawable", context.packageName)
        if (round != 0) round
        else context.resources.getIdentifier("ic_launcher", "drawable", context.packageName)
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
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 85.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(40.dp))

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

            Spacer(Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .height(1.5.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, JesterGold.copy(0.5f), Color.Transparent)
                        )
                    )
            )

            Spacer(Modifier.height(40.dp))

            val cardInteraction = remember { MutableInteractionSource() }
            val isPressed by cardInteraction.collectIsPressedAsState()
            val pressScale by animateFloatAsState(
                targetValue = if (isPressed) 0.96f else 1f,
                animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow),
                label = "press_play"
            )

            var playVisible by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                delay(120L)
                playVisible = true
            }

            AnimatedVisibility(
                visible = playVisible,
                enter = slideInVertically(
                    initialOffsetY = { it / 3 },
                    animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow)
                ) + fadeIn(tween(400))
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .graphicsLayer { alpha = playGlow * 0.65f }
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            JesterGold.copy(0.45f),
                                            Color.Transparent
                                        ),
                                        radius = 500f
                                    )
                                )
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .height(68.dp)
                                .graphicsLayer { 
                                    scaleX = pressScale
                                    scaleY = pressScale
                                }
                                .shadow(
                                    elevation = 28.dp,
                                    shape = RoundedCornerShape(36.dp),
                                    ambientColor = JesterGold.copy(0.6f),
                                    spotColor = JesterGold.copy(0.5f)
                                )
                                .clip(RoundedCornerShape(36.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            Color(0xFFFFE59A),
                                            Color(0xFFFFD060),
                                            Color(0xFFFFC040),
                                            Color(0xFFFFD060),
                                            Color(0xFFFFE59A)
                                        )
                                    )
                                )
                                .border(
                                    width = 1.5.dp,
                                    brush = Brush.verticalGradient(
                                        listOf(
                                            Color(0xFFFFF2C0),
                                            JesterGold.copy(0.4f)
                                        )
                                    ),
                                    shape = RoundedCornerShape(36.dp)
                                )
                                .clickable(
                                    interactionSource = cardInteraction,
                                    indication = null
                                ) { onPlayClick() },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                Color.White.copy(0.38f),
                                                Color.Transparent
                                            ),
                                            start = Offset(shimmerOffset - 200f, 0f),
                                            end = Offset(shimmerOffset + 200f, 120f)
                                        )
                                    )
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(
                                                listOf(
                                                    Color(0xFFFFF8E8),
                                                    Color(0xFFFFE080)
                                                )
                                            )
                                        )
                                        .shadow(
                                            elevation = 10.dp,
                                            shape = CircleShape,
                                            ambientColor = JesterGold.copy(0.45f),
                                            spotColor = JesterGold.copy(0.35f)
                                        )
                                        .border(
                                            width = 1.5.dp,
                                            brush = Brush.radialGradient(
                                                listOf(
                                                    Color(0xFFFFF6D8),
                                                    Color(0xFFFFD868)
                                                )
                                            ),
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Play",
                                        tint = Color(0xFF4A2C17),
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                                Spacer(Modifier.width(14.dp))
                                Text(
                                    text = "PLAY NOW",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp,
                                    letterSpacing = 2.6.sp,
                                    color = Color(0xFF4A2C17)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "BEST  ",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color.White.copy(0.5f),
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "${uiState.bestScore}",
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = JesterGold
                        )
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(14.dp)
                                .background(Color.White.copy(0.2f))
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "ATTEMPTS  ",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color.White.copy(0.5f),
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "${uiState.attempts}",
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = JesterGold
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 40.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, JesterDark.copy(0.85f))
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(JesterDark.copy(0.92f))
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val collectionInteraction = remember { MutableInteractionSource() }
                val isCollectionPressed by collectionInteraction.collectIsPressedAsState()
                val collectionScale by animateFloatAsState(
                    targetValue = if (isCollectionPressed) 0.94f else 1f,
                    animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow),
                    label = "collectionScale"
                )

                val leaderInteraction = remember { MutableInteractionSource() }
                val isLeaderPressed by leaderInteraction.collectIsPressedAsState()
                val leaderScale by animateFloatAsState(
                    targetValue = if (isLeaderPressed) 0.94f else 1f,
                    animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow),
                    label = "leaderScale"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(72.dp)
                        .graphicsLayer { scaleX = collectionScale; scaleY = collectionScale }
                        .shadow(
                            elevation = 10.dp,
                            shape = RoundedCornerShape(20.dp),
                            ambientColor = JesterPurple.copy(0.4f),
                            spotColor = JesterPurple.copy(0.3f)
                        )
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF3B1E59), Color(0xFF1E0A36))
                            )
                        )
                        .border(
                            BorderStroke(1.dp, JesterPurple.copy(0.6f)),
                            RoundedCornerShape(20.dp)
                        )
                        .clickable(
                            interactionSource = collectionInteraction,
                            indication = null
                        ) { onCollectionClick() }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(JesterPurple.copy(0.3f))
                                .border(1.dp, JesterPurple.copy(0.5f), RoundedCornerShape(13.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Collection",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                letterSpacing = 0.3.sp
                            )
                            Text(
                                text = "Unlock jesters",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = JesterGreen.copy(alpha = 0.9f),
                                letterSpacing = 0.4.sp
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(72.dp)
                        .graphicsLayer { scaleX = leaderScale; scaleY = leaderScale }
                        .shadow(
                            elevation = 10.dp,
                            shape = RoundedCornerShape(20.dp),
                            ambientColor = JesterGold.copy(0.3f),
                            spotColor = JesterGold.copy(0.2f)
                        )
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF4A3F15), Color(0xFF241D06))
                            )
                        )
                        .border(
                            BorderStroke(1.dp, JesterGold.copy(0.5f)),
                            RoundedCornerShape(20.dp)
                        )
                        .clickable(
                            interactionSource = leaderInteraction,
                            indication = null
                        ) { onLeaderboardClick() }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(JesterGold.copy(0.2f))
                                .border(1.dp, JesterGold.copy(0.4f), RoundedCornerShape(13.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = JesterGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Leaderboard",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                letterSpacing = 0.3.sp
                            )
                            Text(
                                text = "Top scores",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = JesterGold.copy(alpha = 0.8f),
                                letterSpacing = 0.4.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
