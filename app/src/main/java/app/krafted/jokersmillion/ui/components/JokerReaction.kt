package app.krafted.jokersmillion.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.krafted.jokersmillion.ui.theme.JesterGold
import app.krafted.jokersmillion.ui.theme.JesterRed
import app.krafted.jokersmillion.viewmodel.JokerState

@Composable
fun JokerReaction(
    state: JokerState,
    quote: String,
    modifier: Modifier = Modifier
) {
    if (state == JokerState.IDLE) return

    val (title, accentColor) = when (state) {
        JokerState.HAPPY -> "Correct!" to JesterGold
        JokerState.SAD -> "Wrong!" to JesterRed
        JokerState.TIMEOUT -> "Time's Up!" to Color.White.copy(0.72f)
        JokerState.IDLE -> "" to Color.Transparent
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(accentColor.copy(0.18f), Color(0xFF11152E).copy(0.94f))
                )
            )
            .border(1.dp, accentColor.copy(0.4f), RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                color = accentColor,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            if (quote.isNotBlank()) {
                Text(
                    text = quote,
                    color = Color.White.copy(0.86f),
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    fontStyle = FontStyle.Italic,
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp
                )
            }
        }
    }
}
