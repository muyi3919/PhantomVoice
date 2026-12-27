package com.phantomvoice.app.bridge

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PcmResampler 纯逻辑边界测试：分片对齐、跨块进位、环形缓冲溢出与舒适底噪。
 */
class PcmResamplerTest {

    private fun pcm16Le(vararg samples: Int): ByteArray {
        val out = ByteArray(samples.size * 2)
        samples.forEachIndexed { i, s ->
            out[i * 2] = (s and 0xFF).toByte()
            out[i * 2 + 1] = ((s ushr 8) and 0xFF).toByte()
        }
        return out
    }

    @Test
    fun upsample24kOddSplitMatchesWholeInput() {
        val whole = pcm16Le(100, -200, 300, -400, 500)
        val expected = PcmUpsamplerTo48kStereo().mono24kLeToStereo48k(whole)

        val up = PcmUpsamplerTo48kStereo()
        val first = up.mono24kLeToStereo48k(whole.copyOfRange(0, 3)) // 奇数分片
        val second = up.mono24kLeToStereo48k(whole.copyOfRange(3, whole.size))
        assertArrayEquals(expected, first + second)
    }

    @Test
    fun upsample16kOddSplitMatchesWholeInput() {
        val whole = pcm16Le(1000, -1000, 2000, -2000)
        val expected = PcmUpsamplerTo48kStereo().mono16kLeToStereo48k(whole)

        val up = PcmUpsamplerTo48kStereo()
        val first = up.mono16kLeToStereo48k(whole.copyOfRange(0, 1))
        val second = up.mono16kLeToStereo48k(whole.copyOfRange(1, whole.size))
        assertArrayEquals(expected, first + second)
    }

    @Test
    fun upsampleEmptyAndSingleByteReturnEmpty() {
        val up = PcmUpsamplerTo48kStereo()
        assertEquals(0, up.mono24kLeToStereo48k(ByteArray(0)).size)
        assertEquals(0, up.mono24kLeToStereo48k(byteArrayOf(0x12)).size)
    }

    @Test
    fun downsampleChunkedMatchesWholeInput() {
        val src = ShortArray(60) { (it * 37 - 1000).toShort() }
        val expected = PcmDownsamplerTo16kMono().stereo48kToMono16kLe(src)

        val down = PcmDownsamplerTo16kMono()
        var actual = ByteArray(0)
        var i = 0
        while (i < src.size) {
            val n = minOf(7, src.size - i) // 非 6 的倍数，触发跨块进位
            actual += down.stereo48kToMono16kLe(src.copyOfRange(i, i + n))
            i += n
        }
        assertArrayEquals(expected, actual)
    }

    @Test
    fun ringBufferOverflowDropsOldest() {
        val ring = ShortRingBuffer(4)
        ring.write(shortArrayOf(1, 2, 3, 4))
        ring.write(shortArrayOf(5, 6))
        val dst = ShortArray(4)
        assertEquals(4, ring.readOrSilence(dst, useComfortNoise = false))
        assertArrayEquals(shortArrayOf(3, 4, 5, 6), dst)
    }

    @Test
    fun ringBufferUnderrunFillsComfortNoiseNotAllZero() {
        val ring = ShortRingBuffer(8)
        val dst = ShortArray(64)
        assertEquals(0, ring.readOrSilence(dst))
        assertTrue(dst.any { it.toInt() != 0 })
        assertTrue(dst.all { it in -4..4 })
    }

    @Test
    fun rmsOfConstantSignalEqualsAmplitude() {
        assertEquals(1000, PcmMath.computeRmsPcm16Le(pcm16Le(1000, -1000, 1000, -1000)))
        assertEquals(0, PcmMath.computeRmsPcm16Le(ByteArray(0)))
    }
}
