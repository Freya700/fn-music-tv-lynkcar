package com.fnmusic.tv.core.playback

import com.fnmusic.tv.core.model.AppError
import com.fnmusic.tv.core.model.AppException
import com.fnmusic.tv.core.model.PlaybackTrack
import com.fnmusic.tv.core.model.RoamNode
import com.fnmusic.tv.core.model.RoamWindow
import com.fnmusic.tv.core.model.playback.PlayMode

internal const val ROAM_BATCH_SIZE = 10
internal const val ROAM_BATCH_MAX_FETCHED_NODES = 80

internal data class RoamBatch(
    val nodes: List<RoamNode>,
    val tracks: List<PlaybackTrack>,
    val startIndex: Int,
)

internal enum class PlaybackNamespaceBinding { Initial, Same, Rebind }

internal fun playbackNamespaceBinding(
    currentNamespace: String?,
    incomingNamespace: String,
): PlaybackNamespaceBinding = when {
    currentNamespace == null -> PlaybackNamespaceBinding.Initial
    currentNamespace == incomingNamespace -> PlaybackNamespaceBinding.Same
    else -> PlaybackNamespaceBinding.Rebind
}

internal fun hasConfiguredQueue(restored: Boolean, mediaItemCount: Int): Boolean {
    require(mediaItemCount >= 0)
    return restored || mediaItemCount > 0
}

internal data class PendingShuffleActivation(
    val generation: Long,
    val baseRevision: Long,
    val activationRevision: Long,
    val canonicalIds: List<String>,
    val orderIds: List<String>,
    val fallbackMode: PlayMode,
    val persistOnAccept: Boolean,
    val persistFallbackOnReject: Boolean,
)

internal data class ShuffleAcknowledgement(
    val revision: Long,
    val orderIds: List<String>,
)

internal fun PendingShuffleActivation.accepts(
    acknowledgement: ShuffleAcknowledgement,
    currentGeneration: Long,
    currentRevision: Long,
    currentCanonicalIds: List<String>,
): Boolean =
    generation == currentGeneration &&
        baseRevision == currentRevision &&
        activationRevision == acknowledgement.revision &&
        canonicalIds == currentCanonicalIds &&
        orderIds == acknowledgement.orderIds &&
        canonicalIds.size == orderIds.size &&
        canonicalIds.distinct().size == canonicalIds.size &&
        orderIds.distinct().size == orderIds.size &&
        canonicalIds.toSet() == orderIds.toSet()

internal enum class RoamDirection { Previous, Next }

internal data class ResolvedRoam(
    val window: RoamWindow,
    val track: PlaybackTrack,
)

internal suspend fun resolvePlayableRoam(
    initial: RoamWindow,
    direction: RoamDirection,
    currentCursor: String?,
    maxWindows: Int = 8,
    ensureCurrent: () -> Unit = {},
    prepare: suspend (RoamWindow) -> PlaybackTrack,
    move: suspend (direction: RoamDirection, roamId: String) -> RoamWindow,
): ResolvedRoam {
    require(maxWindows > 0)
    var candidate = initial
    val seen = linkedSetOf<String>()
    currentCursor?.takeIf(String::isNotBlank)?.let(seen::add)

    repeat(maxWindows) { attempt ->
        ensureCurrent()
        val roamId = candidate.current.roamId
        if (roamId.isBlank() || !seen.add(roamId)) throw AppException(AppError.CollectionChanged)
        try {
            return ResolvedRoam(candidate, prepare(candidate))
        } catch (cause: AppException) {
            if (cause.error != AppError.UnavailableTrack && cause.error != AppError.TranscodeUnavailable) throw cause
        }
        if (attempt == maxWindows - 1) throw AppException(AppError.Empty)
        candidate = move(direction, roamId)
    }
    throw AppException(AppError.Empty)
}

/**
 * 沿漫游链路预先收集一批可播放歌曲。
 *
 * 服务端一次只返回相邻的一到两个节点，因此批量漫游必须连续调用 roam-next 或
 * roam-previous。当前节点和相邻节点都会处理；若后续节点不可播放或歌曲已在本批 /
 * 排除集合中出现，则继续向后补齐，直到取得 [count] 首可播放歌曲或链路结束。
 *
 * [direction] 为 Next 时，返回顺序就是播放顺序；为 Previous 时，采集顺序是倒序，
 * 返回前会反转为正序，并将 [RoamBatch.startIndex] 指向紧邻原批次的第一首之前的那一首。
 */
internal suspend fun resolveRoamBatch(
    initial: RoamWindow,
    direction: RoamDirection,
    count: Int = ROAM_BATCH_SIZE,
    maxFetchedNodes: Int = ROAM_BATCH_MAX_FETCHED_NODES,
    excludedTrackIds: Set<String> = emptySet(),
    ensureCurrent: () -> Unit = {},
    prepare: suspend (RoamNode) -> PlaybackTrack,
    move: suspend (direction: RoamDirection, roamId: String) -> RoamWindow,
): RoamBatch {
    require(count > 0)
    require(maxFetchedNodes >= count)
    val seenRoamIds = linkedSetOf<String>()
    val seenTrackIds = excludedTrackIds.toMutableSet()
    val nodes = mutableListOf<RoamNode>()
    val tracks = mutableListOf<PlaybackTrack>()
    var window = initial
    var fetched = 0
    while (nodes.size < count && fetched < maxFetchedNodes) {
        val candidates = when (direction) {
            RoamDirection.Next -> listOf(window.current, window.next)
            RoamDirection.Previous -> listOf(window.current, window.previous)
        }
        for (candidate in candidates) {
            if (candidate == null || nodes.size >= count || fetched >= maxFetchedNodes) continue
            ensureCurrent()
            fetched++
            val roamId = candidate.roamId
            if (roamId.isBlank() || !seenRoamIds.add(roamId)) {
                throw AppException(AppError.CollectionChanged)
            }
            val trackId = candidate.track.guid.value
            if (!seenTrackIds.add(trackId)) continue
            try {
                val track = prepare(candidate)
                nodes += candidate
                tracks += track
            } catch (cause: AppException) {
                if (cause.error != AppError.UnavailableTrack && cause.error != AppError.TranscodeUnavailable) throw cause
            }
        }
        if (nodes.size >= count || fetched >= maxFetchedNodes) break
        val cursor = when (direction) {
            RoamDirection.Next -> window.next
            RoamDirection.Previous -> window.previous
        }?.roamId ?: break
        window = try {
            move(direction, cursor)
        } catch (cause: AppException) {
            if (cause.error == AppError.Empty) break
            throw cause
        }
    }
    if (nodes.isEmpty()) throw AppException(AppError.Empty)
    return if (direction == RoamDirection.Previous) {
        RoamBatch(
            nodes = nodes.asReversed(),
            tracks = tracks.asReversed(),
            startIndex = nodes.lastIndex,
        )
    } else {
        RoamBatch(nodes = nodes, tracks = tracks, startIndex = 0)
    }
}

internal class RoamAutoAdvanceGate {
    private var consumedToken: String? = null

    fun tryConsume(generation: Long, mediaId: String?): Boolean {
        val token = "$generation:${mediaId.orEmpty()}"
        if (token == consumedToken) return false
        consumedToken = token
        return true
    }

    fun reset() {
        consumedToken = null
    }
}
