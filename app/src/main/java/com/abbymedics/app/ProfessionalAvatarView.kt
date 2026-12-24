package com.abbymedics.app

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File

@Composable
internal fun PatientInitialAvatarView(
    email: String,
    profilePhotoUri: String = "",
    modifier: Modifier = Modifier,
    size: Dp = 110.dp,
    showDefaultPersonIcon: Boolean = false
) {
    val context = LocalContext.current
    val bitmap = remember(profilePhotoUri) {
        if (profilePhotoUri.isNotBlank()) {
            runCatching {
                val uri = Uri.parse(profilePhotoUri)
                if (uri.scheme == "file") {
                    val file = File(uri.path ?: "")
                    if (file.exists()) {
                        android.graphics.BitmapFactory.decodeFile(file.absolutePath)
                    } else null
                } else {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        android.graphics.BitmapFactory.decodeStream(stream)
                    }
                }
            }.getOrNull()
        } else null
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0xFF008099))
            .border(2.dp, MaterialTheme.colorScheme.primaryContainer, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Profile Photo",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else if (showDefaultPersonIcon || email.isBlank()) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(size * 0.5f)
            )
        } else {
            val initial = (email.trim().firstOrNull()?.uppercaseChar() ?: 'A').toString()
            Text(
                text = initial,
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = (size.value * 0.4f).sp),
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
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
