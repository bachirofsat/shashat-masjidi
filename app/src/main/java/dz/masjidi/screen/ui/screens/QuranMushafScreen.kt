package dz.masjidi.screen.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dz.masjidi.screen.R
import dz.masjidi.screen.calc.HijriCalendarHelper
import dz.masjidi.screen.data.*
import dz.masjidi.screen.ui.components.TvActionCard
import dz.masjidi.screen.ui.components.Zellige3DIcon
import dz.masjidi.screen.ui.theme.LocalMasjidiFonts
import dz.masjidi.screen.ui.theme.LocalMasjidiPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class MushafMode(val label: String) {
    READER("المصحف"),
    SURAHS("السور (114)"),
    JUZ_HIZB("الأجزاء والأحزاب"),
    SEARCH("بحث في النص"),
    KHATMA("الختمة والورد")
}

@Composable
fun QuranMushafScreen(
    quranDb: QuranDatabaseHelper,
    useArabicIndic: Boolean,
    initialPageOverride: Int? = null,
    onBack: () -> Unit
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current

    val warshFont = remember { FontFamily(Font(R.font.kfgqpc_warsh)) }
    val hafsFont = remember { FontFamily(Font(R.font.kfgqpc_hafs)) }

    var readerPrefs by remember {
        mutableStateOf(
            quranDb.loadPrefs().let { prefs ->
                if (initialPageOverride != null && initialPageOverride in 1..604) {
                    prefs.copy(lastPage = initialPageOverride).also { quranDb.savePrefs(it) }
                } else prefs
            }
        )
    }
    var activeMode by remember { mutableStateOf(MushafMode.READER) }
    var isImporting by remember { mutableStateOf(!quranDb.isImported(readerPrefs.riwaya)) }

    var surahs by remember { mutableStateOf<List<QuranSurahInfo>>(emptyList()) }
    var pageAyahs by remember { mutableStateOf<List<QuranAyah>>(emptyList()) }

    fun updatePrefs(newPrefs: QuranReaderPrefs) {
        readerPrefs = newPrefs
        quranDb.savePrefs(newPrefs)
    }

    fun navigateToPage(targetPage: Int, countForWird: Boolean = false) {
        val clamped = targetPage.coerceIn(1, 604)
        var nextToday = readerPrefs.todayPagesRead
        var nextKhatma = readerPrefs.khatmaPagesCount
        var nextCompleted = readerPrefs.completedKhatmas
        if (countForWird && clamped != readerPrefs.lastPage) {
            nextToday += 1
            nextKhatma += 1
            if (nextKhatma >= 604) {
                nextCompleted += 1
                nextKhatma = 0
            }
        }
        updatePrefs(
            readerPrefs.copy(
                lastPage = clamped,
                todayPagesRead = nextToday,
                khatmaPagesCount = nextKhatma,
                completedKhatmas = nextCompleted
            )
        )
        activeMode = MushafMode.READER
    }

    // One-time import for the selected Riwaya on IO dispatcher
    LaunchedEffect(readerPrefs.riwaya) {
        isImporting = !quranDb.isImported(readerPrefs.riwaya)
        withContext(Dispatchers.IO) {
            quranDb.ensureImported(readerPrefs.riwaya)
        }
        surahs = withContext(Dispatchers.IO) { quranDb.getSurahs(readerPrefs.riwaya) }
        isImporting = false
    }

    // Load current page verses whenever page or riwaya changes
    LaunchedEffect(isImporting, readerPrefs.riwaya, readerPrefs.lastPage) {
        if (!isImporting) {
            pageAyahs = withContext(Dispatchers.IO) {
                quranDb.getPageAyahs(readerPrefs.riwaya, readerPrefs.lastPage)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // TOP BAR
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.topBarGreen)
                .border(1.5.dp, palette.gold, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Zellige3DIcon(type = ZelligeIconType.MUSHAF, size = 34.dp)
                Column {
                    Text(
                        text = "المصحف الشريف",
                        color = palette.goldBright,
                        fontFamily = fonts.calligraphic,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                    Text(
                        text = "رواية ${readerPrefs.riwaya.arabicLabel} • نص موثّق من مجمع الملك فهد",
                        color = palette.mutedText,
                        fontFamily = fonts.body,
                        fontSize = 10.sp
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                // Switch Warsh / Hafs
                TvActionCard(
                    onClick = {
                        val nextR = if (readerPrefs.riwaya == QuranRiwaya.WARSH) QuranRiwaya.HAFS else QuranRiwaya.WARSH
                        updatePrefs(readerPrefs.copy(riwaya = nextR))
                    },
                    containerColor = palette.cardActiveBg,
                    padding = PaddingValues(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (readerPrefs.riwaya == QuranRiwaya.WARSH) "📖 ورش (تبديل لحفص)" else "📖 حفص (تبديل لورش)",
                        color = palette.goldBright,
                        fontFamily = fonts.body,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }

                // Paper / Night mode
                TvActionCard(
                    onClick = { updatePrefs(readerPrefs.copy(paperMode = !readerPrefs.paperMode)) },
                    padding = PaddingValues(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (readerPrefs.paperMode) "🌙 ليلي" else "📜 ورقي",
                        color = palette.ivory,
                        fontFamily = fonts.body,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }

                TvActionCard(
                    onClick = onBack,
                    padding = PaddingValues(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text("رجوع", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        // SUB-TABS
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MushafMode.entries.forEach { m ->
                val sel = activeMode == m
                TvActionCard(
                    onClick = { activeMode = m },
                    containerColor = if (sel) palette.cardActiveBg else palette.cardBg,
                    borderColor = if (sel) palette.goldBright else palette.gold.copy(alpha = 0.35f),
                    padding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = m.label,
                        color = if (sel) palette.goldBright else palette.ivory,
                        fontFamily = fonts.body,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
            }
        }

        // CONTENT
        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
            if (isImporting) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.cardBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "جاري تجهيز المصحف الشريف (${readerPrefs.riwaya.arabicLabel}) في قاعدة البيانات المحلية...\nيتم ذلك مرة واحدة فقط ليعمل 100% بدون أنترنت",
                        color = palette.goldBright,
                        fontFamily = fonts.body,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                when (activeMode) {
                    MushafMode.READER -> MushafPageReaderView(
                        prefs = readerPrefs,
                        ayahs = pageAyahs,
                        quranFont = if (readerPrefs.riwaya == QuranRiwaya.WARSH) warshFont else hafsFont,
                        useArabicIndic = useArabicIndic,
                        onPrevPage = { navigateToPage(readerPrefs.lastPage - 1, countForWird = false) },
                        onNextPage = { navigateToPage(readerPrefs.lastPage + 1, countForWird = true) },
                        onFontSmaller = { updatePrefs(readerPrefs.copy(fontSizeSp = (readerPrefs.fontSizeSp - 2).coerceAtLeast(20))) },
                        onFontLarger = { updatePrefs(readerPrefs.copy(fontSizeSp = (readerPrefs.fontSizeSp + 2).coerceAtMost(46))) },
                        onToggleBookmark = {
                            val nextSet = readerPrefs.bookmarks.toMutableSet()
                            if (!nextSet.add(readerPrefs.lastPage)) nextSet.remove(readerPrefs.lastPage)
                            updatePrefs(readerPrefs.copy(bookmarks = nextSet))
                        }
                    )

                    MushafMode.SURAHS -> SurahIndexView(
                        surahs = surahs,
                        useArabicIndic = useArabicIndic,
                        onSelectSurah = { navigateToPage(it.startPage) }
                    )

                    MushafMode.JUZ_HIZB -> JuzHizbBookmarksView(
                        quranDb = quranDb,
                        prefs = readerPrefs,
                        useArabicIndic = useArabicIndic,
                        onJumpPage = { navigateToPage(it) }
                    )

                    MushafMode.SEARCH -> QuranSearchView(
                        quranDb = quranDb,
                        riwaya = readerPrefs.riwaya,
                        quranFont = if (readerPrefs.riwaya == QuranRiwaya.WARSH) warshFont else hafsFont,
                        useArabicIndic = useArabicIndic,
                        onSelectResult = { navigateToPage(it.page) }
                    )

                    MushafMode.KHATMA -> KhatmaWirdView(
                        prefs = readerPrefs,
                        useArabicIndic = useArabicIndic,
                        onUpdatePrefs = { updatePrefs(it) },
                        onContinueReading = { activeMode = MushafMode.READER }
                    )
                }
            }
        }
    }
}

@Composable
private fun MushafPageReaderView(
    prefs: QuranReaderPrefs,
    ayahs: List<QuranAyah>,
    quranFont: FontFamily,
    useArabicIndic: Boolean,
    onPrevPage: () -> Unit,
    onNextPage: () -> Unit,
    onFontSmaller: () -> Unit,
    onFontLarger: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current
    val isPaper = prefs.paperMode
    val pageBg = if (isPaper) Color(0xFFFAF3E0) else Color(0xFF0A1912)
    val textColor = if (isPaper) Color(0xFF1A140B) else Color(0xFFF3ECD8)
    val frameGreen = if (isPaper) Color(0xFF0B462B) else palette.gold
    val isBookmarked = prefs.lastPage in prefs.bookmarks

    val firstAyah = ayahs.firstOrNull()
    val headerSurah = firstAyah?.suraNameAr ?: ""
    val headerJuz = firstAyah?.jozz ?: 1
    val headerHizb = firstAyah?.hizb ?: 1

    // Group contiguous ayahs on this page by Surah so Surah headers & Basmala show cleanly
    val groups = remember(ayahs) {
        val result = mutableListOf<Pair<Int, List<QuranAyah>>>()
        for (a in ayahs) {
            if (result.isEmpty() || result.last().first != a.suraNo) {
                result.add(a.suraNo to mutableListOf(a))
            } else {
                (result.last().second as MutableList).add(a)
            }
        }
        result
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // ALGERIAN ORNAMENTAL MUSHAF PAGE FRAME
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(18.dp))
                .background(pageBg)
                .border(3.dp, palette.gold, RoundedCornerShape(18.dp))
                .padding(5.dp)
                .border(1.5.dp, frameGreen, RoundedCornerShape(14.dp))
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Page Metadata Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "سورة $headerSurah",
                        color = frameGreen,
                        fontFamily = fonts.calligraphic,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = HijriCalendarHelper.formatDigits("الجزء $headerJuz • الحزب $headerHizb", useArabicIndic),
                        color = if (isPaper) Color(0xFF7A5610) else palette.goldBright,
                        fontFamily = fonts.body,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = HijriCalendarHelper.formatDigits("صفحة ${prefs.lastPage} / 604", useArabicIndic),
                        color = frameGreen,
                        fontFamily = fonts.numeric,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }

                // Scrollable Quranic Text Body (exact KFGQPC script, never altering a single letter!)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    groups.forEach { (suraNo, list) ->
                        val startsAtAyahOne = list.first().ayaNo == 1
                        if (startsAtAyahOne) {
                            // Algerian ornamental Surah title banner
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFF0A3E26), Color(0xFF13603C), Color(0xFF0A3E26))
                                        )
                                    )
                                    .border(1.5.dp, palette.goldBright, RoundedCornerShape(12.dp))
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "✦  سُورَةُ ${list.first().suraNameAr}  ✦",
                                    color = palette.goldBright,
                                    fontFamily = fonts.calligraphic,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp
                                )
                            }
                            // Basmala before every Surah except Al-Fatiha (1) in Hafs (where it's ayah 1) and At-Tawbah (9)
                            if (suraNo != 9 && !(suraNo == 1 && prefs.riwaya == QuranRiwaya.HAFS)) {
                                Text(
                                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                    color = frameGreen,
                                    fontFamily = fonts.calligraphic,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (prefs.fontSizeSp - 2).coerceAtLeast(18).sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        // Continuous authentic Mushaf paragraph with original KFGQPC text & ornamental ayah numbers
                        val joinedParagraph = remember(list) {
                            list.joinToString("  ") { it.ayaText }
                        }
                        Text(
                            text = joinedParagraph,
                            color = textColor,
                            fontFamily = quranFont,
                            fontSize = prefs.fontSizeSp.sp,
                            lineHeight = (prefs.fontSizeSp * 1.85f).sp,
                            textAlign = TextAlign.Justify,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // BOTTOM NAVIGATION & CONTROLS BAR (TV D-PAD + TOUCH)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TvActionCard(
                onClick = onPrevPage,
                containerColor = palette.cardActiveBg,
                padding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Text("▶ الصفحة السابقة", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }

            TvActionCard(
                onClick = onNextPage,
                containerColor = palette.cardActiveBg,
                padding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Text("الصفحة التالية ◀", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }

            Spacer(Modifier.weight(1f))

            TvActionCard(onClick = onFontSmaller, padding = PaddingValues(horizontal = 10.dp, vertical = 7.dp)) {
                Text("أ-", color = Color.White, fontFamily = fonts.body, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            }
            TvActionCard(onClick = onFontLarger, padding = PaddingValues(horizontal = 10.dp, vertical = 7.dp)) {
                Text("أ+", color = Color.White, fontFamily = fonts.body, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            }

            TvActionCard(
                onClick = onToggleBookmark,
                containerColor = if (isBookmarked) Color(0xFF8C5E08) else palette.cardBg,
                padding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Text(
                    text = if (isBookmarked) "🔖 محفوظة" else "🔖 علامة مرجعية",
                    color = palette.goldBright,
                    fontFamily = fonts.body,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun SurahIndexView(
    surahs: List<QuranSurahInfo>,
    useArabicIndic: Boolean,
    onSelectSurah: (QuranSurahInfo) -> Unit
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current
    var filter by remember { mutableStateOf("") }

    val filtered = remember(surahs, filter) {
        val q = QuranDatabaseHelper.normalizeForSearch(filter)
        if (q.isEmpty()) surahs
        else surahs.filter {
            QuranDatabaseHelper.normalizeForSearch(it.nameAr).contains(q) || it.number.toString() == q
        }
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = filter,
            onValueChange = { filter = it },
            label = { Text("ابحث باسم السورة أو رقمها (1 - 114)...", color = palette.goldBright, fontFamily = fonts.body, fontSize = 12.sp) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = palette.ivory,
                focusedBorderColor = palette.goldBright,
                unfocusedBorderColor = palette.gold.copy(alpha = 0.5f)
            ),
            modifier = Modifier.fillMaxWidth()
        )

        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            items(filtered, key = { it.number }) { s ->
                TvActionCard(
                    onClick = { onSelectSurah(s) },
                    containerColor = palette.cardBg,
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = HijriCalendarHelper.formatDigits("${s.number}", useArabicIndic),
                                color = Color(0xFF062516),
                                fontFamily = fonts.numeric,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(palette.goldBright)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                            Text(
                                text = "سورة ${s.nameAr}",
                                color = palette.goldBright,
                                fontFamily = fonts.calligraphic,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = s.revelationLabel,
                                color = if (s.isMakki) Color(0xFFFFD54F) else Color(0xFF81C784),
                                fontFamily = fonts.body,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Text(
                                text = HijriCalendarHelper.formatDigits("${s.ayahCount} آية", useArabicIndic),
                                color = palette.ivory,
                                fontFamily = fonts.numeric,
                                fontSize = 13.sp
                            )
                            Text(
                                text = HijriCalendarHelper.formatDigits("ص ${s.startPage}", useArabicIndic),
                                color = palette.goldBright,
                                fontFamily = fonts.numeric,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JuzHizbBookmarksView(
    quranDb: QuranDatabaseHelper,
    prefs: QuranReaderPrefs,
    useArabicIndic: Boolean,
    onJumpPage: (Int) -> Unit
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current
    var showHizb by remember { mutableStateOf(false) }
    var pageInput by remember { mutableStateOf(prefs.lastPage.toString()) }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TvActionCard(
                onClick = { showHizb = false },
                containerColor = if (!showHizb) palette.cardActiveBg else palette.cardBg
            ) {
                Text("الأجزاء (30)", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            TvActionCard(
                onClick = { showHizb = true },
                containerColor = if (showHizb) palette.cardActiveBg else palette.cardBg
            ) {
                Text("الأحزاب (60)", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Spacer(Modifier.weight(1f))
            OutlinedTextField(
                value = pageInput,
                onValueChange = { pageInput = it.filter { ch -> ch.isDigit() }.take(3) },
                label = { Text("رقم الصفحة (1-604)", color = palette.goldBright, fontSize = 11.sp) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = palette.ivory,
                    focusedBorderColor = palette.goldBright,
                    unfocusedBorderColor = palette.gold.copy(alpha = 0.5f)
                ),
                modifier = Modifier.width(140.dp)
            )
            TvActionCard(
                onClick = { pageInput.toIntOrNull()?.let { onJumpPage(it) } },
                containerColor = palette.cardActiveBg
            ) {
                Text("انتقال", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        if (prefs.bookmarks.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("🔖 العلامات:", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                prefs.bookmarks.sorted().take(8).forEach { bp ->
                    TvActionCard(
                        onClick = { onJumpPage(bp) },
                        containerColor = Color(0xFF7A4E0B),
                        padding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(HijriCalendarHelper.formatDigits("ص $bp", useArabicIndic), color = Color.White, fontFamily = fonts.numeric, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        val count = if (showHizb) 60 else 30
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 110.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) {
            items(count) { idx ->
                val num = idx + 1
                TvActionCard(
                    onClick = {
                        val p = if (showHizb) quranDb.getStartPageForHizb(prefs.riwaya, num)
                        else quranDb.getStartPageForJuz(prefs.riwaya, num)
                        onJumpPage(p)
                    },
                    containerColor = palette.cardBg
                ) {
                    Text(
                        text = HijriCalendarHelper.formatDigits(if (showHizb) "الحزب $num" else "الجزء $num", useArabicIndic),
                        color = palette.goldBright,
                        fontFamily = fonts.body,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun QuranSearchView(
    quranDb: QuranDatabaseHelper,
    riwaya: QuranRiwaya,
    quranFont: FontFamily,
    useArabicIndic: Boolean,
    onSelectResult: (QuranAyah) -> Unit
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<QuranAyah>>(emptyList()) }

    LaunchedEffect(query, riwaya) {
        results = if (query.trim().length >= 2) {
            withContext(Dispatchers.IO) { quranDb.searchAyahs(riwaya, query, 60) }
        } else emptyList()
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("ابحث بكلمة أو جملة في القرآن الكريم (بدون تشكيل)...", color = palette.goldBright, fontFamily = fonts.body, fontSize = 12.sp) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = palette.ivory,
                focusedBorderColor = palette.goldBright,
                unfocusedBorderColor = palette.gold.copy(alpha = 0.5f)
            ),
            modifier = Modifier.fillMaxWidth()
        )

        if (query.trim().length < 2) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("أدخل حرفين على الأقل للبحث الفوري بدون أنترنت في كامل المصحف الشريف.", color = palette.mutedText, fontFamily = fonts.body, fontSize = 14.sp)
            }
        } else if (results.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("لا توجد آيات مطابقة لـ «$query».", color = palette.mutedText, fontFamily = fonts.body, fontSize = 14.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(results, key = { it.id }) { ayah ->
                    TvActionCard(
                        onClick = { onSelectResult(ayah) },
                        containerColor = palette.cardBg,
                        contentAlignment = Alignment.CenterStart,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = HijriCalendarHelper.formatDigits("سورة ${ayah.suraNameAr} • الآية ${ayah.ayaNo} • صفحة ${ayah.page}", useArabicIndic),
                                color = palette.goldBright,
                                fontFamily = fonts.body,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Text(
                                text = ayah.ayaText,
                                color = Color.White,
                                fontFamily = quranFont,
                                fontSize = 20.sp,
                                lineHeight = 32.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KhatmaWirdView(
    prefs: QuranReaderPrefs,
    useArabicIndic: Boolean,
    onUpdatePrefs: (QuranReaderPrefs) -> Unit,
    onContinueReading: () -> Unit
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current
    val pct = ((prefs.khatmaPagesCount * 100) / 604).coerceIn(0, 100)
    val wirdPct = ((prefs.todayPagesRead * 100) / prefs.dailyTargetPages.coerceAtLeast(1)).coerceIn(0, 100)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.cardBg)
            .border(1.5.dp, palette.gold, RoundedCornerShape(16.dp))
            .padding(18.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("عداد الختمة والورد اليومي", color = palette.goldBright, fontFamily = fonts.calligraphic, fontWeight = FontWeight.Bold, fontSize = 26.sp)

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            KhatmaStatBox("التقدم في الختمة الحالية", HijriCalendarHelper.formatDigits("${prefs.khatmaPagesCount} / 604 صفحة ($pct%)", useArabicIndic), Modifier.weight(1f))
            KhatmaStatBox("الورد اليومي", HijriCalendarHelper.formatDigits("${prefs.todayPagesRead} / ${prefs.dailyTargetPages} صفحة ($wirdPct%)", useArabicIndic), Modifier.weight(1f))
            KhatmaStatBox("الختمات المكتملة", HijriCalendarHelper.formatDigits("${prefs.completedKhatmas} ختمة", useArabicIndic), Modifier.weight(0.8f))
        }

        // Daily Wird Target Selector
        val targets = listOf(4, 10, 20, 30)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("هدف الورد اليومي:", color = palette.ivory, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            targets.forEach { t ->
                val sel = prefs.dailyTargetPages == t
                TvActionCard(
                    onClick = { onUpdatePrefs(prefs.copy(dailyTargetPages = t)) },
                    containerColor = if (sel) palette.cardActiveBg else Color(0x55000000),
                    borderColor = if (sel) palette.goldBright else palette.gold.copy(alpha = 0.4f)
                ) {
                    Text(HijriCalendarHelper.formatDigits("$t صفحات/يوم", useArabicIndic), color = if (sel) palette.goldBright else palette.ivory, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            TvActionCard(onClick = onContinueReading, containerColor = palette.cardActiveBg, modifier = Modifier.weight(1f)) {
                Text(HijriCalendarHelper.formatDigits("📖 متابعة القراءة من صفحة ${prefs.lastPage}", useArabicIndic), color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
            }
            TvActionCard(
                onClick = { onUpdatePrefs(prefs.copy(khatmaPagesCount = 0, lastPage = 1, todayPagesRead = 0)) },
                containerColor = Color(0x77000000),
                modifier = Modifier.weight(0.75f)
            ) {
                Text("بدء ختمة جديدة", color = palette.mutedText, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun KhatmaStatBox(label: String, value: String, modifier: Modifier) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0x66000000))
            .border(1.dp, palette.gold.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Text(label, color = palette.mutedText, fontFamily = fonts.body, fontSize = 12.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, color = palette.goldBright, fontFamily = fonts.numeric, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
    }
}
