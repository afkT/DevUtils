package afkt.project.features.dev_engine

import afkt.project.BR
import afkt.project.R
import afkt.project.app.AppFragment
import afkt.project.app.AppViewModel
import afkt.project.databinding.FragmentDevEngineImageCompressBinding
import android.graphics.BitmapFactory
import android.view.View
import dev.engine.compress.listener.OnCompressListener
import dev.engine.core.compress.CompressConfig
import dev.engine.extensions.compress.compress_list
import dev.engine.extensions.toast.toast_showShort
import dev.utils.app.PathUtils
import dev.utils.app.image.ImageUtils
import dev.utils.common.FileUtils
import java.io.File

/**
 * detail: Image Compress Engine 图片压缩
 * @author Ttt
 */
class ImageCompressFragment :
    AppFragment<FragmentDevEngineImageCompressBinding, ImageCompressViewModel>(
        R.layout.fragment_dev_engine_image_compress, BR.viewModel
    )

/**
 * detail: Image Compress Engine 图片压缩 ViewModel
 * @author Ttt
 */
class ImageCompressViewModel : AppViewModel() {

    val clickCompress = View.OnClickListener { view ->
        val context = view.context
        // 通过资源生成待压缩源文件
        val bitmap = BitmapFactory.decodeResource(view.resources, R.mipmap.icon_launcher)
        val srcFile = PathUtils.getAppExternal().getAppCacheDir("dev_engine_compress_src.jpg")
        ImageUtils.saveBitmapToSDCardJPEG(bitmap, srcFile.absolutePath)
        // 压缩输出目录
        val targetDir = PathUtils.getAppExternal().getAppCacheDir("dev_engine_compress_out")
        FileUtils.createFolder(targetDir.absolutePath)

        val result = listOf(srcFile).compress_list(
            
            // ==============
            // = 扩展参数示例 =
            // ==============

            // 任选一段替换下方的 config 参数, ignoreSize 设为 0 让小图也参与压缩
            // 示例需导入 android.graphics.Bitmap 和 kotlinx.coroutines.Dispatchers

            // 方式一、默认保留原图尺寸, 仅设置压缩质量
            // config = CompressConfig(100, targetDir.absolutePath).setQuality(60),

            // 方式二、按每张原图的比例自动缩放, 无需传入参考宽高
            /*
            config = CompressConfig(100, targetDir.absolutePath)
                .setQuality(60)
                .setHasResolution(true) // 采样总开关, 默认 false, 关闭时始终保留原尺寸
                .setAutoResolution(true, scale = 1F), // 自动计算采样倍数, 默认关闭
            */
            // 例如 1920 x 1200 自动采样为 960 x 600
            // setAutoResolution(true, scale = 0.5F) 进一步缩小为 480 x 300, 放大时最多恢复到原尺寸
            // setAutoResolution(false) 切回手动模式, 需通过 setResolution 指定参考宽高

            // 方式三、手动指定采样参考宽高及其他参数
            /*
            config = CompressConfig(0, targetDir.absolutePath)
                .setFailFinish(true) // 批量压缩失败时结束, 默认 false 继续下一张
                .setResolution(width = 1080, height = 1920) // 开启采样并指定参考宽高 ( px ), 默认不采样
                .setQuality(80) // 压缩质量 ( 0 - 100 ), 默认 80, PNG 会忽略该值
                .setFormat(Bitmap.CompressFormat.JPEG) // JPEG 不保留透明通道, 传入 null 恢复自动选择
                .setSize(
                    maxFileSize = 500L * 1024, // 目标大小 500 KB, 单位 Byte
                    stepSize = 5, // 从当前质量递减, 如 80、75、70
                    maxIteration = 10, // 最大追加压缩次数, 达到上限后可能仍超出目标大小
                    minQuality = 30 // 最低压缩质量
                )
                .setDestination(File(targetDir, "result.jpg")) // 仅单张图片可指定目标文件
                .setCoroutineContext(Dispatchers.IO), // 压缩协程上下文
            */

            // 方式四、自定义 Compressor 约束, 需额外导入 id.zelory.compressor.constraint.*
            // 替代内置的采样、质量和格式配置, 外层的 setSize、setDestination 仍生效
            /*
            config = CompressConfig(0, targetDir.absolutePath)
                .setCompressionPatch {
                    // 文件名转小写, 实现见下方 MyLowerCaseNameConstraint 示例
                    // constraint(MyLowerCaseNameConstraint())
                    // 按文件后缀选择格式, 由 Compressor 处理 EXIF 方向
                    quality(80)
                    // 以下约束按需使用, resolution 和 default 会开启采样
                    // resolution(width = 1080, height = 1920)
                    // format(Bitmap.CompressFormat.WEBP)
                    // 同时设置采样、格式和质量时, 用 default 替换以上约束
                    // default(1080, 1920, Bitmap.CompressFormat.WEBP, 80)
                    // size(maxFileSize = 500L * 1024, stepSize = 5, maxIteration = 10)
                    // destination(File(targetDir, "result.jpg")) // 后缀与输出格式一致
                },
            */
            // 默认跳过 100 KB 及以下的图片、GIF 和动态 WebP, JPEG 按原尺寸以质量 80 压缩
            // 原尺寸 PNG 保留原图内容, 需要有损压缩并保留透明通道可指定 WebP 格式
            config = CompressConfig(100, targetDir.absolutePath),
            compressListener = object : OnCompressListener {
                override fun onStart(
                    index: Int,
                    count: Int
                ) {
                }

                override fun onSuccess(
                    file: File?,
                    index: Int,
                    count: Int
                ) {
                }

                override fun onError(
                    error: Throwable?,
                    index: Int,
                    count: Int
                ) {
                    "压缩失败: ${error?.message}".toast_showShort()
                }

                override fun onComplete(
                    lists: MutableList<File>?,
                    maps: MutableMap<Int, File>?,
                    count: Int
                ) {
                    "压缩完成, 共 ${lists?.size ?: 0} 张".toast_showShort()
                }
            }
        )
        if (!result) "压缩启动失败".toast_showShort()
    }

    // 自定义压缩约束示例, 需导入 id.zelory.compressor.constraint.Constraint
    // 例如 IMG_2026.JPG 转为 img_2026.jpg, 指定 destination 时最终文件名以目标文件为准
    /*
    private class MyLowerCaseNameConstraint : Constraint {

        /**
         * 判断文件名是否已转为小写, 数字、下划线及扩展名分隔符不影响判断
         * @param imageFile 待压缩图片文件
         * @return `true` 已满足约束, `false` 需要转换
         */
        override fun isSatisfied(imageFile: File): Boolean {
            return imageFile.name == imageFile.name.lowercase()
        }

        /**
         * 将 Compressor 缓存文件的文件名转为小写
         * @param imageFile 待压缩图片文件
         * @return 转换后的图片文件
         */
        override fun satisfy(imageFile: File): File {
            val target = File(imageFile.parentFile, imageFile.name.lowercase())
            if (imageFile.renameTo(target)) return target
            // 重命名失败时尝试复制, 复制异常由压缩引擎捕获并回调 onError
            return imageFile.copyTo(target)
        }
    }
    */
}