package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Invitation

@Composable
fun InvitationCardView(
    invitation: Invitation,
    modifier: Modifier = Modifier,
    recipientGreeting: String? = null,
    recipientCustomNote: String? = null,
    showAnimation: Boolean = true
) {
    val primaryColor = Color(invitation.primaryColorHex)
    val bgColor = Color(invitation.backgroundColorHex)
    val textColor = Color(invitation.textColorHex)

    // Shimmer animation for luxury gold borders/accents
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val shimmerAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    val cardShape = when (invitation.borderStyle) {
        "Modern Rounded" -> RoundedCornerShape(24.dp)
        "Floral Corner" -> RoundedCornerShape(16.dp)
        else -> RoundedCornerShape(12.dp)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = cardShape,
                ambientColor = primaryColor.copy(alpha = 0.2f),
                spotColor = primaryColor.copy(alpha = 0.25f)
            ),
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .then(
                    when (invitation.borderStyle) {
                        "Ornate Royal" -> Modifier.border(
                            width = 2.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    primaryColor.copy(alpha = if (showAnimation) shimmerAlpha else 0.8f),
                                    Color(0xFFC59B27),
                                    primaryColor
                                )
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                        "Double Line" -> Modifier.border(
                            width = 1.5.dp,
                            color = primaryColor.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        else -> Modifier.border(
                            width = 1.dp,
                            color = primaryColor.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                )
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Ornate Motif / Emoji
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(primaryColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = invitation.occasion.defaultEmoji,
                        fontSize = 24.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Traditional Auspicious Invocation / Occasion Subtitle
                Text(
                    text = when (invitation.occasion.name) {
                        "WEDDING" -> "|| ॐ श्री गणेशाय नमः ||"
                        "HOUSEWARMING" -> "|| गृहप्रवेश महापूजन ||"
                        "RELIGIOUS" -> "|| श्री हरिः शरणम् ||"
                        else -> "CELEBRATION OF JOY"
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = primaryColor.copy(alpha = 0.85f),
                    letterSpacing = 1.5.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Host Line
                if (invitation.hosts.isNotBlank()) {
                    Text(
                        text = invitation.hosts,
                        fontSize = 13.sp,
                        fontStyle = FontStyle.Italic,
                        color = textColor.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "cordially invite you to celebrate",
                        fontSize = 11.sp,
                        color = textColor.copy(alpha = 0.65f),
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Guest of Honor / Event Headline
                Text(
                    text = if (invitation.guestOfHonor.isNotBlank()) invitation.guestOfHonor else invitation.title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = if (invitation.fontStyle.contains("Serif", ignoreCase = true) ||
                        invitation.fontStyle.contains("Playfair", ignoreCase = true)
                    ) FontFamily.Serif else FontFamily.Default,
                    color = primaryColor,
                    textAlign = TextAlign.Center,
                    lineHeight = 28.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Personalized Greeting Badge (The Key Differentiator!)
                if (!recipientGreeting.isNullOrBlank()) {
                    Surface(
                        color = primaryColor.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(6.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, primaryColor.copy(alpha = 0.25f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = recipientGreeting,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryColor,
                                textAlign = TextAlign.Center
                            )
                            if (!recipientCustomNote.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "\"$recipientCustomNote\"",
                                    fontSize = 12.sp,
                                    fontStyle = FontStyle.Italic,
                                    color = textColor.copy(alpha = 0.85f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                // Main Message Body
                if (invitation.messageText.isNotBlank()) {
                    Text(
                        text = invitation.messageText,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = textColor.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Date & Time Box
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    color = primaryColor.copy(alpha = 0.05f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, primaryColor.copy(alpha = 0.15f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = primaryColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (invitation.eventDate.isNotBlank()) invitation.eventDate else "Date TBD",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = textColor
                            )
                        }
                        Divider(
                            modifier = Modifier
                                .height(18.dp)
                                .width(1.dp),
                            color = primaryColor.copy(alpha = 0.3f)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Schedule,
                                contentDescription = null,
                                tint = primaryColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (invitation.eventTime.isNotBlank()) invitation.eventTime else "Time TBD",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = textColor
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Venue Details
                if (invitation.venueName.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        Icon(
                            Icons.Default.Place,
                            contentDescription = null,
                            tint = primaryColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = invitation.venueName,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textColor,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                if (invitation.venueAddress.isNotBlank()) {
                    Text(
                        text = invitation.venueAddress,
                        fontSize = 11.sp,
                        color = textColor.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                // Dress Code
                if (invitation.dressCode.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Dress Code: ${invitation.dressCode}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = primaryColor.copy(alpha = 0.9f)
                    )
                }

                // RSVP Badge
                if (invitation.rsvpEnabled) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(
                                color = primaryColor.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            Icons.Default.CheckCircleOutline,
                            contentDescription = null,
                            tint = primaryColor,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "RSVP By ${invitation.rsvpDeadline} • Code: ${invitation.publicLinkCode}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = primaryColor
                        )
                    }
                }
            }
        }
    }
}
