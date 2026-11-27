package com.nitte.radio.player.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.annotation.OptIn
import androidx.core.app.NotificationCompat
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.CommandButton
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.nitte.radio.Config
import com.nitte.radio.MainActivity
import com.nitte.radio.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Foreground MediaSessionService powering background playback, lock-screen controls,
 * audio focus handling, and notification controls across all screens.
 */
class RadioMediaSessionService : MediaSessionService() {

    private var mediaSession: MediaSession? = null
    private lateinit var exoPlayer: ExoPlayer
    private val serviceScope = CoroutineScope(Dispatchers.Main + Job())
    private var retryCount = 0
    private var retryJob: Job? = null

    companion object {
        private const val TAG = "RadioMediaService"
        const val CUSTOM_ACTION_SKIP_FORWARD = "com.nitte.radio.SKIP_FORWARD_15"
        const val CUSTOM_ACTION_SKIP_BACKWARD = "com.nitte.radio.SKIP_BACKWARD_15"
        const val CUSTOM_ACTION_STOP = "com.nitte.radio.STOP_PLAYBACK"
    }

    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()

        // Configure audio attributes for music playback with automatic audio focus ducking/pausing
        val audioAttributes = AudioAttributes.Builder()
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .setUsage(C.USAGE_MEDIA)
            .build()

        exoPlayer = ExoPlayer.Builder(this)
            .setAudioAttributes(audioAttributes, true) // Audio focus handled: pause on calls, duck for notifications
            .setHandleAudioBecomingNoisy(true) // Pauses automatically when headphones are unplugged
            .setWakeMode(C.WAKE_MODE_NETWORK) // Keeps network and CPU active for lock-screen live streaming
            .build()

        exoPlayer.addListener(PlayerEventListener())

        // Build Intent to reopen MainActivity when notification is tapped
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val forwardCommand = SessionCommand(CUSTOM_ACTION_SKIP_FORWARD, Bundle.EMPTY)
        val backwardCommand = SessionCommand(CUSTOM_ACTION_SKIP_BACKWARD, Bundle.EMPTY)
        val stopCommand = SessionCommand(CUSTOM_ACTION_STOP, Bundle.EMPTY)

        val forwardButton = CommandButton.Builder()
            .setDisplayName("Skip 15s")
            .setIconResId(android.R.drawable.ic_media_ff)
            .setSessionCommand(forwardCommand)
            .build()

        val backwardButton = CommandButton.Builder()
            .setDisplayName("Back 15s")
            .setIconResId(android.R.drawable.ic_media_rew)
            .setSessionCommand(backwardCommand)
            .build()

        val stopButton = CommandButton.Builder()
            .setDisplayName("Close")
            .setIconResId(android.R.drawable.ic_menu_close_clear_cancel)
            .setSessionCommand(stopCommand)
            .build()

        mediaSession = MediaSession.Builder(this, exoPlayer)
            .setSessionActivity(pendingIntent)
            .setCustomLayout(listOf(backwardButton, forwardButton, stopButton))
            .setCallback(MediaSessionCallback())
            .build()

        // Setup Media3 Notification Provider
        setMediaNotificationProvider(
            DefaultMediaNotificationProvider.Builder(this)
                .setChannelId(Config.NOTIFICATION_CHANNEL_ID)
                .setChannelName(R.string.notification_channel_name)
                .setNotificationId(Config.NOTIFICATION_ID)
                .build()
        )
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                Config.NOTIFICATION_CHANNEL_ID,
                Config.NOTIFICATION_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Campus radio and podcast playback notification"
                setShowBadge(false)
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
            }
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private inner class MediaSessionCallback : MediaSession.Callback {
        @OptIn(UnstableApi::class)
        override fun onConnect(
            session: MediaSession,
            controller: MediaSession.ControllerInfo
        ): MediaSession.ConnectionResult {
            val sessionCommands = MediaSession.ConnectionResult.DEFAULT_SESSION_COMMANDS.buildUpon()
                .add(SessionCommand(CUSTOM_ACTION_SKIP_FORWARD, Bundle.EMPTY))
                .add(SessionCommand(CUSTOM_ACTION_SKIP_BACKWARD, Bundle.EMPTY))
                .add(SessionCommand(CUSTOM_ACTION_STOP, Bundle.EMPTY))
                .build()

            val playerCommands = MediaSession.ConnectionResult.DEFAULT_PLAYER_COMMANDS.buildUpon()
                .build()

            return MediaSession.ConnectionResult.AcceptedResultBuilder(session)
                .setAvailableSessionCommands(sessionCommands)
                .setAvailablePlayerCommands(playerCommands)
                .build()
        }

        override fun onCustomCommand(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
            customCommand: SessionCommand,
            args: Bundle
        ): ListenableFuture<SessionResult> {
            when (customCommand.customAction) {
                CUSTOM_ACTION_SKIP_FORWARD -> {
                    val currentPos = exoPlayer.currentPosition
                    exoPlayer.seekTo(currentPos + Config.SEEK_INCREMENT_MS)
                    return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
                }
                CUSTOM_ACTION_SKIP_BACKWARD -> {
                    val currentPos = exoPlayer.currentPosition
                    exoPlayer.seekTo(maxOf(0L, currentPos - Config.SEEK_INCREMENT_MS))
                    return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
                }
                CUSTOM_ACTION_STOP -> {
                    exoPlayer.stop()
                    exoPlayer.clearMediaItems()
                    stopSelf()
                    return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
                }
            }
            return super.onCustomCommand(session, controller, customCommand, args)
        }
    }

    private inner class PlayerEventListener : Player.Listener {
        override fun onPlayerError(error: PlaybackException) {
            Log.w(TAG, "ExoPlayer playback error: ${error.errorCodeName} - ${error.message}")
            // Handle network failure with exponential backoff retry for live streams
            if (retryCount < Config.MAX_RETRY_COUNT) {
                val delayTime = (Config.INITIAL_RETRY_BACKOFF_MS * Math.pow(Config.BACKOFF_MULTIPLIER.toDouble(), retryCount.toDouble())).toLong()
                retryCount++
                Log.d(TAG, "Network stream retry #$retryCount in ${delayTime}ms")

                retryJob?.cancel()
                retryJob = serviceScope.launch {
                    delay(delayTime)
                    // Check if current item has fallback or can be re-prepared
                    val currentMediaItem = exoPlayer.currentMediaItem
                    if (currentMediaItem != null) {
                        exoPlayer.prepare()
                        exoPlayer.play()
                    }
                }
            } else {
                Log.e(TAG, "Max retry limit reached. Falling back to local offline sound buffer.")
                retryCount = 0
                // Fallback to local raw audio resource if external connection completely fails
                val fallbackUri = Uri.parse("android.resource://$packageName/raw/${Config.SAMPLE_RADIO_RAW}")
                val fallbackItem = MediaItem.Builder()
                    .setUri(fallbackUri)
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle("Nitte Radio (Offline Broadcast)")
                            .setArtist("NMAMIT Radio Station")
                            .build()
                    )
                    .build()
                exoPlayer.setMediaItem(fallbackItem)
                exoPlayer.prepare()
                exoPlayer.play()
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState == Player.STATE_READY) {
                retryCount = 0 // Reset retry count upon successful playback
            }
        }
    }

    override fun onDestroy() {
        retryJob?.cancel()
        exoPlayer.release()
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        super.onDestroy()
    }
}
