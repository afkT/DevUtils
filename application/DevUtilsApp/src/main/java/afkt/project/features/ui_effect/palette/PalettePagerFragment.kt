package afkt.project.features.ui_effect.palette

import afkt.project.R
import afkt.project.app.AppFragment
import afkt.project.app.AppViewModel
import afkt.project.databinding.FragmentUiEffectPalettePagerBinding
import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.lifecycleScope
import androidx.palette.graphics.Palette
import dev.base.simple.FragmentVMType
import dev.utils.DevFinal
import dev.utils.LogPrintUtils
import dev.utils.app.ResourceUtils
import dev.utils.app.helper.quick.QuickHelper
import dev.utils.app.image.ImageUtils
import dev.utils.common.ColorUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.lang.ref.WeakReference

class PaletteViewModel : AppViewModel() {

    val itemPosition = MutableLiveData<Int>()

    val paletteColor = MutableLiveData<Palette>()

    fun postItemPosition(value: Int) {
        itemPosition.value = value
    }

    fun postPalette(value: Palette) {
        paletteColor.value = value
    }
}

// =====================================
// = Palette 效果展示 ViewPager Fragment =
// =====================================

fun newPalettePagerFragment(position: Int) = PalettePagerFragment().apply {
    arguments = Bundle().apply {
        putInt(DevFinal.STR.POSITION, position)
    }
}

class PalettePagerFragment : AppFragment<FragmentUiEffectPalettePagerBinding, PaletteViewModel>(
    R.layout.fragment_ui_effect_palette_pager, vmType = FragmentVMType.APPLICATION
) {

    private var palette: Palette? = null

    private var position: Int = 0

    private var wallpaper: WeakReference<Bitmap>? = null

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)
        position = arguments?.getInt(DevFinal.STR.POSITION) ?: 1
        loadPalette()
    }

    // 不需要添加 TitleBar
    override fun isAddTitleBar(): Boolean = false

    // 不需要设置顶部状态栏、底部导航栏边距
    override fun isApplyWindowInsets(): Boolean = false

    override fun initObserve() {
        super.initObserve()
        viewModel.itemPosition.observe(this) { index ->
            if (index == position) {
                palette?.let { viewModel.postPalette(it) }
            }
        }
    }

    private fun loadPalette() {
        viewLifecycleOwner.lifecycleScope.launch {
            val bitmap: Bitmap
            val result: Palette
            try {
                bitmap = getBitmap() ?: return@launch
                result = palette ?: withContext(Dispatchers.Default) {
                    Palette.from(bitmap).generate()
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                LogPrintUtils.eTag("PalettePagerFragment", exception, "loadPalette")
                return@launch
            }

            palette = result
            refreshUI(bitmap)
        }
    }

    private suspend fun getBitmap(): Bitmap? {
        wallpaper?.get()?.let { return it }
        val rawId = ResourceUtils.getRawId("wallpaper_${position}")
        val bitmap = withContext(Dispatchers.IO) {
            ResourceUtils.openRawResource(rawId)?.use { ImageUtils.decodeStream(it) }
        } ?: return null
        wallpaper = WeakReference(bitmap)
        return bitmap
    }

    private fun refreshUI(bitmap: Bitmap) {
        palette?.let {
            if (position == viewModel.itemPosition.value) {
                viewModel.postPalette(it)
            }
            // 设置图片
            binding.vidBgIv.setImageBitmap(bitmap)

//            // 获取某种特性颜色的样品
//            it.vibrantSwatch?.run {
//                // 谷歌推荐 : 图片的整体的颜色 rgb 的混合值 ( 主色调 )
//                val rgb: Int = rgb
//                // 谷歌推荐 : 图片中间的文字颜色
//                val bodyTextColor: Int = bodyTextColor
//                // 谷歌推荐 : 作为标题的颜色 ( 有一定的和图片的对比度的颜色值 )
//                val titleTextColor: Int = titleTextColor
//                // 颜色向量
//                val hsl: FloatArray = hsl
//                // 分析该颜色在图片中所占的像素多少值
//                val population: Int = population
//            }

            // 获取最活跃的颜色信息 ( 也可以说整个图片出现最多的颜色 )
            it.vibrantSwatch?.run {
                QuickHelper.get(binding.vidTv1)
                    .setBackgroundColor(rgb)
                    .setText(ColorUtils.intToRgbString(rgb).uppercase())
                    .setTextColors(bodyTextColor)
            }
            // 获取活跃明亮的颜色信息
            it.lightVibrantSwatch?.run {
                QuickHelper.get(binding.vidTv2)
                    .setBackgroundColor(rgb)
                    .setText(ColorUtils.intToRgbString(rgb).uppercase())
                    .setTextColors(bodyTextColor)
            }
            // 获取活跃深色的颜色信息
            it.darkVibrantSwatch?.run {
                QuickHelper.get(binding.vidTv3)
                    .setBackgroundColor(rgb)
                    .setText(ColorUtils.intToRgbString(rgb).uppercase())
                    .setTextColors(bodyTextColor)
            }
            // 获取柔和的颜色信息
            it.mutedSwatch?.run {
                QuickHelper.get(binding.vidTv4)
                    .setBackgroundColor(rgb)
                    .setText(ColorUtils.intToRgbString(rgb).uppercase())
                    .setTextColors(bodyTextColor)
            }
            // 获取柔和明亮的颜色信息
            it.lightMutedSwatch?.run {
                QuickHelper.get(binding.vidTv5)
                    .setBackgroundColor(rgb)
                    .setText(ColorUtils.intToRgbString(rgb).uppercase())
                    .setTextColors(bodyTextColor)
            }
            // 获取柔和深色的颜色信息
            it.darkMutedSwatch?.run {
                QuickHelper.get(binding.vidTv6)
                    .setBackgroundColor(rgb)
                    .setText(ColorUtils.intToRgbString(rgb).uppercase())
                    .setTextColors(bodyTextColor)
            }
        }
    }
}