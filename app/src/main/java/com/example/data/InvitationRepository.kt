package com.example.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.example.model.*
import java.util.UUID

object InvitationRepository {

    var branding by mutableStateOf(
        BrandingConfig(
            appName = "InviteX",
            tagline = "Create. Personalize. Invite.",
            primaryColorHex = 0xFF831843, // Royal Maroon
            accentColorHex = 0xFFC59B27   // Royal Gold
        )
    )

    var membership by mutableStateOf(
        MembershipState(
            tier = PlanTier.FREE,
            isPremium = false,
            aiTokensUsed = 12,
            aiTokensMax = 50
        )
    )

    // Master contacts list available to invite
    val masterContacts = mutableStateListOf<Guest>(
        Guest(
            id = "c1",
            name = "Rahul Sharma",
            phone = "+91 98765 43210",
            email = "rahul.s@example.com",
            group = "Family",
            isFavorite = true
        ),
        Guest(
            id = "c2",
            name = "Priya & Vikram Malhotra",
            phone = "+91 98111 22334",
            email = "malhotras@example.com",
            group = "Family",
            isFavorite = true
        ),
        Guest(
            id = "c3",
            name = "Aman Verma",
            phone = "+91 99223 34455",
            email = "aman.v@example.com",
            group = "Friends",
            isFavorite = true
        ),
        Guest(
            id = "c4",
            name = "Sneha & Karan Kapoor",
            phone = "+91 98450 12345",
            email = "sneha.k@example.com",
            group = "Friends",
            isFavorite = false
        ),
        Guest(
            id = "c5",
            name = "Dr. S. K. Gupta & Family",
            phone = "+91 94150 99887",
            email = "skgupta@example.com",
            group = "VIP",
            isFavorite = true
        ),
        Guest(
            id = "c6",
            name = "Rohan Mehta",
            phone = "+91 97654 11223",
            email = "rohan.mehta@example.com",
            group = "Colleagues",
            isFavorite = false
        ),
        Guest(
            id = "c7",
            name = "Anjali & Rajeev Bansal",
            phone = "+91 98100 55443",
            email = "bansal.family@example.com",
            group = "Relatives",
            isFavorite = false
        ),
        Guest(
            id = "c8",
            name = "Aditya Joshi",
            phone = "+91 99887 76655",
            email = "aditya.j@example.com",
            group = "Friends",
            isFavorite = false
        ),
        Guest(
            id = "c9",
            name = "Sunita Chawla Aunty",
            phone = "+91 98220 33441",
            email = "sunita.c@example.com",
            group = "Relatives",
            isFavorite = true
        ),
        Guest(
            id = "c10",
            name = "Neha Singhania",
            phone = "+91 98711 00998",
            email = "neha.s@example.com",
            group = "Colleagues",
            isFavorite = false
        )
    )

    // Templates Library
    val templates = listOf(
        TemplateItem(
            id = "tmpl_royal_gold",
            name = "Royal Saffron & Gold",
            occasion = OccasionType.WEDDING,
            style = "Royal Indian",
            previewGradientColors = listOf(Color(0xFF831843), Color(0xFFC59B27)),
            isPremium = false,
            fontName = "Playfair Display",
            borderStyle = "Ornate Royal",
            popularBadge = true
        ),
        TemplateItem(
            id = "tmpl_emerald_ivory",
            name = "Emerald & Ivory Palace",
            occasion = OccasionType.WEDDING,
            style = "Luxury",
            previewGradientColors = listOf(Color(0xFF064E3B), Color(0xFFFDFBF7)),
            isPremium = true,
            fontName = "Cormorant Garamond",
            borderStyle = "Double Line",
            newBadge = true
        ),
        TemplateItem(
            id = "tmpl_pastel_floral",
            name = "Pastel Rose Blossom",
            occasion = OccasionType.WEDDING,
            style = "Floral",
            previewGradientColors = listOf(Color(0xFFFCE7F3), Color(0xFFBE185D)),
            isPremium = false,
            fontName = "Great Vibes",
            borderStyle = "Floral Corner",
            popularBadge = true
        ),
        TemplateItem(
            id = "tmpl_midnight_champagne",
            name = "Midnight & Champagne Stars",
            occasion = OccasionType.PARTY,
            style = "Cinematic Modern",
            previewGradientColors = listOf(Color(0xFF0F172A), Color(0xFFFBBF24)),
            isPremium = true,
            fontName = "Cinzel",
            borderStyle = "Minimalist Gold"
        ),
        TemplateItem(
            id = "tmpl_fun_balloon",
            name = "Carnival Confetti & Balloons",
            occasion = OccasionType.BIRTHDAY,
            style = "Playful Pop",
            previewGradientColors = listOf(Color(0xFF3B82F6), Color(0xFFF43F5E)),
            isPremium = false,
            fontName = "Poppins",
            borderStyle = "Modern Rounded",
            popularBadge = true
        ),
        TemplateItem(
            id = "tmpl_traditional_marigold",
            name = "Marigold & Diya Blessings",
            occasion = OccasionType.HOUSEWARMING,
            style = "Traditional Vedic",
            previewGradientColors = listOf(Color(0xFFEA580C), Color(0xFFFEF3C7)),
            isPremium = false,
            fontName = "Cinzel Decorative",
            borderStyle = "Ornate Royal"
        ),
        TemplateItem(
            id = "tmpl_executive_slate",
            name = "Executive Global Summit",
            occasion = OccasionType.BUSINESS,
            style = "Minimal Corporate",
            previewGradientColors = listOf(Color(0xFF1E293B), Color(0xFF38BDF8)),
            isPremium = false,
            fontName = "Inter",
            borderStyle = "Clean Border"
        ),
        TemplateItem(
            id = "tmpl_baby_clouds",
            name = "Starlit Pastel Nursery",
            occasion = OccasionType.BABY_SHOWER,
            style = "Soft Whimsical",
            previewGradientColors = listOf(Color(0xFFE0F2FE), Color(0xFFFBCFE8)),
            isPremium = true,
            fontName = "Quicksand",
            borderStyle = "Floral Corner",
            newBadge = true
        )
    )

    // Active & Draft invitations
    val invitations = mutableStateListOf<Invitation>(
        Invitation(
            id = "inv_1",
            occasion = OccasionType.WEDDING,
            title = "Ananya & Rahul's Wedding Celebration",
            guestOfHonor = "Ananya & Rahul",
            hosts = "Smt. Sunita & Shri Ramesh Sharma",
            eventDate = "Sunday, December 20, 2026",
            eventTime = "7:30 PM onwards",
            venueName = "The Grand Chola Palace Ballroom",
            venueAddress = "74 Residency Road, Richmond Circle, Bengaluru",
            mapLocationUrl = "https://maps.google.com/?q=The+Grand+Chola+Ballroom+Bengaluru",
            dressCode = "Traditional Indian Festive / Formal Ethnic",
            messageText = "With the divine blessings of our ancestors, we cordially invite you to celebrate the joyous union of our daughter Ananya with Rahul. Your gracious presence will make this milestone unforgettable.",
            wordingStyle = WordingStyle.ROYAL,
            format = InvitationFormat.CARD,
            rsvpEnabled = true,
            rsvpDeadline = "Dec 10, 2026",
            publicLinkCode = "SHARMA2026",
            templateId = "tmpl_royal_gold",
            primaryColorHex = 0xFF831843,
            backgroundColorHex = 0xFFFFFDF5,
            textColorHex = 0xFF1E1B4B,
            fontStyle = "Playfair Display",
            borderStyle = "Ornate Royal",
            backgroundPattern = "Mandala Elegance",
            isDraft = false
        ),
        Invitation(
            id = "inv_2",
            occasion = OccasionType.BIRTHDAY,
            title = "Aarav's 5th Dinosaur Safari Bash",
            guestOfHonor = "Aarav",
            hosts = "Priya & Kunal Verma",
            eventDate = "Saturday, Oct 18, 2026",
            eventTime = "4:30 PM - 7:30 PM",
            venueName = "Jungle Quest Adventure Cafe",
            venueAddress = "4th Block, Koramangala, Bengaluru",
            mapLocationUrl = "https://maps.google.com/?q=Koramangala+Bengaluru",
            dressCode = "Bright & Fun / Safari Explorer",
            messageText = "Roar! Our little explorer Aarav is turning 5! Join us for a thrilling afternoon of dinosaur games, magic shows, pizza, cake and endless giggles.",
            wordingStyle = WordingStyle.FRIENDLY,
            format = InvitationFormat.CARD,
            rsvpEnabled = true,
            rsvpDeadline = "Oct 12, 2026",
            publicLinkCode = "AARAV5TH",
            templateId = "tmpl_fun_balloon",
            primaryColorHex = 0xFF2563EB,
            backgroundColorHex = 0xFFF0FDF4,
            textColorHex = 0xFF0F172A,
            fontStyle = "Poppins",
            borderStyle = "Modern Rounded",
            backgroundPattern = "Confetti Pop",
            isDraft = false
        ),
        Invitation(
            id = "inv_3",
            occasion = OccasionType.HOUSEWARMING,
            title = "Griha Pravesh of 'Aashiyana'",
            guestOfHonor = "The Mehta Family",
            hosts = "Neha & Rohit Mehta",
            eventDate = "Sunday, Nov 15, 2026",
            eventTime = "10:00 AM Puja & Lunch",
            venueName = "Villa 42, Palm Meadows Estates",
            venueAddress = "Airport Road, Whitefield, Bengaluru",
            mapLocationUrl = "https://maps.google.com/?q=Whitefield+Bengaluru",
            dressCode = "Traditional Festive",
            messageText = "A new home is a sanctuary of love and memories. We warmly welcome you and your family to join us for our Griha Pravesh Puja followed by celebratory lunch.",
            wordingStyle = WordingStyle.TRADITIONAL,
            format = InvitationFormat.TEXT_ONLY,
            rsvpEnabled = true,
            rsvpDeadline = "Nov 08, 2026",
            publicLinkCode = "MEHTAHOME",
            isDraft = true
        )
    )

    // Guests mapped to invitation ID
    val guestMap = mutableMapOf<String, MutableList<Guest>>()

    init {
        // Seed guests for inv_1 (Wedding)
        guestMap["inv_1"] = mutableListOf(
            Guest(
                id = "g1",
                name = "Rahul Sharma",
                phone = "+91 98765 43210",
                group = "Family",
                personalizedGreeting = "Dearest Rahul,",
                customNote = "Looking forward to having you lead the baaraat with us!",
                status = GuestStatus.RSVP_RECEIVED,
                rsvpResponse = RSVPResponse.YES,
                attendingCount = 2,
                foodPreference = FoodPreference.VEG,
                specialRequests = "Vegetarian feast",
                lastSharedAt = System.currentTimeMillis() - 86400000
            ),
            Guest(
                id = "g2",
                name = "Priya & Vikram Malhotra",
                phone = "+91 98111 22334",
                group = "Family",
                personalizedGreeting = "Respected Malhotra Ji & Family,",
                customNote = "Your blessings mean the world to Ananya and Rahul.",
                status = GuestStatus.RSVP_RECEIVED,
                rsvpResponse = RSVPResponse.YES,
                attendingCount = 3,
                foodPreference = FoodPreference.VEG,
                specialRequests = "None",
                lastSharedAt = System.currentTimeMillis() - 86400000
            ),
            Guest(
                id = "g3",
                name = "Aman Verma",
                phone = "+91 99223 34455",
                group = "Friends",
                personalizedGreeting = "Hey Aman bro,",
                customNote = "No excuses! You have to be there for the sangeet dance rehearsals.",
                status = GuestStatus.SHARED,
                rsvpResponse = RSVPResponse.MAYBE,
                attendingCount = 1,
                foodPreference = FoodPreference.NON_VEG,
                lastSharedAt = System.currentTimeMillis() - 43200000
            ),
            Guest(
                id = "g4",
                name = "Dr. S. K. Gupta & Family",
                phone = "+91 94150 99887",
                group = "VIP",
                personalizedGreeting = "Respected Dr. Gupta & Family,",
                customNote = "We would be honored by your gracious presence and blessings.",
                status = GuestStatus.SHARED,
                rsvpResponse = RSVPResponse.PENDING,
                attendingCount = 2,
                foodPreference = FoodPreference.JAIN,
                lastSharedAt = System.currentTimeMillis() - 36000000
            ),
            Guest(
                id = "g5",
                name = "Sneha & Karan Kapoor",
                phone = "+91 98450 12345",
                group = "Friends",
                personalizedGreeting = "Dear Sneha & Karan,",
                customNote = "Can't wait to dance our hearts out together!",
                status = GuestStatus.READY,
                rsvpResponse = RSVPResponse.PENDING,
                attendingCount = 2,
                foodPreference = FoodPreference.ANY
            ),
            Guest(
                id = "g6",
                name = "Rohan Mehta",
                phone = "+91 97654 11223",
                group = "Colleagues",
                personalizedGreeting = "Hi Rohan,",
                customNote = "Looking forward to celebrating together after all our busy sprints!",
                status = GuestStatus.READY,
                rsvpResponse = RSVPResponse.PENDING,
                attendingCount = 1,
                foodPreference = FoodPreference.ANY
            )
        )

        // Seed guests for inv_2 (Birthday)
        guestMap["inv_2"] = mutableListOf(
            Guest(
                id = "g10",
                name = "Aman Verma",
                phone = "+91 99223 34455",
                group = "Friends",
                personalizedGreeting = "Hey Aman & Family,",
                customNote = "Bring Riya along, Aarav will love playing together!",
                status = GuestStatus.RSVP_RECEIVED,
                rsvpResponse = RSVPResponse.YES,
                attendingCount = 3,
                foodPreference = FoodPreference.VEG
            ),
            Guest(
                id = "g11",
                name = "Aditya Joshi",
                phone = "+91 99887 76655",
                group = "Friends",
                personalizedGreeting = "Hi Adi,",
                customNote = "Come ready for dinosaur cake and fun games!",
                status = GuestStatus.SHARED,
                rsvpResponse = RSVPResponse.PENDING,
                attendingCount = 1
            )
        )
    }

    fun getGuestsForInvitation(invitationId: String): List<Guest> {
        return guestMap.getOrPut(invitationId) { mutableListOf() }
    }

    fun addGuestsToInvitation(invitationId: String, newGuests: List<Guest>) {
        val list = guestMap.getOrPut(invitationId) { mutableListOf() }
        newGuests.forEach { g ->
            if (list.none { it.phone == g.phone }) {
                list.add(g)
            }
        }
    }

    fun updateGuest(invitationId: String, updatedGuest: Guest) {
        val list = guestMap[invitationId] ?: return
        val index = list.indexOfFirst { it.id == updatedGuest.id }
        if (index != -1) {
            list[index] = updatedGuest
        }
    }

    fun saveInvitation(invitation: Invitation): Invitation {
        val existingIndex = invitations.indexOfFirst { it.id == invitation.id }
        if (existingIndex >= 0) {
            invitations[existingIndex] = invitation.copy(updatedAt = System.currentTimeMillis())
            return invitations[existingIndex]
        } else {
            invitations.add(0, invitation)
            return invitation
        }
    }

    fun deleteInvitation(id: String) {
        invitations.removeAll { it.id == id }
        guestMap.remove(id)
    }

    fun duplicateInvitation(id: String): Invitation? {
        val original = invitations.find { it.id == id } ?: return null
        val newId = "inv_" + UUID.randomUUID().toString().take(8)
        val copy = original.copy(
            id = newId,
            title = "${original.title} (Copy)",
            publicLinkCode = UUID.randomUUID().toString().take(6).uppercase(),
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        invitations.add(0, copy)
        // Also duplicate guests
        val origGuests = guestMap[id] ?: emptyList()
        val copiedGuests = origGuests.map {
            it.copy(
                id = UUID.randomUUID().toString(),
                status = GuestStatus.READY,
                rsvpResponse = RSVPResponse.PENDING,
                lastSharedAt = null
            )
        }.toMutableList()
        guestMap[newId] = copiedGuests
        return copy
    }

    // AI Wording Engine
    fun generateAIWording(
        occasion: OccasionType,
        style: WordingStyle,
        guestOfHonor: String,
        hosts: String,
        venue: String,
        date: String,
        time: String,
        dressCode: String,
        customPrompt: String = ""
    ): String {
        val honor = if (guestOfHonor.isNotBlank()) guestOfHonor else "Our Family"
        val hostLine = if (hosts.isNotBlank()) hosts else "We"
        val whenLine = if (date.isNotBlank()) "$date at $time" else "an auspicious evening"
        val whereLine = if (venue.isNotBlank()) "at $venue" else "our special venue"
        val attireLine = if (dressCode.isNotBlank()) " (Attire: $dressCode)" else ""

        return when (style) {
            WordingStyle.ROYAL -> {
                when (occasion) {
                    OccasionType.WEDDING ->
                        "Shubh Vivah: $hostLine cordially request the honour of your benign presence and blessings on the joyous and auspicious wedding of $honor. Please grace the occasion on $whenLine $whereLine$attireLine. Your presence will be our greatest blessing."
                    OccasionType.HOUSEWARMING ->
                        "Griha Pravesh Mahotsav: With the supreme grace of the Almighty, $hostLine request your auspicious presence as we step into our new abode 'Aashiyana' on $whenLine $whereLine. Join us for Mangal Aarti and Prasadam."
                    else ->
                        "$hostLine warmly invite you to celebrate $honor with grandeur and joy on $whenLine $whereLine$attireLine. Please bestow your warm blessings upon us."
                }
            }
            WordingStyle.TRADITIONAL -> {
                "$hostLine heartily welcome you and your family to join us in celebrating the momentous occasion of $honor. The celebrations will commence on $whenLine $whereLine$attireLine. We eagerly await your gracious arrival."
            }
            WordingStyle.ELEGANT -> {
                "Together with their families, $hostLine invite you to share in the joy and elegance of $honor. Join us for an enchanting celebration on $whenLine $whereLine$attireLine. Black tie & celebratory finery welcome."
            }
            WordingStyle.MODERN -> {
                "It's official! We're celebrating $honor and we want our favorite people there. Mark your calendar for $whenLine $whereLine$attireLine. Good vibes, great food, and memories await!"
            }
            WordingStyle.FRIENDLY -> {
                "Hey! We have something wonderful to celebrate – $honor! Come party with us on $whenLine $whereLine$attireLine. There will be delicious treats, music, and endless laughs. See you there!"
            }
            WordingStyle.EMOTIONAL -> {
                "Some moments in life are made truly meaningful by the loved ones who stand beside us. $hostLine invite you to celebrate the cherished milestone of $honor on $whenLine $whereLine. Your love and presence mean everything to us."
            }
            WordingStyle.LUXURY -> {
                "An evening of grand celebration: You are exclusively invited to celebrate $honor. Please join us for a gala celebration on $whenLine $whereLine$attireLine. RSVP for concierge hospitality."
            }
            WordingStyle.FUNNY -> {
                "Attention! You have been drafted to celebrate $honor. Yes, you! Attendance is mandatory, fun is guaranteed, and excuses will not be accepted. Report on $whenLine $whereLine$attireLine!"
            }
            WordingStyle.SHORT -> {
                "You're Invited! Join $hostLine to celebrate $honor. Date: $whenLine | Venue: $whereLine$attireLine. RSVP appreciated!"
            }
            WordingStyle.FORMAL -> {
                "$hostLine request the pleasure of your company at the celebration of $honor on $whenLine $whereLine$attireLine. An early response is kindly requested."
            }
        }
    }

    // AI Rewriting / Transforming Action
    fun transformText(currentText: String, action: String): String {
        return when (action) {
            "Make Shorter" -> {
                val sentences = currentText.split(". ")
                if (sentences.size > 2) {
                    "${sentences.first()}. ${sentences.last()}"
                } else {
                    currentText.replace("cordially request the honour of your benign presence and blessings", "cordially invite you")
                        .replace("Please grace the occasion on", "On")
                }
            }
            "Make More Formal" -> {
                "We respectfully request the honor of your company. $currentText Kindly favor us with your esteemed presence."
            }
            "Make Friendly" -> {
                "We can't wait to celebrate together! $currentText See you there for an unforgettable time!"
            }
            "Translate to Hindi" -> {
                "सादर निमंत्रण: परमपिता परमात्मा के आशीर्वाद से, हम आपको इस मांगलिक अवसर पर सपरिवार सादर आमंत्रित करते हैं। आपकी गरिमामयी उपस्थिति हमारे उत्साह एवं आनंद को द्विगुणित करेगी। कृपया पधारकर हमें अनुग्रहित करें।"
            }
            "Translate to English" -> {
                "A Warm Invitation: With blessings of elders, we cordially invite you and your family to celebrate this joyful occasion with us. Your gracious presence will make this celebration complete."
            }
            else -> currentText
        }
    }

    // AI Design Assistant
    fun generateDesignFromPrompt(prompt: String): Map<String, Any> {
        val lower = prompt.lowercase()
        return when {
            lower.contains("beach") || lower.contains("sundowner") || lower.contains("cocktail") -> {
                mapOf(
                    "colors" to listOf(0xFF0F172A, 0xFFF59E0B, 0xFF38BDF8),
                    "paletteName" to "Sunset Champagne & Ocean",
                    "font" to "Cinzel Decorative",
                    "border" to "Minimalist Gold",
                    "pattern" to "Geometric Elegance",
                    "wordingStyle" to WordingStyle.MODERN,
                    "animation" to "Breeze Fade"
                )
            }
            lower.contains("boho") || lower.contains("mehendi") || lower.contains("pastel") || lower.contains("floral") -> {
                mapOf(
                    "colors" to listOf(0xFFF472B6, 0xFF10B981, 0xFFFFF1F2),
                    "paletteName" to "Pastel Rose & Sage Floral",
                    "font" to "Great Vibes",
                    "border" to "Floral Corner",
                    "pattern" to "Botanical Leaves",
                    "wordingStyle" to WordingStyle.ELEGANT,
                    "animation" to "Floating Petals"
                )
            }
            lower.contains("kids") || lower.contains("dinosaur") || lower.contains("carnival") || lower.contains("superhero") -> {
                mapOf(
                    "colors" to listOf(0xFF2563EB, 0xFFF59E0B, 0xFF10B981),
                    "paletteName" to "Vibrant Play Pop",
                    "font" to "Poppins",
                    "border" to "Modern Rounded",
                    "pattern" to "Confetti Pop",
                    "wordingStyle" to WordingStyle.FRIENDLY,
                    "animation" to "Confetti Burst"
                )
            }
            else -> {
                mapOf(
                    "colors" to listOf(0xFF831843, 0xFFC59B27, 0xFFFFFDF5),
                    "paletteName" to "Imperial Gold & Velvet Maroon",
                    "font" to "Playfair Display",
                    "border" to "Ornate Royal",
                    "pattern" to "Mandala Elegance",
                    "wordingStyle" to WordingStyle.ROYAL,
                    "animation" to "Golden Shimmer"
                )
            }
        }
    }
}
