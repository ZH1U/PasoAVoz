package com.deapm.pasoavoz.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

/** Íconos Material que sustituyen a los emojis. La clave se guarda en cada tarjeta. */
object AppIcons {
    val all: Map<String, ImageVector> = mapOf(
        "person" to Icons.Filled.Person,
        "face" to Icons.Filled.Face,
        "woman" to Icons.Filled.Woman,
        "man" to Icons.Filled.Man,
        "heart" to Icons.Filled.Favorite,
        "walk" to Icons.Filled.DirectionsWalk,
        "games" to Icons.Filled.SportsEsports,
        "restaurant" to Icons.Filled.Restaurant,
        "drink" to Icons.Filled.LocalDrink,
        "fastfood" to Icons.Filled.Fastfood,
        "leaf" to Icons.Filled.Eco,
        "cafe" to Icons.Filled.LocalCafe,
        "cake" to Icons.Filled.Cake,
        "tired" to Icons.Filled.BatteryAlert,
        "sad" to Icons.Filled.SentimentDissatisfied,
        "happy" to Icons.Filled.SentimentSatisfiedAlt,
        "angry" to Icons.Filled.SentimentVeryDissatisfied,
        "scared" to Icons.Filled.MoodBad,
        "mood" to Icons.Filled.Mood,
        "toilet" to Icons.Filled.Wc,
        "sleep" to Icons.Filled.Bedtime,
        "medicine" to Icons.Filled.Medication,
        "cold" to Icons.Filled.AcUnit,
        "hot" to Icons.Filled.Whatshot,
        "park" to Icons.Filled.Park,
        "brush" to Icons.Filled.Brush,
        "palette" to Icons.Filled.Palette,
        "music" to Icons.Filled.MusicNote,
        "party" to Icons.Filled.Celebration,
        "book" to Icons.Filled.MenuBook,
        "tv" to Icons.Filled.Tv,
        "soccer" to Icons.Filled.SportsSoccer,
        "doctor" to Icons.Filled.MedicalServices,
        "school" to Icons.Filled.School,
        "voice" to Icons.Filled.RecordVoiceOver,
        "fire" to Icons.Filled.LocalFireDepartment,
        "police" to Icons.Filled.LocalPolice,
        "hospital" to Icons.Filled.LocalHospital,
        "work" to Icons.Filled.Work,
        "home" to Icons.Filled.Home,
        "bus" to Icons.Filled.DirectionsBus,
        "pets" to Icons.Filled.Pets,
        "phone" to Icons.Filled.Phone,
        "cart" to Icons.Filled.ShoppingCart,
        "bolt" to Icons.Filled.Bolt,
        "star" to Icons.Filled.Star
    )

    fun get(key: String): ImageVector? = all[key]
}
