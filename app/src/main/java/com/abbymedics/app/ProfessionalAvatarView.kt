package com.abbymedics.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun PatientInitialAvatarView(
    email: String,
    modifier: Modifier = Modifier
) {
    val initial = (email.trim().firstOrNull()?.uppercaseChar() ?: 'A').toString()

    Box(
        modifier = modifier
            .size(110.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary)
            .border(3.dp, MaterialTheme.colorScheme.primaryContainer, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 44.sp),
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

// Retain alias for compatibility
@Composable
internal fun ProfessionalAvatarView(
    gender: String,
    age: Int,
    modifier: Modifier = Modifier
) {
    PatientInitialAvatarView(email = gender, modifier = modifier)
}
