package app.krafted.jokersmillion.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.krafted.jokersmillion.data.db.AppDatabase
import app.krafted.jokersmillion.data.db.PlayerProgress
import app.krafted.jokersmillion.ui.theme.JesterDark
import app.krafted.jokersmillion.ui.theme.JesterGold
import app.krafted.jokersmillion.ui.theme.JesterGreen
import app.krafted.jokersmillion.ui.theme.JesterPurple
import app.krafted.jokersmillion.viewmodel.CollectionViewModel
import kotlinx.coroutines.delay

private data class JesterCard(
    val name: String,
    val subtitle: String,
    val quote: String,
    val unlockDescription: String,
    val suit: String,
    val isUnlocked: (PlayerProgress) -> Boolean
)

private val ALL_CARDS = listOf(
    JesterCard("THE FOOL", "First Steps",
        "Everyone starts somewhere. Even me.",
        "Play your first game", "♠",
        { it.attempts >= 1 }),
    JesterCard("THE TRICKSTER", "Five Games Deep",
        "You're starting to understand the joke.",
        "Play 5 games", "♥",
        { it.attempts >= 5 }),
    JesterCard("THE RIDDLER", "Halfway There",
        "Rung 8. The comfortable lie.",
        "Reach Rung 8", "♦",
        { it.maxCorrect >= 8 }),
    JesterCard("THE DARK JESTER", "Safe Passage",
        "The second floor. Most never reach it.",
        "Reach Rung 10", "♣",
        { it.maxCorrect >= 10 }),
    JesterCard("THE GRAND VIZIER", "Near the Top",
        "You smell the million. Intoxicating, isn't it?",
        "Reach Rung 13", "♠",
        { it.maxCorrect >= 13 }),
    JesterCard("THE MILLION DOLLAR FOOL", "Champion",
        "You won. I let you win. Don't read into it.",
        "Win a complete game", "♦",
        { it.wins >= 1 })
)

@Composable
fun CollectionScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val db = remember { AppDatabase.getInstance(context) }
    val viewModel = remember { CollectionViewModel(db.playerProgressDao()) }
    val progress by viewModel.progress.collectAsState(initial = PlayerProgress())

    val unlockedCount = ALL_CARDS.count { it.isUnlocked(progress) }

    val infiniteTransition = rememberInfiniteTransition(label = "col")
    val shimmer by infiniteTransition.animateFloat(
        initialValue = -400f, targetValue = 800f,
        animationSpec = infiniteRepeatable(tween(3200, easing = LinearEasing)),
        label = "shimmer"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(JesterDark, Color(0xFF0D0520), JesterDark)))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp, start = 8.dp, end = 16.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(0.06f))
                        .border(1.dp, Color.White.copy(0.12f), CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onBack() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.ArrowBack, null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "COLLECTION",
                        style = TextStyle(
                            brush = Brush.linearGradient(
                                listOf(Color.White.copy(0.6f), Color.White, JesterGold, Color.White, Color.White.copy(0.6f)),
                                start = Offset(shimmer, 0f),
                                end = Offset(shimmer + 380f, 0f)
                            ),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.sp
                        )
                    )
                    Text(
                        text = "Unlock all 6 Joker personas",
                        color = Color.White.copy(0.35f),
                        fontSize = 11.sp,
                        letterSpacing = 0.3.sp
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$unlockedCount / 6",
                        color = JesterGold,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "UNLOCKED",
                        color = JesterGold.copy(0.5f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }

            UnlockProgressBar(unlockedCount = unlockedCount, total = ALL_CARDS.size)

            Spacer(Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(ALL_CARDS) { index, card ->
                    AnimatedCard(index = index, card = card, progress = progress)
                }
                item { Spacer(Modifier.height(32.dp)) }
                item { Spacer(Modifier.height(32.dp)) }
            }
        }
    }
}

@Composable
private fun UnlockProgressBar(unlockedCount: Int, total: Int) {
    val fraction = if (total > 0) unlockedCount.toFloat() / total else 0f
    val animatedFraction by animateFloatAsState(
        targetValue = fraction,
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "progressFraction"
    )
    Box(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .height(3.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(Color.White.copy(0.08f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedFraction)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(
                    Brush.horizontalGradient(listOf(JesterPurple.copy(0.8f), JesterGold))
                )
        )
    }
}

@Composable
private fun AnimatedCard(index: Int, card: JesterCard, progress: PlayerProgress) {
    val unlocked = card.isUnlocked(progress)
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(80L * index); visible = true }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "cardAlpha_$index"
    )

    Box(
        modifier = Modifier
            .height(210.dp)
            .graphicsLayer { this.alpha = alpha }
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (unlocked)
                    Brush.linearGradient(listOf(Color(0xFF3B1E59), Color(0xFF200D40), Color(0xFF1E0A36)))
                else
                    Brush.linearGradient(listOf(Color(0xFF0E0519), Color(0xFF080213)))
            )
            .border(
                1.dp,
                if (unlocked) JesterPurple.copy(0.55f) else Color.White.copy(0.05f),
                RoundedCornerShape(16.dp)
            )
            .padding(14.dp)
    ) {
        if (unlocked) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = card.suit,
                        color = JesterGold,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black
                    )
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(JesterGreen.copy(0.15f))
                            .border(1.dp, JesterGreen.copy(0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "✓", color = JesterGreen, fontSize = 10.sp, fontWeight = FontWeight.Black)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = card.name,
                    color = JesterGold,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp,
                    letterSpacing = 0.6.sp,
                    maxLines = 2
                )
                Text(
                    text = card.subtitle,
                    color = Color.White.copy(0.5f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(JesterPurple.copy(0.3f))
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "\"${card.quote}\"",
                    color = Color.White.copy(0.65f),
                    fontStyle = FontStyle.Italic,
                    fontSize = 10.sp,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 15.sp
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(0.04f))
                        .border(1.dp, Color.White.copy(0.08f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Lock, null, tint = Color.White.copy(0.2f), modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "???",
                    color = Color.White.copy(0.2f),
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = card.unlockDescription,
                    color = Color.White.copy(0.22f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 14.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}
