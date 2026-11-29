package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Invitation
import kotlinx.coroutines.delay

@Composable
fun VideoPreviewView(
    invitation: Invitation,
    modifier: Modifier = Modifier,
    isPremiumUser: Boolean = false
) {
    var isPlaying by remember { mutableStateOf(true) }
    var currentSceneIndex by remember { mutableStateOf(0) }
    var progress by remember { mutableFloatStateOf(0f) }
    var isAudioMuted by remember { mutableStateOf(false) }

    val scenes = remember(invitation) {
        listOf(
            Triple("Divine Blessings", "Opening Ceremony & Shubh Aarambh", "Royal Gold Mandala"),
            Triple(
                invitation.guestOfHonor.ifBlank { invitation.title },
                "Are stepping into a sacred new chapter",
                "Cinematic Rose Cascade"
            ),
            Triple(
                "${invitation.eventDate}\n${invitation.eventTime}",
                "Mark your calendars for an auspicious day",
                "Golden Temple Glow"
            ),
            Triple(
                invitation.venueName.ifBlank { "The Royal Palace" },
                invitation.venueAddress.ifBlank { "Join us with your family" },
                "Chandelier Luxury"
            ),
            Triple(
                "Your Presence is our Blessing",
                "RSVP Code: ${invitation.publicLinkCode}",
                "Celebratory Sparklers"
            )
        )
    }

    // Auto-advance video playback loop
    LaunchedEffect(isPlaying, currentSceneIndex) {
        if (isPlaying) {
            val stepTime = 50L
            val sceneDuration = 3000L
            val steps = (sceneDuration / stepTime).toInt()
            for (i in 0..steps) {
                if (!isPlaying) break
                progress = (currentSceneIndex * steps + i).toFloat() / (scenes.size * steps)
                delay(stepTime)
            }
            if (isPlaying) {
                currentSceneIndex = (currentSceneIndex + 1) % scenes.size
            }
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Video Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (isPlaying) Color(0xFFEF4444) else Color(0xFF94A3B8))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPlaying) "PREVIEWING 4K AI VIDEO" else "PAUSED",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                }

                Surface(
                    color = Color(0xFFC59B27).copy(alpha = 0.2f),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC59B27))
                ) {
                    Text(
                        text = "Theme: ${invitation.videoTheme}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFFDE68A),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Cinematic Video Screen (16:9 or 4:5 mobile card ratio)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(invitation.primaryColorHex).copy(alpha = 0.85f),
                                Color(0xFF0F172A)
                            )
                        )
                    )
                    .border(1.dp, Color(0xFFC59B27).copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = currentSceneIndex,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(600)) togetherWith
                                fadeOut(animationSpec = tween(400))
                    },
                    label = "sceneChange"
                ) { targetScene ->
                    val scene = scenes[targetScene]
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        // Scene Icon / Graphic
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFC59B27).copy(alpha = 0.25f))
                                .border(1.dp, Color(0xFFFDE68A), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when (targetScene) {
                                    0 -> "✨"
                                    1 -> invitation.occasion.defaultEmoji
                                    2 -> "🗓️"
                                    3 -> "📍"
                                    else -> "💌"
                                },
                                fontSize = 28.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = scene.first,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            color = Color(0xFFFFFBEB),
                            textAlign = TextAlign.Center,
                            lineHeight = 26.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = scene.second,
                            fontSize = 13.sp,
                            color = Color(0xFFE2E8F0),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Surface(
                            color = Color.Black.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(
                                text = "Scene ${targetScene + 1} of ${scenes.size} • ${scene.third}",
                                fontSize = 10.sp,
                                color = Color(0xFFCBD5E1),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Watermark for Free users
                if (!isPremiumUser) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Created with InviteX (Upgrade to remove)",
                            fontSize = 9.sp,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }
            }

            // Video Timeline Progress Bar
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
                color = Color(0xFFC59B27),
                trackColor = Color(0xFF334155)
            )

            // Video Controls & Audio Info
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { isPlaying = !isPlaying },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = {
                            currentSceneIndex = (currentSceneIndex + 1) % scenes.size
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.SkipNext,
                            contentDescription = "Next Scene",
                            tint = Color(0xFFCBD5E1)
                        )
                    }
                    IconButton(
                        onClick = { isAudioMuted = !isAudioMuted },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isAudioMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                            contentDescription = "Audio toggle",
                            tint = if (isAudioMuted) Color(0xFFEF4444) else Color(0xFF10B981)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = Color(0xFFC59B27),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isAudioMuted) "Audio Muted" else invitation.videoMusicTrack,
                        fontSize = 11.sp,
                        color = Color(0xFFCBD5E1)
                    )
                }
            }
        }
    }
}
