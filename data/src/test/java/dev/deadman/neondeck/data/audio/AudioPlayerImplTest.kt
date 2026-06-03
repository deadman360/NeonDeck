package dev.deadman.neondeck.data.audio

import android.content.Context
import android.media.MediaPlayer
import android.media.SoundPool
import dev.deadman.neondeck.domain.model.Sound
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.runCurrent
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.io.File
import java.lang.reflect.Field

@OptIn(ExperimentalCoroutinesApi::class)
class AudioPlayerImplTest {

    private lateinit var classUnderTest: AudioPlayerImpl
    private val testDispatcher = StandardTestDispatcher()
    private val context: Context = mockk()
    private val soundPool: SoundPool = mockk(relaxed = true)
    private val mediaPlayer: MediaPlayer = mockk(relaxed = true)

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        classUnderTest = AudioPlayerImpl(context)
        
        val delegateField = classUnderTest.javaClass.getDeclaredField("soundPool\$delegate")
        delegateField.isAccessible = true
        delegateField.set(classUnderTest, lazy { soundPool })
        
        injectMediaPlayer()
    }
    
    private fun injectMediaPlayer() {
        val field = classUnderTest.javaClass.getDeclaredField("mediaPlayer")
        field.isAccessible = true
        field.set(classUnderTest, mediaPlayer)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun `play non-existent file sets playingSoundId to null`() = runTest {
        val sound = Sound(id = 1, title = "Test", duration = 1.0f, fileFormat = "mp3", filePath = "non_existent.mp3")
        classUnderTest.play(sound)
        assertNull(classUnderTest.playingSoundId.value)
    }

    @Test
    fun `play short sound loads and plays SoundPool`() = runTest {
        val tempFile = File.createTempFile("test_sound", ".mp3")
        val sound = Sound(id = 1, title = "Test", duration = 3.0f, fileFormat = "mp3", filePath = tempFile.absolutePath)
        
        every { soundPool.load(any<String>(), any()) } returns 101
        
        // Capture OnLoadCompleteListener
        val listenerSlot = io.mockk.slot<SoundPool.OnLoadCompleteListener>()
        every { soundPool.setOnLoadCompleteListener(capture(listenerSlot)) } returns Unit
        
        every { soundPool.play(101, 1.0f, 1.0f, 1, 0, 1.0f) } returns 202

        classUnderTest.play(sound)
        
        // Assert it's playing
        assertEquals(1, classUnderTest.playingSoundId.value)
        
        // Trigger load complete
        listenerSlot.captured.onLoadComplete(soundPool, 101, 0)
        
        verify { soundPool.play(101, 1.0f, 1.0f, 1, 0, 1.0f) }
        
        tempFile.delete()
    }

    @Test
    fun `stop cancels active SoundPool stream`() = runTest {
        val tempFile = File.createTempFile("test_sound", ".mp3")
        val sound = Sound(id = 1, title = "Test", duration = 3.0f, fileFormat = "mp3", filePath = tempFile.absolutePath)
        
        every { soundPool.load(any<String>(), any()) } returns 101
        val listenerSlot = io.mockk.slot<SoundPool.OnLoadCompleteListener>()
        every { soundPool.setOnLoadCompleteListener(capture(listenerSlot)) } returns Unit
        every { soundPool.play(101, 1.0f, 1.0f, 1, 0, 1.0f) } returns 202

        classUnderTest.play(sound)
        listenerSlot.captured.onLoadComplete(soundPool, 101, 0)
        
        // Stream should be playing, now stop
        classUnderTest.stop()
        
        verify { soundPool.stop(202) }
        assertNull(classUnderTest.playingSoundId.value)
        
        tempFile.delete()
    }

    @Test
    fun `stop cancels active MediaPlayer`() = runTest {
        val tempFile = File.createTempFile("test_sound", ".mp3")
        val sound = Sound(id = 1, title = "Long Sound", duration = 10.0f, fileFormat = "mp3", filePath = tempFile.absolutePath)
        
        every { mediaPlayer.isPlaying } returns true
        
        // To test stop on mediaPlayer, we don't actually need to play it if it's injected
        classUnderTest.stop()
        
        verify { mediaPlayer.stop() }
        verify { mediaPlayer.release() }
        assertNull(classUnderTest.playingSoundId.value)
        
        tempFile.delete()
    }

    @Test
    fun `release clears all resources`() = runTest {
        val tempFile = File.createTempFile("test_sound", ".mp3")
        val sound = Sound(id = 1, title = "Long Sound", duration = 10.0f, fileFormat = "mp3", filePath = tempFile.absolutePath)
        
        classUnderTest.release()
        
        verify { soundPool.release() }
        verify { mediaPlayer.release() }
        
        tempFile.delete()
    }

    @Test
    fun `play already loaded short sound uses cached id`() = runTest {
        val tempFile = File.createTempFile("test_sound", ".mp3")
        val sound = Sound(id = 1, title = "Test", duration = 3.0f, fileFormat = "mp3", filePath = tempFile.absolutePath)
        
        every { soundPool.load(any<String>(), any()) } returns 101
        val listenerSlot = io.mockk.slot<SoundPool.OnLoadCompleteListener>()
        every { soundPool.setOnLoadCompleteListener(capture(listenerSlot)) } returns Unit
        every { soundPool.play(101, 1.0f, 1.0f, 1, 0, 1.0f) } returns 202

        // First play
        classUnderTest.play(sound)
        listenerSlot.captured.onLoadComplete(soundPool, 101, 0)
        
        // Mock a different stream id for second play
        every { soundPool.play(101, 1.0f, 1.0f, 1, 0, 1.0f) } returns 203
        
        // Second play should not trigger load again
        classUnderTest.play(sound)
        
        verify(exactly = 1) { soundPool.load(any<String>(), any()) }
        // Let's just verify stop was called on first stream
        verify { soundPool.stop(202) }
        
        tempFile.delete()
    }

    @Test
    fun `auto stop coroutine stops soundPool after duration`() = runTest {
        val tempFile = File.createTempFile("test_sound", ".mp3")
        val sound = Sound(id = 1, title = "Test", duration = 3.0f, fileFormat = "mp3", filePath = tempFile.absolutePath)
        
        every { soundPool.load(any<String>(), any()) } returns 101
        val listenerSlot = io.mockk.slot<SoundPool.OnLoadCompleteListener>()
        every { soundPool.setOnLoadCompleteListener(capture(listenerSlot)) } returns Unit
        every { soundPool.play(101, 1.0f, 1.0f, 1, 0, 1.0f) } returns 202

        classUnderTest.play(sound)
        listenerSlot.captured.onLoadComplete(soundPool, 101, 0)
        
        // Advance time by 3 seconds
        advanceTimeBy(3001)
        advanceUntilIdle()
        
        verify { soundPool.stop(202) }
        assertNull(classUnderTest.playingSoundId.value)
        
        tempFile.delete()
    }

    @Test
    fun `playPreview stops current playback and starts preview`() = runTest {
        mockkConstructor(MediaPlayer::class)
        every { anyConstructed<MediaPlayer>().setDataSource(any<String>()) } returns Unit
        every { anyConstructed<MediaPlayer>().prepare() } returns Unit
        every { anyConstructed<MediaPlayer>().seekTo(any()) } returns Unit
        every { anyConstructed<MediaPlayer>().start() } returns Unit
        every { anyConstructed<MediaPlayer>().isPlaying } returns true
        every { anyConstructed<MediaPlayer>().stop() } returns Unit
        every { anyConstructed<MediaPlayer>().release() } returns Unit

        val tempFile = File.createTempFile("test_preview", ".mp3")
        
        classUnderTest.playPreview(tempFile.absolutePath, 1.0f, 3.0f)

        verify { anyConstructed<MediaPlayer>().setDataSource(tempFile.absolutePath) }
        verify { anyConstructed<MediaPlayer>().prepare() }
        verify { anyConstructed<MediaPlayer>().seekTo(1000) }
        verify { anyConstructed<MediaPlayer>().start() }
        verify { anyConstructed<MediaPlayer>().release() }

        tempFile.delete()
    }

    @Test
    fun `playPreview does nothing for non-existent file`() = runTest {
        mockkConstructor(MediaPlayer::class)
        classUnderTest.playPreview("non_existent_file.mp3", 1.0f, 3.0f)
        verify(exactly = 0) { anyConstructed<MediaPlayer>().start() }
    }

    @Test
    fun `play sound with logical trim uses MediaPlayer instead of SoundPool`() = runTest {
        val tempFile = File.createTempFile("test_trim", ".mp3")
        val sound = Sound(
            id = 1,
            title = "Trimmed Track",
            duration = 4.0f,
            fileFormat = "mp3",
            filePath = tempFile.absolutePath,
            trimStart = 1.0f,
            trimEnd = 3.0f
        )
        
        mockkConstructor(MediaPlayer::class)
        every { anyConstructed<MediaPlayer>().setDataSource(any<String>()) } returns Unit
        every { anyConstructed<MediaPlayer>().prepare() } returns Unit
        every { anyConstructed<MediaPlayer>().seekTo(any()) } returns Unit
        every { anyConstructed<MediaPlayer>().start() } returns Unit
        every { anyConstructed<MediaPlayer>().isPlaying } returns true
        every { anyConstructed<MediaPlayer>().stop() } returns Unit
        every { anyConstructed<MediaPlayer>().release() } returns Unit
        every { anyConstructed<MediaPlayer>().setOnCompletionListener(any()) } returns Unit

        classUnderTest.play(sound)
        runCurrent()

        verify { anyConstructed<MediaPlayer>().setDataSource(tempFile.absolutePath) }
        verify { anyConstructed<MediaPlayer>().prepare() }
        verify { anyConstructed<MediaPlayer>().seekTo(1000) }
        verify { anyConstructed<MediaPlayer>().start() }

        classUnderTest.stop()
        tempFile.delete()
    }

    @Test
    fun `play media player with loop loops within bounds`() = runTest {
        val tempFile = File.createTempFile("test_trim", ".mp3")
        val sound = Sound(
            id = 1,
            title = "Trimmed Loop Track",
            duration = 4.0f,
            fileFormat = "mp3",
            filePath = tempFile.absolutePath,
            trimStart = 1.0f,
            trimEnd = 3.0f
        )
        
        mockkConstructor(MediaPlayer::class)
        every { anyConstructed<MediaPlayer>().setDataSource(any<String>()) } returns Unit
        every { anyConstructed<MediaPlayer>().prepare() } returns Unit
        every { anyConstructed<MediaPlayer>().seekTo(any()) } returns Unit
        every { anyConstructed<MediaPlayer>().start() } returns Unit
        every { anyConstructed<MediaPlayer>().isPlaying } returns false
        every { anyConstructed<MediaPlayer>().stop() } returns Unit
        every { anyConstructed<MediaPlayer>().release() } returns Unit
        every { anyConstructed<MediaPlayer>().setOnCompletionListener(any()) } returns Unit

        classUnderTest.play(sound)
        runCurrent()

        verify { anyConstructed<MediaPlayer>().start() }

        advanceTimeBy(2100)
        runCurrent()
        
        verify(exactly = 2) { anyConstructed<MediaPlayer>().seekTo(1000) }
        verify(exactly = 2) { anyConstructed<MediaPlayer>().start() }

        classUnderTest.stop()
        tempFile.delete()
    }
}
