package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.InvitationRepository
import com.example.model.Invitation
import com.example.model.TemplateItem
import com.example.ui.screens.*

enum class AppScreen {
    HOME,
    CREATE,
    EVENTS,
    TEMPLATES,
    PROFILE,
    VIDEO_STUDIO,
    PREMIUM
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InviteXApp() {
    var currentScreen by remember { mutableStateOf(AppScreen.HOME) }
    var selectedInvitationForEdit by remember { mutableStateOf<Invitation?>(null) }
    var selectedTemplateForCreate by remember { mutableStateOf<TemplateItem?>(null) }
    var showNotificationsSheet by remember { mutableStateOf(false) }

    val branding = InvitationRepository.branding

    Scaffold(
        bottomBar = {
            // Hide bottom bar when inside the multi-step create wizard or video studio or premium screen
            if (currentScreen != AppScreen.CREATE && currentScreen != AppScreen.VIDEO_STUDIO && currentScreen != AppScreen.PREMIUM) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp,
                    shadowElevation = 16.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .height(68.dp)
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 1. Home
                        BottomNavItem(
                            icon = Icons.Default.Home,
                            label = "Home",
                            isSelected = currentScreen == AppScreen.HOME,
                            onClick = { currentScreen = AppScreen.HOME }
                        )

                        // 2. Events & RSVPs
                        BottomNavItem(
                            icon = Icons.Default.Event,
                            label = "Events",
                            isSelected = currentScreen == AppScreen.EVENTS,
                            onClick = { currentScreen = AppScreen.EVENTS }
                        )

                        // 3. Prominent Center "+ Create" Action Button
                        Box(
                            modifier = Modifier
                                .offset(y = (-10).dp)
                                .size(56.dp)
                                .shadow(8.dp, CircleShape)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            Color(branding.primaryColorHex),
                                            Color(branding.accentColorHex)
                                        )
                                    )
                                )
                                .clickable {
                                    selectedInvitationForEdit = null
                                    selectedTemplateForCreate = null
                                    currentScreen = AppScreen.CREATE
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = "Create Invitation",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        // 4. Templates
                        BottomNavItem(
                            icon = Icons.Default.DashboardCustomize,
                            label = "Templates",
                            isSelected = currentScreen == AppScreen.TEMPLATES,
                            onClick = { currentScreen = AppScreen.TEMPLATES }
                        )

                        // 5. Profile
                        BottomNavItem(
                            icon = Icons.Default.PersonOutline,
                            label = "Profile",
                            isSelected = currentScreen == AppScreen.PROFILE,
                            onClick = { currentScreen = AppScreen.PROFILE }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (currentScreen) {
                AppScreen.HOME -> HomeScreen(
                    onCreateClick = {
                        selectedInvitationForEdit = null
                        currentScreen = AppScreen.CREATE
                    },
                    onOpenInvitation = { inv ->
                        selectedInvitationForEdit = inv
                        currentScreen = AppScreen.CREATE
                    },
                    onUseTemplate = { tmpl ->
                        selectedTemplateForCreate = tmpl
                        currentScreen = AppScreen.CREATE
                    },
                    onOpenPremium = { currentScreen = AppScreen.PREMIUM },
                    onOpenVideoStudio = { currentScreen = AppScreen.VIDEO_STUDIO },
                    onOpenNotifications = { showNotificationsSheet = true }
                )
                AppScreen.CREATE -> CreateWizardScreen(
                    initialInvitation = selectedInvitationForEdit,
                    onFinish = {
                        selectedInvitationForEdit = null
                        currentScreen = AppScreen.EVENTS
                    },
                    onCancel = {
                        selectedInvitationForEdit = null
                        currentScreen = AppScreen.HOME
                    },
                    onOpenPremium = { currentScreen = AppScreen.PREMIUM }
                )
                AppScreen.EVENTS -> EventsScreen(
                    onSelectInvitation = { inv ->
                        selectedInvitationForEdit = inv
                        currentScreen = AppScreen.CREATE
                    },
                    onCreateNew = {
                        selectedInvitationForEdit = null
                        currentScreen = AppScreen.CREATE
                    }
                )
                AppScreen.TEMPLATES -> TemplatesScreen(
                    onSelectTemplate = { tmpl ->
                        selectedTemplateForCreate = tmpl
                        currentScreen = AppScreen.CREATE
                    },
                    onOpenPremium = { currentScreen = AppScreen.PREMIUM }
                )
                AppScreen.PROFILE -> ProfileScreen(
                    onOpenPremium = { currentScreen = AppScreen.PREMIUM }
                )
                AppScreen.VIDEO_STUDIO -> AIVideoStudioScreen(
                    onBack = { currentScreen = AppScreen.HOME },
                    onOpenPremium = { currentScreen = AppScreen.PREMIUM }
                )
                AppScreen.PREMIUM -> PremiumScreen(
                    onBack = { currentScreen = AppScreen.HOME }
                )
            }
        }
    }

    // Notifications Bottom Sheet
    if (showNotificationsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNotificationsSheet = false },
            sheetState = rememberModalBottomSheetState()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Notifications & Alerts", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { showNotificationsSheet = false }) { Text("Mark read") }
                }
                Spacer(modifier = Modifier.height(10.dp))

                listOf(
                    Triple("🎉 RSVP Received: Rahul Sharma", "Confirmed attendance for 2 guests (Vegetarian meal requested)", "10m ago"),
                    Triple("🤔 RSVP Update: Aman Verma", "Marked 'Maybe' for Ananya & Rahul's Wedding", "1h ago"),
                    Triple("✨ AI Suggestion Ready", "Your Diwali Milan card wording has been polished in Royal style", "3h ago")
                ).forEach { (title, msg, time) ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(time, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(msg, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
