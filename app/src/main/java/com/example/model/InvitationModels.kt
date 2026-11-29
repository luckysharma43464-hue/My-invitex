package com.example.model

import androidx.compose.ui.graphics.Color

enum class OccasionType(
    val title: String,
    val subtitle: String,
    val iconName: String,
    val defaultEmoji: String,
    val suggestedColors: List<Color>
) {
    WEDDING(
        title = "Wedding & Reception",
        subtitle = "Grand celebrations, shaadi, nikah & sangeet",
        iconName = "Favorite",
        defaultEmoji = "💍",
        suggestedColors = listOf(Color(0xFF831843), Color(0xFFC59B27), Color(0xFFFFFBEB))
    ),
    BIRTHDAY(
        title = "Birthday Party",
        subtitle = "Milestones, kids & surprise bashes",
        iconName = "Cake",
        defaultEmoji = "🎂",
        suggestedColors = listOf(Color(0xFF2563EB), Color(0xFFF43F5E), Color(0xFFFEF3C7))
    ),
    ANNIVERSARY(
        title = "Anniversary",
        subtitle = "Silver, golden & romantic milestones",
        iconName = "FavoriteBorder",
        defaultEmoji = "🥂",
        suggestedColors = listOf(Color(0xFF9333EA), Color(0xFFD97706), Color(0xFFF3E8FF))
    ),
    BABY_SHOWER(
        title = "Baby Shower & Naming",
        subtitle = "Godh bharai, naming ceremony & welcome",
        iconName = "ChildCare",
        defaultEmoji = "👶",
        suggestedColors = listOf(Color(0xFF0EA5E9), Color(0xFFF472B6), Color(0xFFF0FDF4))
    ),
    HOUSEWARMING(
        title = "Housewarming (Griha Pravesh)",
        subtitle = "Puja, blessing & celebration of new home",
        iconName = "Home",
        defaultEmoji = "🏡",
        suggestedColors = listOf(Color(0xFFD97706), Color(0xFF059669), Color(0xFFFFFBEB))
    ),
    RELIGIOUS(
        title = "Religious & Puja",
        subtitle = "Satyanarayan, Jagran, Eid, Diwali & Satsang",
        iconName = "WbSunny",
        defaultEmoji = "🪔",
        suggestedColors = listOf(Color(0xFFDC2626), Color(0xFFF59E0B), Color(0xFFFEF2F2))
    ),
    PARTY(
        title = "Party & Social",
        subtitle = "Cocktail, dinner, reunion & weekend hangout",
        iconName = "LocalBar",
        defaultEmoji = "🎉",
        suggestedColors = listOf(Color(0xFF1E1B4B), Color(0xFFEC4899), Color(0xFFE0E7FF))
    ),
    BUSINESS(
        title = "Business & Corporate",
        subtitle = "Launch, conference, seminar & gala dinner",
        iconName = "BusinessCenter",
        defaultEmoji = "💼",
        suggestedColors = listOf(Color(0xFF0F172A), Color(0xFF0284C7), Color(0xFFF8FAFC))
    ),
    GRADUATION(
        title = "Graduation & Farewell",
        subtitle = "School, college convocation & goodbye bash",
        iconName = "School",
        defaultEmoji = "🎓",
        suggestedColors = listOf(Color(0xFF047857), Color(0xFF1D4ED8), Color(0xFFECFDF5))
    ),
    CUSTOM(
        title = "Custom Occasion",
        subtitle = "Design any personalized unique event",
        iconName = "AutoAwesome",
        defaultEmoji = "✨",
        suggestedColors = listOf(Color(0xFF4F46E5), Color(0xFFC026D3), Color(0xFFF5F3FF))
    )
}

enum class InvitationFormat {
    CARD,
    TEXT_ONLY,
    ANIMATED_VIDEO
}

enum class WordingStyle(val label: String, val description: String) {
    TRADITIONAL("Traditional", "Warm cultural blessings and respectful phrasing"),
    ELEGANT("Elegant", "Sophisticated tone suited for high-class evenings"),
    MODERN("Modern", "Crisp, chic and lively contemporary language"),
    FRIENDLY("Friendly", "Casual, cozy and heartfelt invite"),
    EMOTIONAL("Emotional", "Touching words highlighting bonding and memories"),
    FORMAL("Formal", "Polite, professional and ceremonial"),
    LUXURY("Luxury", "Royal grandeur with opulent words"),
    FUNNY("Funny", "Witty, playful and energetic"),
    SHORT("Short & Sweet", "Quick to read, key details front-and-center"),
    ROYAL("Royal Indian", "Grand courtly wording with traditional shlokas & respect")
}

enum class GuestStatus {
    NOT_INVITED,
    DRAFT,
    READY,
    SHARED,
    RSVP_RECEIVED
}

enum class RSVPResponse {
    PENDING,
    YES,
    MAYBE,
    NO
}

enum class FoodPreference {
    ANY,
    VEG,
    NON_VEG,
    VEGAN,
    JAIN
}

data class Guest(
    val id: String,
    val name: String,
    val phone: String,
    val email: String = "",
    val group: String = "Friends", // Family, Friends, Office, Relatives, VIP
    val personalizedGreeting: String = "",
    val customNote: String = "",
    val status: GuestStatus = GuestStatus.READY,
    val rsvpResponse: RSVPResponse = RSVPResponse.PENDING,
    val attendingCount: Int = 1,
    val foodPreference: FoodPreference = FoodPreference.ANY,
    val specialRequests: String = "",
    val isFavorite: Boolean = false,
    val lastSharedAt: Long? = null
)

data class Invitation(
    val id: String,
    val occasion: OccasionType,
    val title: String,
    val guestOfHonor: String = "", // e.g. "Rahul & Ananya" or "Aarav"
    val hosts: String = "",        // e.g. "The Sharma Family"
    val eventDate: String = "",     // e.g. "Sunday, Nov 24, 2026"
    val eventTime: String = "",     // e.g. "7:00 PM onwards"
    val venueName: String = "",     // e.g. "The Grand Palace Ballroom"
    val venueAddress: String = "",  // e.g. "MG Road, Bengaluru"
    val mapLocationUrl: String = "https://maps.google.com/?q=MG+Road+Bengaluru",
    val dressCode: String = "",     // e.g. "Traditional Indian / Black Tie"
    val messageText: String = "",
    val wordingStyle: WordingStyle = WordingStyle.ROYAL,
    val language: String = "English", // English, Hindi, etc.
    val format: InvitationFormat = InvitationFormat.CARD,
    val rsvpEnabled: Boolean = true,
    val rsvpDeadline: String = "Nov 15, 2026",
    val allowPlusOnes: Boolean = true,
    val askFoodPreference: Boolean = true,
    val publicLinkCode: String = "W8X29K",
    val isPublicLinkActive: Boolean = true,
    // Design properties
    val templateId: String = "tmpl_royal_gold",
    val primaryColorHex: Long = 0xFFC59B27,
    val backgroundColorHex: Long = 0xFFFFFDF7,
    val textColorHex: Long = 0xFF1E1B4B,
    val fontStyle: String = "Playfair Display (Serif)",
    val borderStyle: String = "Ornate Royal", // Ornate, Minimal, Floral, Double
    val backgroundPattern: String = "Mandala Elegance", // Mandala, Floral, Geometric, Minimal
    val stickerIcon: String = "Mandala",
    val animationStyle: String = "Golden Shimmer",
    val photoUrl: String? = null,
    // Video Properties
    val videoTheme: String = "Royal Wedding",
    val videoMusicTrack: String = "Acoustic Shehnai & Strings",
    // Metadata
    val isDraft: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class TemplateItem(
    val id: String,
    val name: String,
    val occasion: OccasionType,
    val style: String,
    val previewGradientColors: List<Color>,
    val isPremium: Boolean,
    val fontName: String,
    val borderStyle: String,
    val popularBadge: Boolean = false,
    val newBadge: Boolean = false
)

data class VideoScene(
    val id: Int,
    val title: String,
    val subtitle: String,
    val backgroundTheme: String,
    val durationSec: Int
)

data class BrandingConfig(
    val appName: String = "InviteX",
    val tagline: String = "Create. Personalize. Invite.",
    val primaryColorHex: Long = 0xFF831843,
    val accentColorHex: Long = 0xFFC59B27
)

enum class PlanTier {
    FREE,
    MONTHLY,
    YEARLY,
    ONE_TIME_PASS
}

data class MembershipState(
    val tier: PlanTier = PlanTier.FREE,
    val isPremium: Boolean = false,
    val aiTokensUsed: Int = 14,
    val aiTokensMax: Int = 50
)
