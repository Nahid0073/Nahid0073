package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MessageStatus
import com.example.ui.theme.AirCallTokens
import kotlinx.coroutines.delay

@Composable
fun MessengerAvatar(
    name: String,
    colorStart: Long,
    colorEnd: Long,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    isOnline: Boolean = false,
    showStatusDot: Boolean = true,
    hasStoryRing: Boolean = false,
    isStoryViewed: Boolean = false,
    ringBackgroundColor: Color = MaterialTheme.colorScheme.background
) {
    val extended = AirCallTokens.colors
    val dotSize = (size * 0.27f).coerceIn(10.dp, 17.dp)
    val outerSize = if (hasStoryRing) size + 8.dp else size

    Box(modifier = modifier.size(outerSize), contentAlignment = Alignment.Center) {
        if (hasStoryRing) {
            val ringBrush = if (isStoryViewed) {
                SolidColor(extended.divider)
            } else {
                Brush.linearGradient(listOf(extended.storyAccentStart, extended.storyAccentEnd))
            }
            Box(
                modifier = Modifier
                    .size(outerSize)
                    .clip(CircleShape)
                    .border(width = 2.5.dp, brush = ringBrush, shape = CircleShape)
            )
        }

        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(Color(colorStart), Color(colorEnd))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = TimeUtils.initialsOf(name),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.34f).sp
            )
        }

        if (showStatusDot && isOnline) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = if (hasStoryRing) (-2).dp else 0.dp, y = if (hasStoryRing) (-2).dp else 0.dp)
                    .size(dotSize + 4.dp)
                    .clip(CircleShape)
                    .background(ringBackgroundColor),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(dotSize)
                        .clip(CircleShape)
                        .background(extended.onlineGreen)
                )
            }
        }
    }
}

@Composable
fun OnlineStatusDot(
    isOnline: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 9.dp
) {
    val extended = AirCallTokens.colors
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(if (isOnline) extended.onlineGreen else extended.offlineGray)
    )
}

@Composable
fun CircularIconAction(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = AirCallTokens.colors.iconButtonBg,
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(backgroundColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun PillSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    testTag: String = "search_bar_input"
) {
    val extended = AirCallTokens.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(extended.searchPillBg)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = "Search",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(testTag)
            )
        }
        if (query.isNotEmpty()) {
            IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier.testTag("clear_search_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Clear search",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun UnreadCountBadge(count: Int, modifier: Modifier = Modifier) {
    if (count <= 0) return
    val text = if (count > 99) "99+" else count.toString()
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFFFF3B30))
            .padding(horizontal = 5.dp, vertical = 1.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
fun ReadReceiptIcon(
    status: MessageStatus,
    modifier: Modifier = Modifier,
    seenTint: Color = AirCallTokens.colors.readCheckBlue,
    defaultTint: Color = AirCallTokens.colors.deliveredGray,
    iconSize: Dp = 15.dp
) {
    val (icon, tint, desc) = when (status) {
        MessageStatus.SENDING -> Triple(Icons.Rounded.Schedule, defaultTint, "Sending")
        MessageStatus.SENT -> Triple(Icons.Rounded.Done, defaultTint, "Sent")
        MessageStatus.DELIVERED -> Triple(Icons.Rounded.DoneAll, defaultTint, "Delivered")
        MessageStatus.SEEN -> Triple(Icons.Rounded.DoneAll, seenTint, "Seen")
    }
    Icon(
        imageVector = icon,
        contentDescription = desc,
        tint = tint,
        modifier = modifier.size(iconSize)
    )
}

@Composable
fun TypingIndicatorBubble(modifier: Modifier = Modifier) {
    val extended = AirCallTokens.colors
    val infinite = rememberInfiniteTransition(label = "typing")
    val dot1 by infinite.animateFloat(
        initialValue = 0.25f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(450, delayMillis = 0), RepeatMode.Reverse),
        label = "dot1"
    )
    val dot2 by infinite.animateFloat(
        initialValue = 0.25f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(450, delayMillis = 150), RepeatMode.Reverse),
        label = "dot2"
    )
    val dot3 by infinite.animateFloat(
        initialValue = 0.25f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(450, delayMillis = 300), RepeatMode.Reverse),
        label = "dot3"
    )

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp, 18.dp, 18.dp, 6.dp))
            .background(extended.incomingBubble)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(dot1, dot2, dot3).forEach { alpha ->
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .alpha(alpha)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant)
            )
        }
    }
}

@Composable
fun VoiceWaveformBubble(
    durationSec: Int,
    isFromMe: Boolean,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    var isPlaying by remember { mutableStateOf(false) }
    var progressBar by remember { mutableStateOf(0) }
    val barHeights = remember { listOf(10, 18, 12, 24, 16, 22, 10, 20, 26, 14, 18, 12, 22, 16, 10, 18, 14, 8) }

    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            for (i in 0..barHeights.size) {
                progressBar = i
                delay((durationSec.coerceAtLeast(3) * 1000L) / barHeights.size)
            }
            isPlaying = false
            progressBar = 0
        }
    }

    Row(
        modifier = modifier
            .clickable { isPlaying = !isPlaying }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(if (isFromMe) Color.White.copy(alpha = 0.22f) else MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (isPlaying) "Pause voice message" else "Play voice message",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            barHeights.forEachIndexed { idx, h ->
                val active = isPlaying && idx < progressBar
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(h.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            if (active) contentColor
                            else contentColor.copy(alpha = if (isFromMe) 0.55f else 0.35f)
                        )
                )
            }
        }
        Text(
            text = TimeUtils.formatTimer(durationSec),
            style = MaterialTheme.typography.labelSmall,
            color = contentColor.copy(alpha = 0.9f)
        )
    }
}
