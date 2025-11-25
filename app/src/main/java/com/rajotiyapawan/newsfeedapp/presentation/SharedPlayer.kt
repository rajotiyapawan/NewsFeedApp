package com.rajotiyapawan.newsfeedapp.presentation

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer

object SharedPlayerManager {
    private var player: ExoPlayer? = null

    @OptIn(UnstableApi::class)
    fun getInstance(context: Context): ExoPlayer {
        if (player == null) {
            player = ExoPlayer.Builder(context).build().apply {
                setAudioAttributes(
                    AudioAttributes.DEFAULT,
                    true
                )
                videoScalingMode = C.VIDEO_SCALING_MODE_SCALE_TO_FIT
            }
        }
        return player!!
    }

    fun release() {
        player?.release()
        player = null
    }
}
