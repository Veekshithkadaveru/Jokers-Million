package app.krafted.jokersmillion.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.krafted.jokersmillion.ui.theme.JesterGold
import app.krafted.jokersmillion.ui.theme.JesterPurple

private val prizeLadder = listOf(
    100L, 200L, 300L, 500L, 1000L,
    2000L, 4000L, 8000L, 16000L, 32000L,
    64000L, 125000L, 250000L, 500000L, 1000000L
)

@Composable
fun MoneyLadder(
    currentRung: Int,
    securedRungs: List<Int> = listOf(4, 9),
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        for (index in prizeLadder.indices.reversed()) {
            MoneyLadderRow(
                questionNumber = index + 1,
                prize = prizeLadder[index],
                isCurrent = index == currentRung,
                isSecured = securedRungs.contains(index),
                isPast = index < currentRung
            )
        }
    }
}

@Composable
fun CompactMoneyLadder(
    currentRung: Int,
    securedRungs: List<Int> = listOf(4, 9),
    modifier: Modifier = Modifier
) {
    val currentIndex = currentRung.coerceIn(0, prizeLadder.lastIndex)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Prize Ladder",
                color = Color.White.copy(0.92f),
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Text(
                text = "Q${currentIndex + 1} • ${formatPrize(prizeLadder[currentIndex])}",
                color = Color.White.copy(0.45f),
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            prizeLadder.forEachIndexed { index, _ ->
                MiniMoneyStep(
                    isCurrent = index == currentIndex,
                    isSecured = securedRungs.contains(index),
                    isPast = index < currentIndex,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MoneyLadderRow(
    questionNumber: Int,
    prize: Long,
    isCurrent: Boolean,
    isSecured: Boolean,
    isPast: Boolean
) {
    val background = when {
        isCurrent -> Brush.horizontalGradient(listOf(JesterGold, JesterGold.copy(0.72f)))
        isPast -> Brush.horizontalGradient(listOf(JesterPurple.copy(0.44f), JesterPurple.copy(0.2f)))
        isSecured -> Brush.horizontalGradient(listOf(JesterGold.copy(0.28f), JesterGold.copy(0.12f)))
        else -> Brush.horizontalGradient(listOf(Color(0xFF1E2147).copy(0.84f), Color(0xFF10132A).copy(0.84f)))
    }

    val textColor = when {
        isCurrent -> Color(0xFF101221)
        isPast || isSecured -> Color.White
        else -> Color.White.copy(0.52f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (isCurrent) 34.dp else 28.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .shadow(
                    elevation = if (isCurrent) 12.dp else if (isSecured) 4.dp else 0.dp,
                    shape = RoundedCornerShape(percent = 50),
                    ambientColor = if (isCurrent) JesterGold else Color.Black,
                    spotColor = if (isCurrent) JesterGold else Color.Black
                )
                .clip(RoundedCornerShape(percent = 50))
                .background(background)
                .border(
                    width = if (isCurrent) 2.dp else 1.dp,
                    color = when {
                        isCurrent -> Color.White.copy(0.92f)
                        isSecured -> JesterGold.copy(0.74f)
                        else -> Color.White.copy(0.08f)
                    },
                    shape = RoundedCornerShape(percent = 50)
                ),
            contentAlignment = Alignment.CenterEnd
        ) {
            Text(
                text = formatPrize(prize),
                color = textColor,
                fontWeight = if (isCurrent || isSecured) FontWeight.ExtraBold else FontWeight.Medium,
                fontSize = if (isCurrent) 14.sp else 11.sp,
                modifier = Modifier.padding(horizontal = 14.dp)
            )
        }

        Spacer(Modifier.width(8.dp))

        Box(
            modifier = Modifier.width(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$questionNumber",
                color = if (isCurrent) JesterGold else Color.White.copy(0.36f),
                fontWeight = if (isCurrent || isSecured) FontWeight.ExtraBold else FontWeight.Medium,
                fontSize = if (isCurrent) 12.sp else 10.sp
            )
        }
    }
}

@Composable
private fun MiniMoneyStep(
    isCurrent: Boolean,
    isSecured: Boolean,
    isPast: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxHeight(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(if (isCurrent) 0.9f else 0.7f)
                .height(
                    when {
                        isCurrent -> 30.dp
                        isSecured -> 24.dp
                        isPast -> 18.dp
                        else -> 14.dp
                    }
                )
                .clip(RoundedCornerShape(999.dp))
                .background(
                    when {
                        isCurrent -> Brush.verticalGradient(listOf(Color(0xFFFFF1A6), JesterGold))
                        isPast -> Brush.verticalGradient(listOf(JesterPurple.copy(0.7f), JesterPurple.copy(0.4f)))
                        isSecured -> Brush.verticalGradient(listOf(JesterGold.copy(0.45f), JesterGold.copy(0.18f)))
                        else -> Brush.verticalGradient(listOf(Color(0xFF2A315A), Color(0xFF151936)))
                    }
                )
                .border(
                    width = if (isCurrent) 1.5.dp else 1.dp,
                    color = when {
                        isCurrent -> Color.White.copy(0.92f)
                        isSecured -> JesterGold.copy(0.8f)
                        else -> Color.White.copy(0.08f)
                    },
                    shape = RoundedCornerShape(999.dp)
                )
        )
    }
}

private fun formatPrize(prize: Long): String = when {
    prize >= 1_000_000L -> "$${prize / 1_000_000}M"
    prize >= 1_000L -> "$${prize / 1_000}K"
    else -> "$$prize"
}
