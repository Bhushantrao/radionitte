package com.nitte.radio

/**
 * Global configuration constants for Nitte Radio.
 * You can replace the stream URLs with your live Icecast / Shoutcast / HLS server URLs.
 */
object Config {
    // --- LIVE STREAM CHANNELS ---
    // Placeholder stream URLs for NMAMIT Campus Radio
    // You can replace these with your actual icecast/shoutcast stream links (e.g. http://stream.nmamit.in:8000/live)
    // Reliable fallback audio stream URLs are provided below so the app plays immediately out-of-the-box.
    const val LIVE_STREAM_MAIN = "https://stream.zeno.fm/f3wvbbqmdg8uv"
    const val LIVE_STREAM_EVENTS = "https://stream.zeno.fm/0r0xa792kwzuv"
    const val LIVE_STREAM_MUSIC = "https://stream.zeno.fm/s493z892kwzuv"

    // Raw resource fallback URIs when offline or for local testing
    const val RAW_RESOURCE_SCHEME = "android.resource://com.nitte.radio/raw/"
    const val SAMPLE_RADIO_RAW = "sample_radio"
    const val SAMPLE_PODCAST_RAW = "sample_podcast"

    // --- NOTIFICATION & FOREGROUND SERVICE ---
    const val NOTIFICATION_CHANNEL_ID = "nitte_radio_playback_channel"
    const val NOTIFICATION_CHANNEL_NAME = "Nitte Radio Live Playback"
    const val NOTIFICATION_ID = 1001

    // --- RETRY & PLAYBACK PARAMETERS ---
    const val MAX_RETRY_COUNT = 5
    const val INITIAL_RETRY_BACKOFF_MS = 1500L
    const val BACKOFF_MULTIPLIER = 1.8f
    const val SEEK_INCREMENT_MS = 15000L // ±15 seconds skip

    // --- VOTING PARAMETERS ---
    const val MAX_VOTES_PER_USER = 3
    const val VOTING_CLOSE_HOUR = 20 // 8:00 PM

    // --- DATASTORE KEYS ---
    const val PREFS_NAME = "nitte_radio_preferences"
}
