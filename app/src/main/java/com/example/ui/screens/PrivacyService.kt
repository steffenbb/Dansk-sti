package com.example.ui.screens

import androidx.compose.ui.graphics.vector.ImageVector

/** Polish P4: one online service on the privacy page – what it is for, its host(s) and what it receives. */
internal data class PrivacyService(
    val icon: ImageVector,
    val purpose: String,
    val host: String,
    val description: String
)
