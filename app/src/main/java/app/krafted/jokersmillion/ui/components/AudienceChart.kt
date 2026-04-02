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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.krafted.jokersmillion.ui.theme.JesterGold
import kotlinx.coroutines.delay

private val optionLabels = listOf("A", "B", "C", "D")

@Composable
fun AudienceChart(
    percentages: List<Int>,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var animatedPercentages by remember { mutableStateOf(listOf(0, 0, 0, 0)) }

    LaunchedEffect(percentages) {
        val steps = 16
        for (step in 1..steps) {
            animatedPercentages = percentages.map { it * step / steps }
            delay(24)
        }
        animatedPercentages = percentages
    }

    LaunchedEffect(Unit) {
        delay(3000)
        onDismiss()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xEE11152E))
            .border(1.dp, JesterGold.copy(0.3f), RoundedCornerShape(22.dp))
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Audience Poll",
            color = JesterGold,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            for (i in 0..3) {
                AudienceBar(
                    percentage = animatedPercentages[i],
                    label = optionLabels[i],
                    isTopChoice = percentages[i] == percentages.maxOrNull(),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun AudienceBar(
    percentage: Int,
    label: String,
    isTopChoice: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = "$percentage%",
            color = if (isTopChoice) JesterGold else Color.White.copy(0.7f),
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFF1B2040)),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height((percentage * 130).dp / 100)
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                if (isTopChoice) JesterGold else Color(0xFF5E68B8),
                                if (isTopChoice) JesterGold.copy(0.66f) else Color(0xFF3C4484)
                            )
                        )
                    )
            )
        }

        Spacer(Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .width(34.dp)
                .height(24.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFF171B42))
                .border(
                    width = 1.dp,
                    color = if (isTopChoice) JesterGold.copy(0.5f) else Color.White.copy(0.14f),
                    shape = RoundedCornerShape(6.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = if (isTopChoice) JesterGold else Color.White.copy(0.74f),
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
    }
}
