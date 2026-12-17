package dev.engine

import android.content.Context
import com.scwang.smart.refresh.footer.ClassicsFooter
import com.scwang.smart.refresh.header.ClassicsHeader
import com.scwang.smart.refresh.layout.SmartRefreshLayout
import com.tencent.mmkv.MMKV
import dev.DevUtils
import dev.engine.analytics.DevAnalyticsEngine
import dev.engine.analytics.IAnalyticsEngine
import dev.engine.barcode.DevBarCodeEngine
import dev.engine.barcode.IBarCodeEngine
import dev.engine.cache.DevCacheEngine
import dev.engine.cache.ICacheEngine
import dev.engine.compress.DevCompressEngine
import dev.engine.compress.ICompressEngine
import dev.engine.core.barcode.BarCodeConfig
import dev.engine.core.barcode.ZXingEngineImpl
import dev.engine.core.cache.CacheConfig
import dev.engine.core.cache.DevCacheEngineImpl
import dev.engine.core.compress.CompressorEngineImpl
import dev.engine.core.compress.LubanEngineImpl
import dev.engine.core.eventbus.EventBusConfig
import dev.engine.core.eventbus.LiveEventBusEngineImpl
import dev.engine.core.image.GlideEngineImpl
import dev.engine.core.json.FastjsonEngineImpl
import dev.engine.core.json.GsonEngineImpl
import dev.engine.core.keyvalue.*
import dev.engine.core.log.DevLoggerEngineImpl
import dev.engine.core.log.TimberEngineImpl
import dev.engine.core.media.PictureSelectorEngineImpl
import dev.engine.core.permission.XXPermissionsEngineImpl
import dev.engine.core.popnotification.DialogXPopNotificationEngineImpl
import dev.engine.core.popnotification.PopNotificationConfig
import dev.engine.core.poptip.DialogXPopTipEngineImpl
import dev.engine.core.poptip.PopTipConfig
import dev.engine.core.refresh.RefreshConfig
import dev.engine.core.refresh.SmartRefreshLayoutEngineImpl
import dev.engine.core.router.RouterConfig
import dev.engine.core.router.TheRouterEngineImpl
import dev.engine.core.storage.DevMediaStoreEngineImpl
import dev.engine.core.toast.ToasterEngineImpl
import dev.engine.core.web.WebConfig
import dev.engine.core.web.WebViewEngineImpl
import dev.engine.debug.DevDebugEngine
import dev.engine.eventbus.DevEventBusEngine
import dev.engine.eventbus.IEventBusEngine
import dev.engine.image.DevImageEngine
import dev.engine.image.IImageEngine
import dev.engine.json.DevJSONEngine
import dev.engine.json.IJSONEngine
import dev.engine.keyvalue.DevKeyValueEngine
import dev.engine.keyvalue.IKeyValueEngine
import dev.engine.log.DevLogEngine
import dev.engine.log.ILogEngine
import dev.engine.media.DevMediaEngine
import dev.engine.media.IMediaEngine
import dev.engine.permission.DevPermissionEngine
import dev.engine.permission.IPermissionEngine
import dev.engine.popnotification.DevPopNotificationEngine
import dev.engine.popnotification.IPopNotificationEngine
import dev.engine.poptip.DevPopTipEngine
import dev.engine.poptip.IPopTipEngine
import dev.engine.push.DevPushEngine
import dev.engine.push.IPushEngine
import dev.engine.refresh.DevRefreshEngine
import dev.engine.refresh.IRefreshEngine
import dev.engine.router.DevRouterEngine
import dev.engine.router.IRouterEngine
import dev.engine.share.DevShareEngine
import dev.engine.share.IShareEngine
import dev.engine.storage.DevStorageEngine
import dev.engine.storage.IStorageEngine
import dev.engine.toast.DevToastEngine
import dev.engine.toast.IToastEngine
import dev.engine.web.DevWebEngine
import dev.engine.web.IWebEngine
import dev.utils.app.cache.DevCache
import dev.utils.app.logger.LogConfig
import dev.utils.common.cipher.Cipher

/**
 * detail: DevEngine
 * @author Ttt
 * <p></p>
 * GitHub
 * @see https://github.com/afkT/DevUtils
 * DevApp Api
 * @see https://github.com/afkT/DevUtils/blob/master/lib/DevApp/README.md
 * DevAssist Api
 * @see https://github.com/afkT/DevUtils/blob/master/lib/DevAssist/README.md
 * DevBase README
 * @see https://github.com/afkT/DevUtils/blob/master/lib/DevBase/README.md
 * DevEngine README
 * @see https://github.com/afkT/DevUtils/blob/master/lib/DevEngine/README.md
 * DevSimple README
 * @see https://github.com/afkT/DevUtils/blob/master/lib/DevSimple/README.md
 * DevWidget Api
 * @see https://github.com/afkT/DevUtils/blob/master/lib/DevWidget/README.md
 * DevRetrofit Api
 * @see https://github.com/afkT/DevUtils/blob/master/lib/DevRetrofit/README.md
 * DevHttpManager Api
 * @see https://github.com/afkT/DevUtils/blob/master/lib/DevHttpManager/README.md
 * DevHttpCapture Api
 * @see https://github.com/afkT/DevUtils/blob/master/lib/DevHttpCapture/README.md
 * DevEnvironment Api
 * @see https://github.com/afkT/DevUtils/blob/master/lib/Environment
 * DevDeprecated Api
 * @see https://github.com/afkT/DevUtils/blob/master/lib/DevDeprecated/README.md
 * DevJava Api
 * @see https://github.com/afkT/DevUtils/blob/master/lib/DevJava/README.md
 */
object DevEngine {

    // ============
    // = 工具类版本 =
    // ============

    /**
     * 获取 DevEngine 版本号
     * @return DevEngine versionCode
     */
    fun getDevEngineVersionCode(): Int {
        return BuildConfig.DevEngine_VersionCode
    }

    /**
     * 获取 DevEngine 版本
     * @return DevEngine versionName
     */
    fun getDevEngineVersion(): String {
        return BuildConfig.DevEngine_Version
    }

    /**
     * 获取 DevAssist 版本号
     * @return DevAssist versionCode
     */
    fun getDevAssistVersionCode(): Int {
        return BuildConfig.DevAssist_VersionCode
    }

    /**
     * 获取 DevAssist 版本
     * @return DevAssist versionName
     */
    fun getDevAssistVersion(): String {
        return BuildConfig.DevAssist_Version
    }

    // ==========
    // = 快捷方法 =
    // ==========

    /**
     * 创建 MMKV Config
     * @param mmkv [MMKV]
     * @param cipher 加解密中间层
     * @return [MMKVConfig]
     * <p></p>
     * 需先调用 [defaultMMKVInitialize]
     */
    fun createMMKVConfig(
        mmkv: MMKV,
        cipher: Cipher? = null
    ): MMKVConfig {
        return MMKVConfig(mmkv, cipher)
    }

    /**
     * 使用 DevEngine 库内部默认实现 MMKV 初始化
     * @param context Context?
     * @return DevEngine
     */
    fun defaultMMKVInitialize(context: Context?): DevEngine {
        DevUtils.getContext(context)?.let {
            MMKVUtils.initialize(it.applicationContext)
        }
        return this
    }

    // ============
    // = 初始化方法 =
    // ============

    /**
     * 完整初始化 ( 全面使用该库调用该方法初始化即可 )
     * @param context Context
     * @param cacheConfig Cache Engine Config
     * @param keyValueConfig Key-Value Engine Config
     * @param logConfig Log Config
     * @param barCodeConfig BarCode Config
     * @param eventBusConfig EventBus Config
     * @param refreshConfig Refresh Config
     * @param popTipConfig PopTip Config
     * @param popNotificationConfig PopNotification Config
     * @param routerConfig Router Config
     * @param webConfig WebView Config
     * 如果使用 MMKV 必须先调用 [defaultMMKVInitialize] 默认使用 MMKV
     */
    fun completeInitialize(
        context: Context,
        cacheConfig: CacheConfig? = CacheConfig(DevCache.newCache()),
        keyValueConfig: IKeyValueEngine.EngineConfig? = null,
        logConfig: LogConfig? = null,
        barCodeConfig: BarCodeConfig? = null,
        eventBusConfig: EventBusConfig? = EventBusConfig.create(),
        refreshConfig: RefreshConfig? = RefreshConfig.create(),
        popTipConfig: PopTipConfig? = PopTipConfig.create(),
        popNotificationConfig: PopNotificationConfig? = PopNotificationConfig.create(),
        routerConfig: RouterConfig? = RouterConfig.create(),
        webConfig: WebConfig? = WebConfig.default(),
    ) {
        // 使用 DevEngine 库内部默认实现 MMKV 初始化
        defaultMMKVInitialize(context)
        // Key-Value Engine Config
        var _keyValueConfig = keyValueConfig
        if (_keyValueConfig == null) {
            try {
                // 如果 MMKV 不为 null 则进行初始化
                val mmkv = MMKVUtils.defaultHolder().mmkv
                _keyValueConfig = createMMKVConfig(cipher = null, mmkv = mmkv!!)
            } catch (_: Exception) {
            }
        }
        initializeDefaultEngines(
            context, cacheConfig, _keyValueConfig, logConfig,
            barCodeConfig, eventBusConfig, refreshConfig,
            popTipConfig, popNotificationConfig, routerConfig, webConfig
        )
    }

    /**
     * 使用 DevEngine 库内部默认实现 Engine
     * @param context Context
     * @param cacheConfig Cache Engine Config
     * @param keyValueConfig Key-Value Engine Config
     * @param logConfig Log Config
     * @param barCodeConfig BarCode Config
     * @param eventBusConfig EventBus Config
     * @param refreshConfig Refresh Config
     * @param popTipConfig PopTip Config
     * @param popNotificationConfig PopNotification Config
     * @param routerConfig Router Config
     * @param webConfig WebView Config
     * 如果使用 MMKV 必须先调用 [defaultMMKVInitialize]
     */
    private fun initializeDefaultEngines(
        context: Context,
        cacheConfig: CacheConfig?,
        keyValueConfig: IKeyValueEngine.EngineConfig?,
        logConfig: LogConfig?,
        barCodeConfig: BarCodeConfig?,
        eventBusConfig: EventBusConfig?,
        refreshConfig: RefreshConfig?,
        popTipConfig: PopTipConfig?,
        popNotificationConfig: PopNotificationConfig?,
        routerConfig: RouterConfig?,
        webConfig: WebConfig?,
    ) {
        // ========================
        // = BarCode Engine 条形码 =
        // ========================

        // 初始化 ZXing BarCode Engine 实现
        defaultZXingEngineImpl().also { barCode ->
            barCode.initialize(barCodeConfig)
        }

        // ==============================
        // = Cache Engine 有效期键值对缓存 =
        // ==============================

        cacheConfig?.let { config ->
            // 初始化 DevCache ( DevUtils ) Cache Engine 实现
            defaultDevCacheEngineImpl(config)
        }

        // ==========================
        // = EventBus Engine 事件总线 =
        // ==========================

        eventBusConfig?.let { config ->
            // 初始化 LiveEventBus EventBus Engine 实现
            defaultLiveEventBusEngineImpl().initialize(config)
        }

        // ================================
        // = Image Compress Engine 图片压缩 =
        // ================================

        // 初始化 Compressor Image Compress Engine 实现
        defaultCompressorEngineImpl()

        // ====================================
        // = Image Engine 图片加载、下载、转格式等 =
        // ====================================

        // 初始化 Glide Image Engine 实现
        defaultGlideEngineImpl()

        // ===============
        // = JSON Engine =
        // ===============

        // 初始化 Gson JSON Engine 实现
        defaultGsonEngineImpl()
//        // 初始化 Fastjson JSON Engine 实现
//        defaultFastjsonEngineImpl()

        // ============================
        // = KeyValue Engine 键值对存储 =
        // ============================

        keyValueConfig?.let { config ->
            if (config is MMKVConfig) {
                // 初始化 MMKV Key-Value Engine 实现
                defaultMMKVKeyValueEngineImpl(config)
            } else if (config is SPConfig) {
                // 初始化 SharedPreferences Key-Value Engine 实现
                defaultSPKeyValueEngineImpl(config)
            }
        }

        // =====================
        // = Log Engine 日志打印 =
        // =====================

        // 初始化 DevLogger Log Engine 实现
        defaultDevLoggerEngineImpl(logConfig)

        // =====================================
        // = Media Selector Engine 多媒体资源选择 =
        // =====================================

        // 初始化 PictureSelector Media Selector Engine 实现
        defaultPictureSelectorEngineImpl()

        // ============================
        // = Permission Engine 权限申请 =
        // ============================

        // 初始化 XXPermissions Engine 实现
        defaultXXPermissionsEngineImpl()

        // ======================================
        // = Refresh Engine 下拉刷新、上拉加载 View =
        // ======================================

        refreshConfig?.let { config ->
            // 初始化下拉刷新框架
            initializeSmartRefreshLayout()
            // 初始化 SmartRefreshLayout Refresh Engine 实现
            defaultSmartRefreshLayoutEngineImpl(config)
        }

        // ===============================
        // = PopTip Engine 非阻断式文本提示 =
        // ===============================

        popTipConfig?.let { config ->
            // 初始化 DialogX PopTip Engine 实现
            defaultDialogXPopTipEngineImpl(config)
        }

        // ====================================
        // = PopNotification Engine 简单通知提示 =
        // ====================================

        popNotificationConfig?.let { config ->
            // 初始化 DialogX PopNotification Engine 实现
            defaultDialogXPopNotificationEngineImpl(config)
        }

        // =======================
        // = Router Engine 页面路由 =
        // =======================

        routerConfig?.let { config ->
            // 初始化 TheRouter Router Engine 实现
            defaultTheRouterEngineImpl(config).initialize(config)
        }

        // =================================
        // = Storage Engine 外部、内部文件存储 =
        // =================================

        // 初始化 DevUtils MediaStore Engine 实现
        defaultDevMediaStoreEngineImpl()

        // =======================
        // = Toast Engine 吐司提示 =
        // =======================

        // 默认初始化 Toaster Toast Engine 实现
        defaultToasterEngineImpl().also { toast ->
            toast.initialize(DevUtils.getApplication(context))
        }

        // ======================
        // = WebView Engine 网页 =
        // ======================

        webConfig?.let { config ->
            // 初始化 System WebView Engine 实现
            defaultWebViewEngineImpl(config)
        }
    }

    // =====================
    // = Engine 设置内部实现 =
    // =====================

    // ========================
    // = BarCode Engine 条形码 =
    // ========================

    /**
     * 默认初始化 ZXing BarCode Engine 实现
     * @return ZXingEngineImpl
     */
    fun defaultZXingEngineImpl(): ZXingEngineImpl {
        return newZXingEngineImpl().apply {
            DevBarCodeEngine.setEngine(this)
        }
    }

    // ==============================
    // = Cache Engine 有效期键值对缓存 =
    // ==============================

    /**
     * 默认初始化 DevCache ( DevUtils ) Cache Engine 实现
     * @param config Cache Config
     * @return DevCacheEngineImpl
     */
    fun defaultDevCacheEngineImpl(config: CacheConfig): DevCacheEngineImpl {
        return newDevCacheEngineImpl(config).apply {
            DevCacheEngine.setEngine(this)
        }
    }

    // ==========================
    // = EventBus Engine 事件总线 =
    // ==========================

    /**
     * 默认初始化 LiveEventBus EventBus Engine 实现
     * @return LiveEventBusEngineImpl
     */
    fun defaultLiveEventBusEngineImpl(): LiveEventBusEngineImpl {
        return newLiveEventBusEngineImpl().apply {
            DevEventBusEngine.setEngine(this)
        }
    }

    // ================================
    // = Image Compress Engine 图片压缩 =
    // ================================

    /**
     * 默认初始化 Compressor Image Compress Engine 实现
     * @return CompressorEngineImpl
     */
    fun defaultCompressorEngineImpl(): CompressorEngineImpl {
        return newCompressorEngineImpl().apply {
            DevCompressEngine.setEngine(this)
        }
    }

    /**
     * 默认初始化 Luban Image Compress Engine 实现
     * @return LubanEngineImpl
     */
    fun defaultLubanEngineImpl(): LubanEngineImpl {
        return newLubanEngineImpl().apply {
            DevCompressEngine.setEngine(this)
        }
    }

    // ====================================
    // = Image Engine 图片加载、下载、转格式等 =
    // ====================================

    /**
     * 默认初始化 Glide Image Engine 实现
     * @return GlideEngineImpl
     */
    fun defaultGlideEngineImpl(): GlideEngineImpl {
        return newGlideEngineImpl().apply {
            DevImageEngine.setEngine(this)
        }
    }

    // ===============
    // = JSON Engine =
    // ===============

    /**
     * 默认初始化 Gson JSON Engine 实现 ( JSON Engine )
     * @return GsonEngineImpl
     */
    fun defaultGsonEngineImpl(): GsonEngineImpl {
        return newGsonEngineImpl().apply {
            DevJSONEngine.setEngine(this)
        }
    }

    /**
     * 默认初始化 Fastjson JSON Engine 实现 ( JSON Engine )
     * @return FastjsonEngineImpl
     */
    fun defaultFastjsonEngineImpl(): FastjsonEngineImpl {
        return newFastjsonEngineImpl().apply {
            DevJSONEngine.setEngine(this)
        }
    }

    // ============================
    // = KeyValue Engine 键值对存储 =
    // ============================

    /**
     * 默认初始化 MMKV Key-Value Engine 实现
     * @param config MMKV Config
     * @return MMKVKeyValueEngineImpl
     */
    fun defaultMMKVKeyValueEngineImpl(config: MMKVConfig): MMKVKeyValueEngineImpl {
        return newMMKVKeyValueEngineImpl(config).apply {
            DevKeyValueEngine.setEngine(this)
        }
    }

    /**
     * 默认初始化 SharedPreferences Key-Value Engine 实现
     * @param config SharedPreferences Config
     * @return SPKeyValueEngineImpl
     */
    fun defaultSPKeyValueEngineImpl(config: SPConfig): SPKeyValueEngineImpl {
        return newSPKeyValueEngineImpl(config).apply {
            DevKeyValueEngine.setEngine(this)
        }
    }

    // =====================
    // = Log Engine 日志打印 =
    // =====================

    /**
     * 默认初始化 DevLogger Log Engine 实现
     * @param logConfig Log Config
     * @return DevLoggerEngineImpl
     */
    fun defaultDevLoggerEngineImpl(logConfig: LogConfig?): DevLoggerEngineImpl {
        return newDevLoggerEngineImpl(logConfig).apply {
            DevLogEngine.setEngine(this)
        }
    }

    /**
     * 默认初始化 DevLogger Log Engine 实现
     * @param logConfig Log Config
     * @param printLog 是否打印日志
     * @return DevLoggerEngineImpl
     */
    fun defaultDevLoggerEngineImpl(
        logConfig: LogConfig?,
        printLog: () -> Boolean
    ): DevLoggerEngineImpl {
        return newDevLoggerEngineImpl(logConfig, printLog).apply {
            DevLogEngine.setEngine(this)
        }
    }

    /**
     * 默认初始化 Timber Log Engine 实现并设为全局默认 Engine
     * @return Timber Log Engine 实现
     */
    fun defaultTimberEngineImpl(): TimberEngineImpl {
        return newTimberEngineImpl().apply {
            DevLogEngine.setEngine(this)
        }
    }

    /**
     * 默认初始化 Timber Log Engine 实现并设为全局默认 Engine
     * @param printLog 是否打印日志
     * @return Timber Log Engine 实现
     */
    fun defaultTimberEngineImpl(printLog: () -> Boolean): TimberEngineImpl {
        return newTimberEngineImpl(printLog).apply {
            DevLogEngine.setEngine(this)
        }
    }

    // =====================================
    // = Media Selector Engine 多媒体资源选择 =
    // =====================================

    /**
     * 默认初始化 PictureSelector Media Selector Engine 实现
     * @return PictureSelectorEngineImpl
     */
    fun defaultPictureSelectorEngineImpl(): PictureSelectorEngineImpl {
        return newPictureSelectorEngineImpl().apply {
            DevMediaEngine.setEngine(this)
        }
    }

    // ============================
    // = Permission Engine 权限申请 =
    // ============================

    /**
     * 默认初始化 XXPermissions Engine 实现
     * @return XXPermissionsEngineImpl
     */
    fun defaultXXPermissionsEngineImpl(): XXPermissionsEngineImpl {
        return newXXPermissionsEngineImpl().apply {
            DevPermissionEngine.setEngine(this)
        }
    }

    // ======================================
    // = Refresh Engine 下拉刷新、上拉加载 View =
    // ======================================

    /**
     * 默认初始化 SmartRefreshLayout Refresh Engine 实现
     * @return SmartRefreshLayoutEngineImpl
     */
    fun defaultSmartRefreshLayoutEngineImpl(
        config: RefreshConfig
    ): SmartRefreshLayoutEngineImpl {
        return newSmartRefreshLayoutEngineImpl(config).apply {
            DevRefreshEngine.setEngine(this)
        }
    }

    // ===============================
    // = PopTip Engine 非阻断式文本提示 =
    // ===============================

    /**
     * 默认初始化 DialogX PopTip Engine 实现
     * @param config PopTip Config
     * @return DialogXPopTipEngineImpl
     */
    fun defaultDialogXPopTipEngineImpl(
        config: PopTipConfig
    ): DialogXPopTipEngineImpl {
        return newDialogXPopTipEngineImpl(config).apply {
            DevPopTipEngine.setEngine(this)
        }
    }

    // ====================================
    // = PopNotification Engine 简单通知提示 =
    // ====================================

    /**
     * 默认初始化 DialogX PopNotification Engine 实现
     * @param config PopNotification Config
     * @return DialogXPopNotificationEngineImpl
     */
    fun defaultDialogXPopNotificationEngineImpl(
        config: PopNotificationConfig
    ): DialogXPopNotificationEngineImpl {
        return newDialogXPopNotificationEngineImpl(config).apply {
            DevPopNotificationEngine.setEngine(this)
        }
    }

    // =======================
    // = Router Engine 页面路由 =
    // =======================

    /**
     * 默认初始化 TheRouter Router Engine 实现
     * @param config Router Config
     * @return TheRouterEngineImpl
     */
    fun defaultTheRouterEngineImpl(
        config: RouterConfig
    ): TheRouterEngineImpl {
        return newTheRouterEngineImpl(config).apply {
            DevRouterEngine.setEngine(this)
        }
    }

    // =================================
    // = Storage Engine 外部、内部文件存储 =
    // =================================

    /**
     * 默认初始化 DevUtils MediaStore Engine 实现
     * @return DevMediaStoreEngineImpl
     */
    fun defaultDevMediaStoreEngineImpl(): DevMediaStoreEngineImpl {
        return newDevMediaStoreEngineImpl().apply {
            DevStorageEngine.setEngine(this)
        }
    }

    // =======================
    // = Toast Engine 吐司提示 =
    // =======================

    /**
     * 默认初始化 Toaster Toast Engine 实现
     * @return ToasterEngineImpl
     */
    fun defaultToasterEngineImpl(): ToasterEngineImpl {
        return newToasterEngineImpl().apply {
            DevToastEngine.setEngine(this)
        }
    }

    // ======================
    // = WebView Engine 网页 =
    // ======================

    /**
     * 默认初始化 System WebView Engine 实现
     * @param config WebView Config
     * @return WebViewEngineImpl
     */
    fun defaultWebViewEngineImpl(
        config: WebConfig
    ): WebViewEngineImpl {
        return newWebViewEngineImpl(config).apply {
            DevWebEngine.setEngine(this)
        }
    }

    // ==============
    // = Engine set =
    // ==============

    /**
     * 设置 Analytics Engine
     * @param key    key
     * @param engine {@link IAnalyticsEngine}
     */
    fun <Config : IAnalyticsEngine.EngineConfig, Item : IAnalyticsEngine.EngineItem> setAnalyticsEngine(
        key: String,
        engine: IAnalyticsEngine<Config, Item>
    ) {
        DevAnalyticsEngine.setEngine(key, engine)
    }

    /**
     * 设置 BarCode Engine
     * @param key    key
     * @param engine {@link IBarCodeEngine}
     */
    fun <Config : IBarCodeEngine.EngineConfig, Item : IBarCodeEngine.EngineItem, Result : IBarCodeEngine.EngineResult> setBarCodeEngine(
        key: String,
        engine: IBarCodeEngine<Config, Item, Result>
    ) {
        DevBarCodeEngine.setEngine(key, engine)
    }

    /**
     * 设置 Cache Engine
     * @param key    key
     * @param engine {@link ICacheEngine}
     */
    fun <Config : ICacheEngine.EngineConfig, Item : ICacheEngine.EngineItem> setCacheEngine(
        key: String,
        engine: ICacheEngine<Config, Item>
    ) {
        DevCacheEngine.setEngine(key, engine)
    }

    /**
     * 设置 Compress Engine
     * @param key    key
     * @param engine {@link ICompressEngine}
     */
    fun <Config : ICompressEngine.EngineConfig> setCompressEngine(
        key: String,
        engine: ICompressEngine<Config>
    ) {
        DevCompressEngine.setEngine(key, engine)
    }

    /**
     * 设置 EventBus Engine
     * @param key    key
     * @param engine {@link IEventBusEngine}
     */
    fun <Config : IEventBusEngine.EngineConfig> setEventBusEngine(
        key: String,
        engine: IEventBusEngine<Config>
    ) {
        DevEventBusEngine.setEngine(key, engine)
    }

    /**
     * 设置 Image Engine
     * @param key    key
     * @param engine {@link IImageEngine}
     */
    fun <Config : IImageEngine.EngineConfig> setImageEngine(
        key: String,
        engine: IImageEngine<Config>
    ) {
        DevImageEngine.setEngine(key, engine)
    }

    /**
     * 设置 JSON Engine
     * @param key    key
     * @param engine {@link IJSONEngine}
     */
    fun <Config : IJSONEngine.EngineConfig> setJSONEngine(
        key: String,
        engine: IJSONEngine<Config>
    ) {
        DevJSONEngine.setEngine(key, engine)
    }

    /**
     * 设置 KeyValue Engine
     * @param key    key
     * @param engine {@link IKeyValueEngine}
     */
    fun <Config : IKeyValueEngine.EngineConfig> setKeyValueEngine(
        key: String,
        engine: IKeyValueEngine<Config>
    ) {
        DevKeyValueEngine.setEngine(key, engine)
    }

    /**
     * 设置 Log Engine
     * @param key    key
     * @param engine {@link ILogEngine}
     */
    fun setLogEngine(
        key: String,
        engine: ILogEngine
    ) {
        DevLogEngine.setEngine(key, engine)
    }

    /**
     * 设置 Media Engine
     * @param key    key
     * @param engine {@link IMediaEngine}
     */
    fun <Config : IMediaEngine.EngineConfig, Data : IMediaEngine.EngineData> setMediaEngine(
        key: String,
        engine: IMediaEngine<Config, Data>
    ) {
        DevMediaEngine.setEngine(key, engine)
    }

    /**
     * 设置 Permission Engine
     * @param key    key
     * @param engine {@link IPermissionEngine}
     */
    fun <Config : IPermissionEngine.EngineConfig, Item : IPermissionEngine.EngineItem> setPermissionEngine(
        key: String,
        engine: IPermissionEngine<Config, Item>
    ) {
        DevPermissionEngine.setEngine(key, engine)
    }

    /**
     * 设置 PopTip Engine
     * @param key    key
     * @param engine {@link IPopTipEngine}
     */
    fun <Config : IPopTipEngine.EngineConfig, Item : IPopTipEngine.EngineItem> setPopTipEngine(
        key: String,
        engine: IPopTipEngine<Config, Item>
    ) {
        DevPopTipEngine.setEngine(key, engine)
    }

    /**
     * 设置 PopNotification Engine
     * @param key    key
     * @param engine {@link IPopNotificationEngine}
     */
    fun <Config : IPopNotificationEngine.EngineConfig, Item : IPopNotificationEngine.EngineItem> setPopNotificationEngine(
        key: String,
        engine: IPopNotificationEngine<Config, Item>
    ) {
        DevPopNotificationEngine.setEngine(key, engine)
    }

    /**
     * 设置 Push Engine
     * @param key    key
     * @param engine {@link IPushEngine}
     */
    fun <Config : IPushEngine.EngineConfig, Item : IPushEngine.EngineItem> setPushEngine(
        key: String,
        engine: IPushEngine<Config, Item>
    ) {
        DevPushEngine.setEngine(key, engine)
    }

    /**
     * 设置 Refresh Engine
     * @param key    key
     * @param engine {@link IRefreshEngine}
     */
    fun <Config : IRefreshEngine.EngineConfig, Item : IRefreshEngine.EngineItem> setRefreshEngine(
        key: String,
        engine: IRefreshEngine<Config, Item>
    ) {
        DevRefreshEngine.setEngine(key, engine)
    }

    /**
     * 设置 Router Engine
     * @param key    key
     * @param engine {@link IRouterEngine}
     */
    fun <Config : IRouterEngine.EngineConfig, Item : IRouterEngine.EngineItem> setRouterEngine(
        key: String,
        engine: IRouterEngine<Config, Item>
    ) {
        DevRouterEngine.setEngine(key, engine)
    }

    /**
     * 设置 Share Engine
     * @param key    key
     * @param engine {@link IShareEngine}
     */
    fun <Config : IShareEngine.EngineConfig, Item : IShareEngine.EngineItem> setShareEngine(
        key: String,
        engine: IShareEngine<Config, Item>
    ) {
        DevShareEngine.setEngine(key, engine)
    }

    /**
     * 设置 Storage Engine
     * @param key    key
     * @param engine {@link IStorageEngine}
     */
    fun <Item : IStorageEngine.EngineItem, Result : IStorageEngine.EngineResult> setStorageEngine(
        key: String,
        engine: IStorageEngine<Item, Result>
    ) {
        DevStorageEngine.setEngine(key, engine)
    }

    /**
     * 设置 Toast Engine
     * @param key    key
     * @param engine {@link IToastEngine}
     */
    fun <Config : IToastEngine.EngineConfig, Item : IToastEngine.EngineItem> setToastEngine(
        key: String,
        engine: IToastEngine<Config, Item>
    ) {
        DevToastEngine.setEngine(key, engine)
    }

    /**
     * 设置 Web Engine
     * @param key    key
     * @param engine {@link IWebEngine}
     */
    fun <Config : IWebEngine.EngineConfig, Item : IWebEngine.EngineItem> setWebEngine(
        key: String,
        engine: IWebEngine<Config, Item>
    ) {
        DevWebEngine.setEngine(key, engine)
    }

    // ==========
    // = 获取方法 =
    // ==========

    // ==============
    // = Engine get =
    // ==============

    /**
     * 获取 Analytics Engine
     * @return Analytics Engine
     */
    fun getAnalytics() = DevAnalyticsEngine.getEngine()

    /**
     * 获取 BarCode Engine
     * @return BarCode Engine
     */
    fun getBarCode() = DevBarCodeEngine.getEngine()

    /**
     * 获取 Cache Engine
     * @return Cache Engine
     */
    fun getCache() = DevCacheEngine.getEngine()

    /**
     * 获取 Compress Engine
     * @return Compress Engine
     */
    fun getCompress() = DevCompressEngine.getEngine()

    /**
     * 获取 Debug Engine
     * @return Debug Engine
     */
    fun getDebug() = DevDebugEngine.getEngine()

    /**
     * 获取 EventBus Engine
     * @return EventBus Engine
     */
    fun getEventBus() = DevEventBusEngine.getEngine()

    /**
     * 获取 Image Engine
     * @return Image Engine
     */
    fun getImage() = DevImageEngine.getEngine()

    /**
     * 获取 JSON Engine
     * @return JSON Engine
     */
    fun getJSON() = DevJSONEngine.getEngine()

    /**
     * 获取 KeyValue Engine
     * @return KeyValue Engine
     */
    fun getKeyValue() = DevKeyValueEngine.getEngine()

    /**
     * 获取 Log Engine
     * @return Log Engine
     */
    fun getLog() = DevLogEngine.getEngine()

    /**
     * 获取 Media Engine
     * @return Media Engine
     */
    fun getMedia() = DevMediaEngine.getEngine()

    /**
     * 获取 Permission Engine
     * @return Permission Engine
     */
    fun getPermission() = DevPermissionEngine.getEngine()

    /**
     * 获取 PopTip Engine
     * @return PopTip Engine
     */
    fun getPopTip() = DevPopTipEngine.getEngine()

    /**
     * 获取 PopNotification Engine
     * @return PopNotification Engine
     */
    fun getPopNotification() = DevPopNotificationEngine.getEngine()

    /**
     * 获取 Push Engine
     * @return Push Engine
     */
    fun getPush() = DevPushEngine.getEngine()

    /**
     * 获取 Refresh Engine
     * @return Refresh Engine
     */
    fun getRefresh() = DevRefreshEngine.getEngine()

    /**
     * 获取 Router Engine
     * @return Router Engine
     */
    fun getRouter() = DevRouterEngine.getEngine()

    /**
     * 获取 Share Engine
     * @return Share Engine
     */
    fun getShare() = DevShareEngine.getEngine()

    /**
     * 获取 Storage Engine
     * @return Storage Engine
     */
    fun getStorage() = DevStorageEngine.getEngine()

    /**
     * 获取 Toast Engine
     * @return Toast Engine
     */
    fun getToast() = DevToastEngine.getEngine()

    /**
     * 获取 Web Engine
     * @return Web Engine
     */
    fun getWeb() = DevWebEngine.getEngine()

    // ==================
    // = Engine Key get =
    // ==================

    /**
     * 获取 Analytics Engine
     * @return Analytics Engine
     */
    fun getAnalytics(key: String?) = DevAnalyticsEngine.getEngine(key)

    /**
     * 获取 BarCode Engine
     * @return BarCode Engine
     */
    fun getBarCode(key: String?) = DevBarCodeEngine.getEngine(key)

    /**
     * 获取 Cache Engine
     * @return Cache Engine
     */
    fun getCache(key: String?) = DevCacheEngine.getEngine(key)

    /**
     * 获取 Compress Engine
     * @return Compress Engine
     */
    fun getCompress(key: String?) = DevCompressEngine.getEngine(key)

    /**
     * 获取 Debug Engine
     * @return Debug Engine
     */
    fun getDebug(key: String?) = DevDebugEngine.getEngine(key)

    /**
     * 获取 EventBus Engine
     * @return EventBus Engine
     */
    fun getEventBus(key: String?) = DevEventBusEngine.getEngine(key)

    /**
     * 获取 Image Engine
     * @return Image Engine
     */
    fun getImage(key: String?) = DevImageEngine.getEngine(key)

    /**
     * 获取 JSON Engine
     * @return JSON Engine
     */
    fun getJSON(key: String?) = DevJSONEngine.getEngine(key)

    /**
     * 获取 KeyValue Engine
     * @return KeyValue Engine
     */
    fun getKeyValue(key: String?) = DevKeyValueEngine.getEngine(key)

    /**
     * 获取 Log Engine
     * @return Log Engine
     */
    fun getLog(key: String?) = DevLogEngine.getEngine(key)

    /**
     * 获取 Media Engine
     * @return Media Engine
     */
    fun getMedia(key: String?) = DevMediaEngine.getEngine(key)

    /**
     * 获取 Permission Engine
     * @return Permission Engine
     */
    fun getPermission(key: String?) = DevPermissionEngine.getEngine(key)

    /**
     * 获取 PopTip Engine
     * @return PopTip Engine
     */
    fun getPopTip(key: String?) = DevPopTipEngine.getEngine(key)

    /**
     * 获取 PopNotification Engine
     * @return PopNotification Engine
     */
    fun getPopNotification(key: String?) = DevPopNotificationEngine.getEngine(key)

    /**
     * 获取 Push Engine
     * @return Push Engine
     */
    fun getPush(key: String?) = DevPushEngine.getEngine(key)

    /**
     * 获取 Refresh Engine
     * @return Refresh Engine
     */
    fun getRefresh(key: String?) = DevRefreshEngine.getEngine(key)

    /**
     * 获取 Router Engine
     * @return Router Engine
     */
    fun getRouter(key: String?) = DevRouterEngine.getEngine(key)

    /**
     * 获取 Share Engine
     * @return Share Engine
     */
    fun getShare(key: String?) = DevShareEngine.getEngine(key)

    /**
     * 获取 Storage Engine
     * @return Storage Engine
     */
    fun getStorage(key: String?) = DevStorageEngine.getEngine(key)

    /**
     * 获取 Toast Engine
     * @return Toast Engine
     */
    fun getToast(key: String?) = DevToastEngine.getEngine(key)

    /**
     * 获取 Web Engine
     * @return Web Engine
     */
    fun getWeb(key: String?) = DevWebEngine.getEngine(key)

    // =================
    // = Engine Assist =
    // =================

    /**
     * 获取 Analytics Engine Generic Assist
     * @return Analytics Engine Generic Assist
     */
    fun getAnalyticsAssist() = DevAnalyticsEngine.getAssist()

    /**
     * 获取 BarCode Engine Generic Assist
     * @return BarCode Engine Generic Assist
     */
    fun getBarCodeAssist() = DevBarCodeEngine.getAssist()

    /**
     * 获取 Cache Engine Generic Assist
     * @return Cache Engine Generic Assist
     */
    fun getCacheAssist() = DevCacheEngine.getAssist()

    /**
     * 获取 Compress Engine Generic Assist
     * @return Compress Engine Generic Assist
     */
    fun getCompressAssist() = DevCompressEngine.getAssist()

    /**
     * 获取 Debug Engine Generic Assist
     * @return Debug Engine Generic Assist
     */
    fun getDebugAssist() = DevDebugEngine.getAssist()

    /**
     * 获取 EventBus Engine Generic Assist
     * @return EventBus Engine Generic Assist
     */
    fun getEventBusAssist() = DevEventBusEngine.getAssist()

    /**
     * 获取 Image Engine Generic Assist
     * @return Image Engine Generic Assist
     */
    fun getImageAssist() = DevImageEngine.getAssist()

    /**
     * 获取 JSON Engine Generic Assist
     * @return JSON Engine Generic Assist
     */
    fun getJSONAssist() = DevJSONEngine.getAssist()

    /**
     * 获取 KeyValue Engine Generic Assist
     * @return KeyValue Engine Generic Assist
     */
    fun getKeyValueAssist() = DevKeyValueEngine.getAssist()

    /**
     * 获取 Log Engine Generic Assist
     * @return Log Engine Generic Assist
     */
    fun getLogAssist() = DevLogEngine.getAssist()

    /**
     * 获取 Media Engine Generic Assist
     * @return Media Engine Generic Assist
     */
    fun getMediaAssist() = DevMediaEngine.getAssist()

    /**
     * 获取 Permission Engine Generic Assist
     * @return Permission Engine Generic Assist
     */
    fun getPermissionAssist() = DevPermissionEngine.getAssist()

    /**
     * 获取 PopTip Engine Generic Assist
     * @return PopTip Engine Generic Assist
     */
    fun getPopTipAssist() = DevPopTipEngine.getAssist()

    /**
     * 获取 PopNotification Engine Generic Assist
     * @return PopNotification Engine Generic Assist
     */
    fun getPopNotificationAssist() = DevPopNotificationEngine.getAssist()

    /**
     * 获取 Push Engine Generic Assist
     * @return Push Engine Generic Assist
     */
    fun getPushAssist() = DevPushEngine.getAssist()

    /**
     * 获取 Refresh Engine Generic Assist
     * @return Refresh Engine Generic Assist
     */
    fun getRefreshAssist() = DevRefreshEngine.getAssist()

    /**
     * 获取 Router Engine Generic Assist
     * @return Router Engine Generic Assist
     */
    fun getRouterAssist() = DevRouterEngine.getAssist()

    /**
     * 获取 Share Engine Generic Assist
     * @return Share Engine Generic Assist
     */
    fun getShareAssist() = DevShareEngine.getAssist()

    /**
     * 获取 Storage Engine Generic Assist
     * @return Storage Engine Generic Assist
     */
    fun getStorageAssist() = DevStorageEngine.getAssist()

    /**
     * 获取 Toast Engine Generic Assist
     * @return Toast Engine Generic Assist
     */
    fun getToastAssist() = DevToastEngine.getAssist()

    /**
     * 获取 Web Engine Generic Assist
     * @return Web Engine Generic Assist
     */
    fun getWebAssist() = DevWebEngine.getAssist()

    // ==================
    // = 内置 Engine 实现 =
    // ==================

    // ========================
    // = BarCode Engine 条形码 =
    // ========================

    /**
     * 创建 ZXing BarCode Engine 实现
     * @return ZXing BarCode Engine 实现
     */
    fun newZXingEngineImpl(): ZXingEngineImpl {
        return ZXingEngineImpl()
    }

    // ==============================
    // = Cache Engine 有效期键值对缓存 =
    // ==============================

    /**
     * 创建 DevCache ( DevUtils ) Cache Engine 实现
     * @param config Cache Config
     * @return DevCache ( DevUtils ) Cache Engine 实现
     */
    fun newDevCacheEngineImpl(config: CacheConfig): DevCacheEngineImpl {
        return DevCacheEngineImpl(config)
    }

    // ==========================
    // = EventBus Engine 事件总线 =
    // ==========================

    /**
     * 创建 LiveEventBus EventBus Engine 实现
     * @return LiveEventBus EventBus Engine 实现
     */
    fun newLiveEventBusEngineImpl(): LiveEventBusEngineImpl {
        return LiveEventBusEngineImpl()
    }

    // ================================
    // = Image Compress Engine 图片压缩 =
    // ================================

    /**
     * 创建 Compressor Image Compress Engine 实现
     * @return Compressor Image Compress Engine 实现
     */
    fun newCompressorEngineImpl(): CompressorEngineImpl {
        return CompressorEngineImpl()
    }

    /**
     * 创建 Luban Image Compress Engine 实现
     * @return Luban Image Compress Engine 实现
     */
    fun newLubanEngineImpl(): LubanEngineImpl {
        return LubanEngineImpl()
    }

    // ====================================
    // = Image Engine 图片加载、下载、转格式等 =
    // ====================================

    /**
     * 创建 Glide Image Engine 实现
     * @return Glide Image Engine 实现
     */
    fun newGlideEngineImpl(): GlideEngineImpl {
        return GlideEngineImpl()
    }

    // ===============
    // = JSON Engine =
    // ===============

    /**
     * 创建 Gson JSON Engine 实现 ( JSON Engine )
     * @return Gson JSON Engine 实现 ( JSON Engine )
     */
    fun newGsonEngineImpl(): GsonEngineImpl {
        return GsonEngineImpl()
    }

    /**
     * 创建 Fastjson JSON Engine 实现 ( JSON Engine )
     * @return Fastjson JSON Engine 实现 ( JSON Engine )
     */
    fun newFastjsonEngineImpl(): FastjsonEngineImpl {
        return FastjsonEngineImpl()
    }

    // ============================
    // = KeyValue Engine 键值对存储 =
    // ============================

    /**
     * 创建 MMKV Key-Value Engine 实现
     * @param config MMKV Config
     * @return MMKV Key-Value Engine 实现
     */
    fun newMMKVKeyValueEngineImpl(config: MMKVConfig): MMKVKeyValueEngineImpl {
        return MMKVKeyValueEngineImpl(config)
    }

    /**
     * 创建 SharedPreferences Key-Value Engine 实现
     * @param config SharedPreferences Config
     * @return SharedPreferences Key-Value Engine 实现
     */
    fun newSPKeyValueEngineImpl(config: SPConfig): SPKeyValueEngineImpl {
        return SPKeyValueEngineImpl(config)
    }

    // =====================
    // = Log Engine 日志打印 =
    // =====================

    // =============
    // = DevLogger =
    // =============

    /**
     * 创建 DevLogger Log Engine 实现
     * @param logConfig Log Config
     * @return DevLogger Log Engine 实现
     */
    fun newDevLoggerEngineImpl(logConfig: LogConfig?): DevLoggerEngineImpl {
        return newDevLoggerEngineImpl(logConfig) {
            // 属于 Debug 模式才打印日志
            DevUtils.isDebug()
        }
    }

    /**
     * 创建 DevLogger Log Engine 实现
     * @param logConfig Log Config
     * @param printLog 是否打印日志
     * @return DevLogger Log Engine 实现
     */
    fun newDevLoggerEngineImpl(
        logConfig: LogConfig?,
        printLog: () -> Boolean
    ): DevLoggerEngineImpl {
        return object : DevLoggerEngineImpl(logConfig) {
            override fun isPrintLog(): Boolean {
                return printLog()
            }
        }
    }

    // ==========
    // = Timber =
    // ==========

    /**
     * 创建 Timber Log Engine 实现
     * @return Timber Log Engine 实现
     * @see dev.engine.core.log.TimberEngineImpl
     */
    fun newTimberEngineImpl(): TimberEngineImpl {
        return newTimberEngineImpl {
            DevUtils.isDebug()
        }
    }

    /**
     * 创建 Timber Log Engine 实现
     * @param printLog 是否打印日志
     * @return Timber Log Engine 实现
     * @see dev.engine.core.log.TimberEngineImpl
     */
    fun newTimberEngineImpl(printLog: () -> Boolean): TimberEngineImpl {
        return object : TimberEngineImpl() {
            override fun isPrintLog(): Boolean {
                return printLog()
            }
        }
    }

    // =====================================
    // = Media Selector Engine 多媒体资源选择 =
    // =====================================

    /**
     * 创建 PictureSelector Media Selector Engine 实现
     * @return PictureSelector Media Selector Engine 实现
     */
    fun newPictureSelectorEngineImpl(): PictureSelectorEngineImpl {
        return PictureSelectorEngineImpl()
    }

    // ============================
    // = Permission Engine 权限申请 =
    // ============================

    /**
     * 创建 XXPermissions Engine 实现
     * @return XXPermissions Engine 实现
     */
    fun newXXPermissionsEngineImpl(): XXPermissionsEngineImpl {
        return XXPermissionsEngineImpl()
    }

    // ======================================
    // = Refresh Engine 下拉刷新、上拉加载 View =
    // ======================================

    /**
     * 创建 SmartRefreshLayout Refresh Engine 实现
     * @param config Refresh Config
     * @return SmartRefreshLayout Refresh Engine 实现
     */
    fun newSmartRefreshLayoutEngineImpl(
        config: RefreshConfig
    ): SmartRefreshLayoutEngineImpl {
        return SmartRefreshLayoutEngineImpl(config)
    }

    // ===============================
    // = PopTip Engine 非阻断式文本提示 =
    // ===============================

    /**
     * 创建 DialogX PopTip Engine 实现
     * @param config PopTip Config
     * @return DialogX PopTip Engine 实现
     */
    fun newDialogXPopTipEngineImpl(
        config: PopTipConfig
    ): DialogXPopTipEngineImpl {
        return DialogXPopTipEngineImpl(config)
    }

    // ====================================
    // = PopNotification Engine 简单通知提示 =
    // ====================================

    /**
     * 创建 DialogX PopNotification Engine 实现
     * @param config PopNotification Config
     * @return DialogX PopNotification Engine 实现
     */
    fun newDialogXPopNotificationEngineImpl(
        config: PopNotificationConfig
    ): DialogXPopNotificationEngineImpl {
        return DialogXPopNotificationEngineImpl(config)
    }

    // =======================
    // = Router Engine 页面路由 =
    // =======================

    /**
     * 创建 TheRouter Router Engine 实现
     * @param config Router Config
     * @return TheRouter Router Engine 实现
     */
    fun newTheRouterEngineImpl(
        config: RouterConfig = RouterConfig.create()
    ): TheRouterEngineImpl {
        return TheRouterEngineImpl(config)
    }

    // =================================
    // = Storage Engine 外部、内部文件存储 =
    // =================================

    /**
     * 创建 DevUtils MediaStore Engine 实现
     * @return DevUtils MediaStore Engine 实现
     */
    fun newDevMediaStoreEngineImpl(): DevMediaStoreEngineImpl {
        return DevMediaStoreEngineImpl()
    }

    // =======================
    // = Toast Engine 吐司提示 =
    // =======================

    /**
     * 默认初始化 Toaster Toast Engine 实现
     */
    fun newToasterEngineImpl(): ToasterEngineImpl {
        return ToasterEngineImpl()
    }

    // ======================
    // = WebView Engine 网页 =
    // ======================

    /**
     * 创建 System WebView Engine 实现
     * @param config WebView Config
     * @return System WebView Engine 实现
     */
    fun newWebViewEngineImpl(
        config: WebConfig
    ): WebViewEngineImpl {
        return WebViewEngineImpl(config)
    }

    // ===============
    // = 其他初始化方法 =
    // ===============

    /**
     * 初始化下拉刷新框架
     */
    private fun initializeSmartRefreshLayout() {
        // 设置全局的 Header 构建器
        SmartRefreshLayout.setDefaultRefreshHeaderCreator { context, layout ->
            return@setDefaultRefreshHeaderCreator ClassicsHeader(context)
        }
        // 设置全局的 Footer 构建器
        SmartRefreshLayout.setDefaultRefreshFooterCreator { context, layout ->
            return@setDefaultRefreshFooterCreator ClassicsFooter(context)
        }
    }
}