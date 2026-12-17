package dev.engine.core.compress

import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.core.net.toUri
import androidx.exifinterface.media.ExifInterface
import com.bumptech.glide.load.ImageHeaderParser
import com.bumptech.glide.load.resource.bitmap.DefaultImageHeaderParser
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
import id.zelory.compressor.constraint.Constraint
import id.zelory.compressor.constraint.SizeConstraint
import id.zelory.compressor.constraint.destination
import id.zelory.compressor.decodeSampledBitmapFromFile
import id.zelory.compressor.overWrite
import kotlinx.coroutines.*
import top.zibin.luban.InputStreamProvider
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.io.InputStream
import java.util.*
import kotlin.coroutines.CoroutineContext
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * detail: Compressor Image Compress Config
 * @author Ttt
 */
open class CompressConfig @JvmOverloads constructor(
    // 默认跳过 100 KB 及以下的图片, 设为 0 取消大小过滤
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

    // 分辨率采样总开关, 默认保留原图尺寸
    var hasResolution: Boolean = false
        private set

    // 是否按每张原图的宽高自动计算采样倍数
    var autoResolution: Boolean = false
        private set

    // 自动计算后的等比缩放系数, 最大保留原图尺寸
    var autoResolutionScale: Float = 1F
        private set

    // 采样参考宽、高 ( 单位 px )
    var width: Int = 0
        private set
    var height: Int = 0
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

    // 最大追加压缩次数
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
     * 设置是否开启分辨率采样
     * <pre>
     *     关闭时保留原图尺寸, 不清除自动采样和手动参考宽高的设置
     *     开启时优先使用 [setAutoResolution] 指定的自动模式, 否则使用 [setResolution] 的参考宽高
     * </pre>
     * @param hasResolution `true` 开启采样, `false` 保留原图尺寸
     * @return CompressConfig
     */
    open fun setHasResolution(hasResolution: Boolean): CompressConfig {
        this.hasResolution = hasResolution
        return this
    }

    /**
     * 设置是否自动计算图片分辨率
     * <pre>
     *     仅在 [hasResolution] 为 true 时生效, 无需指定宽高
     *     参照 Luban 按原图长短边计算采样倍数, 再按 scale 等比缩放, 不放大到原图尺寸以上
     *     例如 1920 x 1200 自动采样为 960 x 600, scale 为 0.5F 时输出 480 x 300
     * </pre>
     * @param autoResolution `true` 自动计算, `false` 使用手动参考宽高
     * @param scale          相对于自动计算结果的缩放系数, 必须为大于 0 的有限值, 默认 1F
     * @return CompressConfig
     */
    @JvmOverloads
    open fun setAutoResolution(
        autoResolution: Boolean,
        scale: Float = 1F
    ): CompressConfig {
        this.autoResolution = autoResolution
        this.autoResolutionScale = scale
        return this
    }

    /**
     * 设置图片采样参考宽高并开启分辨率采样
     * <pre>
     *     手动模式按参考宽高计算采样倍数, 不强制缩放到指定尺寸
     *     开启自动模式时忽略参考宽高, 关闭自动模式后恢复使用
     * </pre>
     * @param width  参考宽度 ( 单位 px, 大于 0 )
     * @param height 参考高度 ( 单位 px, 大于 0 )
     * @return CompressConfig
     */
    open fun setResolution(
        width: Int,
        height: Int
    ): CompressConfig {
        this.width = width
        this.height = height
        hasResolution = true
        return this
    }

    /**
     * 设置图片压缩质量
     * @param quality 压缩质量 ( 0 - 100 ), 默认 80, PNG 无损编码会忽略该值
     * @return CompressConfig
     */
    open fun setQuality(quality: Int): CompressConfig {
        this.quality = quality
        return this
    }

    /**
     * 设置图片压缩格式
     * <pre>
     *     默认保留 JPEG、PNG、WebP 格式, 其他类型回退到 PNG
     *     关闭 focusAlpha 时默认输出 JPEG, 显式指定的格式优先
     *     PNG 保持原尺寸和格式时直接保留原图内容, 需要有损压缩可指定 WebP
     * </pre>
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
     *     默认不限制文件大小, 设置后仅在压缩结果超出目标大小时追加质量压缩
     *     内置压缩从当前质量按步长递减, PNG 和无损 WebP 不重复编码
     *     达到最低质量或最大压缩次数时返回最后一次压缩的文件, 结果可能大于目标大小
     *     使用自定义约束时, 追加压缩沿用 Compressor 的 SizeConstraint
     * </pre>
     * @param maxFileSize  目标文件大小 ( 单位 Byte ), 传入 null 取消限制
     * @param stepSize     每次递减的压缩质量
     * @param maxIteration 最大追加压缩次数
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
     *     需要保留原图尺寸时, 不要在自定义约束中调用 `default` 或 `resolution`
     *     自定义约束自行处理图片方向和动图, quality 会根据文件后缀选择编码格式
     *     可组合使用 `default`、`resolution`、`quality`、`format`、`size`、
     *     `destination` 及 `constraint` 添加自定义约束
     *     额外设置的大小限制、目标文件会在自定义约束之后生效
     *     自定义约束处理完成后, isSatisfied 需返回 true
     *
     *     setCompressionPatch {
     *         constraint(MyLowerCaseNameConstraint())
     *         quality(80)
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
        if (!accepted || (config.ignoreSize > 0 && file.length() <= config.ignoreSize * 1024L)) {
            return false
        }
        // 自定义约束由调用方处理, 内置压缩避免将动图解码为单帧
        if (config.compressionPatch != null) return true
        return when (type) {
            ImageType.TYPE_GIF -> false
            ImageType.TYPE_WEBP -> file.inputStream().use {
                DefaultImageHeaderParser().getType(it) != ImageHeaderParser.ImageType.ANIMATED_WEBP
            }

            else -> true
        }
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
            if (hasResolution && autoResolution) {
                if (!autoResolutionScale.isFinite() || autoResolutionScale <= 0F) {
                    return IllegalArgumentException("Invalid auto resolution scale: $autoResolutionScale")
                }
            } else if (hasResolution && (width <= 0 || height <= 0)) {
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
            // 自定义约束可能改变格式和质量, 由 Compressor 继续处理大小限制
            config.maxFileSize?.let { size ->
                constraint(
                    SizeConstraint(size, config.stepSize, config.maxIteration, config.minQuality)
                )
            }
        } else {
            // 优先使用指定格式, 默认根据图片内容保留 JPEG、PNG 和 WebP 格式
            @Suppress("DEPRECATION")
            val format = config.format ?: when {
                !config.focusAlpha || type == ImageType.TYPE_JPG -> Bitmap.CompressFormat.JPEG
                type == ImageType.TYPE_WEBP -> Bitmap.CompressFormat.WEBP
                else -> Bitmap.CompressFormat.PNG
            }
            // PNG 忽略质量参数, 无需采样或转格式时直接使用 Compressor 的缓存副本
            val keepPng = type == ImageType.TYPE_PNG && format == Bitmap.CompressFormat.PNG
            if (config.hasResolution || !keepPng) {
                constraint(ImageConstraint(config, format))
            }
        }
        if (target != null) destination(target)
    }

    /**
     * detail: 图片质量压缩约束
     * <pre>
     *     每张图片单独计算采样倍数, 不修改批量压缩共用的配置
     *     按图片内容选择编码格式, 避免无后缀的输入流丢失透明通道
     * </pre>
     * @author Ttt
     */
    private class ImageConstraint(
        private val config: CompressConfig,
        private val format: Bitmap.CompressFormat
    ) : Constraint {

        private var isResolved = false

        /**
         * 判断图片是否已完成质量压缩
         * @param imageFile 待压缩图片文件
         * @return `true` 已完成压缩, `false` 需要压缩
         */
        override fun isSatisfied(imageFile: File): Boolean {
            return isResolved
        }

        /**
         * 解码并压缩 Compressor 缓存文件
         * @param imageFile 待压缩图片文件
         * @return 压缩结果文件
         */
        override fun satisfy(imageFile: File): File {
            // 保留 EXIF 方向标记, 不旋转像素, 避免宽高互换
            val orientation = ExifInterface(imageFile).getAttributeInt(
                ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_UNDEFINED
            )
            val bitmap = when {
                !config.hasResolution -> BitmapFactory.decodeFile(imageFile.absolutePath)
                config.autoResolution -> decodeAutoBitmap(imageFile)
                else -> decodeSampledBitmapFromFile(imageFile, config.width, config.height)
            }
            checkNotNull(bitmap) { "Cannot decode ${imageFile.name}" }
            try {
                val result = encode(imageFile, bitmap, orientation)
                isResolved = true
                return result
            } finally {
                bitmap.recycle()
            }
        }

        /**
         * 按原图比例自动采样并缩放
         * @param imageFile 待压缩图片文件
         * @return 缩放后的图片, 解码失败返回 null
         */
        private fun decodeAutoBitmap(imageFile: File): Bitmap? {
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(imageFile.absolutePath, options)
            val width = options.outWidth
            val height = options.outHeight
            if (width <= 0 || height <= 0) return null

            // 使用同一倍数计算宽高, 奇数边长仅在选择采样倍数时补齐
            val sample = calculateSampleSize(width, height)
            val divisor = (sample / config.autoResolutionScale.toDouble()).coerceAtLeast(1.0)
            val targetWidth = (width / divisor).roundToInt().coerceAtLeast(1)
            val targetHeight = (height / divisor).roundToInt().coerceAtLeast(1)

            // 优先在解码时采样, 实际解码尺寸与目标不一致时再等比缩放
            options.inJustDecodeBounds = false
            options.inSampleSize = divisor.toInt().coerceAtMost(maxOf(width, height))
            val bitmap = BitmapFactory.decodeFile(imageFile.absolutePath, options) ?: return null
            if (bitmap.width == targetWidth && bitmap.height == targetHeight) return bitmap
            try {
                return Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true)
            } finally {
                bitmap.recycle()
            }
        }

        /**
         * 参照 Luban 1.1.8 Engine.computeSize 计算采样倍数
         * @param width  原图宽度 ( 单位 px )
         * @param height 原图高度 ( 单位 px )
         * @return 采样倍数, 1 表示保留原尺寸
         */
        private fun calculateSampleSize(
            width: Int,
            height: Int
        ): Int {
            val longSide = maxOf(width, height).let { it + it % 2 }
            val shortSide = minOf(width, height).let { it + it % 2 }
            val ratio = shortSide.toFloat() / longSide
            return when {
                ratio <= 0.5F -> ceil(longSide / (1280.0 / ratio)).toInt()
                ratio <= 0.5625F -> (longSide / 1280).coerceAtLeast(1)
                longSide < 1664 -> 1
                longSide < 4990 -> 2
                longSide in 4991..10239 -> 4
                // Luban 在长边恰好为 4990 或达到 10240 时按长边计算
                else -> longSide / 1280
            }
        }

        /**
         * 按指定质量编码, 超出目标大小时使用同一张 Bitmap 逐步降低质量
         * @param imageFile   Compressor 缓存文件
         * @param bitmap      待编码图片
         * @param orientation 原图 EXIF 方向
         * @return 压缩结果文件
         */
        private fun encode(
            imageFile: File,
            bitmap: Bitmap,
            orientation: Int
        ): File {
            val lossless = format == Bitmap.CompressFormat.PNG ||
                    (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                            format == Bitmap.CompressFormat.WEBP_LOSSLESS)
            val limit = config.maxFileSize
            val retries = if (lossless || limit == null) 0 else config.maxIteration
            val keepOrientation = orientation in
                    ExifInterface.ORIENTATION_FLIP_HORIZONTAL..ExifInterface.ORIENTATION_ROTATE_270
            var result = imageFile
            var quality = config.quality
            for (iteration in 0..retries) {
                if (iteration > 0) {
                    quality = (quality - config.stepSize).coerceAtLeast(config.minQuality)
                }
                result = overWrite(result, bitmap, format, quality)
                // 只写入旋转、镜像标记, 文件大小统计包含方向信息
                if (keepOrientation) {
                    ExifInterface(result).apply {
                        setAttribute(ExifInterface.TAG_ORIENTATION, orientation.toString())
                        saveAttributes()
                    }
                }
                if (limit == null || result.length() <= limit || quality <= config.minQuality) break
            }
            return result
        }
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