package example.opencanvas

import com.opencanvas.core.sync.CanvasSyncAction
import com.opencanvas.core.sync.CanvasSyncPolicy
import com.opencanvas.core.sync.FrameEnvelope
import com.opencanvas.core.sync.Mp4FrameSizes
import com.opencanvas.core.sync.RangeReader
import com.opencanvas.core.sync.SyncAligner
import com.opencanvas.core.sync.SyncMap
import com.opencanvas.core.sync.SyncSegment
import java.io.File
import java.io.RandomAccessFile
import kotlinx.coroutines.runBlocking
import kotlin.math.roundToLong

private class LocalMedia(path: String) : RangeReader, AutoCloseable {
    private val file = RandomAccessFile(File(path), "r")
    override val length: Long = file.length()

    override suspend fun read(from: Long, count: Int): ByteArray {
        val available = minOf(count.toLong(), (length - from).coerceAtLeast(0)).toInt()
        if (available == 0) return ByteArray(0)
        file.seek(from)
        return ByteArray(available).also(file::readFully)
    }

    override fun close() = file.close()
}

private const val SAMPLE_SONG = "docs/demo/sample/sample-song.m4a"
private const val SAMPLE_VIDEO = "docs/demo/sample/sample-video.mp4"

fun main(args: Array<String>) = runBlocking {
    require(args.isEmpty() || args.size == 2) { "Pass both the song and video paths, or use the bundled sample." }
    val songPath = args.getOrElse(0) { SAMPLE_SONG }
    val videoPath = args.getOrElse(1) { SAMPLE_VIDEO }
    val song = LocalMedia(songPath).use { Mp4FrameSizes.read(it) }
        ?: error("No readable AAC track in $songPath")
    val video = LocalMedia(videoPath).use { Mp4FrameSizes.read(it) }
        ?: error("No readable AAC track in $videoPath")
    val match = SyncAligner.align(FrameEnvelope.build(song), FrameEnvelope.build(video), FrameEnvelope.RATE_HZ)
    check(match.error == null && match.segments.isNotEmpty()) {
        "No matching timing map: ${match.error ?: "empty map"}"
    }

    val measuredMap = SyncMap(match.segments)
    val videoLengthMs = (video.sizes.size * video.frameSeconds * 1000).roundToLong()
    val measured = CanvasSyncPolicy(measuredMap, videoLengthMs)
    println("Measured ${measuredMap.segments.size} matching spans from $songPath and $videoPath")
    for (span in measuredMap.segments) {
        println("  Song ${span.songStartMs}..${span.songEndMs} ms, starting offset ${span.offsetMs} ms")
        val midpoint = span.songStartMs + (span.songEndMs - span.songStartMs) / 2
        showAction("Measured seek", measured, midpoint)
    }

    // A predictable edit fixture keeps all three host actions visible even for a one-span recording.
    val edited = CanvasSyncPolicy(
        SyncMap(listOf(SyncSegment(0, 5_500, 2_200), SyncSegment(8_000, 15_000, 4_300))),
        videoDurationMs = 20_000,
    )
    println("Edit fixture")
    showAction("Before the cut", edited, 3_000)
    showAction("Unmatched section", edited, 6_500)
    showAction("After the cut", edited, 10_000)
}

private fun showAction(label: String, policy: CanvasSyncPolicy, songMs: Long) {
    val action = when (val result = policy.decide(songMs, 0, songPlaying = true, videoReady = true)) {
        is CanvasSyncAction.SeekTo -> "seek video to ${result.videoMs} ms"
        CanvasSyncAction.Hidden, CanvasSyncAction.Ended -> "show artwork"
        CanvasSyncAction.Hold -> "hold video"
        is CanvasSyncAction.Nudge -> "set video speed to ${result.speed}"
    }
    println("  $label at $songMs ms -> $action")
}
