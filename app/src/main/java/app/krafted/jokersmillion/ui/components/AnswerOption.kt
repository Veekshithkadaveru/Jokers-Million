package app.krafted.jokersmillion.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.krafted.jokersmillion.ui.theme.JesterGold
import app.krafted.jokersmillion.ui.theme.JesterGreen
import app.krafted.jokersmillion.ui.theme.JesterRed

private val optionLabels = listOf("A", "B", "C", "D")

@Composable
fun AnswerOption(
    text: String,
    optionIndex: Int,
    selectedAnswer: Int?,
    correctIndex: Int,
    isRevealed: Boolean,
    isHidden: Boolean = false,
    compactMode: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(stiffness = 400f, dampingRatio = 0.6f),
        label = "answerOptionScale"
    )

    val isSelected = selectedAnswer == optionIndex
    val isCorrect = optionIndex == correctIndex
    val isWrong = isSelected && !isCorrect
    val minHeight = if (compactMode) 60.dp else 76.dp
    val cornerRadius = if (compactMode) 20.dp else 24.dp
    val indicatorSize = if (compactMode) 34.dp else 40.dp

    val (backgroundBrush, borderColor, textColor) = when {
        isHidden -> Triple(
            Brush.linearGradient(listOf(Color.Transparent, Color.Transparent)),
            Color.Transparent,
            Color.Transparent
        )
        isRevealed && isCorrect -> Triple(
            Brush.horizontalGradient(listOf(JesterGreen.copy(0.82f), JesterGreen.copy(0.44f))),
            JesterGreen,
            Color.White
        )
        isRevealed && isWrong -> Triple(
            Brush.horizontalGradient(listOf(JesterRed.copy(0.78f), JesterRed.copy(0.42f))),
            JesterRed,
            Color.White
        )
        isSelected -> Triple(
            Brush.horizontalGradient(listOf(JesterGold.copy(0.82f), JesterGold.copy(0.42f))),
            JesterGold,
            Color.White
        )
        else -> Triple(
            Brush.horizontalGradient(listOf(Color(0xFF171B42).copy(0.96f), Color(0xFF0D1128).copy(0.96f))),
            JesterGold.copy(0.44f),
            Color.White.copy(0.92f)
        )
    }

    if (isHidden) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = minHeight)
        )
        return
    }

    Box(
        modifier = modifier
            .scale(scale)
            .fillMaxWidth()
            .defaultMinSize(minHeight = minHeight)
            .shadow(
                elevation = if (isSelected || isCorrect || isWrong) 12.dp else 4.dp,
                shape = RoundedCornerShape(cornerRadius),
                ambientColor = borderColor,
                spotColor = borderColor
            )
            .clip(RoundedCornerShape(cornerRadius))
            .background(backgroundBrush)
            .border(
                width = if (isSelected || isCorrect || isWrong) 3.dp else 1.5.dp,
                brush = Brush.verticalGradient(listOf(borderColor, borderColor.copy(0.4f))),
                shape = RoundedCornerShape(cornerRadius)
            )
            .clickable(
                enabled = !isRevealed && !isHidden,
                interactionSource = interactionSource,
                indication = null
            ) { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (compactMode) 14.dp else 18.dp,
                    vertical = if (compactMode) 12.dp else 14.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Box(
                modifier = Modifier
                    .size(indicatorSize)
                    .clip(CircleShape)
                    .background(
                        when {
                            isRevealed && isCorrect -> Brush.radialGradient(listOf(Color.White, JesterGreen))
                            isRevealed && isWrong -> Brush.radialGradient(listOf(Color.White, JesterRed))
                            isSelected -> Brush.radialGradient(listOf(Color.White, JesterGold))
                            else -> Brush.radialGradient(listOf(Color(0xFF2E2E55), Color(0xFF1A1A3A)))
                        }
                    )
                    .border(
                        width = 1.dp,
                        color = when {
                            isSelected || (isRevealed && (isCorrect || isWrong)) -> Color.White
                            else -> JesterGold.copy(0.6f)
                        },
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = optionLabels[optionIndex],
                    color = if (isSelected || (isRevealed && (isCorrect || isWrong))) Color(0xFF101221) else JesterGold,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (compactMode) 15.sp else 16.sp
                )
            }

            Spacer(Modifier.width(if (compactMode) 12.dp else 16.dp))

            Text(
                text = text,
                color = textColor,
                fontWeight = if (isSelected || isCorrect || isWrong) FontWeight.Bold else FontWeight.Medium,
                fontSize = if (compactMode) 14.sp else 15.sp,
                lineHeight = if (compactMode) 19.sp else 21.sp,
                textAlign = TextAlign.Left,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
