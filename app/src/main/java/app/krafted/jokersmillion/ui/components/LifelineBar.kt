package app.krafted.jokersmillion.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.krafted.jokersmillion.ui.theme.JesterGold
import app.krafted.jokersmillion.viewmodel.Lifelines

@Composable
fun LifelineBar(
    lifelines: Lifelines,
    selectedAnswer: Int?,
    onFiftyFiftyClick: () -> Unit,
    onAskFriendClick: () -> Unit,
    onAudiencePollClick: () -> Unit,
    forceCompactLayout: Boolean = false,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val compactLayout = forceCompactLayout || maxWidth < 420.dp

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(if (compactLayout) 10.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LifelineButton(
                icon = Icons.Default.Remove,
                label = "50:50",
                enabled = lifelines.fiftyFifty && selectedAnswer == null,
                used = !lifelines.fiftyFifty,
                compactLayout = compactLayout,
                onClick = onFiftyFiftyClick,
                modifier = Modifier.weight(1f)
            )
            LifelineButton(
                icon = Icons.Default.Call,
                label = "Ask Friend",
                enabled = lifelines.askFriend && selectedAnswer == null,
                used = !lifelines.askFriend,
                compactLayout = compactLayout,
                onClick = onAskFriendClick,
                modifier = Modifier.weight(1f)
            )
            LifelineButton(
                icon = Icons.Default.Groups,
                label = "Audience Poll",
                enabled = lifelines.audiencePoll && selectedAnswer == null,
                used = !lifelines.audiencePoll,
                compactLayout = compactLayout,
                onClick = onAudiencePollClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun LifelineButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    used: Boolean,
    compactLayout: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundBrush = if (used) {
        Brush.linearGradient(listOf(Color(0xFF171B42).copy(0.7f), Color(0xFF0D1128).copy(0.7f)))
    } else {
        Brush.linearGradient(listOf(Color(0xFF3B2B63), Color(0xFF1F1736)))
    }

    val borderColor = if (used) Color.White.copy(0.14f) else JesterGold.copy(0.6f)
    val contentColor = if (used) Color.White.copy(0.3f) else Color.White

    Box(
        modifier = modifier
            .height(if (compactLayout) 72.dp else 58.dp)
            .shadow(
                elevation = if (used) 0.dp else 8.dp,
                shape = RoundedCornerShape(if (compactLayout) 22.dp else 28.dp),
                ambientColor = JesterGold.copy(0.35f),
                spotColor = JesterGold.copy(0.25f)
            )
            .clip(RoundedCornerShape(if (compactLayout) 22.dp else 28.dp))
            .background(backgroundBrush)
            .border(
                width = if (used) 1.dp else 1.5.dp,
                color = borderColor,
                shape = RoundedCornerShape(if (compactLayout) 22.dp else 28.dp)
            )
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (compactLayout) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(if (used) Color.Transparent else JesterGold.copy(0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (used) contentColor else JesterGold,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = label,
                    color = contentColor,
                    fontWeight = if (used) FontWeight.Medium else FontWeight.Bold,
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(if (used) Color.Transparent else JesterGold.copy(0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (used) contentColor else JesterGold,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    text = label,
                    color = contentColor,
                    fontWeight = if (used) FontWeight.Medium else FontWeight.ExtraBold,
                    fontSize = 11.sp
                )
            }
        }
    }
}
