package com.abbymedics.app

import android.media.MediaPlayer
import android.net.Uri
import android.widget.VideoView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

@Composable
internal fun VideoPlayer3DView(
    administrationRoute: String
) {
    val context = LocalContext.current
    val videoUri = Uri.parse("android.resource://${context.packageName}/${R.raw.route_animation}")
    var isMuted by remember { mutableStateOf(true) }
    var currentPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                VideoView(ctx).apply {
                    setVideoURI(videoUri)
                    setOnPreparedListener { mediaPlayer ->
                        currentPlayer = mediaPlayer
                        mediaPlayer.isLooping = true
                        mediaPlayer.setVolume(0f, 0f)
                        mediaPlayer.start()
                    }
                    start()
                }
            },
            update = { view ->
                if (!view.isPlaying) {
                    view.start()
                }
            }
        )

        // Mute / Unmute Toggle Button (Muted by default)
        FloatingActionButton(
            onClick = {
                isMuted = !isMuted
                val vol = if (isMuted) 0f else 1f
                currentPlayer?.setVolume(vol, vol)
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp)
        ) {
            Text(if (isMuted) "🔇" else "🔊")
        }
    }
}
