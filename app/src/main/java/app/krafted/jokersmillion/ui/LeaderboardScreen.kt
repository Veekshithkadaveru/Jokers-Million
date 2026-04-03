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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.krafted.jokersmillion.data.db.AppDatabase
import app.krafted.jokersmillion.data.db.ScoreRecord
import app.krafted.jokersmillion.ui.theme.JesterCardBg
import app.krafted.jokersmillion.ui.theme.JesterDark
import app.krafted.jokersmillion.ui.theme.JesterGold
import app.krafted.jokersmillion.viewmodel.LeaderboardViewModel
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Silver = Color(0xFFB8C0CC)
private val Bronze = Color(0xFFCD7F32)

@Composable
fun LeaderboardScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val db = remember { AppDatabase.getInstance(context) }
    val viewModel = remember { LeaderboardViewModel(db.scoreRecordDao()) }
    val scores by viewModel.scores.collectAsState(initial = emptyList())

    val infiniteTransition = rememberInfiniteTransition(label = "lb")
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
                Text(
                    text = "LEADERBOARD",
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
            }

            Spacer(Modifier.height(4.dp))

            if (scores.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.EmojiEvents, null, tint = JesterGold.copy(0.25f), modifier = Modifier.size(52.dp))
                        Spacer(Modifier.height(14.dp))
                        Text(
                            "No games yet.\nTake the hot seat.",
                            color = Color.White.copy(0.35f),
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 24.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    itemsIndexed(scores) { index, record ->
                        if (index == 0) {
                            TopEntryHero(record = record)
                        } else {
                            AnimatedRow(rank = index + 1, record = record, delayMs = index * 55L)
                        }
                    }
                    item { Spacer(Modifier.height(32.dp)) }
                }
            }
        }
    }
}

@Composable
private fun TopEntryHero(record: ScoreRecord) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF3A2A00), Color(0xFF1A1200), Color(0xFF3A2A00))))
            .border(1.dp, JesterGold.copy(0.4f), RoundedCornerShape(20.dp))
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(JesterGold.copy(0.2f), Color.Transparent)))
                    .border(1.5.dp, JesterGold.copy(0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.EmojiEvents, null, tint = JesterGold, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = record.playerName.ifBlank { "Anonymous" },
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 17.sp
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "Rung ${record.correctCount} of 15  ·  ${
                        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(record.timestamp))
                    }",
                    color = Color.White.copy(0.45f),
                    fontSize = 11.sp
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "£${NumberFormat.getNumberInstance(Locale.UK).format(record.score)}",
                    color = JesterGold,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp
                )
                Text(text = "#1", color = JesterGold.copy(0.55f), fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun AnimatedRow(rank: Int, record: ScoreRecord, delayMs: Long) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(delayMs); visible = true }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(280, easing = FastOutSlowInEasing),
        label = "rowAlpha_$rank"
    )

    val rankColor = when (rank) {
        2 -> Silver
        3 -> Bronze
        else -> Color.White.copy(0.28f)
    }
    val borderColor = when (rank) {
        2 -> Silver.copy(0.22f)
        3 -> Bronze.copy(0.22f)
        else -> Color.White.copy(0.05f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { this.alpha = alpha }
            .clip(RoundedCornerShape(14.dp))
            .background(JesterCardBg)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "#$rank",
            color = rankColor,
            fontWeight = FontWeight.Black,
            fontSize = 13.sp,
            modifier = Modifier.width(30.dp)
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = record.playerName.ifBlank { "Anonymous" },
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Text(
                text = "Rung ${record.correctCount}  ·  ${
                    SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(record.timestamp))
                }",
                color = Color.White.copy(0.38f),
                fontSize = 11.sp
            )
        }
        Text(
            text = "£${NumberFormat.getNumberInstance(Locale.UK).format(record.score)}",
            color = Color.White.copy(0.7f),
            fontWeight = FontWeight.Black,
            fontSize = 14.sp
        )
    }
}
