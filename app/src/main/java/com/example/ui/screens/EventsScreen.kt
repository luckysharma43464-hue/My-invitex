package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.model.*
import com.example.ui.components.RSVPSimulatorSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventsScreen(
    onSelectInvitation: (Invitation) -> Unit,
    onCreateNew: () -> Unit
) {
    val context = LocalContext.current
    val invitations = InvitationRepository.invitations.filter { !it.isDraft }
    var selectedEventForDetail by remember { mutableStateOf<Invitation?>(invitations.firstOrNull()) }
    var simulatorGuest by remember { mutableStateOf<Guest?>(null) }
    var showRSVPSimulator by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Events & RSVP Tracker", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onCreateNew) {
                        Icon(Icons.Default.Add, contentDescription = "New Invitation")
                    }
                }
            )
        }
    ) { padding ->
        if (invitations.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No events created yet", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = onCreateNew) {
                        Text("+ Create Your First Invitation")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Event selector tabs/cards if multiple
                item {
                    Text(
                        text = "Select Event to Manage:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        invitations.forEach { event ->
                            val isSelected = selectedEventForDetail?.id == event.id
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedEventForDetail = event },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                border = androidx.compose.foundation.BorderStroke(
                                    if (isSelected) 2.dp else 1.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                )
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "${event.occasion.defaultEmoji} ${event.title}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = event.eventDate,
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                selectedEventForDetail?.let { event ->
                    val guests = InvitationRepository.getGuestsForInvitation(event.id)
                    val yesList = guests.filter { it.rsvpResponse == RSVPResponse.YES }
                    val maybeList = guests.filter { it.rsvpResponse == RSVPResponse.MAYBE }
                    val noList = guests.filter { it.rsvpResponse == RSVPResponse.NO }
                    val pendingList = guests.filter { it.rsvpResponse == RSVPResponse.PENDING }

                    val vegCount = yesList.count { it.foodPreference == FoodPreference.VEG || it.foodPreference == FoodPreference.JAIN }
                    val nonVegCount = yesList.count { it.foodPreference == FoodPreference.NON_VEG }

                    // Event Header Card
                    item {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = event.title,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${event.eventDate} • ${event.eventTime}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "${event.venueName}, ${event.venueAddress}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Button(
                                        onClick = { onSelectInvitation(event) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text("Edit / Card", fontSize = 11.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Quick Actions: Open Map, Calendar, Copy Link
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            val mapIntent = Intent(Intent.ACTION_VIEW, Uri.parse(event.mapLocationUrl))
                                            try { context.startActivity(mapIntent) } catch (e: Exception) {}
                                        },
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(4.dp),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.Place, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Google Map", fontSize = 11.sp)
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            val calIntent = Intent(Intent.ACTION_INSERT).apply {
                                                data = android.provider.CalendarContract.Events.CONTENT_URI
                                                putExtra(android.provider.CalendarContract.Events.TITLE, event.title)
                                                putExtra(android.provider.CalendarContract.Events.EVENT_LOCATION, event.venueName)
                                                putExtra(android.provider.CalendarContract.Events.DESCRIPTION, event.messageText)
                                            }
                                            try { context.startActivity(calIntent) } catch (e: Exception) {}
                                        },
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(4.dp),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.Event, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Calendar", fontSize = 11.sp)
                                    }

                                    Button(
                                        onClick = {
                                            simulatorGuest = guests.firstOrNull()
                                            showRSVPSimulator = true
                                        },
                                        modifier = Modifier.weight(1.2f),
                                        contentPadding = PaddingValues(4.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                                    ) {
                                        Icon(Icons.Default.OpenInBrowser, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Simulate RSVP", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }

                    // RSVP Analytics Stats Cards
                    item {
                        Text(
                            text = "RSVP Dashboard & Attendance Breakdown:",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                Triple("Yes", "${yesList.size}", Color(0xFF16A34A)),
                                Triple("Maybe", "${maybeList.size}", Color(0xFFD97706)),
                                Triple("No", "${noList.size}", Color(0xFFDC2626)),
                                Triple("Awaiting", "${pendingList.size}", Color(0xFF64748B))
                            ).forEach { (label, count, color) ->
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    color = color.copy(alpha = 0.1f),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.3f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(text = count, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = color)
                                        Text(text = label, fontSize = 11.sp, color = color)
                                    }
                                }
                            }
                        }

                        // Meal Preference summary
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "Catering Metrics (Confirmed)", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                Text(
                                    text = "🥦 Veg/Jain: $vegCount  •  🍗 Non-Veg: $nonVegCount",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    // Guest Records Section
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Guest List (${guests.size})",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "“One invite, personalized for each”",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    items(guests) { guest ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = guest.name,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Surface(
                                                shape = RoundedCornerShape(4.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant
                                            ) {
                                                Text(
                                                    text = guest.group,
                                                    fontSize = 9.sp,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = guest.phone,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    // RSVP Badge
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = when (guest.rsvpResponse) {
                                            RSVPResponse.YES -> Color(0xFF16A34A).copy(alpha = 0.15f)
                                            RSVPResponse.MAYBE -> Color(0xFFD97706).copy(alpha = 0.15f)
                                            RSVPResponse.NO -> Color(0xFFDC2626).copy(alpha = 0.15f)
                                            RSVPResponse.PENDING -> Color(0xFF64748B).copy(alpha = 0.15f)
                                        }
                                    ) {
                                        Text(
                                            text = when (guest.rsvpResponse) {
                                                RSVPResponse.YES -> "Attending (${guest.attendingCount})"
                                                RSVPResponse.MAYBE -> "Maybe"
                                                RSVPResponse.NO -> "Regret"
                                                RSVPResponse.PENDING -> "Awaiting"
                                            },
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when (guest.rsvpResponse) {
                                                RSVPResponse.YES -> Color(0xFF16A34A)
                                                RSVPResponse.MAYBE -> Color(0xFFD97706)
                                                RSVPResponse.NO -> Color(0xFFDC2626)
                                                RSVPResponse.PENDING -> Color(0xFF64748B)
                                            },
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                if (guest.personalizedGreeting.isNotBlank() || guest.customNote.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            if (guest.personalizedGreeting.isNotBlank()) {
                                                Text(
                                                    text = "Greeting: ${guest.personalizedGreeting}",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            if (guest.customNote.isNotBlank()) {
                                                Text(
                                                    text = "Personal Note: \"${guest.customNote}\"",
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Send / Remind via WhatsApp button
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            simulatorGuest = guest
                                            showRSVPSimulator = true
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text("Test Guest RSVP", fontSize = 10.sp)
                                    }

                                    Spacer(modifier = Modifier.width(6.dp))

                                    Button(
                                        onClick = {
                                            val text = "✨ *${event.title}* ✨\n\n" +
                                                    "${guest.personalizedGreeting.ifBlank { "Dear ${guest.name}," }}\n\n" +
                                                    (if (guest.customNote.isNotBlank()) "${guest.customNote}\n\n" else "") +
                                                    "${event.messageText}\n\n" +
                                                    "🗓️ *Date:* ${event.eventDate} at ${event.eventTime}\n" +
                                                    "📍 *Venue:* ${event.venueName}, ${event.venueAddress}\n\n" +
                                                    "💌 *RSVP here:* https://invitex.app/invite/${event.publicLinkCode}"

                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                putExtra(Intent.EXTRA_TEXT, text)
                                                type = "text/plain"
                                            }
                                            context.startActivity(Intent.createChooser(intent, "Send to ${guest.name}"))
                                            InvitationRepository.updateGuest(
                                                event.id,
                                                guest.copy(
                                                    status = GuestStatus.SHARED,
                                                    lastSharedAt = System.currentTimeMillis()
                                                )
                                            )
                                        },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        shape = RoundedCornerShape(6.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366))
                                    ) {
                                        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.White)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Send to ${guest.name.split(" ").first()}", fontSize = 11.sp, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Interactive Guest RSVP Simulator Sheet
    if (showRSVPSimulator && selectedEventForDetail != null) {
        RSVPSimulatorSheet(
            invitation = selectedEventForDetail!!,
            guest = simulatorGuest,
            onDismiss = { showRSVPSimulator = false },
            onSubmitRSVP = { name, response, count, food, notes ->
                simulatorGuest?.let { g ->
                    InvitationRepository.updateGuest(
                        selectedEventForDetail!!.id,
                        g.copy(
                            rsvpResponse = response,
                            attendingCount = count,
                            foodPreference = food,
                            specialRequests = notes,
                            status = GuestStatus.RSVP_RECEIVED
                        )
                    )
                }
            }
        )
    }
}
