package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.ui.graphics.vector.ImageVector

enum class BottomTab(
    val route: String,
    val label: String,
    val iconOutlined: ImageVector,
    val iconFilled: ImageVector
) {
    HOME("home", "Oggi", Icons.Outlined.Home, Icons.Rounded.Home),
    CATALOG("catalog", "Catalogo", Icons.Outlined.FitnessCenter, Icons.Rounded.FitnessCenter),
    WORKOUT("workout", "Allena", Icons.Outlined.Timer, Icons.Rounded.Timer),
    TIKTOK("tiktok", "TikTok", Icons.Outlined.VideoLibrary, Icons.Rounded.VideoLibrary),
    COACH("coach", "Coach AI", Icons.Outlined.AutoAwesome, Icons.Rounded.AutoAwesome)
}
