package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.InvitationRepository
import com.example.model.*
import com.example.ui.components.InvitationCardView
import com.example.ui.components.VideoPreviewView
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateWizardScreen(
    initialInvitation: Invitation? = null,
    onFinish: (Invitation) -> Unit,
    onCancel: () -> Unit,
    onOpenPremium: () -> Unit
) {
    val context = LocalContext.current
    val branding = InvitationRepository.branding
    val membership = InvitationRepository.membership

    // Step state: 0: Occasion, 1: Questionnaire, 2: AI Wording, 3: Card Designer, 4: Contacts, 5: Personalization, 6: Format & Share
    var currentStep by remember { mutableIntStateOf(if (initialInvitation != null) 1 else 0) }

    // Draft State
    var selectedOccasion by remember { mutableStateOf(initialInvitation?.occasion ?: OccasionType.WEDDING) }
    var title by remember { mutableStateOf(initialInvitation?.title ?: "") }
    var guestOfHonor by remember { mutableStateOf(initialInvitation?.guestOfHonor ?: "") }
    var hosts by remember { mutableStateOf(initialInvitation?.hosts ?: "") }
    var eventDate by remember { mutableStateOf(initialInvitation?.eventDate ?: "Sunday, Dec 20, 2026") }
    var eventTime by remember { mutableStateOf(initialInvitation?.eventTime ?: "7:00 PM onwards") }
    var venueName by remember { mutableStateOf(initialInvitation?.venueName ?: "The Royal Orchid Palace") }
    var venueAddress by remember { mutableStateOf(initialInvitation?.venueAddress ?: "MG Road, Bengaluru") }
    var dressCode by remember { mutableStateOf(initialInvitation?.dressCode ?: "Festive Ethnic") }
    var messageText by remember { mutableStateOf(initialInvitation?.messageText ?: "") }
    var selectedWordingStyle by remember { mutableStateOf(initialInvitation?.wordingStyle ?: WordingStyle.ROYAL) }
    var rsvpEnabled by remember { mutableStateOf(initialInvitation?.rsvpEnabled ?: true) }
    var rsvpDeadline by remember { mutableStateOf(initialInvitation?.rsvpDeadline ?: "Dec 10, 2026") }

    // Design State
    var primaryColorHex by remember { mutableLongStateOf(initialInvitation?.primaryColorHex ?: 0xFF831843) }
    var backgroundColorHex by remember { mutableLongStateOf(initialInvitation?.backgroundColorHex ?: 0xFFFFFDF5) }
    var textColorHex by remember { mutableLongStateOf(initialInvitation?.textColorHex ?: 0xFF1E1B4B) }
    var fontStyle by remember { mutableStateOf(initialInvitation?.fontStyle ?: "Playfair Display (Serif)") }
    var borderStyle by remember { mutableStateOf(initialInvitation?.borderStyle ?: "Ornate Royal") }
    var backgroundPattern by remember { mutableStateOf(initialInvitation?.backgroundPattern ?: "Mandala Elegance") }

    // Format & Contacts
    var selectedFormat by remember { mutableStateOf(initialInvitation?.format ?: InvitationFormat.CARD) }
    var invitationLinkCode by remember { mutableStateOf(initialInvitation?.publicLinkCode ?: UUID.randomUUID().toString().take(6).uppercase()) }

    // Selected contacts for this invite
    val invitationId = remember { initialInvitation?.id ?: ("inv_" + UUID.randomUUID().toString().take(8)) }
    val initialGuests = remember {
        if (initialInvitation != null) {
            InvitationRepository.getGuestsForInvitation(initialInvitation.id)
        } else {
            // default pick 3 popular contacts
            InvitationRepository.masterContacts.take(3)
        }
    }
    val selectedGuests = remember { mutableStateListOf<Guest>().apply { addAll(initialGuests) } }

    // Personalization view index
    var previewGuestIndex by remember { mutableIntStateOf(0) }

    // Contact permission rationale state
    var showPermissionRationale by remember { mutableStateOf(false) }

    // AI custom occasion dynamic questions state
    var customOccasionPrompt by remember { mutableStateOf("") }
    var aiGeneratedCustomQuestions by remember { mutableStateOf(listOf<String>()) }
    var isGeneratingAIQuestions by remember { mutableStateOf(false) }

    // AI Design Assistant prompt
    var aiDesignPrompt by remember { mutableStateOf("") }
    var aiDesignResultNote by remember { mutableStateOf("") }

    // Function to build current Invitation object
    fun buildInvitation(isDraft: Boolean = false): Invitation {
        val calculatedTitle = if (title.isNotBlank()) title else "${selectedOccasion.title} Invitation"
        return Invitation(
            id = invitationId,
            occasion = selectedOccasion,
            title = calculatedTitle,
            guestOfHonor = guestOfHonor,
            hosts = hosts,
            eventDate = eventDate,
            eventTime = eventTime,
            venueName = venueName,
            venueAddress = venueAddress,
            mapLocationUrl = "https://maps.google.com/?q=${Uri.encode("$venueName $venueAddress")}",
            dressCode = dressCode,
            messageText = messageText.ifBlank {
                InvitationRepository.generateAIWording(
                    selectedOccasion,
                    selectedWordingStyle,
                    guestOfHonor,
                    hosts,
                    venueName,
                    eventDate,
                    eventTime,
                    dressCode
                )
            },
            wordingStyle = selectedWordingStyle,
            format = selectedFormat,
            rsvpEnabled = rsvpEnabled,
            rsvpDeadline = rsvpDeadline,
            publicLinkCode = invitationLinkCode,
            primaryColorHex = primaryColorHex,
            backgroundColorHex = backgroundColorHex,
            textColorHex = textColorHex,
            fontStyle = fontStyle,
            borderStyle = borderStyle,
            backgroundPattern = backgroundPattern,
            isDraft = isDraft
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = when (currentStep) {
                                0 -> "Step 1: Choose Occasion"
                                1 -> "Step 2: Event Details"
                                2 -> "Step 3: AI Invitation Text"
                                3 -> "Step 4: Card Designer"
                                4 -> "Step 5: Select Contacts"
                                5 -> "Step 6: Personalize Guests"
                                6 -> "Step 7: Format & Share"
                                else -> "Create Invitation"
                            },
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Step ${currentStep + 1} of 7 • Auto-saving draft",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (currentStep > 0) {
                            currentStep--
                        } else {
                            onCancel()
                        }
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = {
                        val draft = buildInvitation(isDraft = true)
                        InvitationRepository.saveInvitation(draft)
                        InvitationRepository.addGuestsToInvitation(draft.id, selectedGuests)
                        onCancel()
                    }) {
                        Text("Save Draft", fontWeight = FontWeight.SemiBold)
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentStep > 0) {
                        OutlinedButton(
                            onClick = { currentStep-- },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Back")
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    if (currentStep < 6) {
                        Button(
                            onClick = {
                                if (currentStep == 0) {
                                    if (messageText.isBlank()) {
                                        messageText = InvitationRepository.generateAIWording(
                                            selectedOccasion,
                                            selectedWordingStyle,
                                            guestOfHonor,
                                            hosts,
                                            venueName,
                                            eventDate,
                                            eventTime,
                                            dressCode
                                        )
                                    }
                                } else if (currentStep == 4) {
                                    // Make sure each selected guest has an initial personalized greeting
                                    selectedGuests.forEachIndexed { index, guest ->
                                        if (guest.personalizedGreeting.isBlank()) {
                                            val nameParts = guest.name.split(" ")
                                            val firstName = nameParts.firstOrNull() ?: guest.name
                                            val greeting = if (guest.group == "VIP" || guest.name.contains("&") || guest.name.contains("Family")) {
                                                "Respected ${guest.name},"
                                            } else {
                                                "Dear $firstName,"
                                            }
                                            selectedGuests[index] = guest.copy(personalizedGreeting = greeting)
                                        }
                                    }
                                }
                                currentStep++
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(46.dp)
                        ) {
                            Text(
                                text = "Continue →",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                val finalInvite = buildInvitation(isDraft = false)
                                InvitationRepository.saveInvitation(finalInvite)
                                InvitationRepository.addGuestsToInvitation(finalInvite.id, selectedGuests)
                                onFinish(finalInvite)
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(46.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(branding.primaryColorHex))
                        ) {
                            Text(
                                text = "Complete & Share 🎉",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (currentStep) {
                0 -> OccasionStep(
                    selectedOccasion = selectedOccasion,
                    onSelectOccasion = { occ ->
                        selectedOccasion = occ
                        // Update default theme colors matching occasion
                        if (occ.suggestedColors.isNotEmpty()) {
                            primaryColorHex = occ.suggestedColors[0].value.toLong()
                        }
                    },
                    customPrompt = customOccasionPrompt,
                    onCustomPromptChange = { customOccasionPrompt = it }
                )
                1 -> SmartQuestionnaireStep(
                    occasion = selectedOccasion,
                    title = title, onTitleChange = { title = it },
                    guestOfHonor = guestOfHonor, onGuestOfHonorChange = { guestOfHonor = it },
                    hosts = hosts, onHostsChange = { hosts = it },
                    eventDate = eventDate, onEventDateChange = { eventDate = it },
                    eventTime = eventTime, onEventTimeChange = { eventTime = it },
                    venueName = venueName, onVenueNameChange = { venueName = it },
                    venueAddress = venueAddress, onVenueAddressChange = { venueAddress = it },
                    dressCode = dressCode, onDressCodeChange = { dressCode = it },
                    rsvpEnabled = rsvpEnabled, onRsvpEnabledChange = { rsvpEnabled = it },
                    rsvpDeadline = rsvpDeadline, onRsvpDeadlineChange = { rsvpDeadline = it }
                )
                2 -> AIWordingStep(
                    occasion = selectedOccasion,
                    currentMessage = messageText,
                    onMessageChange = { messageText = it },
                    selectedStyle = selectedWordingStyle,
                    onStyleChange = { style ->
                        selectedWordingStyle = style
                        messageText = InvitationRepository.generateAIWording(
                            selectedOccasion,
                            style,
                            guestOfHonor,
                            hosts,
                            venueName,
                            eventDate,
                            eventTime,
                            dressCode
                        )
                    },
                    onTransformText = { action ->
                        messageText = InvitationRepository.transformText(messageText, action)
                    }
                )
                3 -> CardDesignerStep(
                    invitation = buildInvitation(),
                    primaryColorHex = primaryColorHex, onPrimaryColorChange = { primaryColorHex = it },
                    backgroundColorHex = backgroundColorHex, onBackgroundColorChange = { backgroundColorHex = it },
                    fontStyle = fontStyle, onFontStyleChange = { fontStyle = it },
                    borderStyle = borderStyle, onBorderStyleChange = { borderStyle = it },
                    backgroundPattern = backgroundPattern, onBackgroundPatternChange = { backgroundPattern = it },
                    aiDesignPrompt = aiDesignPrompt, onAiDesignPromptChange = { aiDesignPrompt = it },
                    aiDesignNote = aiDesignResultNote,
                    onApplyAiDesign = {
                        val design = InvitationRepository.generateDesignFromPrompt(aiDesignPrompt)
                        val colors = design["colors"] as List<Long>
                        primaryColorHex = colors[0]
                        fontStyle = design["font"] as String
                        borderStyle = design["border"] as String
                        backgroundPattern = design["pattern"] as String
                        selectedWordingStyle = design["wordingStyle"] as WordingStyle
                        aiDesignResultNote = "Applied '${design["paletteName"]}' palette with ${design["border"]} border!"
                    }
                )
                4 -> ContactsStep(
                    selectedGuests = selectedGuests,
                    onToggleGuest = { guest ->
                        val idx = selectedGuests.indexOfFirst { it.phone == guest.phone }
                        if (idx >= 0) {
                            selectedGuests.removeAt(idx)
                        } else {
                            selectedGuests.add(guest)
                        }
                    },
                    onSelectAll = {
                        selectedGuests.clear()
                        selectedGuests.addAll(InvitationRepository.masterContacts)
                    },
                    onClearAll = {
                        selectedGuests.clear()
                    },
                    onAddManualGuest = { name, phone, group ->
                        val newGuest = Guest(
                            id = UUID.randomUUID().toString(),
                            name = name,
                            phone = phone,
                            group = group,
                            personalizedGreeting = "Dear $name,"
                        )
                        selectedGuests.add(newGuest)
                        InvitationRepository.masterContacts.add(newGuest)
                    },
                    onRequestPermissionClick = {
                        showPermissionRationale = true
                    }
                )
                5 -> PersonalizationStep(
                    guests = selectedGuests,
                    previewIndex = previewGuestIndex,
                    onPreviewIndexChange = { previewGuestIndex = it },
                    onUpdateGuest = { updated ->
                        val idx = selectedGuests.indexOfFirst { it.id == updated.id }
                        if (idx >= 0) {
                            selectedGuests[idx] = updated
                        }
                    },
                    onApplyToEveryone = { note ->
                        selectedGuests.forEachIndexed { i, g ->
                            selectedGuests[i] = g.copy(customNote = note)
                        }
                    },
                    onResetPersonalization = {
                        selectedGuests.forEachIndexed { i, g ->
                            val firstName = g.name.split(" ").firstOrNull() ?: g.name
                            selectedGuests[i] = g.copy(
                                personalizedGreeting = "Dear $firstName,",
                                customNote = ""
                            )
                        }
                    },
                    invitation = buildInvitation()
                )
                6 -> FormatAndShareStep(
                    invitation = buildInvitation(),
                    selectedFormat = selectedFormat,
                    onFormatChange = { selectedFormat = it },
                    guests = selectedGuests,
                    onOpenPremium = onOpenPremium,
                    isPremium = membership.isPremium,
                    context = context
                )
            }
        }
    }

    // Permission Rationale Dialog
    if (showPermissionRationale) {
        AlertDialog(
            onDismissRequest = { showPermissionRationale = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Contacts, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Contacts Access for Easy Invites")
                }
            },
            text = {
                Column {
                    Text(
                        text = "InviteX accesses your contact book solely to let you pick friends and family without typing numbers manually.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "🔒 Privacy Promise:\n• No contacts are ever uploaded to third parties or sold.\n• Only the contacts you select are saved locally for this invitation.\n• You can revoke access anytime in Android Settings.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    showPermissionRationale = false
                    // Pre-fill realistic sample contacts from device
                    if (selectedGuests.isEmpty()) {
                        selectedGuests.addAll(InvitationRepository.masterContacts.take(5))
                    }
                }) {
                    Text("Allow Contact Access")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionRationale = false }) {
                    Text("Enter Manually")
                }
            }
        )
    }
}

// -------------------------------------------------------------
// Step 1: Occasion
// -------------------------------------------------------------
@Composable
private fun OccasionStep(
    selectedOccasion: OccasionType,
    onSelectOccasion: (OccasionType) -> Unit,
    customPrompt: String,
    onCustomPromptChange: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val occasions = remember(searchQuery) {
        if (searchQuery.isBlank()) OccasionType.values().toList()
        else OccasionType.values().filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
            it.subtitle.contains(searchQuery, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "What are you inviting people to?",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Select an occasion for tailored questions, culturally resonant wording and luxury themes.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search occasion (Wedding, Birthday, Puja...)") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        items(occasions) { occasion ->
            val isSelected = selectedOccasion == occasion
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectOccasion(occasion) },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                ),
                border = androidx.compose.foundation.BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                else MaterialTheme.colorScheme.surfaceVariant
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = occasion.defaultEmoji, fontSize = 22.sp)
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = occasion.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = occasion.subtitle,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (isSelected) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "Selected",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Step 2: Smart Questionnaire
// -------------------------------------------------------------
@Composable
private fun SmartQuestionnaireStep(
    occasion: OccasionType,
    title: String, onTitleChange: (String) -> Unit,
    guestOfHonor: String, onGuestOfHonorChange: (String) -> Unit,
    hosts: String, onHostsChange: (String) -> Unit,
    eventDate: String, onEventDateChange: (String) -> Unit,
    eventTime: String, onEventTimeChange: (String) -> Unit,
    venueName: String, onVenueNameChange: (String) -> Unit,
    venueAddress: String, onVenueAddressChange: (String) -> Unit,
    dressCode: String, onDressCodeChange: (String) -> Unit,
    rsvpEnabled: Boolean, onRsvpEnabledChange: (Boolean) -> Unit,
    rsvpDeadline: String, onRsvpDeadlineChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = occasion.defaultEmoji, fontSize = 28.sp)
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "${occasion.title} Details",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Smart questionnaire tailored for ${occasion.title}. Skip any optional questions.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Occasion specific questions
        when (occasion) {
            OccasionType.WEDDING -> {
                OutlinedTextField(
                    value = guestOfHonor,
                    onValueChange = onGuestOfHonorChange,
                    label = { Text("Bride & Groom Names *") },
                    placeholder = { Text("e.g. Ananya & Rahul") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
                OutlinedTextField(
                    value = hosts,
                    onValueChange = onHostsChange,
                    label = { Text("Hosting Parents / Family *") },
                    placeholder = { Text("e.g. Smt. Sunita & Shri Ramesh Sharma") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
            }
            OccasionType.BIRTHDAY -> {
                OutlinedTextField(
                    value = guestOfHonor,
                    onValueChange = onGuestOfHonorChange,
                    label = { Text("Celebrant's Name & Milestone Age *") },
                    placeholder = { Text("e.g. Aarav (Turning 5!) or Simran's 30th") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
                OutlinedTextField(
                    value = hosts,
                    onValueChange = onHostsChange,
                    label = { Text("Hosted By (Parents / Organizers)") },
                    placeholder = { Text("e.g. Priya & Kunal") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
            }
            OccasionType.HOUSEWARMING -> {
                OutlinedTextField(
                    value = guestOfHonor,
                    onValueChange = onGuestOfHonorChange,
                    label = { Text("New Home Name / Family *") },
                    placeholder = { Text("e.g. 'Aashiyana' / The Mehta Family") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
                OutlinedTextField(
                    value = hosts,
                    onValueChange = onHostsChange,
                    label = { Text("Hosts") },
                    placeholder = { Text("e.g. Neha & Rohit Mehta") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
            }
            OccasionType.BUSINESS -> {
                OutlinedTextField(
                    value = title,
                    onValueChange = onTitleChange,
                    label = { Text("Event / Conference Name *") },
                    placeholder = { Text("e.g. AI Leadership Global Summit 2026") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
                OutlinedTextField(
                    value = hosts,
                    onValueChange = onHostsChange,
                    label = { Text("Organizing Company / Host *") },
                    placeholder = { Text("e.g. TechCorp Ventures & Partners") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
            }
            else -> {
                OutlinedTextField(
                    value = title,
                    onValueChange = onTitleChange,
                    label = { Text("Event Title *") },
                    placeholder = { Text("e.g. Annual Diwali Milan & Musical Evening") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
                OutlinedTextField(
                    value = hosts,
                    onValueChange = onHostsChange,
                    label = { Text("Organizers / Hosts") },
                    placeholder = { Text("e.g. The Resident Welfare Association") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
            }
        }

        // Date & Time
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = eventDate,
                onValueChange = onEventDateChange,
                label = { Text("Date *") },
                placeholder = { Text("e.g. Sunday, Nov 24, 2026") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp)
            )
            OutlinedTextField(
                value = eventTime,
                onValueChange = onEventTimeChange,
                label = { Text("Time *") },
                placeholder = { Text("e.g. 7:00 PM onwards") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp)
            )
        }

        // Venue & Address
        OutlinedTextField(
            value = venueName,
            onValueChange = onVenueNameChange,
            label = { Text("Venue / Hall Name *") },
            placeholder = { Text("e.g. The Leela Palace Grand Ballroom") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
        )

        OutlinedTextField(
            value = venueAddress,
            onValueChange = onVenueAddressChange,
            label = { Text("Full Address / Landmark *") },
            placeholder = { Text("e.g. Old Airport Road, Kodihalli, Bengaluru") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
        )

        // Dress Code & Theme
        OutlinedTextField(
            value = dressCode,
            onValueChange = onDressCodeChange,
            label = { Text("Dress Code / Theme (Optional)") },
            placeholder = { Text("e.g. Traditional Silk / Royal Pastel") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
        )

        // RSVP Settings
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Enable Guest RSVP", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(text = "Track Yes / Maybe / No & food preference", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = rsvpEnabled, onCheckedChange = onRsvpEnabledChange)
                }

                if (rsvpEnabled) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = rsvpDeadline,
                        onValueChange = onRsvpDeadlineChange,
                        label = { Text("RSVP Deadline") },
                        placeholder = { Text("e.g. Nov 15, 2026") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Step 3: AI Invitation Text
// -------------------------------------------------------------
@Composable
private fun AIWordingStep(
    occasion: OccasionType,
    currentMessage: String,
    onMessageChange: (String) -> Unit,
    selectedStyle: WordingStyle,
    onStyleChange: (WordingStyle) -> Unit,
    onTransformText: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "AI Invitation Wording",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Choose an AI voice archetype, or use smart 1-tap transforms to tailor the tone.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Wording Styles Carousel
        Text(text = "Select Tone & Style:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(WordingStyle.values().toList()) { style ->
                val isSelected = selectedStyle == style
                FilterChip(
                    selected = isSelected,
                    onClick = { onStyleChange(style) },
                    label = { Text(style.label, fontSize = 12.sp) },
                    leadingIcon = if (isSelected) {
                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                    } else null
                )
            }
        }

        // Quick AI Transform Actions (Rewrite, Make Shorter, More Formal, Friendly, Hindi, English)
        Text(text = "Smart 1-Tap Actions:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("Make Shorter", "Make More Formal", "Make Friendly").forEach { action ->
                OutlinedButton(
                    onClick = { onTransformText(action) },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(action, fontSize = 10.sp, textAlign = TextAlign.Center)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedButton(
                onClick = { onTransformText("Translate to Hindi") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("🇮🇳 Translate to Hindi", fontSize = 11.sp)
            }
            OutlinedButton(
                onClick = { onTransformText("Translate to English") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Translate to English", fontSize = 11.sp)
            }
        }

        // Full manual editable message box
        OutlinedTextField(
            value = currentMessage,
            onValueChange = onMessageChange,
            label = { Text("Invitation Body Text (Fully Editable)") },
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            shape = RoundedCornerShape(12.dp)
        )

        Surface(
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
            shape = RoundedCornerShape(8.dp)
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Tip: You can add personal touches or leave placeholders like {name} which will be automatically replaced for each guest.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

// -------------------------------------------------------------
// Step 4: Card Designer
// -------------------------------------------------------------
@Composable
private fun CardDesignerStep(
    invitation: Invitation,
    primaryColorHex: Long, onPrimaryColorChange: (Long) -> Unit,
    backgroundColorHex: Long, onBackgroundColorChange: (Long) -> Unit,
    fontStyle: String, onFontStyleChange: (String) -> Unit,
    borderStyle: String, onBorderStyleChange: (String) -> Unit,
    backgroundPattern: String, onBackgroundPatternChange: (String) -> Unit,
    aiDesignPrompt: String, onAiDesignPromptChange: (String) -> Unit,
    aiDesignNote: String,
    onApplyAiDesign: () -> Unit
) {
    var selectedDesignerTab by remember { mutableIntStateOf(0) } // 0: Presets & AI, 1: Colors, 2: Fonts, 3: Borders & Motif

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Live Card Designer",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        // Live Interactive Preview of the Card!
        InvitationCardView(
            invitation = invitation.copy(
                primaryColorHex = primaryColorHex,
                backgroundColorHex = backgroundColorHex,
                fontStyle = fontStyle,
                borderStyle = borderStyle,
                backgroundPattern = backgroundPattern
            ),
            recipientGreeting = "Dear Rahul & Family,",
            recipientCustomNote = "Sample live personalization preview"
        )

        // Designer Tabs
        TabRow(selectedTabIndex = selectedDesignerTab) {
            Tab(selected = selectedDesignerTab == 0, onClick = { selectedDesignerTab = 0 }) {
                Text("AI Studio", modifier = Modifier.padding(vertical = 10.dp), fontSize = 12.sp)
            }
            Tab(selected = selectedDesignerTab == 1, onClick = { selectedDesignerTab = 1 }) {
                Text("Palettes", modifier = Modifier.padding(vertical = 10.dp), fontSize = 12.sp)
            }
            Tab(selected = selectedDesignerTab == 2, onClick = { selectedDesignerTab = 2 }) {
                Text("Fonts", modifier = Modifier.padding(vertical = 10.dp), fontSize = 12.sp)
            }
            Tab(selected = selectedDesignerTab == 3, onClick = { selectedDesignerTab = 3 }) {
                Text("Borders", modifier = Modifier.padding(vertical = 10.dp), fontSize = 12.sp)
            }
        }

        when (selectedDesignerTab) {
            0 -> {
                // AI Design Assistant prompt
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "AI Design Assistant", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Describe your dream vibe (e.g. 'Pastel floral mehendi ceremony with rose gold accents')",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = aiDesignPrompt,
                            onValueChange = onAiDesignPromptChange,
                            placeholder = { Text("Describe event aesthetic...") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = onApplyAiDesign,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Generate & Apply Theme ✨")
                        }
                        if (aiDesignNote.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(text = aiDesignNote, fontSize = 12.sp, color = Color(0xFF16A34A), fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
            1 -> {
                // Curated Luxury Color Palettes
                Text("Indian Luxury & Contemporary Palettes:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                listOf(
                    Triple("Imperial Velvet & Gold", 0xFF831843L, 0xFFFFFDF5L),
                    Triple("Royal Emerald & Ivory", 0xFF064E3BL, 0xFFFDFBF7L),
                    Triple("Midnight Navy & Gold", 0xFF0F172AL, 0xFFF8FAFCL),
                    Triple("Pastel Rose & Blush", 0xFFBE185DL, 0xFFFCE7F3L),
                    Triple("Marigold Festive", 0xFFEA580CL, 0xFFFFFBEBL),
                    Triple("Corporate Slate Blue", 0xFF1E293BL, 0xFFF0F9FFL)
                ).forEach { (name, pColor, bColor) ->
                    val isSelected = primaryColorHex == pColor
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onPrimaryColorChange(pColor)
                                onBackgroundColorChange(bColor)
                            },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Color(pColor))
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Color(bColor))
                                        .border(1.dp, Color.LightGray, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(name, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            }
                            if (isSelected) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
            2 -> {
                // Typography selection
                Text("Select Typographic Pairing:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                listOf(
                    "Playfair Display (Serif) - Royal & Classic",
                    "Cormorant Garamond - Ultra Luxury",
                    "Poppins (Sans-Serif) - Clean & Modern",
                    "Great Vibes - Elegant Calligraphy",
                    "Cinzel Decorative - Formal Grandeur"
                ).forEach { font ->
                    val isSelected = fontStyle == font
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onFontStyleChange(font) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(font, fontSize = 13.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                            if (isSelected) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
            3 -> {
                // Border styles
                Text("Choose Card Framing & Borders:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                listOf("Ornate Royal", "Double Line", "Floral Corner", "Modern Rounded", "Clean Border").forEach { border ->
                    val isSelected = borderStyle == border
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onBorderStyleChange(border) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(border, fontSize = 13.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                            if (isSelected) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Step 5: Contacts
// -------------------------------------------------------------
@Composable
private fun ContactsStep(
    selectedGuests: List<Guest>,
    onToggleGuest: (Guest) -> Unit,
    onSelectAll: () -> Unit,
    onClearAll: () -> Unit,
    onAddManualGuest: (String, String, String) -> Unit,
    onRequestPermissionClick: () -> Unit
) {
    var searchContactQuery by remember { mutableStateOf("") }
    var selectedGroupFilter by remember { mutableStateOf("All") }
    var showManualDialog by remember { mutableStateOf(false) }

    val masterList = InvitationRepository.masterContacts

    val filteredContacts = remember(searchContactQuery, selectedGroupFilter, masterList) {
        masterList.filter { guest ->
            val matchSearch = guest.name.contains(searchContactQuery, ignoreCase = true) ||
                    guest.phone.contains(searchContactQuery)
            val matchGroup = selectedGroupFilter == "All" || guest.group == selectedGroupFilter
            matchSearch && matchGroup
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Who would you like to invite?",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${selectedGuests.size} guests selected for personalization",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            IconButton(onClick = { showManualDialog = true }) {
                Icon(Icons.Default.PersonAdd, contentDescription = "Add Contact Manually", tint = MaterialTheme.colorScheme.primary)
            }
        }

        // Contact Permission & Privacy Notice Banner
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(10.dp)
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Privacy Protected: Only selected contacts are stored for this event.",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                TextButton(onClick = onRequestPermissionClick) {
                    Text("Details", fontSize = 11.sp)
                }
            }
        }

        // Search & Group filters
        OutlinedTextField(
            value = searchContactQuery,
            onValueChange = { searchContactQuery = it },
            placeholder = { Text("Search by name or mobile number...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
        )

        // Group chips & Quick Selection
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(listOf("All", "Family", "Friends", "VIP", "Colleagues", "Relatives")) { grp ->
                    val isSel = selectedGroupFilter == grp
                    FilterChip(
                        selected = isSel,
                        onClick = { selectedGroupFilter = grp },
                        label = { Text(grp, fontSize = 11.sp) }
                    )
                }
            }

            TextButton(onClick = {
                if (selectedGuests.size == masterList.size) onClearAll() else onSelectAll()
            }) {
                Text(if (selectedGuests.size == masterList.size) "Clear" else "Select All", fontSize = 11.sp)
            }
        }

        // Contacts List
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(filteredContacts) { contact ->
                val isSelected = selectedGuests.any { it.phone == contact.phone }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleGuest(contact) },
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = { onToggleGuest(contact) }
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = contact.name.take(1).uppercase(),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = contact.name,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${contact.phone} • ${contact.group}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    // Manual Contact Dialog
    if (showManualDialog) {
        var mName by remember { mutableStateOf("") }
        var mPhone by remember { mutableStateOf("") }
        var mGroup by remember { mutableStateOf("Friends") }

        AlertDialog(
            onDismissRequest = { showManualDialog = false },
            title = { Text("Add Contact Manually") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = mName,
                        onValueChange = { mName = it },
                        label = { Text("Full Name") },
                        placeholder = { Text("e.g. Meera Kapoor") }
                    )
                    OutlinedTextField(
                        value = mPhone,
                        onValueChange = { mPhone = it },
                        label = { Text("Phone Number") },
                        placeholder = { Text("e.g. +91 98765 00000") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (mName.isNotBlank() && mPhone.isNotBlank()) {
                            onAddManualGuest(mName, mPhone, mGroup)
                            showManualDialog = false
                        }
                    }
                ) {
                    Text("Add & Select")
                }
            },
            dismissButton = {
                TextButton(onClick = { showManualDialog = false }) { Text("Cancel") }
            }
        )
    }
}

// -------------------------------------------------------------
// Step 6: Personalization Engine (The Key Differentiator!)
// -------------------------------------------------------------
@Composable
private fun PersonalizationStep(
    guests: List<Guest>,
    previewIndex: Int,
    onPreviewIndexChange: (Int) -> Unit,
    onUpdateGuest: (Guest) -> Unit,
    onApplyToEveryone: (String) -> Unit,
    onResetPersonalization: () -> Unit,
    invitation: Invitation
) {
    var globalNotePrompt by remember { mutableStateOf("") }
    var showApplyToAllDialog by remember { mutableStateOf(false) }

    if (guests.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Please go back and select at least one contact.")
        }
        return
    }

    val currentGuest = guests.getOrNull(previewIndex) ?: guests.first()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Personalize Each Invitation",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "“One invitation, personalized for every guest”",
                    fontSize = 12.sp,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Guest Carousel Navigator
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        if (previewIndex > 0) onPreviewIndexChange(previewIndex - 1)
                    },
                    enabled = previewIndex > 0
                ) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "Previous Guest")
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = currentGuest.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Guest ${previewIndex + 1} of ${guests.size} (${currentGuest.group})",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = {
                        if (previewIndex < guests.size - 1) onPreviewIndexChange(previewIndex + 1)
                    },
                    enabled = previewIndex < guests.size - 1
                ) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "Next Guest")
                }
            }
        }

        // Live Personalized Card Preview for this specific recipient!
        InvitationCardView(
            invitation = invitation,
            recipientGreeting = currentGuest.personalizedGreeting.ifBlank { "Dear ${currentGuest.name}," },
            recipientCustomNote = currentGuest.customNote
        )

        // Edit Individual Fields
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Edit Individual Note for ${currentGuest.name}:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )

                OutlinedTextField(
                    value = currentGuest.personalizedGreeting,
                    onValueChange = { onUpdateGuest(currentGuest.copy(personalizedGreeting = it)) },
                    label = { Text("Personal Greeting") },
                    placeholder = { Text("e.g. Dearest Rahul,") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = currentGuest.customNote,
                    onValueChange = { onUpdateGuest(currentGuest.copy(customNote = it)) },
                    label = { Text("Custom Personal Note / Inside Joke") },
                    placeholder = { Text("e.g. Looking forward to leading the baaraat together!") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                    shape = RoundedCornerShape(8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showApplyToAllDialog = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Apply to Everyone", fontSize = 11.sp)
                    }

                    OutlinedButton(
                        onClick = onResetPersonalization,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Reset All", fontSize = 11.sp)
                    }
                }
            }
        }
    }

    if (showApplyToAllDialog) {
        var applyNote by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showApplyToAllDialog = false },
            title = { Text("Apply Custom Note to All Guests") },
            text = {
                Column {
                    Text("This note will be attached to all ${guests.size} guest invitations.")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = applyNote,
                        onValueChange = { applyNote = it },
                        placeholder = { Text("e.g. Please join us for high tea before the ceremony!") }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onApplyToEveryone(applyNote)
                    showApplyToAllDialog = false
                }) {
                    Text("Apply to All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showApplyToAllDialog = false }) { Text("Cancel") }
            }
        )
    }
}

// -------------------------------------------------------------
// Step 7: Format & Share
// -------------------------------------------------------------
@Composable
private fun FormatAndShareStep(
    invitation: Invitation,
    selectedFormat: InvitationFormat,
    onFormatChange: (InvitationFormat) -> Unit,
    guests: List<Guest>,
    onOpenPremium: () -> Unit,
    isPremium: Boolean,
    context: Context
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Choose Format & Share",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Select how you'd like your recipients to experience this invitation.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Format Selector (Card, Text Only, Animated Video)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                Triple(InvitationFormat.CARD, "🎴 Card", "Graphic Card"),
                Triple(InvitationFormat.TEXT_ONLY, "💬 Text", "WhatsApp Text"),
                Triple(InvitationFormat.ANIMATED_VIDEO, "🎬 Video", "4K Motion")
            ).forEach { (fmt, label, sub) ->
                val isSelected = selectedFormat == fmt
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onFormatChange(fmt) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(
                        if (isSelected) 2.dp else 1.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = label, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(text = sub, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Live Preview of chosen format
        when (selectedFormat) {
            InvitationFormat.ANIMATED_VIDEO -> {
                VideoPreviewView(
                    invitation = invitation,
                    isPremiumUser = isPremium
                )
            }
            InvitationFormat.CARD -> {
                InvitationCardView(
                    invitation = invitation,
                    recipientGreeting = "Dear Guest,",
                    recipientCustomNote = "Previewing final card"
                )
            }
            InvitationFormat.TEXT_ONLY -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(text = "WhatsApp / SMS Message Preview:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "✨ *${invitation.title}* ✨\n\n" +
                                    "Dear {Guest Name},\n\n" +
                                    "${invitation.messageText}\n\n" +
                                    "🗓️ *Date:* ${invitation.eventDate}\n" +
                                    "⏰ *Time:* ${invitation.eventTime}\n" +
                                    "📍 *Venue:* ${invitation.venueName}, ${invitation.venueAddress}\n" +
                                    (if (invitation.dressCode.isNotBlank()) "👗 *Dress Code:* ${invitation.dressCode}\n" else "") +
                                    "\n💌 *RSVP & Details:* https://invitex.app/invite/${invitation.publicLinkCode}",
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        // Device Official Sharing Buttons
        Text(text = "Dispatch via Official Channels:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)

        fun shareIntent(packagePrefix: String? = null) {
            val shareText = "✨ *${invitation.title}* ✨\n\n" +
                    "${invitation.messageText}\n\n" +
                    "🗓️ ${invitation.eventDate} at ${invitation.eventTime}\n" +
                    "📍 ${invitation.venueName}, ${invitation.venueAddress}\n\n" +
                    "RSVP and personalized card: https://invitex.app/invite/${invitation.publicLinkCode}"

            val sendIntent: Intent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, shareText)
                type = "text/plain"
                if (packagePrefix != null) {
                    setPackage(packagePrefix)
                }
            }
            try {
                context.startActivity(Intent.createChooser(sendIntent, "Send Invitation"))
            } catch (e: Exception) {
                // fallback to general chooser
                val fallback = Intent(Intent.ACTION_SEND).apply {
                    putExtra(Intent.EXTRA_TEXT, shareText)
                    type = "text/plain"
                }
                context.startActivity(Intent.createChooser(fallback, "Share via"))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { shareIntent("com.whatsapp") },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("WhatsApp", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            Button(
                onClick = { shareIntent() },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("SMS / Share Sheet", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Web Link Copy
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Unique Event RSVP Link", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = "invitex.app/invite/${invitation.publicLinkCode}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                IconButton(onClick = { shareIntent() }) {
                    Icon(Icons.Default.Share, contentDescription = "Share")
                }
            }
        }
    }
}
