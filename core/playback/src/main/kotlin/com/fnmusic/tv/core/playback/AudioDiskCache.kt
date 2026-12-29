package com.fnmusic.tv.core.playback

import android.content.Context
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.cache.Cache
import androidx.media3.datasource.cache.CacheEvictor
import androidx.media3.datasource.cache.CacheSpan
import androidx.media3.datasource.cache.SimpleCache
import java.io.File
import java.util.TreeSet

/**
 * 播放音频（音乐流）磁盘缓存。
 *
 * 使用 Media3 的 [SimpleCache] 把播放过的歌曲流写入 `cacheDir/audio_cache`，
 * 再次播放同一首歌时直接从本地读取，减少 NAS / 网络流量。
 * 缓存上限由 [configure] / [applyBudget] 在运行时动态调整（设置页的 500MB / 1GB / 2GB / 5GB），
 * 超出上限时按「最久未使用」顺序淘汰旧歌曲。
 */
@androidx.annotation.OptIn(UnstableApi::class)
object AudioDiskCache {
    private const val CACHE_DIRECTORY = "audio_cache"
    private const val MIN_BUDGET_BYTES = 64L * 1024L * 1024L
    const val DEFAULT_BUDGET_BYTES = 1024L * 1024L * 1024L

    @Volatile
    private var budgetBytes: Long = DEFAULT_BUDGET_BYTES
    private var cache: SimpleCache? = null
    private var evictor: BudgetedLruEvictor? = null
    private var openAttempted = false

    /** 设置当前缓存上限（字节），立即生效并淘汰超出部分。 */
    fun configure(context: Context, budgetBytes: Long) {
        this.budgetBytes = budgetBytes.coerceAtLeast(MIN_BUDGET_BYTES)
        trimIfOpen()
    }

    /** 与 [configure] 相同，语义上用于设置页修改上限时调用。 */
    fun applyBudget(context: Context, budgetBytes: Long) = configure(context, budgetBytes)

    /** 获取（或惰性创建）音频缓存；初始化失败时返回 null，调用方回退为不缓存播放。 */
    @Synchronized
    fun open(context: Context): Cache? {
        cache?.let { return it }
        if (openAttempted) return null
        openAttempted = true
        return runCatching {
            val directory = File(context.applicationContext.cacheDir, CACHE_DIRECTORY)
            val budgetEvictor = BudgetedLruEvictor { budgetBytes }
            val created = SimpleCache(directory, budgetEvictor)
            evictor = budgetEvictor
            cache = created
            created
        }.getOrNull()
    }

    /** 已占用的音频缓存字节数。 */
    fun usageBytes(context: Context): Long =
        runCatching { open(context)?.cacheSpace ?: 0L }.getOrDefault(0L)

    /** 清空全部音频缓存（播放中调用也安全：删除失败的片段会被跳过）。 */
    fun clear(context: Context) {
        val target = runCatching { open(context) }.getOrNull() ?: return
        runCatching {
            synchronized(target) {
                target.keys.toList().forEach { key ->
                    runCatching { target.removeResource(key) }
                }
            }
        }
    }

    private fun trimIfOpen() {
        val target = cache ?: return
        val budgetEvictor = evictor ?: return
        runCatching { synchronized(target) { budgetEvictor.trim(target) } }
    }
}

/**
 * 预算可动态调整的 LRU 缓存淘汰器：逻辑与 Media3 的 LeastRecentlyUsedCacheEvictor 一致，
 * 但上限每次从 [budgetBytes] 读取，而不是构造时固定。
 */
@androidx.annotation.OptIn(UnstableApi::class)
internal class BudgetedLruEvictor(
    private val budgetBytes: () -> Long,
) : CacheEvictor {
    private val leastRecentlyUsed = TreeSet<CacheSpan>(SPAN_ORDER)
    private var currentSize = 0L

    override fun requiresCacheSpanTouches(): Boolean = true

    override fun onCacheInitialized() = Unit

    override fun onStartFile(cache: Cache, key: String, position: Long, length: Long) {
        if (length != C.LENGTH_UNSET.toLong()) {
            evictCache(cache, length)
        }
    }

    override fun onSpanAdded(cache: Cache, span: CacheSpan) {
        if (leastRecentlyUsed.add(span)) {
            currentSize += span.length
        }
        evictCache(cache, 0L)
    }

    override fun onSpanRemoved(cache: Cache, span: CacheSpan) {
        if (leastRecentlyUsed.remove(span)) {
            currentSize -= span.length
        }
    }

    override fun onSpanTouched(cache: Cache, oldSpan: CacheSpan, newSpan: CacheSpan) {
        onSpanRemoved(cache, oldSpan)
        onSpanAdded(cache, newSpan)
    }

    /** 主动按当前预算裁剪（设置页调低上限时立即释放空间）。 */
    fun trim(cache: Cache) = evictCache(cache, 0L)

    private fun evictCache(cache: Cache, requiredSpace: Long) {
        val maxBytes = budgetBytes().coerceAtLeast(0L)
        while (leastRecentlyUsed.isNotEmpty() && currentSize + requiredSpace > maxBytes) {
            val oldest = leastRecentlyUsed.first()
            cache.removeResource(oldest.key)
            if (leastRecentlyUsed.contains(oldest)) {
                // removeResource 未触发回调（例如片段被占用）时，手动剔除以避免死循环
                leastRecentlyUsed.remove(oldest)
                currentSize -= oldest.length
            }
        }
    }

    private companion object {
        val SPAN_ORDER = Comparator<CacheSpan> { a, b ->
            var result = a.lastTouchTimestamp.compareTo(b.lastTouchTimestamp)
            if (result == 0) result = a.key.compareTo(b.key)
            if (result == 0) result = a.position.compareTo(b.position)
            if (result == 0) result = a.length.compareTo(b.length)
            result
        }
    }
}
