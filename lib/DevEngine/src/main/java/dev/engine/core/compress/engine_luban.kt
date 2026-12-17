package dev.engine.core.compress

import android.content.Context
import android.net.Uri
import dev.DevUtils
import dev.engine.compress.ICompressEngine
import dev.engine.compress.listener.CompressFilter
import dev.engine.compress.listener.OnCompressListener
import dev.engine.compress.listener.OnRenameListener
import dev.utils.LogPrintUtils
import kotlinx.coroutines.*
import top.zibin.luban.InputStreamProvider
import top.zibin.luban.Luban
import java.io.File
import java.io.FileNotFoundException

/**
 * detail: Luban Image Compress Config
 * @author Ttt
 */
open class LubanCompressConfig @JvmOverloads constructor(
    // 单位 KB 默认 100 kb 以下不压缩
    val ignoreSize: Int,
    // 是否保留透明通道
    val focusAlpha: Boolean = true,
    // 压缩图片存储路径
    val targetDir: String? = null
) : ICompressEngine.EngineConfig {

    // 压缩失败、异常是否结束压缩
    @Volatile
    private var mFailFinish = false

    constructor(targetDir: String?) : this(100, true, targetDir)

    constructor(
        ignoreSize: Int,
        targetDir: String?
    ) : this(ignoreSize, true, targetDir)

    // =

    /**
     * 压缩失败时是否结束批量压缩
     * @return `true` 结束压缩, `false` 继续压缩
     */
    open fun isFailFinish(): Boolean {
        return mFailFinish
    }

    /**
     * 设置压缩失败时是否结束批量压缩
     * <pre>
     *     每张图片失败时先回调 onError, 再判断是否继续压缩下一张图片
     * </pre>
     * @param failFinish 是否结束压缩
     * @return LubanCompressConfig
     */
    open fun setFailFinish(failFinish: Boolean): LubanCompressConfig {
        mFailFinish = failFinish
        return this
    }
}

/**
 * detail: Luban Image Compress Engine 实现
 * @author Ttt
 */
open class LubanEngineImpl : ICompressEngine<ICompressEngine.EngineConfig> {

    // 日志 TAG
    private val TAG = javaClass.simpleName

    // 图片压缩协程作用域
    private val mScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // =============
    // = 对外公开方法 =
    // =============

    /**
     * 压缩方法
     * @param data             待压缩图片
     * @param config           压缩配置参数 [LubanCompressConfig]
     * @param compressListener 压缩回调接口
     * @return `true` 已提交压缩任务, `false` 未提交压缩任务
     */
    override fun compress(
        data: Any?,
        config: ICompressEngine.EngineConfig?,
        compressListener: OnCompressListener?
    ): Boolean {
        return compress(data, config, null, null, compressListener)
    }

    /**
     * 压缩方法
     * @param data             待压缩图片
     * @param config           压缩配置参数 [LubanCompressConfig]
     * @param filter           开启压缩条件
     * @param renameListener   压缩前重命名接口
     * @param compressListener 压缩回调接口
     * @return `true` 已提交压缩任务, `false` 未提交压缩任务
     */
    override fun compress(
        data: Any?,
        config: ICompressEngine.EngineConfig?,
        filter: CompressFilter?,
        renameListener: OnRenameListener?,
        compressListener: OnCompressListener?
    ): Boolean {
        if (data == null) return false
        return compress(listOf(data), config, filter, renameListener, compressListener)
    }

    // =

    /**
     * 压缩方法
     * @param lists            待压缩图片集合
     * @param config           压缩配置参数 [LubanCompressConfig]
     * @param compressListener 压缩回调接口
     * @return `true` 已提交压缩任务, `false` 未提交压缩任务
     */
    override fun compress(
        lists: List<*>?,
        config: ICompressEngine.EngineConfig?,
        compressListener: OnCompressListener?
    ): Boolean {
        return compress(lists, config, null, null, compressListener)
    }

    /**
     * 压缩方法
     * @param lists            待压缩图片集合
     * @param config           压缩配置参数 [LubanCompressConfig]
     * @param filter           开启压缩条件
     * @param renameListener   压缩前重命名接口
     * @param compressListener 压缩回调接口
     * @return `true` 已提交压缩任务, `false` 未提交压缩任务
     */
    override fun compress(
        lists: List<*>?,
        config: ICompressEngine.EngineConfig?,
        filter: CompressFilter?,
        renameListener: OnRenameListener?,
        compressListener: OnCompressListener?
    ): Boolean {
        if (config !is LubanCompressConfig) return false
        if (lists == null || compressListener == null) return false
        var count = 0
        try {
            val context = DevUtils.getContext() ?: return false
            val sources = lists.mapNotNull(::prepareSource)
            count = sources.size
            if (count == 0) return false
            val initialFailFinish = config.isFailFinish()
            // 后台顺序压缩, 主线程回调
            mScope.launch {
                val fileMaps = linkedMapOf<Int, File?>()
                for ((index, source) in sources.withIndex()) {
                    val result = compressListener.compressItem(source, index, count) { data ->
                        compressImage(context, data, config, filter, renameListener)
                    }
                    fileMaps[index] = result.getOrNull()
                    val error = result.exceptionOrNull() ?: continue
                    compressListener.notifyError(error, index, count)
                    // 回调内可以修改失败处理方式, 读取异常时沿用提交时的设置
                    val failFinish = runCatching { config.isFailFinish() }
                        .getOrDefault(initialFailFinish)
                    if (failFinish) break
                }
                compressListener.notifyComplete(fileMaps, count)
            }
            return true
        } catch (e: Throwable) {
            mScope.launch { compressListener.notifyError(e, 0, count) }
            return false
        }
    }

    // ==========
    // = 内部方法 =
    // ==========

    /**
     * 筛选待压缩图片, 保留路径转换异常以便按图片索引回调
     * @param data 待压缩图片
     * @return 图片源或转换异常, 不支持的类型及空路径返回 null
     */
    private fun prepareSource(data: Any?): Result<Any>? {
        if (data is File || data is Uri || data is InputStreamProvider) {
            return Result.success(data)
        }
        if (data !is CharSequence) return null
        return try {
            val path = data.toString()
            if (path.isBlank()) null else Result.success(path)
        } catch (e: Throwable) {
            Result.failure(e)
        }
    }

    /**
     * 压缩单张图片并回调, 统一捕获压缩及回调异常
     * @param source   待压缩图片源
     * @param index    当前压缩索引
     * @param count    压缩总数
     * @param block    图片压缩方法
     * @return 当前图片压缩结果
     */
    private suspend fun OnCompressListener.compressItem(
        source: Result<Any>,
        index: Int,
        count: Int,
        block: suspend (Any) -> Result<File>
    ): Result<File> {
        try {
            withContext(Dispatchers.Main) { onStart(index, count) }
            val data = source.getOrElse { return Result.failure(it) }
            return block(data).onSuccess { file ->
                withContext(Dispatchers.Main) { onSuccess(file, index, count) }
            }
        } catch (e: Throwable) {
            return Result.failure(e)
        }
    }

    /**
     * 通知批量压缩完成
     * @param fileMaps 每个已处理索引对应的压缩结果
     * @param count    压缩总数
     */
    private suspend fun OnCompressListener.notifyComplete(
        fileMaps: Map<Int, File?>,
        count: Int
    ) {
        try {
            // 压缩成功后文件可能已被移走, 仅返回仍然存在的文件
            val files = fileMaps.values.mapNotNull { it?.takeIf(File::exists) }
            withContext(Dispatchers.Main) { onComplete(files, fileMaps, count) }
        } catch (e: Throwable) {
            notifyError(e, fileMaps.size - 1, count)
        }
    }

    /**
     * 通知压缩失败
     * @param error 异常信息
     * @param index 当前压缩索引
     * @param count 压缩总数
     */
    private suspend fun OnCompressListener.notifyError(
        error: Throwable,
        index: Int,
        count: Int
    ) {
        try {
            withContext(Dispatchers.Main) {
                onError(error, index, count)
            }
        } catch (e: Throwable) {
            // 失败回调及自定义日志接口都可能发生异常, 避免重复触发 onError
            runCatching { LogPrintUtils.eTag(TAG, e, "onError") }.getOrDefault(Unit)
        }
    }

    // ==========
    // = 图片压缩 =
    // ==========

    /**
     * 使用 Luban 压缩单张图片
     * @param context        全局上下文
     * @param data           待压缩图片
     * @param config         压缩配置参数
     * @param filter         开启压缩条件
     * @param renameListener 压缩前重命名接口
     * @return 压缩结果, 跳过压缩时返回原图
     */
    private fun compressImage(
        context: Context,
        data: Any,
        config: LubanCompressConfig,
        filter: CompressFilter?,
        renameListener: OnRenameListener?
    ): Result<File> {
        val builder = Luban.with(context)
        when (data) {
            is File -> builder.load(data)
            is Uri -> builder.load(data)
            is InputStreamProvider -> builder.load(data)
            is String -> builder.load(data)
        }
        if (renameListener != null) {
            builder.setRenameListener { path -> renameListener.rename(path) }
        }
        // 在后台逐张获取结果, 发生异常时按配置决定是否继续压缩
        val file = builder.ignoreBy(config.ignoreSize)
            .setFocusAlpha(config.focusAlpha)
            .setTargetDir(config.targetDir)
            .filter { path ->
                filter?.apply(path) ?: (!path.isNullOrEmpty() && !path.endsWith(".gif", true))
            }
            .get().firstOrNull() ?: return Result.failure(FileNotFoundException())
        if (!file.exists()) return Result.failure(FileNotFoundException(file.absolutePath))
        return Result.success(file)
    }
}