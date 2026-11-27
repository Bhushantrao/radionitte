package com.nitte.radio

import com.nitte.radio.data.model.ChannelType
import com.nitte.radio.data.model.Song
import com.nitte.radio.data.model.StreamQuality
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VotingAndPlaybackUnitTest {

    @Test
    fun testConfigConstants() {
        assertEquals(3, Config.MAX_VOTES_PER_USER)
        assertEquals(20, Config.VOTING_CLOSE_HOUR)
        assertEquals(15000L, Config.SEEK_INCREMENT_MS)
        assertTrue(Config.LIVE_STREAM_MAIN.startsWith("http"))
        assertTrue(Config.LIVE_STREAM_EVENTS.startsWith("http"))
        assertTrue(Config.LIVE_STREAM_MUSIC.startsWith("http"))
    }

    @Test
    fun testStreamQualityParsing() {
        assertEquals(StreamQuality.LOW, StreamQuality.fromName("low"))
        assertEquals(StreamQuality.NORMAL, StreamQuality.fromName("normal"))
        assertEquals(StreamQuality.HIGH, StreamQuality.fromName("HIGH"))
        assertEquals(StreamQuality.NORMAL, StreamQuality.fromName("unknown_fallback"))
        assertEquals(64, StreamQuality.LOW.bitrateKbps)
        assertEquals(128, StreamQuality.NORMAL.bitrateKbps)
        assertEquals(256, StreamQuality.HIGH.bitrateKbps)
    }

    @Test
    fun testMaxVotesPerUserLogic() {
        val userVotes = mutableSetOf<String>()
        val maxAllowed = Config.MAX_VOTES_PER_USER

        fun toggleVote(songId: String): Result<Boolean> {
            return if (userVotes.contains(songId)) {
                userVotes.remove(songId)
                Result.success(false)
            } else {
                if (userVotes.size >= maxAllowed) {
                    Result.failure(IllegalStateException("Max $maxAllowed votes reached"))
                } else {
                    userVotes.add(songId)
                    Result.success(true)
                }
            }
        }

        // Vote 1
        val res1 = toggleVote("song_1")
        assertTrue(res1.isSuccess)
        assertTrue(res1.getOrThrow())
        assertEquals(1, userVotes.size)

        // Vote 2
        val res2 = toggleVote("song_2")
        assertTrue(res2.isSuccess)
        assertEquals(2, userVotes.size)

        // Vote 3
        val res3 = toggleVote("song_3")
        assertTrue(res3.isSuccess)
        assertEquals(3, userVotes.size)

        // Vote 4 - Exceeds limit of 3
        val res4 = toggleVote("song_4")
        assertTrue(res4.isFailure)
        assertEquals("Max 3 votes reached", res4.exceptionOrNull()?.message)
        assertEquals(3, userVotes.size)

        // Deselect Vote 2 to change vote
        val res2Unvote = toggleVote("song_2")
        assertTrue(res2Unvote.isSuccess)
        assertFalse(res2Unvote.getOrThrow())
        assertEquals(2, userVotes.size)

        // Now Vote 4 succeeds!
        val res4Retry = toggleVote("song_4")
        assertTrue(res4Retry.isSuccess)
        assertTrue(res4Retry.getOrThrow())
        assertEquals(3, userVotes.size)
        assertTrue(userVotes.contains("song_4"))
    }

    @Test
    fun testChannelTypes() {
        val channels = ChannelType.entries
        assertEquals(3, channels.size)
        assertTrue(channels.contains(ChannelType.MAIN))
        assertTrue(channels.contains(ChannelType.EVENTS))
        assertTrue(channels.contains(ChannelType.MUSIC))
    }
}
