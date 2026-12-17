package dev.engine.core.compress

import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.net.Uri
import androidx.core.net.toUri
import dev.DevUtils
import dev.engine.compress.ICompressEngine
import dev.engine.compress.listener.CompressFilter
import dev.engine.compress.listener.OnCompressListener
import dev.engine.compress.listener.OnRenameListener
import dev.utils.LogPrintUtils
import dev.utils.app.PathUtils
import dev.utils.app.image.ImageUtils
import dev.utils.app.image.ImageUtils.ImageType
import id.zelory.compressor.Compressor
import id.zelory.compressor.constraint.Compression
import id.zelory.compressor.constraint.SizeConstraint
import id.zelory.compressor.constraint.default
import id.zelory.compressor.constraint.destination
import kotlinx.coroutines.*
import top.zibin.luban.InputStreamProvider
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.io.InputStream
import java.util.*
import kotlin.coroutines.CoroutineContext

/**
 * detail: Compressor Image Compress Config
 * @author Ttt
 */
open class CompressConfig @JvmOverloads constructor(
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
     * @return CompressConfig
     */
    open fun setFailFinish(failFinish: Boolean): CompressConfig {
        mFailFinish = failFinish
        return this
    }

    // ==========
    // = 扩展参数 =
    // ==========

    // Compressor 图片压缩 https://github.com/zetbaitsu/Compressor

    // 采样参考宽、高 ( 单位 px )
    var width: Int = 612
        private set
    var height: Int = 816
        private set

    // 图片压缩质量 ( 0 - 100 )
    var quality: Int = 80
        private set

    // 图片压缩格式, 未设置时根据原图类型、focusAlpha 选择
    var format: Bitmap.CompressFormat? = null
        private set

    // 目标文件大小 ( 单位 Byte ), 未设置时不限制
    var maxFileSize: Long? = null
        private set

    // 每次递减的压缩质量
    var stepSize: Int = 10
        private set

    // 最大压缩次数
    var maxIteration: Int = 10
        private set

    // 最低压缩质量
    var minQuality: Int = 10
        private set

    // 指定单张图片压缩结果文件, 优先于 targetDir 和重命名回调
    var destination: File? = null
        private set

    // Compressor 压缩协程上下文
    var coroutineContext: CoroutineContext = Dispatchers.IO
        private set

    // 自定义压缩约束
    var compressionPatch: (Compression.() -> Unit)? = null
        private set

    // =

    /**
     * 设置图片压缩分辨率
     * @param width  参考宽度 ( 单位 px )
     * @param height 参考高度 ( 单位 px )
     * @return CompressConfig
     */
    open fun setResolution(
        width: Int,
        height: Int
    ): CompressConfig {
        this.width = width
        this.height = height
        return this
    }

    /**
     * 设置图片压缩质量
     * @param quality 压缩质量 ( 0 - 100 )
     * @return CompressConfig
     */
    open fun setQuality(quality: Int): CompressConfig {
        this.quality = quality
        return this
    }

    /**
     * 设置图片压缩格式
     * @param format 压缩格式, 传入 null 恢复默认选择
     * @return CompressConfig
     */
    open fun setFormat(format: Bitmap.CompressFormat?): CompressConfig {
        this.format = format
        return this
    }

    /**
     * 设置图片压缩大小限制
     * <pre>
     *     达到最大压缩次数时返回最后一次压缩的文件, 结果可能大于目标大小
     * </pre>
     * @param maxFileSize  目标文件大小 ( 单位 Byte ), 传入 null 取消限制
     * @param stepSize     每次递减的压缩质量
     * @param maxIteration 最大压缩次数
     * @param minQuality   最低压缩质量
     * @return CompressConfig
     */
    @JvmOverloads
    open fun setSize(
        maxFileSize: Long?,
        stepSize: Int = 10,
        maxIteration: Int = 10,
        minQuality: Int = 10
    ): CompressConfig {
        this.maxFileSize = maxFileSize
        this.stepSize = stepSize
        this.maxIteration = maxIteration
        this.minQuality = minQuality
        return this
    }

    /**
     * 设置单张图片压缩结果文件
     * <pre>
     *     批量压缩时指定同一目标文件会触发失败回调, 可使用 targetDir 和重命名回调
     * </pre>
     * @param destination 目标文件, 传入 null 取消指定
     * @return CompressConfig
     */
    open fun setDestination(destination: File?): CompressConfig {
        this.destination = destination
        return this
    }

    /**
     * 设置 Compressor 压缩协程上下文
     * @param coroutineContext 压缩协程上下文, 默认使用 [Dispatchers.IO]
     * @return CompressConfig
     */
    open fun setCoroutineContext(coroutineContext: CoroutineContext): CompressConfig {
        this.coroutineContext = coroutineContext
        return this
    }

    /**
     * 设置 Compressor 自定义压缩约束
     * <pre>
     *     每张图片单独执行, 替代默认的分辨率、质量和格式配置
     *     可组合使用 `default`、`resolution`、`quality`、`format`、`size`、
     *     `destination` 及 `constraint` 添加自定义约束
     *     额外设置的大小限制、目标文件会在自定义约束之后生效
     *     自定义约束处理完成后, isSatisfied 需返回 true
     *
     *     setCompressionPatch {
     *         constraint(MyLowerCaseNameConstraint())
     *         quality(80)
     *         format(Bitmap.CompressFormat.WEBP)
     *     }
     * </pre>
     * @param compressionPatch 自定义压缩配置, 传入 null 恢复默认配置
     * @return CompressConfig
     */
    open fun setCompressionPatch(compressionPatch: (Compression.() -> Unit)?): CompressConfig {
        this.compressionPatch = compressionPatch
        return this
    }
}

/**
 * detail: Compressor Image Compress Engine 实现
 * @author Ttt
 */
open class CompressorEngineImpl : ICompressEngine<ICompressEngine.EngineConfig> {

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
     * @param config           压缩配置参数 [CompressConfig]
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
     * @param config           压缩配置参数 [CompressConfig]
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
     * @param config           压缩配置参数 [CompressConfig]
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
     * @param config           压缩配置参数 [CompressConfig]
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
        if (config !is CompressConfig) return false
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
                        compressImage(context, data, config, filter, renameListener, count)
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
            val files = fileMaps.values.filterNotNull()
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
     * 使用 Compressor 压缩单张图片
     * @param context        全局上下文
     * @param data           待压缩图片
     * @param config         压缩配置参数
     * @param filter         开启压缩条件
     * @param renameListener 压缩前重命名接口
     * @param count          压缩总数
     * @return 压缩结果, 跳过压缩时返回原图
     */
    private suspend fun compressImage(
        context: Context,
        data: Any,
        config: CompressConfig,
        filter: CompressFilter?,
        renameListener: OnRenameListener?,
        count: Int
    ): Result<File> {
        val source = getSource(context, data)
        try {
            val file = source.readFile()
                ?: return Result.failure(FileNotFoundException(source.path))
            val type = ImageUtils.getImageType(file)
            if (!source.needCompress(file, type, config, filter)) {
                // 输入流没有可直接返回的原文件, 保留未压缩的图片
                if (source.open == null) return Result.success(file)
                return source.saveResult(file, source.cacheDir)
            }
            config.getConfigError(count)?.let { return Result.failure(it) }
            val dir = config.targetDir?.takeIf { it.isNotBlank() }?.let { File(it) }
                ?: source.cacheDir
            val target = source.getTarget(dir, config.destination, renameListener)
                .getOrElse { return Result.failure(it) }

            // 无后缀时先复制到临时文件, 避免库转换格式时误截取含点的目录名
            val input = if (file.extension.isEmpty()) file.copyTo(source.temp) else file
            val result = Compressor.compress(source.cacheContext, input, config.coroutineContext) {
                applyConfig(config, type, target)
            }
            return source.saveResult(result, dir)
        } finally {
            source.workDir.deleteRecursively()
        }
    }

    /**
     * 判断图片是否需要压缩
     * @param file   待压缩图片文件
     * @param type   原图类型
     * @param config 压缩配置参数
     * @param filter 开启压缩条件
     * @return `true` 需要压缩, `false` 保留原图
     */
    private fun Source.needCompress(
        file: File,
        type: ImageType?,
        config: CompressConfig,
        filter: CompressFilter?
    ): Boolean {
        val accepted = filter?.apply(path)
            ?: (!path.endsWith(".gif", true) && type != ImageType.TYPE_GIF)
        return accepted && (config.ignoreSize <= 0 || file.length() > config.ignoreSize * 1024L)
    }

    /**
     * 检查 Compressor 压缩参数
     * @param count 压缩总数
     * @return 参数异常信息, 配置有效时返回 null
     */
    private fun CompressConfig.getConfigError(count: Int): IllegalArgumentException? {
        if (count > 1 && destination != null) {
            return IllegalArgumentException("Use targetDir for multiple images")
        }
        if (compressionPatch == null) {
            if (width <= 0 || height <= 0) {
                return IllegalArgumentException("Invalid resolution: $width x $height")
            }
            if (quality !in 0..100) return IllegalArgumentException("Invalid quality: $quality")
        }
        val size = maxFileSize ?: return null
        if (size <= 0 || stepSize !in 1..100 || maxIteration <= 0 || minQuality !in 0..100) {
            return IllegalArgumentException("Invalid size constraint")
        }
        return null
    }

    /**
     * 设置 Compressor 压缩约束
     * @param config 图片压缩配置
     * @param type   原图类型
     * @param target 指定压缩结果文件
     */
    private fun Compression.applyConfig(
        config: CompressConfig,
        type: ImageType?,
        target: File?
    ) {
        val patch = config.compressionPatch
        if (patch != null) {
            patch()
        } else {
            // JPEG 不含透明通道, 其余图片按配置选择是否保留透明通道
            val format = config.format ?: if (config.focusAlpha && type != ImageType.TYPE_JPG) {
                Bitmap.CompressFormat.PNG
            } else {
                Bitmap.CompressFormat.JPEG
            }
            default(config.width, config.height, format, config.quality)
        }
        // 每张图片单独创建大小约束, 避免共用压缩次数
        config.maxFileSize?.let { size ->
            constraint(
                SizeConstraint(size, config.stepSize, config.maxIteration, config.minQuality)
            )
        }
        if (target != null) destination(target)
    }

    // ==========
    // = 图片文件 =
    // ==========

    /**
     * detail: 待压缩图片源
     * @author Ttt
     */
    private class Source(
        context: Context,
        // 原图路径, 用于过滤、重命名
        val path: String,
        // 非本地文件通过输入流读取
        val open: (() -> InputStream?)? = null
    ) {
        val original = File(path)
        val id = UUID.randomUUID().toString()
        val cacheDir = PathUtils.getInternal().getAppCacheDir("compressor")
        val workDir = File(cacheDir, id)
        val temp = File(workDir, if (original.extension.isEmpty()) "source.tmp" else original.name)

        // Compressor 按原文件名写入缓存, 单独创建目录避免同名图片相互覆盖
        val cacheContext = object : ContextWrapper(context) {
            override fun getCacheDir(): File = workDir
        }
    }

    /**
     * 获取待压缩图片源
     * @param context 全局上下文
     * @param data    待压缩图片
     * @return 图片源
     */
    private fun getSource(
        context: Context,
        data: Any
    ): Source {
        when (data) {
            is File -> return Source(context, data.absolutePath)
            is Uri -> {
                val path = data.path ?: data.toString()
                if (data.scheme == null || data.scheme == "file") return Source(context, path)
                return Source(context, path) { context.contentResolver.openInputStream(data) }
            }

            is InputStreamProvider -> return Source(context, data.path.orEmpty()) { data.open() }
        }
        val path = data.toString()
        if (path.startsWith("content://") || path.startsWith("file://")) {
            return getSource(context, path.toUri())
        }
        return Source(context, path)
    }

    /**
     * 读取图片文件, 将非本地输入流保存到临时目录
     * @return 待压缩图片文件, 文件不存在或输入流为空时返回 null
     */
    private fun Source.readFile(): File? {
        if (open == null) return original.takeIf { it.isFile }
        workDir.mkdirs()
        val input = open.invoke() ?: return null
        input.use { stream ->
            temp.outputStream().use { stream.copyTo(it) }
        }
        return temp
    }

    /**
     * 获取并校验指定的压缩结果文件
     * @param dir            图片存储目录
     * @param destination    指定压缩结果文件
     * @param renameListener 压缩前重命名接口
     * @return 目标文件校验结果, 未指定文件时由引擎自动命名
     */
    private fun Source.getTarget(
        dir: File,
        destination: File?,
        renameListener: OnRenameListener?
    ): Result<File?> {
        val target = destination ?: renameListener?.rename(path)?.let { name ->
            if (name.isBlank()) return@let null
            if (File(name).name != name || name == "." || name == "..") {
                return Result.failure(IllegalArgumentException("Invalid file name: $name"))
            }
            File(dir, name)
        }
        if (target == null) return Result.success(null)
        if (target.isDirectory || target.canonicalFile == original.canonicalFile) {
            return Result.failure(IOException("Cannot overwrite $target"))
        }
        return Result.success(target)
    }

    /**
     * 保存压缩结果, 自定义约束已指定输出文件时直接返回
     * @param result 压缩结果文件
     * @param dir    图片存储目录
     * @return 图片文件保存结果
     */
    private fun Source.saveResult(
        result: File,
        dir: File
    ): Result<File> {
        if (!result.isFile || result.length() == 0L) {
            return Result.failure(FileNotFoundException(result.path))
        }
        if (!result.canonicalFile.startsWith(workDir.canonicalFile)) {
            return Result.success(result)
        }
        dir.mkdirs()
        // 保留自定义约束修改的文件名, 并发处理同名图片时避免覆盖
        val renamed = File(dir, result.name)
        val output = if (result.nameWithoutExtension != temp.nameWithoutExtension &&
            renamed.createNewFile()
        ) {
            renamed
        } else {
            val suffix = ImageUtils.getImageType(result)?.value ?: result.extension
            File(dir, "$id.$suffix")
        }
        return runCatching {
            // 跨存储目录无法直接移动时复制文件
            if (!result.renameTo(output)) {
                result.inputStream().use { stream ->
                    output.outputStream().use { stream.copyTo(it) }
                }
            }
            output
        }.onFailure { output.delete() }
    }
}