package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.InvitationRepository
import com.example.model.PlanTier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumScreen(
    onBack: () -> Unit
) {
    var membership by remember { mutableStateOf(InvitationRepository.membership) }
    var selectedPlan by remember { mutableStateOf(PlanTier.YEARLY) }
    var showSuccessSnackbar by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("InviteX Premium", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero VIP Badge Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF0F172A),
                                    Color(0xFF1E1B4B),
                                    Color(0xFF831843)
                                )
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFC59B27).copy(alpha = 0.25f))
                                .border(1.dp, Color(0xFFFDE68A), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.WorkspacePremium,
                                contentDescription = null,
                                tint = Color(0xFFFDE68A),
                                modifier = Modifier.size(30.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Elevate Every Celebration",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFFBEB)
                        )

                        Text(
                            text = "Unlock 4K AI Videos, Royal Palaces, Unlimited Personalization & No Watermark",
                            fontSize = 12.sp,
                            color = Color(0xFFCBD5E1),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Live Developer / Reviewer Instant Toggle!
                        Surface(
                            color = Color.White.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(20.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC59B27))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (membership.isPremium) "Status: VIP PRO ACTIVE ✨" else "Status: Free Tier",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (membership.isPremium) Color(0xFFFDE68A) else Color.White
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Switch(
                                    checked = membership.isPremium,
                                    onCheckedChange = { isPro ->
                                        membership = membership.copy(
                                            isPremium = isPro,
                                            tier = if (isPro) PlanTier.YEARLY else PlanTier.FREE
                                        )
                                        InvitationRepository.membership = membership
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Plan Options (Yearly, Monthly, One-time pass)
            Text(
                text = "Choose Your Membership:",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )

            listOf(
                Triple(PlanTier.YEARLY, "Annual VIP Pass", "₹1,999 / year (Save 45%) • Best Value"),
                Triple(PlanTier.MONTHLY, "Monthly Unlimited", "₹299 / month • Cancel anytime"),
                Triple(PlanTier.ONE_TIME_PASS, "Single Event Pass", "₹149 • 1 event full unlock")
            ).forEach { (tier, name, price) ->
                val isSelected = selectedPlan == tier
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedPlan = tier },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        if (isSelected) 2.dp else 1.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedPlan = tier }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(name, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(price, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        if (tier == PlanTier.YEARLY) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFC59B27)
                            ) {
                                Text(
                                    text = "MOST POPULAR",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Free vs Premium Feature Comparison Matrix
            Text(
                text = "Feature Comparison Matrix:",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(
                        Triple("Occasion Templates", "Basic Templates", "All Luxury & Royal"),
                        Triple("Invitation Format", "Card & Text Only", "Card, Text & 4K AI Video"),
                        Triple("Watermark on Export", "InviteX Watermark", "Zero Watermark / Clean"),
                        Triple("Guest Personalization", "Up to 10 guests", "Unlimited Guests"),
                        Triple("AI Wording & Translation", "5 Generations", "Unlimited + Hindi/Regional"),
                        Triple("RSVP Tracking & Catering", "Basic Yes/No", "Full Food & Notes Analytics"),
                        Triple("Cloud Storage & Backup", "Local Only", "Secure Cloud Backup")
                    ).forEach { (feat, freeVal, proVal) ->
                        Column {
                            Text(feat, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Free: $freeVal", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("PRO: $proVal", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFC59B27))
                            }
                            Divider(modifier = Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }
                }
            }

            // Upgrade CTA Button
            Button(
                onClick = {
                    membership = membership.copy(isPremium = true, tier = selectedPlan)
                    InvitationRepository.membership = membership
                    showSuccessSnackbar = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC59B27))
            ) {
                Text(
                    text = "Subscribe to ${selectedPlan.name.replace("_", " ")} ✨",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
            }

            if (showSuccessSnackbar) {
                Surface(
                    color = Color(0xFF16A34A).copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF16A34A))
                ) {
                    Text(
                        text = "🎉 Welcome to InviteX VIP! All premium templates and 4K videos are unlocked.",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF16A34A),
                        modifier = Modifier.padding(12.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
