package echo.music.iad1tya

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ComponentCallbacks2
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.datastore.preferences.core.edit
import androidx.work.Configuration
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.disk.directory
import coil3.memory.MemoryCache
import coil3.request.CachePolicy
import coil3.request.allowHardware
import coil3.request.allowRgb565
import coil3.request.crossfade
import com.music.innertube.YouTube
import com.music.innertube.models.IpVersion
import com.music.innertube.models.YouTubeLocale
import com.music.kugou.KuGou
import dagger.hilt.android.HiltAndroidApp
import echo.music.iad1tya.constants.*
import echo.music.iad1tya.di.ApplicationScope
import echo.music.iad1tya.extensions.toEnum
import echo.music.iad1tya.extensions.toInetSocketAddress
import echo.music.iad1tya.utils.AppContextHolder
import echo.music.iad1tya.utils.CrashHandler
import echo.music.iad1tya.utils.LocalAlbumArtFetcher
import echo.music.iad1tya.utils.NewEpisodesWorker
import echo.music.iad1tya.utils.YouTubeThumbnailFallbackInterceptor
import echo.music.iad1tya.utils.dataStore
import echo.music.iad1tya.utils.reportException
import java.net.Authenticator
import java.net.PasswordAuthentication
import java.net.Proxy
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Credentials
import timber.log.Timber

@HiltAndroidApp
class App : Application(), SingletonImageLoader.Factory, Configuration.Provider {

  @Inject @ApplicationScope lateinit var applicationScope: CoroutineScope

  @Volatile private var cachedCoilCacheSize: Int? = null
  @Volatile private var imageLoaderCreated: Boolean = false

  override val workManagerConfiguration: Configuration
    get() =
      Configuration.Builder()
        .setMinimumLoggingLevel(
          if (BuildConfig.DEBUG) android.util.Log.DEBUG else android.util.Log.ERROR,
        )
        .build()

  override fun startForegroundService(service: Intent): android.content.ComponentName? {
    return try {
      super.startForegroundService(service)
    } catch (e: Exception) {
      if (
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
          e is android.app.ForegroundServiceStartNotAllowedException
      ) {
        Timber.e(e, "Suppressed ForegroundServiceStartNotAllowedException in App")
        null
      } else {
        throw e
      }
    }
  }

  @Suppress("DEPRECATION")
  override fun onTrimMemory(level: Int) {
    super.onTrimMemory(level)
    if (
      imageLoaderCreated &&
        (level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN ||
          level == ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW)
    ) {
      SingletonImageLoader.get(this).memoryCache?.clear()
    }
  }

  override fun onLowMemory() {
    super.onLowMemory()
    if (imageLoaderCreated) {
      SingletonImageLoader.get(this).memoryCache?.clear()
    }
  }

  private fun getCurrentProcessName(): String? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
      Application.getProcessName()
    } else {
      val pid = android.os.Process.myPid()
      val manager = getSystemService(Context.ACTIVITY_SERVICE) as? android.app.ActivityManager
      manager?.runningAppProcesses?.firstOrNull { it.pid == pid }?.processName
    }
  }

  private fun isCrashProcess(): Boolean {
    return getCurrentProcessName() == "$packageName:crash"
  }

  private fun isMainProcess(): Boolean {
    val processName = getCurrentProcessName()
    return processName == null || processName == packageName
  }

  override fun onCreate() {
    super.onCreate()

    if (isCrashProcess()) {
      CrashHandler.install(this)
      return
    }

    CrashHandler.install(this)

    if (!isMainProcess()) {
      return
    }

    AppContextHolder.initialize(this)
    echo.music.iad1tya.utils.cipher.CipherDeobfuscator.initialize(this)
    echo.music.iad1tya.utils.YTPlayerUtils.initialize()

    if (BuildConfig.DEBUG) {
      Timber.plant(Timber.DebugTree())
    }

    applicationScope.launch(Dispatchers.IO) {
      NewEpisodesWorker.schedule(this@App)
      try {
        java.net.InetAddress.getByName("music.youtube.com")
        java.net.InetAddress.getByName("youtubei.googleapis.com")
        java.net.InetAddress.getByName("googlevideo.com")
      } catch (_: Exception) {
      }
    }

    applicationScope.launch(Dispatchers.IO) {
      initializeSettings()
      echo.music.iad1tya.utils.InnerTubeXResolver.init(this@App)
      observeSettingsChanges()
    }
  }

  private suspend fun initializeSettings() {
    val settings = dataStore.data.first()
    cachedCoilCacheSize =
      try {
        settings[MaxImageCacheSizeKey]
      } catch (_: Exception) {
        null
      } ?: 128

    val locale = Locale.getDefault()
    val languageTag = locale.language

    YouTube.locale =
      YouTubeLocale(
        gl =
          settings[ContentCountryKey]?.takeIf { it != SYSTEM_DEFAULT }
            ?: locale.country.takeIf { it in CountryCodeToName }
            ?: "US",
        hl =
          settings[ContentLanguageKey]?.takeIf { it != SYSTEM_DEFAULT }
            ?: locale.language.takeIf { it in LanguageCodeToName }
            ?: languageTag.takeIf { it in LanguageCodeToName }
            ?: "en",
      )

    if (languageTag == "zh-TW") {
      KuGou.useTraditionalChinese = true
    }

    if (settings[ProxyEnabledKey] == true) {
      val username = settings[ProxyUsernameKey].orEmpty()
      val password = settings[ProxyPasswordKey].orEmpty()
      val type = settings[ProxyTypeKey].toEnum(defaultValue = Proxy.Type.HTTP)

      if (username.isNotEmpty() || password.isNotEmpty()) {
        if (type == Proxy.Type.HTTP) {
          YouTube.proxyAuth = Credentials.basic(username, password)
        } else {
          Authenticator.setDefault(
            object : Authenticator() {
              override fun getPasswordAuthentication(): PasswordAuthentication =
                PasswordAuthentication(username, password.toCharArray())
            },
          )
        }
      }
      try {
        settings[ProxyUrlKey]?.let { YouTube.proxy = Proxy(type, it.toInetSocketAddress()) }
      } catch (e: Exception) {
        withContext(Dispatchers.Main) {
          Toast.makeText(this@App, getString(R.string.failed_to_parse_proxy), Toast.LENGTH_SHORT)
            .show()
        }
        reportException(e)
      }
    }

    YouTube.useLoginForBrowse = settings[UseLoginForBrowse] ?: true
    YouTube.ipVersion =
      settings[IpVersionKey]?.toEnum(defaultValue = IpVersion.AUTO) ?: IpVersion.AUTO

    val engineName = settings[echo.music.iad1tya.constants.PlaybackEngineKey]
    echo.music.iad1tya.utils.YTPlayerUtils.playbackEngine =
      try {
        if (engineName != null) echo.music.iad1tya.constants.PlaybackEngine.valueOf(engineName)
        else echo.music.iad1tya.constants.PlaybackEngine.AUTO
      } catch (_: Exception) {
        echo.music.iad1tya.constants.PlaybackEngine.AUTO
      }

    val channel =
      NotificationChannel(
          "updates",
          getString(R.string.update_channel_name),
          NotificationManager.IMPORTANCE_DEFAULT,
        )
        .apply { description = getString(R.string.update_channel_desc) }
    val nm = getSystemService(NotificationManager::class.java)
    nm.createNotificationChannel(channel)
  }

  private fun observeSettingsChanges() {
    echo.music.iad1tya.utils.lastfm.LastFM.initialize(
      apiKey = BuildConfig.LASTFM_API_KEY.takeIf { it.isNotEmpty() } ?: "",
      secret = BuildConfig.LASTFM_SECRET.takeIf { it.isNotEmpty() } ?: "",
    )

    applicationScope.launch(Dispatchers.IO) {
      var lastVisitorData: String? = null
      var visitorInitialized = false
      var lastDataSyncId: String? = null
      var dataSyncInitialized = false
      var lastCookie: String? = null
      var cookieInitialized = false
      var lastLocaleKey: Triple<String?, String?, String?>? = null
      var lastIpVersion: String? = null
      var ipInitialized = false

      dataStore.data.collect { prefs ->
        val visitorData = runCatching { prefs[VisitorDataKey] }.getOrNull()
        if (!visitorInitialized || visitorData != lastVisitorData) {
          visitorInitialized = true
          lastVisitorData = visitorData
          YouTube.visitorData =
            visitorData?.takeIf { it != "null" }
              ?: YouTube.visitorData().getOrNull()?.also { newVisitorData ->
                dataStore.edit { settings -> settings[VisitorDataKey] = newVisitorData }
              }
        }

        val dataSyncId = runCatching { prefs[DataSyncIdKey] }.getOrNull()
        if (!dataSyncInitialized || dataSyncId != lastDataSyncId) {
          dataSyncInitialized = true
          lastDataSyncId = dataSyncId
          YouTube.dataSyncId = dataSyncId?.let {
            it.takeIf { !it.contains("||") }
              ?: it.takeIf { it.endsWith("||") }?.substringBefore("||")
              ?: it.substringAfter("||")
          }
        }

        val cookie = runCatching { prefs[InnerTubeCookieKey] }.getOrNull()
        if (!cookieInitialized || cookie != lastCookie) {
          cookieInitialized = true
          lastCookie = cookie
          try {
            YouTube.cookie = cookie
          } catch (e: Exception) {
            Timber.e(e, "Could not parse cookie. Clearing existing cookie.")
            forgetAccount(this@App)
          }
        }

        val localeKey =
          Triple(
            runCatching { prefs[ContentCountryKey] }.getOrNull(),
            runCatching { prefs[ContentLanguageKey] }.getOrNull(),
            runCatching { prefs[AppLanguageKey] }.getOrNull(),
          )
        if (localeKey != lastLocaleKey) {
          lastLocaleKey = localeKey
          val (contentCountry, contentLanguage, appLanguage) = localeKey
          val systemLocale = Locale.getDefault()
          val effectiveAppLocale =
            appLanguage?.takeUnless { it == SYSTEM_DEFAULT }?.let { Locale.forLanguageTag(it) }
              ?: systemLocale

          YouTube.locale =
            YouTubeLocale(
              gl =
                contentCountry?.takeIf { it != SYSTEM_DEFAULT }
                  ?: effectiveAppLocale.country.takeIf { it in CountryCodeToName }
                  ?: systemLocale.country.takeIf { it in CountryCodeToName }
                  ?: "US",
              hl =
                contentLanguage?.takeIf { it != SYSTEM_DEFAULT }
                  ?: effectiveAppLocale.toLanguageTag().takeIf { it in LanguageCodeToName }
                  ?: effectiveAppLocale.language.takeIf { it in LanguageCodeToName }
                  ?: "en",
            )
        }

        val ipVersion = runCatching { prefs[IpVersionKey] }.getOrNull()
        if (!ipInitialized || ipVersion != lastIpVersion) {
          ipInitialized = true
          lastIpVersion = ipVersion
          YouTube.ipVersion = ipVersion?.toEnum(defaultValue = IpVersion.AUTO) ?: IpVersion.AUTO
        }
      }
    }
  }

  override fun newImageLoader(context: PlatformContext): ImageLoader {
    imageLoaderCreated = true
    val cacheSize = cachedCoilCacheSize ?: 128
    return ImageLoader.Builder(this)
      .apply {
        crossfade(false)
        allowRgb565(true)
        allowHardware(Build.VERSION.SDK_INT >= Build.VERSION_CODES.P)
        components {
          add(YouTubeThumbnailFallbackInterceptor())
          add(LocalAlbumArtFetcher.Factory())
        }

        memoryCache { MemoryCache.Builder().maxSizePercent(context, 0.12).build() }
        if (cacheSize == 0) {
          diskCachePolicy(CachePolicy.DISABLED)
        } else {
          diskCache(
            DiskCache.Builder()
              .directory(cacheDir.resolve("coil"))
              .maxSizeBytes(cacheSize.coerceAtMost(256) * 1024 * 1024L)
              .build(),
          )
        }
      }
      .build()
  }

  companion object {
    suspend fun forgetAccount(context: Context) {
      context.dataStore.edit { settings ->
        settings.remove(InnerTubeCookieKey)
        settings.remove(VisitorDataKey)
        settings.remove(DataSyncIdKey)
        settings.remove(AccountNameKey)
        settings.remove(AccountEmailKey)
        settings.remove(AccountChannelHandleKey)
      }

      YouTube.cookie = null
      YouTube.visitorData = null
      YouTube.dataSyncId = null
      echo.music.iad1tya.utils.InnerTubeXResolver.onSessionChanged()

      withContext(Dispatchers.Main) {
        android.webkit.CookieManager.getInstance().apply {
          removeAllCookies {}
          flush()
        }
      }
    }
  }
}
