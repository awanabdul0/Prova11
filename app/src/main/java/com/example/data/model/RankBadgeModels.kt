package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class RankTier(
    val title: String,
    val tierLabel: String,
    val minXp: Int,
    val accentColor: Color
) {
    BRONZO("Principiante", "BRONZO", 0, Color(0xFFCD8B5B)),
    FERRO("Apprendista", "FERRO", 150, Color(0xFF94A3B8)),
    ARGENTO("Atleta Casa", "ARGENTO", 400, Color(0xFFE2E8F0)),
    ORO("Guerriero", "ORO", 800, Color(0xFFF5B041)),
    PLATINO("Elite", "PLATINO", 1400, Color(0xFF4CC9F0)),
    DIAMANTE("Leggenda", "DIAMANTE", 2200, Color(0xFFFF6B57));

    val nextTier: RankTier?
        get() = entries.getOrNull(ordinal + 1)
}

data class RankProgress(
    val current: RankTier,
    val next: RankTier?,
    val xp: Int,
    val progress: Float,
    val xpToNext: Int
)

fun computeRankProgress(xp: Int): RankProgress {
    val safeXp = xp.coerceAtLeast(0)
    val current = RankTier.entries.lastOrNull { safeXp >= it.minXp } ?: RankTier.BRONZO
    val next = current.nextTier
    if (next == null) {
        return RankProgress(current, null, safeXp, 1f, 0)
    }
    val span = (next.minXp - current.minXp).coerceAtLeast(1)
    val into = (safeXp - current.minXp).coerceIn(0, span)
    return RankProgress(
        current = current,
        next = next,
        xp = safeXp,
        progress = into.toFloat() / span.toFloat(),
        xpToNext = (next.minXp - safeXp).coerceAtLeast(0)
    )
}

data class RankBadgeInfo(
    val id: String,
    val title: String,
    val requirement: String,
    val unlocked: Boolean,
    val accentColor: Color
)

fun computeBadges(profile: UserProfile): List<RankBadgeInfo> = listOf(
    RankBadgeInfo(
        id = "first_set",
        title = "Prima Serie",
        requirement = "1 serie",
        unlocked = profile.totalSetsCompleted >= 1,
        accentColor = Color(0xFF4CC9F0)
    ),
    RankBadgeInfo(
        id = "first_workout",
        title = "Primo Round",
        requirement = "1 sessione",
        unlocked = profile.totalWorkoutsCompleted >= 1,
        accentColor = Color(0xFF34D399)
    ),
    RankBadgeInfo(
        id = "pushup_king",
        title = "Push-up Pro",
        requirement = "10 serie push-up",
        unlocked = profile.pushUpSetsCompleted >= 10,
        accentColor = Color(0xFFFF5A3D)
    ),
    RankBadgeInfo(
        id = "core_steel",
        title = "Core d'Acciaio",
        requirement = "10 serie core",
        unlocked = profile.coreSetsCompleted >= 10,
        accentColor = Color(0xFFF5B041)
    ),
    RankBadgeInfo(
        id = "strong_legs",
        title = "Gambe Forti",
        requirement = "10 serie gambe",
        unlocked = profile.legSetsCompleted >= 10,
        accentColor = Color(0xFFA78BFA)
    ),
    RankBadgeInfo(
        id = "rank_argento",
        title = "Rango Argento",
        requirement = "400 XP",
        unlocked = profile.xp >= 400,
        accentColor = Color(0xFFE2E8F0)
    ),
    RankBadgeInfo(
        id = "rank_oro",
        title = "Rango Oro",
        requirement = "800 XP",
        unlocked = profile.xp >= 800,
        accentColor = Color(0xFFF5B041)
    ),
    RankBadgeInfo(
        id = "no_excuses",
        title = "Senza Scuse",
        requirement = "10 sessioni",
        unlocked = profile.totalWorkoutsCompleted >= 10,
        accentColor = Color(0xFFFF6B57)
    )
)

const val XP_PER_SET = 15
const val XP_WORKOUT_BONUS = 30
