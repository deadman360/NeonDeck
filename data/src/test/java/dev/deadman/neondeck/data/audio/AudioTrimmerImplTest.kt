package dev.deadman.neondeck.data.audio

import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.nio.ByteBuffer

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class AudioTrimmerImplTest {

    private lateinit var trimmer: AudioTrimmerImpl

    @Before
    fun setUp() {
        trimmer = AudioTrimmerImpl()
        mockkStatic(MediaCodec::class)
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `getWaveformAmplitudes returns mock amplitudes when no audio track is found`() = runTest {
        mockkConstructor(MediaExtractor::class)
        every { anyConstructed<MediaExtractor>().setDataSource(any<String>()) } returns Unit
        every { anyConstructed<MediaExtractor>().trackCount } returns 0
        every { anyConstructed<MediaExtractor>().release() } returns Unit

        val result = trimmer.getWaveformAmplitudes("some_dummy_path")

        assertNotNull(result)
        assertEquals(100, result.size)
        verify { anyConstructed<MediaExtractor>().setDataSource("some_dummy_path") }
    }

    @Test
    fun `getWaveformAmplitudes returns mock amplitudes when mime type is null`() = runTest {
        mockkConstructor(MediaExtractor::class)
        every { anyConstructed<MediaExtractor>().setDataSource(any<String>()) } returns Unit
        every { anyConstructed<MediaExtractor>().trackCount } returns 1
        
        val mockFormat = mockk<MediaFormat>()
        every { anyConstructed<MediaExtractor>().getTrackFormat(0) } returns mockFormat
        every { mockFormat.getString(MediaFormat.KEY_MIME) } returns null
        every { anyConstructed<MediaExtractor>().release() } returns Unit

        val result = trimmer.getWaveformAmplitudes("some_dummy_path")

        assertNotNull(result)
        assertEquals(100, result.size)
    }

    @Test
    fun `getWaveformAmplitudes success path with small output returns bucketed amplitudes`() = runTest {
        mockkConstructor(MediaExtractor::class)
        every { anyConstructed<MediaExtractor>().setDataSource(any<String>()) } returns Unit
        every { anyConstructed<MediaExtractor>().trackCount } returns 1
        
        val mockFormat = mockk<MediaFormat>()
        every { anyConstructed<MediaExtractor>().getTrackFormat(0) } returns mockFormat
        every { mockFormat.getString(MediaFormat.KEY_MIME) } returns "audio/mp4a-latm"
        every { anyConstructed<MediaExtractor>().selectTrack(0) } returns Unit
        every { anyConstructed<MediaExtractor>().release() } returns Unit

        val mockCodec = mockk<MediaCodec>(relaxed = true)
        every { MediaCodec.createDecoderByType("audio/mp4a-latm") } returns mockCodec

        // Mock input buffer dequeue
        var inputCount = 0
        every { mockCodec.dequeueInputBuffer(any<Long>()) } answers {
            if (inputCount == 0) {
                inputCount++
                0
            } else {
                -1
            }
        }
        val inputBuffer = ByteBuffer.allocate(1024)
        every { mockCodec.getInputBuffer(any<Int>()) } returns inputBuffer

        // Mock readSampleData
        every { anyConstructed<MediaExtractor>().readSampleData(any<ByteBuffer>(), any<Int>()) } returns -1 // Trigger EOS on first try

        // Mock output buffer dequeue
        var outputCount = 0
        every { mockCodec.dequeueOutputBuffer(any<MediaCodec.BufferInfo>(), any<Long>()) } answers {
            val info = it.invocation.args[0] as MediaCodec.BufferInfo
            if (outputCount == 0) {
                info.flags = 0
                info.size = 4
                info.offset = 0
                info.presentationTimeUs = 0L
                outputCount++
                0
            } else {
                -1
            }
        }

        val outputBuffer = ByteBuffer.allocate(4).order(java.nio.ByteOrder.LITTLE_ENDIAN)
        outputBuffer.putShort(16384.toShort())
        outputBuffer.putShort(8192.toShort())
        outputBuffer.position(0)

        every { mockCodec.getOutputBuffer(any<Int>()) } returns outputBuffer

        val result = trimmer.getWaveformAmplitudes("some_dummy_path")

        assertNotNull(result)
        assertEquals(100, result.size)
        verify { mockCodec.configure(mockFormat, null, null, 0) }
        verify { mockCodec.start() }
        verify { mockCodec.stop() }
        verify { mockCodec.release() }
    }

    @Test
    fun `getWaveformAmplitudes success path with large output returns averaged bucketed amplitudes`() = runTest {
        mockkConstructor(MediaExtractor::class)
        every { anyConstructed<MediaExtractor>().setDataSource(any<String>()) } returns Unit
        every { anyConstructed<MediaExtractor>().trackCount } returns 1
        
        val mockFormat = mockk<MediaFormat>()
        every { anyConstructed<MediaExtractor>().getTrackFormat(0) } returns mockFormat
        every { mockFormat.getString(MediaFormat.KEY_MIME) } returns "audio/mp4a-latm"
        every { anyConstructed<MediaExtractor>().selectTrack(0) } returns Unit
        every { anyConstructed<MediaExtractor>().release() } returns Unit

        val mockCodec = mockk<MediaCodec>(relaxed = true)
        every { MediaCodec.createDecoderByType("audio/mp4a-latm") } returns mockCodec

        // Mock input buffer dequeue
        var inputCount = 0
        every { mockCodec.dequeueInputBuffer(any<Long>()) } answers {
            if (inputCount == 0) {
                inputCount++
                0
            } else {
                -1
            }
        }
        val inputBuffer = ByteBuffer.allocate(1024)
        every { mockCodec.getInputBuffer(any<Int>()) } returns inputBuffer

        // Mock readSampleData
        every { anyConstructed<MediaExtractor>().readSampleData(any<ByteBuffer>(), any<Int>()) } returns -1 // Trigger EOS on first try

        // Mock output buffer dequeue to return 200 samples (400 bytes)
        var outputCount = 0
        every { mockCodec.dequeueOutputBuffer(any<MediaCodec.BufferInfo>(), any<Long>()) } answers {
            val info = it.invocation.args[0] as MediaCodec.BufferInfo
            if (outputCount == 0) {
                info.flags = 0
                info.size = 400
                info.offset = 0
                info.presentationTimeUs = 0L
                outputCount++
                0
            } else {
                -1
            }
        }

        val outputBuffer = ByteBuffer.allocate(400).order(java.nio.ByteOrder.LITTLE_ENDIAN)
        for (i in 0 until 200) {
            outputBuffer.putShort((16384 + i).toShort())
        }
        outputBuffer.position(0)

        every { mockCodec.getOutputBuffer(any<Int>()) } returns outputBuffer

        val result = trimmer.getWaveformAmplitudes("some_dummy_path")

        assertNotNull(result)
        assertEquals(100, result.size)
    }

    @Test
    fun `getWaveformAmplitudes returns mock amplitudes when exception is thrown`() = runTest {
        mockkConstructor(MediaExtractor::class)
        every { anyConstructed<MediaExtractor>().setDataSource(any<String>()) } throws RuntimeException("Extractor failed")
        every { anyConstructed<MediaExtractor>().release() } returns Unit

        val result = trimmer.getWaveformAmplitudes("some_dummy_path")

        assertNotNull(result)
        assertEquals(100, result.size)
    }

    @Test
    fun `trimAudio success path correctly trims audio and writes wav file`() = runTest {
        val inputTemp = File.createTempFile("input", ".wav")
        val outputTemp = File.createTempFile("output", ".wav")
        outputTemp.delete() // Ensure it is created by trimAudio

        mockkConstructor(MediaExtractor::class)
        every { anyConstructed<MediaExtractor>().setDataSource(any<String>()) } returns Unit
        every { anyConstructed<MediaExtractor>().trackCount } returns 1

        val mockFormat = mockk<MediaFormat>()
        every { anyConstructed<MediaExtractor>().getTrackFormat(0) } returns mockFormat
        every { mockFormat.getString(MediaFormat.KEY_MIME) } returns "audio/mp4a-latm"
        every { mockFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE) } returns 44100
        every { mockFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT) } returns 2
        every { anyConstructed<MediaExtractor>().selectTrack(0) } returns Unit
        every { anyConstructed<MediaExtractor>().seekTo(any<Long>(), any<Int>()) } returns Unit
        every { anyConstructed<MediaExtractor>().release() } returns Unit

        val mockCodec = mockk<MediaCodec>(relaxed = true)
        every { MediaCodec.createDecoderByType("audio/mp4a-latm") } returns mockCodec

        // Mock input buffer dequeue
        var inputCount = 0
        every { mockCodec.dequeueInputBuffer(any<Long>()) } answers {
            if (inputCount < 2) {
                inputCount++
                0
            } else {
                -1
            }
        }
        val inputBuffer = ByteBuffer.allocate(1024)
        every { mockCodec.getInputBuffer(any<Int>()) } returns inputBuffer

        // Mock readSampleData
        every { anyConstructed<MediaExtractor>().readSampleData(any<ByteBuffer>(), any<Int>()) } returnsMany listOf(10, -1)
        every { anyConstructed<MediaExtractor>().sampleTime } returnsMany listOf(100L, 200L)
        every { anyConstructed<MediaExtractor>().advance() } returns true

        // Mock output buffer dequeue
        var outputCount = 0
        every { mockCodec.dequeueOutputBuffer(any<MediaCodec.BufferInfo>(), any<Long>()) } answers {
            val info = it.invocation.args[0] as MediaCodec.BufferInfo
            if (outputCount == 0) {
                info.flags = 0
                info.size = 10
                info.offset = 0
                info.presentationTimeUs = 100L
                outputCount++
                0
            } else if (outputCount == 1) {
                info.flags = MediaCodec.BUFFER_FLAG_END_OF_STREAM
                info.size = 0
                info.presentationTimeUs = 200L
                outputCount++
                0
            } else {
                -1
            }
        }

        val outputBuffer = ByteBuffer.allocate(10)
        every { mockCodec.getOutputBuffer(any<Int>()) } returns outputBuffer
        every { mockCodec.releaseOutputBuffer(any<Int>(), false) } returns Unit

        trimmer.trimAudio(
            inputPath = inputTemp.absolutePath,
            outputPath = outputTemp.absolutePath,
            startMs = 0L,
            endMs = 1000L
        )

        assertTrue(outputTemp.exists())
        // Wav header is 44 bytes, and output buffer has size 10, total 54 bytes
        assertEquals(54, outputTemp.length())

        inputTemp.delete()
        outputTemp.delete()
    }

    @Test
    fun `trimAudio when sampleTime exceeds endUs queues EOS`() = runTest {
        val inputTemp = File.createTempFile("input", ".wav")
        val outputTemp = File.createTempFile("output", ".wav")
        outputTemp.delete()

        mockkConstructor(MediaExtractor::class)
        every { anyConstructed<MediaExtractor>().setDataSource(any<String>()) } returns Unit
        every { anyConstructed<MediaExtractor>().trackCount } returns 1

        val mockFormat = mockk<MediaFormat>()
        every { anyConstructed<MediaExtractor>().getTrackFormat(0) } returns mockFormat
        every { mockFormat.getString(MediaFormat.KEY_MIME) } returns "audio/mp4a-latm"
        every { mockFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE) } returns 44100
        every { mockFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT) } returns 2
        every { anyConstructed<MediaExtractor>().selectTrack(0) } returns Unit
        every { anyConstructed<MediaExtractor>().seekTo(any<Long>(), any<Int>()) } returns Unit
        every { anyConstructed<MediaExtractor>().release() } returns Unit

        val mockCodec = mockk<MediaCodec>(relaxed = true)
        every { MediaCodec.createDecoderByType("audio/mp4a-latm") } returns mockCodec

        var inputCount = 0
        every { mockCodec.dequeueInputBuffer(any<Long>()) } answers {
            if (inputCount < 2) {
                inputCount++
                0
            } else {
                -1
            }
        }
        val inputBuffer = ByteBuffer.allocate(1024)
        every { mockCodec.getInputBuffer(any<Int>()) } returns inputBuffer

        // First call has sampleTime = 100L. Second call has sampleTime = 2000000L (exceeds endMs * 1000 = 1000000Us)
        every { anyConstructed<MediaExtractor>().readSampleData(any<ByteBuffer>(), any<Int>()) } returns 10
        every { anyConstructed<MediaExtractor>().sampleTime } returnsMany listOf(100L, 2000000L)
        every { anyConstructed<MediaExtractor>().advance() } returns true

        var outputCount = 0
        every { mockCodec.dequeueOutputBuffer(any<MediaCodec.BufferInfo>(), any<Long>()) } answers {
            val info = it.invocation.args[0] as MediaCodec.BufferInfo
            if (outputCount == 0) {
                info.flags = 0
                info.size = 10
                info.offset = 0
                info.presentationTimeUs = 100L
                outputCount++
                0
            } else if (outputCount == 1) {
                info.flags = MediaCodec.BUFFER_FLAG_END_OF_STREAM
                info.size = 0
                info.presentationTimeUs = 2000000L
                outputCount++
                0
            } else {
                -1
            }
        }

        val outputBuffer = ByteBuffer.allocate(10)
        every { mockCodec.getOutputBuffer(any<Int>()) } returns outputBuffer
        every { mockCodec.releaseOutputBuffer(any<Int>(), false) } returns Unit

        trimmer.trimAudio(
            inputPath = inputTemp.absolutePath,
            outputPath = outputTemp.absolutePath,
            startMs = 0L,
            endMs = 1000L // endUs is 1000000 Us
        )

        assertTrue(outputTemp.exists())
        assertEquals(54, outputTemp.length())

        inputTemp.delete()
        outputTemp.delete()
    }

    @Test
    fun `trimAudio copies input to output when exception occurs`() = runTest {
        val inputTemp = File.createTempFile("input", ".wav")
        inputTemp.writeText("original content")
        val outputTemp = File.createTempFile("output", ".wav")
        outputTemp.delete()
        
        mockkConstructor(MediaExtractor::class)
        every { anyConstructed<MediaExtractor>().setDataSource(any<String>()) } returns Unit
        every { anyConstructed<MediaExtractor>().trackCount } returns 0 // No track found to force exception
        every { anyConstructed<MediaExtractor>().release() } returns Unit

        trimmer.trimAudio(inputTemp.absolutePath, outputTemp.absolutePath, 0L, 1000L)

        assertTrue(outputTemp.exists())
        assertEquals("original content", outputTemp.readText())

        inputTemp.delete()
        outputTemp.delete()
    }
}
