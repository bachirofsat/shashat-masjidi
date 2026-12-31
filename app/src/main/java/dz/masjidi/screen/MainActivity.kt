package dz.masjidi.screen

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import dz.masjidi.screen.audio.AdhanPlayer
import dz.masjidi.screen.calc.DailyPrayerTimes
import dz.masjidi.screen.calc.PrayerTimeCalculator
import dz.masjidi.screen.calc.PrayerType
import dz.masjidi.screen.data.*
import dz.masjidi.screen.ui.components.ZelligeBackground
import dz.masjidi.screen.ui.screens.*
import dz.masjidi.screen.ui.theme.ProvideMasjidiTheme
import dz.masjidi.screen.update.AppUpdateManager
import dz.masjidi.screen.update.RemoteUpdateInfo
import dz.masjidi.screen.update.UpdateCheckResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

private enum class AppScreen {
    MAIN, QURAN, HAMAYIM, QIBLA, MINISTRY, CALENDAR, IMAM_QR_MODAL, PIN_GATE, FORCE_CHANGE_PIN, SETTINGS, MOSQUE_PICKER, DOOR_POSTER, LANDING_PREVIEW
}

class MainActivity : ComponentActivity() {

    private lateinit var settingsRepo: SettingsRepository
    private lateinit var adhanPlayer: AdhanPlayer
    private lateinit var imamAuth: ImamAuthManager
    private lateinit var mosqueDb: MosqueDatabaseHelper
    private lateinit var quranDb: QuranDatabaseHelper
    private lateinit var hamayimRepo: HamayimRepository
    private lateinit var updateManager: AppUpdateManager

    // Observed by Compose whenever a deep link arrives via onCreate or onNewIntent
    private val incomingDeepLink = mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Keep screen on permanently for Mosque TV Box display
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        hideSystemBars()

        settingsRepo = SettingsRepository(this)
        adhanPlayer = AdhanPlayer(this)
        imamAuth = ImamAuthManager(this)
        mosqueDb = MosqueDatabaseHelper(this)
        quranDb = QuranDatabaseHelper(this)
        hamayimRepo = HamayimRepository(this)
        updateManager = AppUpdateManager(this)

        extractDeepLink(intent)

        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                ShashatMasjidiApp(
                    settingsRepo = settingsRepo,
                    adhanPlayer = adhanPlayer,
                    imamAuth = imamAuth,
                    mosqueDb = mosqueDb,
                    quranDb = quranDb,
                    hamayimRepo = hamayimRepo,
                    updateManager = updateManager,
                    incomingDeepLink = incomingDeepLink.value,
                    onConsumeDeepLink = { incomingDeepLink.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractDeepLink(intent)
    }

    private fun extractDeepLink(intent: Intent?) {
        val uri = intent?.data ?: return
        if (uri.scheme == "masjidi" && uri.host == "settings") {
            incomingDeepLink.value = uri
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    override fun onDestroy() {
        super.onDestroy()
        adhanPlayer.stop()
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}

@Composable
private fun ShashatMasjidiApp(
    settingsRepo: SettingsRepository,
    adhanPlayer: AdhanPlayer,
    imamAuth: ImamAuthManager,
    mosqueDb: MosqueDatabaseHelper,
    quranDb: QuranDatabaseHelper,
    hamayimRepo: HamayimRepository,
    updateManager: AppUpdateManager,
    incomingDeepLink: Uri?,
    onConsumeDeepLink: () -> Unit
) {
    var settings by remember { mutableStateOf(settingsRepo.load()) }
    var currentScreen by remember { mutableStateOf(AppScreen.MAIN) }
    var quranTargetPage by remember { mutableStateOf<Int?>(null) }
    var statusMessage by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    // OTA Auto-Update state
    var pendingUpdateInfo by remember { mutableStateOf<RemoteUpdateInfo?>(null) }
    var isDownloadingUpdate by remember { mutableStateOf(false) }
    var updateDownloadPct by remember { mutableIntStateOf(0) }
    var updateStatusText by remember { mutableStateOf("") }
    var needsInstallPerm by remember { mutableStateOf(false) }
    val cloudSyncManager = remember { CloudSyncManager() }

    // One-time background GeoJSON -> SQLite import, sync code init & cleanup of leftover update APKs
    LaunchedEffect(Unit) {
        if (settings.cloudSyncCode.isBlank()) {
            val withCode = settings.copy(cloudSyncCode = CloudSyncManager.generateMosqueSyncCode())
            settings = withCode
            settingsRepo.save(withCode)
        }
        withContext(Dispatchers.IO) {
            updateManager.cleanupOldUpdateFiles()
            if (!mosqueDb.isPopulated()) {
                mosqueDb.ensureImported()
            }
        }
    }

    // Live background sync from Imam's Phone Remote Control Portal (every 15 seconds; silent when offline)
    LaunchedEffect(settings.cloudSyncEnabled, settings.cloudSyncCode) {
        if (!settings.cloudSyncEnabled || settings.cloudSyncCode.isBlank()) return@LaunchedEffect
        delay(3_000L)
        while (true) {
            val currentSnapshot = settings
            val res = withContext(Dispatchers.IO) {
                cloudSyncManager.fetchRemoteSettings(currentSnapshot, currentSnapshot.cloudLastSyncedAt)
            }
            if (res.updatedSettings != null) {
                val synced = res.updatedSettings.copy(cloudLastSyncedAt = res.remoteUpdatedAt)
                settings = synced
                settingsRepo.save(synced)
                statusMessage = res.statusText
            }
            delay(15_000L)
        }
    }

    // Central Ministry & Wilaya Directorate Directives sync (every 60 seconds; silent when offline)
    LaunchedEffect(settings.centralDirectorateSyncEnabled, settings.wilayaCode) {
        if (!settings.centralDirectorateSyncEnabled) return@LaunchedEffect
        delay(6_000L)
        while (true) {
            val currentSnapshot = settings
            val res = withContext(Dispatchers.IO) {
                cloudSyncManager.fetchCentralDirectorateFeed(currentSnapshot, currentSnapshot.centralLastSyncedAt)
            }
            if (res.updatedSettings != null) {
                settings = res.updatedSettings
                settingsRepo.save(res.updatedSettings)
                statusMessage = res.statusText
            }
            delay(60_000L)
        }
    }

    // Silent background OTA update check (10s after start, then every 6 hours; zero impact when offline)
    LaunchedEffect(settings.autoCheckUpdates) {
        if (!settings.autoCheckUpdates) return@LaunchedEffect
        delay(10_000L)
        while (true) {
            val res = withContext(Dispatchers.IO) { updateManager.checkForUpdate() }
            if (res is UpdateCheckResult.UpdateAvailable) {
                pendingUpdateInfo = res.info
                updateStatusText = ""
            }
            delay(6 * 60 * 60 * 1000L)
        }
    }

    // Imam QR & PIN security state
    var pendingLoginMethod by remember { mutableStateOf(ImamLoginMethod.DIRECT_PIN) }
    var activeTempQrSession by remember { mutableStateOf<TempQrSession?>(null) }
    var qrRejectionMessage by remember { mutableStateOf<String?>(null) }
    var showPrintableQrModal by remember { mutableStateOf(false) }
    var permanentQrDeepLink by remember { mutableStateOf(imamAuth.buildPermanentQrDeepLink()) }
    var recentLogins by remember { mutableStateOf(imamAuth.getRecentLogins()) }

    // Process incoming deep links: masjidi://settings?token=XXXX&exp=TIMESTAMP or ?ptoken=YYYY
    LaunchedEffect(incomingDeepLink) {
        val uri = incomingDeepLink ?: return@LaunchedEffect
        onConsumeDeepLink()
        when (val result = imamAuth.validateDeepLink(uri, settings.qrLoginEnabled)) {
            is QrLinkValidationResult.Valid -> {
                pendingLoginMethod = result.method
                activeTempQrSession = null
                qrRejectionMessage = null
                statusMessage = ""
                // ALWAYS enforce PIN entry even after scanning a valid QR code
                currentScreen = AppScreen.PIN_GATE
            }
            is QrLinkValidationResult.Rejected -> {
                qrRejectionMessage = result.message
            }
        }
    }

    // Live clock state updated every second
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val nowCal = remember(nowMillis) {
        Calendar.getInstance().apply { timeInMillis = nowMillis }
    }

    val todayPrayers = remember(
        nowCal.get(Calendar.DAY_OF_YEAR),
        nowCal.get(Calendar.YEAR),
        settings.latitude,
        settings.longitude,
        settings.fajrOffset,
        settings.sunriseOffset,
        settings.dhuhrOffset,
        settings.asrOffset,
        settings.maghribOffset,
        settings.ishaOffset
    ) {
        PrayerTimeCalculator.calculateForCalendar(
            cal = nowCal,
            latitude = settings.latitude,
            longitude = settings.longitude,
            offsets = settings.prayerOffsets()
        )
    }

    // Overlays state
    var activeAdhanPrayer by remember { mutableStateOf<PrayerType?>(null) }
    var activeSilencePrayer by remember { mutableStateOf<PrayerType?>(null) }
    var silenceRemainingSec by remember { mutableIntStateOf(0) }

    // Deduplication keys so alerts/adhan fire once per prayer per day
    var lastTriggeredAdhanKey by remember { mutableStateOf("") }
    var lastTriggeredPreAlertKey by remember { mutableStateOf("") }
    var lastTriggeredIqamaKey by remember { mutableStateOf("") }

    // Countdown & automatic scheduler
    val countdownState = remember(nowMillis, todayPrayers, settings) {
        computeCountdownState(nowCal, todayPrayers, settings)
    }

    // Automatic triggers every second
    LaunchedEffect(nowMillis) {
        val dayKey = "${nowCal.get(Calendar.YEAR)}-${nowCal.get(Calendar.DAY_OF_YEAR)}"
        val nowSecOfDay = nowCal.get(Calendar.HOUR_OF_DAY) * 3600 +
            nowCal.get(Calendar.MINUTE) * 60 +
            nowCal.get(Calendar.SECOND)

        if (activeSilencePrayer != null) {
            if (silenceRemainingSec > 1) {
                silenceRemainingSec -= 1
            } else {
                activeSilencePrayer = null
                silenceRemainingSec = 0
            }
        }

        for (prayer in PrayerType.entries) {
            if (!prayer.hasAdhan) continue
            val prayerSec = todayPrayers.timeMinutes(prayer) * 60
            val iqamaSec = prayerSec + settings.iqamaMinutes(prayer) * 60
            val preAlertSec = prayerSec - 5 * 60

            val preKey = "$dayKey-${prayer.name}-pre"
            if (settings.preAdhanAlertEnabled &&
                nowSecOfDay in preAlertSec..(preAlertSec + 2) &&
                lastTriggeredPreAlertKey != preKey
            ) {
                lastTriggeredPreAlertKey = preKey
                adhanPlayer.playAlertChime(settings.adhanVolume)
            }

            val adhanKey = "$dayKey-${prayer.name}-adhan"
            if (settings.adhanEnabled &&
                nowSecOfDay in prayerSec..(prayerSec + 2) &&
                lastTriggeredAdhanKey != adhanKey
            ) {
                lastTriggeredAdhanKey = adhanKey
                activeAdhanPrayer = prayer
                adhanPlayer.playAdhan(
                    isFajr = (prayer == PrayerType.FAJR),
                    volume = settings.adhanVolume,
                    customRegularPath = settings.customAdhanRegularPath,
                    customFajrPath = settings.customAdhanFajrPath,
                    onComplete = { activeAdhanPrayer = null }
                )
            }

            val iqamaKey = "$dayKey-${prayer.name}-iqama"
            if (nowSecOfDay in iqamaSec..(iqamaSec + 2) &&
                lastTriggeredIqamaKey != iqamaKey
            ) {
                lastTriggeredIqamaKey = iqamaKey
                if (settings.iqamaAlertEnabled) {
                    adhanPlayer.playAlertChime(settings.adhanVolume)
                }
                activeAdhanPrayer = null
                adhanPlayer.stop()
                activeSilencePrayer = prayer
                silenceRemainingSec = settings.prayerSilenceMinutes * 60
            }
        }
    }

    // Storage Access Framework launchers for custom audio, custom Qandusi TTF font, JSON export/import
    val pickRegularAdhanLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val savedPath = settingsRepo.copyUriToInternalFile(uri, "custom_adhan_regular.audio")
            if (savedPath != null) {
                settings = settings.copy(customAdhanRegularPath = savedPath)
                settingsRepo.save(settings)
                statusMessage = "تم حفظ ملف الأذان العادي المخصص بنجاح"
            }
        }
    }

    val pickFajrAdhanLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val savedPath = settingsRepo.copyUriToInternalFile(uri, "custom_adhan_fajr.audio")
            if (savedPath != null) {
                settings = settings.copy(customAdhanFajrPath = savedPath)
                settingsRepo.save(settings)
                statusMessage = "تم حفظ ملف أذان الفجر المخصص بنجاح"
            }
        }
    }

    val pickFontLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val savedPath = settingsRepo.copyUriToInternalFile(uri, "custom_qandusi.ttf")
            if (savedPath != null) {
                settings = settings.copy(customFontPath = savedPath)
                settingsRepo.save(settings)
                statusMessage = "تم استيراد الخط القندوسي المخصص وتطبيقه بنجاح"
            }
        }
    }

    val exportSettingsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            val ok = settingsRepo.exportToUri(uri, settings)
            statusMessage = if (ok) "تم تصدير الإعدادات بنجاح" else "تعذر تصدير الإعدادات"
        }
    }

    val importSettingsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val imported = settingsRepo.importFromUri(uri)
            if (imported != null) {
                settings = imported
                statusMessage = "تم استيراد الإعدادات وتطبيقها بنجاح"
            } else {
                statusMessage = "ملف الإعدادات غير صالح"
            }
        }
    }

    // Back button behavior for TV remote & phone
    BackHandler(
        enabled = activeAdhanPrayer != null ||
            activeSilencePrayer != null ||
            qrRejectionMessage != null ||
            showPrintableQrModal ||
            currentScreen != AppScreen.MAIN
    ) {
        when {
            qrRejectionMessage != null -> qrRejectionMessage = null
            showPrintableQrModal -> showPrintableQrModal = false
            activeAdhanPrayer != null -> {
                adhanPlayer.stop()
                activeAdhanPrayer = null
            }
            activeSilencePrayer != null -> {
                activeSilencePrayer = null
                silenceRemainingSec = 0
            }
            currentScreen == AppScreen.IMAM_QR_MODAL -> {
                imamAuth.cancelActiveTempQrSession()
                activeTempQrSession = null
                currentScreen = AppScreen.MAIN
            }
            currentScreen == AppScreen.MOSQUE_PICKER ||
                currentScreen == AppScreen.DOOR_POSTER ||
                currentScreen == AppScreen.LANDING_PREVIEW -> {
                currentScreen = AppScreen.SETTINGS
            }
            currentScreen != AppScreen.MAIN -> {
                currentScreen = AppScreen.MAIN
            }
        }
    }

    val context = androidx.compose.ui.platform.LocalContext.current
    fun openExternalUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            statusMessage = "تعذر فتح الرابط على هذا الجهاز: $url"
        }
    }

    ProvideMasjidiTheme(
        zelligeStyle = settings.zelligeStyle,
        customFontPath = settings.customFontPath
    ) {
        ZelligeBackground(
            backgroundPhoto = settings.backgroundPhoto,
            photoDimming = settings.photoDimming,
            zelligeIntensity = settings.zelligeIntensity
        ) {
            when (currentScreen) {
                AppScreen.MAIN -> MainPrayerScreen(
                    settings = settings,
                    nowCal = nowCal,
                    todayPrayers = todayPrayers,
                    countdownState = countdownState,
                    onOpenQibla = { currentScreen = AppScreen.QIBLA },
                    onOpenQuran = {
                        quranTargetPage = null
                        currentScreen = AppScreen.QURAN
                    },
                    onOpenHamayim = { currentScreen = AppScreen.HAMAYIM },
                    onOpenMinistry = { currentScreen = AppScreen.MINISTRY },
                    onOpenCalendar = { currentScreen = AppScreen.CALENDAR },
                    onOpenSettings = {
                        // Settings are ALWAYS protected by PIN
                        statusMessage = ""
                        pendingLoginMethod = ImamLoginMethod.DIRECT_PIN
                        currentScreen = AppScreen.PIN_GATE
                    },
                    onOpenImamLogin = {
                        statusMessage = ""
                        if (settings.qrLoginEnabled) {
                            activeTempQrSession = imamAuth.generateTempQrSession(settings.qrExpiryMinutes)
                            currentScreen = AppScreen.IMAM_QR_MODAL
                        } else {
                            pendingLoginMethod = ImamLoginMethod.DIRECT_PIN
                            currentScreen = AppScreen.PIN_GATE
                        }
                    }
                )

                AppScreen.QURAN -> QuranMushafScreen(
                    quranDb = quranDb,
                    useArabicIndic = settings.useArabicIndicDigits,
                    initialPageOverride = quranTargetPage,
                    onBack = {
                        quranTargetPage = null
                        currentScreen = AppScreen.MAIN
                    }
                )

                AppScreen.HAMAYIM -> HamayimScreen(
                    settings = settings,
                    nowCal = nowCal,
                    todayPrayers = todayPrayers,
                    hamayimRepo = hamayimRepo,
                    onOpenMushafPage = { page ->
                        quranTargetPage = page
                        currentScreen = AppScreen.QURAN
                    },
                    onOpenExternalUrl = { url -> openExternalUrl(url) },
                    onBack = { currentScreen = AppScreen.MAIN }
                )

                AppScreen.QIBLA -> QiblaScreen(
                    settings = settings,
                    onBack = { currentScreen = AppScreen.MAIN }
                )

                AppScreen.MINISTRY -> MinistryScreen(
                    settings = settings,
                    onOpenCalendar = { currentScreen = AppScreen.CALENDAR },
                    onOpenExternalUrl = { url -> openExternalUrl(url) },
                    onBack = { currentScreen = AppScreen.MAIN }
                )

                AppScreen.CALENDAR -> MonthlyCalendarScreen(
                    settings = settings,
                    onBack = { currentScreen = AppScreen.MAIN }
                )

                AppScreen.IMAM_QR_MODAL -> {
                    val session = activeTempQrSession ?: imamAuth.generateTempQrSession(settings.qrExpiryMinutes).also {
                        activeTempQrSession = it
                    }
                    ImamTempQrModal(
                        session = session,
                        qrLoginEnabled = settings.qrLoginEnabled,
                        useArabicIndic = settings.useArabicIndicDigits,
                        onRegenerate = {
                            activeTempQrSession = imamAuth.generateTempQrSession(settings.qrExpiryMinutes)
                        },
                        onEnterPinDirectly = {
                            imamAuth.cancelActiveTempQrSession()
                            activeTempQrSession = null
                            pendingLoginMethod = ImamLoginMethod.DIRECT_PIN
                            currentScreen = AppScreen.PIN_GATE
                        },
                        onCancel = {
                            imamAuth.cancelActiveTempQrSession()
                            activeTempQrSession = null
                            currentScreen = AppScreen.MAIN
                        }
                    )
                }

                AppScreen.PIN_GATE -> PinGateScreen(
                    loginMethod = pendingLoginMethod,
                    isDefaultPinActive = imamAuth.mustChangeDefaultPin(),
                    verifyPin = { candidate -> imamAuth.verifyPin(candidate) },
                    onUnlocked = {
                        if (imamAuth.mustChangeDefaultPin()) {
                            currentScreen = AppScreen.FORCE_CHANGE_PIN
                        } else {
                            imamAuth.recordSuccessfulLogin(pendingLoginMethod)
                            recentLogins = imamAuth.getRecentLogins()
                            currentScreen = AppScreen.SETTINGS
                        }
                    },
                    onCancel = { currentScreen = AppScreen.MAIN }
                )

                AppScreen.FORCE_CHANGE_PIN -> ForceChangePinScreen(
                    onPinChanged = { newPin ->
                        if (imamAuth.updatePin(newPin)) {
                            imamAuth.recordSuccessfulLogin(pendingLoginMethod)
                            recentLogins = imamAuth.getRecentLogins()
                            statusMessage = "تم تغيير رمز PIN السري بنجاح وحفظه محلياً"
                            currentScreen = AppScreen.SETTINGS
                        }
                    },
                    onCancel = { currentScreen = AppScreen.MAIN }
                )

                AppScreen.SETTINGS -> SettingsScreen(
                    settings = settings,
                    statusMessage = statusMessage,
                    recentLogins = recentLogins,
                    onUpdate = { updated ->
                        settings = updated
                        settingsRepo.save(updated)
                    },
                    onOpenMosquePicker = { currentScreen = AppScreen.MOSQUE_PICKER },
                    onTestDownloadLink = { url -> openExternalUrl(url) },
                    onOpenLandingPreview = { currentScreen = AppScreen.LANDING_PREVIEW },
                    onOpenDoorPoster = { currentScreen = AppScreen.DOOR_POSTER },
                    appVersionLabel = "v${updateManager.getCurrentVersionName()}",
                    onCheckUpdateNow = {
                        statusMessage = "جاري التحقق من وجود تحديث..."
                        coroutineScope.launch {
                            when (val res = withContext(Dispatchers.IO) { updateManager.checkForUpdate() }) {
                                is UpdateCheckResult.UpdateAvailable -> {
                                    statusMessage = "يوجد تحديث جديد v${res.info.versionName}!"
                                    updateStatusText = ""
                                    needsInstallPerm = false
                                    pendingUpdateInfo = res.info
                                }
                                is UpdateCheckResult.UpToDate -> {
                                    statusMessage = "أنت تستخدم أحدث إصدار بالفعل (v${res.currentVersionName})"
                                }
                                is UpdateCheckResult.OfflineOrError -> {
                                    statusMessage = res.reason
                                }
                            }
                        }
                    },
                    onOpenImamRemotePortal = {
                        openExternalUrl(CloudSyncManager.buildImamPortalUrl(settings.cloudSyncCode))
                    },
                    onSyncCloudNow = {
                        statusMessage = "جاري المزامنة مع لوحة جوال الإمام..."
                        coroutineScope.launch {
                            val currentSnapshot = settings
                            val res = withContext(Dispatchers.IO) {
                                cloudSyncManager.fetchRemoteSettings(currentSnapshot, 0L)
                            }
                            if (res.updatedSettings != null) {
                                val synced = res.updatedSettings.copy(cloudLastSyncedAt = res.remoteUpdatedAt)
                                settings = synced
                                settingsRepo.save(synced)
                            }
                            statusMessage = res.statusText
                        }
                    },
                    onOpenMinistryCentralPortal = {
                        openExternalUrl(CloudSyncManager.MINISTRY_ADMIN_PORTAL_URL)
                    },
                    onSyncCentralNow = {
                        statusMessage = "جاري جلب البيانات الرسمية من القاعدة المركزية..."
                        coroutineScope.launch {
                            val currentSnapshot = settings
                            val res = withContext(Dispatchers.IO) {
                                cloudSyncManager.fetchCentralDirectorateFeed(currentSnapshot, 0L)
                            }
                            if (res.updatedSettings != null) {
                                settings = res.updatedSettings
                                settingsRepo.save(res.updatedSettings)
                            }
                            statusMessage = res.statusText
                        }
                    },
                    onChangePin = { newPin ->
                        if (imamAuth.updatePin(newPin)) {
                            statusMessage = "تم تحديث رمز PIN السري بنجاح"
                        }
                    },
                    onOpenPrintableQr = {
                        permanentQrDeepLink = imamAuth.buildPermanentQrDeepLink()
                        showPrintableQrModal = true
                    },
                    onTestAdhanRegular = {
                        adhanPlayer.playAdhan(
                            isFajr = false,
                            volume = settings.adhanVolume,
                            customRegularPath = settings.customAdhanRegularPath,
                            customFajrPath = settings.customAdhanFajrPath
                        )
                        statusMessage = "جاري تشغيل تجربة الأذان العادي..."
                    },
                    onTestAdhanFajr = {
                        adhanPlayer.playAdhan(
                            isFajr = true,
                            volume = settings.adhanVolume,
                            customRegularPath = settings.customAdhanRegularPath,
                            customFajrPath = settings.customAdhanFajrPath
                        )
                        statusMessage = "جاري تشغيل تجربة أذان الفجر (الصلاة خير من النوم)..."
                    },
                    onStopTestAdhan = {
                        adhanPlayer.stop()
                        statusMessage = "تم إيقاف الصوت"
                    },
                    onPreviewAdhanScreen = {
                        currentScreen = AppScreen.MAIN
                        activeAdhanPrayer = PrayerType.FAJR
                        adhanPlayer.playAdhan(
                            isFajr = true,
                            volume = settings.adhanVolume,
                            customRegularPath = settings.customAdhanRegularPath,
                            customFajrPath = settings.customAdhanFajrPath,
                            onComplete = { activeAdhanPrayer = null }
                        )
                    },
                    onPreviewBlackScreen = {
                        currentScreen = AppScreen.MAIN
                        activeSilencePrayer = PrayerType.MAGHRIB
                        silenceRemainingSec = settings.prayerSilenceMinutes * 60
                    },
                    onPickCustomAdhanRegular = { pickRegularAdhanLauncher.launch(arrayOf("audio/*")) },
                    onPickCustomAdhanFajr = { pickFajrAdhanLauncher.launch(arrayOf("audio/*")) },
                    onPickCustomFont = { pickFontLauncher.launch(arrayOf("*/*")) },
                    onExportSettings = { exportSettingsLauncher.launch("shashat_masjidi_settings.json") },
                    onImportSettings = { importSettingsLauncher.launch(arrayOf("application/json", "*/*")) },
                    onBack = { currentScreen = AppScreen.MAIN }
                )

                AppScreen.MOSQUE_PICKER -> MosquePickerScreen(
                    mosqueDb = mosqueDb,
                    currentSettings = settings,
                    onSelectMosque = { picked ->
                        val addr = buildList {
                            if (picked.addrStreet.isNotBlank()) add(picked.addrStreet)
                            if (picked.addrCity.isNotBlank()) add(picked.addrCity)
                            if (isEmpty()) add("${picked.communeName}، ولاية ${picked.wilayaName}")
                        }.joinToString(" — ")
                        val updated = settings.copy(
                            mosqueName = picked.displayName,
                            mosqueAddress = addr,
                            wilayaCode = picked.wilayaCode,
                            wilayaName = picked.wilayaName,
                            communeName = picked.communeName,
                            latitude = picked.latitude,
                            longitude = picked.longitude,
                            useManualCoords = false
                        )
                        settings = updated
                        settingsRepo.save(updated)
                        statusMessage = "تم اختيار «${picked.displayName}» وتحديث المواقيت والقبلة ورمز QR تلقائياً (يمكنك التعديل يدوياً)"
                        currentScreen = AppScreen.SETTINGS
                    },
                    onBack = { currentScreen = AppScreen.SETTINGS }
                )

                AppScreen.DOOR_POSTER -> MosqueDoorPosterScreen(
                    settings = settings,
                    todayPrayers = todayPrayers,
                    onBack = { currentScreen = AppScreen.SETTINGS }
                )

                AppScreen.LANDING_PREVIEW -> MosqueLandingPreviewScreen(
                    settings = settings,
                    todayPrayers = todayPrayers,
                    countdownState = countdownState,
                    onOpenDownloadLink = { url -> openExternalUrl(url) },
                    onOpenMapLink = { url -> openExternalUrl(url) },
                    onBack = { currentScreen = AppScreen.SETTINGS }
                )
            }

            // Permanent Printable Admin QR Modal (inside Settings)
            if (showPrintableQrModal) {
                PrintableAdminQrModal(
                    deepLink = permanentQrDeepLink,
                    mosqueName = settings.mosqueName,
                    onRegenerate = {
                        imamAuth.regeneratePermanentQrToken()
                        permanentQrDeepLink = imamAuth.buildPermanentQrDeepLink()
                        statusMessage = "تم إلغاء الرمز المطبوع القديم وتوليد رمز دائم جديد"
                    },
                    onRevoke = {
                        imamAuth.revokePermanentQrToken()
                        permanentQrDeepLink = ""
                        statusMessage = "تم إلغاء الرمز الإداري الدائم"
                    },
                    onClose = { showPrintableQrModal = false }
                )
            }

            // Rejected / Expired QR Overlay
            qrRejectionMessage?.let { msg ->
                QrRejectedOverlay(
                    message = msg,
                    onDismiss = { qrRejectionMessage = null }
                )
            }

            // Full-screen Adhan Overlay
            activeAdhanPrayer?.let { prayer ->
                AdhanOverlayScreen(
                    prayer = prayer,
                    mosqueName = settings.mosqueName,
                    volume = settings.adhanVolume,
                    useArabicIndic = settings.useArabicIndicDigits,
                    onVolumeChange = { newVol ->
                        settings = settings.copy(adhanVolume = newVol)
                        settingsRepo.save(settings)
                        adhanPlayer.setVolume(newVol)
                    },
                    onStopAdhan = {
                        adhanPlayer.stop()
                        activeAdhanPrayer = null
                    }
                )
            }

            // Calm Black Prayer Screen ("أغلق هاتفك")
            activeSilencePrayer?.let { prayer ->
                PrayerSilenceScreen(
                    prayer = prayer,
                    remainingSeconds = silenceRemainingSec,
                    useArabicIndic = settings.useArabicIndicDigits,
                    onExitSilence = {
                        activeSilencePrayer = null
                        silenceRemainingSec = 0
                    }
                )
            }
            // OTA Auto-Update Overlay (never interrupts Adhan or Prayer Silence)
            val updateInfo = pendingUpdateInfo
            if (updateInfo != null && activeAdhanPrayer == null && activeSilencePrayer == null) {
                AppUpdateOverlay(
                    updateInfo = updateInfo,
                    isDownloading = isDownloadingUpdate,
                    downloadPercent = updateDownloadPct,
                    updateStatusText = updateStatusText,
                    needsInstallPermission = needsInstallPerm,
                    onGrantInstallPermission = {
                        updateManager.openInstallPermissionSettings()
                        needsInstallPerm = false
                        updateStatusText = "بعد تفعيل الإذن، اضغط «تحميل وتثبيت التحديث الآن»"
                    },
                    onStartDownloadAndInstall = {
                        if (!updateManager.canRequestPackageInstalls()) {
                            needsInstallPerm = true
                            updateStatusText = "يرجى السماح لتطبيق «شاشة مسجدي» بتثبيت التحديثات مرة واحدة فقط"
                            return@AppUpdateOverlay
                        }
                        isDownloadingUpdate = true
                        updateDownloadPct = 0
                        updateStatusText = ""
                        coroutineScope.launch {
                            val file = withContext(Dispatchers.IO) {
                                updateManager.downloadApk(updateInfo.apkUrl) { pct ->
                                    updateDownloadPct = pct
                                }
                            }
                            isDownloadingUpdate = false
                            if (file != null) {
                                val launched = updateManager.launchApkInstaller(file)
                                if (launched) {
                                    updateStatusText = "تم تجهيز التحديث — اضغط «تحديث / Install» لإتمام التثبيت"
                                } else {
                                    updateStatusText = "تعذر فتح المثبّت، تأكد من صلاحية تثبيت التطبيقات"
                                }
                            } else {
                                updateStatusText = "تعذر تحميل ملف التحديث، تحقق من اتصال الأنترنت وحاول مجدداً"
                            }
                        }
                    },
                    onDismiss = {
                        if (!isDownloadingUpdate) {
                            pendingUpdateInfo = null
                            updateStatusText = ""
                        }
                    }
                )
            }
        }
    }
}

private fun computeCountdownState(
    nowCal: Calendar,
    todayPrayers: DailyPrayerTimes,
    settings: MosqueSettings
): PrayerCountdownState {
    val nowSec = nowCal.get(Calendar.HOUR_OF_DAY) * 3600 +
        nowCal.get(Calendar.MINUTE) * 60 +
        nowCal.get(Calendar.SECOND)

    for (prayer in PrayerType.entries) {
        if (!prayer.hasAdhan) continue
        val adhanSec = todayPrayers.timeMinutes(prayer) * 60
        val iqamaSec = adhanSec + settings.iqamaMinutes(prayer) * 60
        if (nowSec in adhanSec until iqamaSec) {
            return PrayerCountdownState(
                nextPrayer = prayer,
                countdownSeconds = iqamaSec - nowSec,
                isIqamaCountdown = true,
                activeIqamaPrayer = prayer
            )
        }
    }

    for (prayer in PrayerType.entries) {
        val pSec = todayPrayers.timeMinutes(prayer) * 60
        if (pSec > nowSec) {
            val remaining = pSec - nowSec
            return PrayerCountdownState(
                nextPrayer = prayer,
                countdownSeconds = remaining,
                isIqamaCountdown = false,
                isPreAdhanWarning = prayer.hasAdhan && remaining <= 5 * 60
            )
        }
    }

    val tomorrowFajrSec = todayPrayers.fajrMinutes * 60 + 24 * 3600
    return PrayerCountdownState(
        nextPrayer = PrayerType.FAJR,
        countdownSeconds = (tomorrowFajrSec - nowSec).coerceAtLeast(0),
        isIqamaCountdown = false
    )
}
