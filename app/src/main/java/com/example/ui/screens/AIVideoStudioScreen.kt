package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.InvitationRepository
import com.example.model.Invitation
import com.example.ui.components.VideoPreviewView
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AIVideoStudioScreen(
    onBack: () -> Unit,
    onOpenPremium: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val membership = InvitationRepository.membership
    val invitations = InvitationRepository.invitations

    var selectedInvite by remember { mutableStateOf(invitations.firstOrNull() ?: InvitationRepository.invitations.first()) }
    var selectedTheme by remember { mutableStateOf("Royal Wedding") }
    var selectedMusic by remember { mutableStateOf("Acoustic Shehnai & Strings") }
    var isRendering by remember { mutableStateOf(false) }
    var renderProgress by remember { mutableFloatStateOf(0f) }
    var isRenderComplete by remember { mutableStateOf(false) }

    val videoThemes = listOf(
        "Royal Wedding", "Luxury", "Floral", "Cinematic",
        "Traditional Indian", "Birthday", "Baby Celebration",
        "Festival", "Modern", "Minimal"
    )

    val musicTracks = listOf(
        "Acoustic Shehnai & Strings",
        "Royal Chandelier Symphony",
        "Lively Dholak & Flute",
        "Cinematic Piano & Cello",
        "Celebration Pop & Beats"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("4K AI Video Studio", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (!membership.isPremium) {
                        Surface(
                            modifier = Modifier.clickable { onOpenPremium() },
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFC59B27).copy(alpha = 0.2f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC59B27))
                        ) {
                            Text(
                                text = "👑 PRO FEATURE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD97706),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live Video Player View
            VideoPreviewView(
                invitation = selectedInvite.copy(
                    videoTheme = selectedTheme,
                    videoMusicTrack = selectedMusic
                ),
                isPremiumUser = membership.isPremium
            )

            // Select Source Invitation
            Text("Select Event to Animate:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(invitations) { inv ->
                    val isSel = selectedInvite.id == inv.id
                    FilterChip(
                        selected = isSel,
                        onClick = { selectedInvite = inv },
                        label = { Text("${inv.occasion.defaultEmoji} ${inv.title.take(20)}...", fontSize = 11.sp) }
                    )
                }
            }

            // Video Themes Carousel
            Text("Select Cinematic Theme:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(videoThemes) { theme ->
                    val isSel = selectedTheme == theme
                    FilterChip(
                        selected = isSel,
                        onClick = { selectedTheme = theme },
                        label = { Text(theme, fontSize = 12.sp) }
                    )
                }
            }

            // Music Soundtracks
            Text("Licensed Music Soundtrack:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                musicTracks.forEach { track ->
                    val isSel = selectedMusic == track
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedMusic = track },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (isSel) MaterialTheme.colorScheme.primary else Color.LightGray)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.MusicNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(track, fontSize = 12.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal)
                            }
                            if (isSel) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }

            // Export & Rendering Progress
            if (isRendering) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Rendering 4K Motion Video...", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { renderProgress },
                            modifier = Modifier.fillMaxWidth().height(6.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${(renderProgress * 100).toInt()}% • Applying cinematic gold shimmer & audio mastering",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else if (isRenderComplete) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFDCFCE7)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF16A34A))
                ) {
                    Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("✨ 4K Video Export Ready!", fontWeight = FontWeight.Bold, color = Color(0xFF166534), fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Ready to share to WhatsApp Status, Instagram Stories, and Telegram.", fontSize = 11.sp, color = Color(0xFF15803D))
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                val share = Intent(Intent.ACTION_SEND).apply {
                                    putExtra(Intent.EXTRA_TEXT, "✨ Check out our animated video invitation: https://invitex.app/video/${selectedInvite.publicLinkCode}")
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(share, "Share Video"))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Share Video Invitation 🎉")
                        }
                    }
                }
            } else {
                Button(
                    onClick = {
                        isRendering = true
                        renderProgress = 0f
                        coroutineScope.launch {
                            for (i in 1..20) {
                                delay(100)
                                renderProgress = i / 20f
                            }
                            isRendering = false
                            isRenderComplete = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A))
                ) {
                    Icon(Icons.Default.MovieFilter, contentDescription = null, tint = Color(0xFFFDE68A))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Export & Render 4K Video", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}
