package com.elkafi.islamic.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.media.MediaPlayer
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.elkafi.islamic.R
import com.elkafi.islamic.data.*
import kotlinx.coroutines.launch

@SuppressLint("MissingPermission")
private fun getLastKnownLocation(context: Context): Location? {
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
    val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
    return providers.mapNotNull { p -> runCatching { lm.getLastKnownLocation(p) }.getOrNull() }.maxByOrNull { it.time }
}

@Composable
fun HomeScreen(
    selectedCityIndex: Int,
    gpsLocation: Triple<Double, Double, String>?,
    onCityChange: (Int) -> Unit,
    onGpsLocation: (Double, Double, String) -> Unit
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val city = IslamicData.cities[selectedCityIndex.coerceIn(0, IslamicData.cities.lastIndex)]
    val activeLat = gpsLocation?.first ?: city.lat
    val activeLon = gpsLocation?.second ?: city.lon
    val activeTz = if (gpsLocation != null) IslamicData.localTzHours() else city.tzHours
    val activeName = gpsLocation?.third ?: city.name

    var methodId by remember { mutableIntStateOf(3) }
    var prayerResp by remember(activeLat, activeLon, methodId) {
        mutableStateOf(
            PrayerResponse(
                IslamicData.calculatePrayersFromCoords(activeLat, activeLon, activeTz),
                "",
                "حساب فلكي"
            )
        )
    }
    var cityMenuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(activeLat, activeLon, methodId) {
        prayerResp = ApiClient.fetchPrayerTimes(activeLat, activeLon, activeTz, methodId)
    }

    fun resolveGps() {
        val loc = getLastKnownLocation(ctx)
        if (loc != null) {
            scope.launch {
                val label = ApiClient.reverseGeocodeCity(loc.latitude, loc.longitude)
                    ?: "موقعي (${"%.2f".format(loc.latitude)}, ${"%.2f".format(loc.longitude)})"
                onGpsLocation(loc.latitude, loc.longitude, label)
            }
        }
    }

    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        if (grants.values.any { it }) resolveGps()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF065F46), Color(0xFF0F766E))))
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("السلام عليكم ورحمة الله", color = Color(0xFFFDE68A), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        if (prayerResp.hijriDate.isNotBlank()) {
                            Text(prayerResp.hijriDate, color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text("مواقيت الصلاة حسب موقعك", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f)) {
                            OutlinedButton(
                                onClick = { cityMenuExpanded = true },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White.copy(alpha = 0.15f), contentColor = Color.White)
                            ) {
                                Text(activeName, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                            DropdownMenu(expanded = cityMenuExpanded, onDismissRequest = { cityMenuExpanded = false }) {
                                IslamicData.cities.forEachIndexed { idx, c ->
                                    DropdownMenuItem(text = { Text(c.name) }, onClick = {
                                        onCityChange(idx)
                                        cityMenuExpanded = false
                                    })
                                }
                            }
                        }
                        Button(
                            onClick = {
                                val hasPerm = ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                if (hasPerm) resolveGps() else permLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24), contentColor = Color(0xFF0F172A))
                        ) {
                            Icon(painterResource(R.drawable.ic_gps), contentDescription = "موقعي", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("موقعي", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(3 to "الرابطة", 4 to "أم القرى", 5 to "المصرية").forEach { (id, lbl) ->
                            FilterChip(
                                selected = methodId == id,
                                onClick = { methodId = id },
                                label = { Text(lbl, fontSize = 10.sp) }
                            )
                        }
                    }
                    Text("المصدر: ${prayerResp.source}", color = Color.White.copy(alpha = 0.75f), fontSize = 10.sp)
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                prayerResp.prayers.chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { p ->
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(p.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(p.time, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary, fontSize = 16.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("حديث اليوم", fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.secondary, fontSize = 13.sp)
                    Text("«خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ» — رواه البخاري.", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun AzkarScreen(tasbihTotal: Int, onTasbihIncrement: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    var showAsma by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf<com.elkafi.islamic.data.DuaCategory?>(null) }
    var sessionCount by remember { mutableIntStateOf(0) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("المسبحة الذكية (بالاهتزاز)", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    Box(
                        modifier = Modifier
                            .size(94.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                sessionCount++
                                onTasbihIncrement()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$sessionCount", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                            Text("سبّح", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
                        }
                    }
                    Text("الإجمالي المحفوظ: $tasbihTotal", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !showAsma,
                    onClick = { showAsma = false },
                    label = { Text("أدعية وأذكار المسلم", fontWeight = FontWeight.Bold) },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = showAsma,
                    onClick = { showAsma = true; selectedCategory = null },
                    label = { Text("أسماء الله الحسنى", fontWeight = FontWeight.Bold) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (showAsma) {
            items(IslamicData.asmaAllah) { a ->
                Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(a.name, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary, fontSize = 16.sp)
                        Text(a.meaning, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        } else if (selectedCategory != null) {
            val cat = selectedCategory!!
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(cat.title, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                    TextButton(onClick = { selectedCategory = null }) {
                        Text("رجوع للأقسام →", fontWeight = FontWeight.Bold)
                    }
                }
            }
            items(cat.items) { z ->
                var remaining by remember(z, cat.id) { mutableIntStateOf(z.targetCount) }
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { if (remaining > 0) remaining-- },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(z.text, modifier = Modifier.weight(1f), fontSize = 14.sp, lineHeight = 22.sp)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (remaining == 0) Color(0xFFD1FAE5) else MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                if (remaining == 0) "✓" else "$remaining",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                color = if (remaining == 0) Color(0xFF065F46) else Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        } else {
            items(IslamicData.duaCategories.indices.toList()) { idx ->
                val cat = IslamicData.duaCategories[idx]
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { selectedCategory = cat },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .graphicsLayer { rotationZ = 45f }
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "${idx + 1}",
                                modifier = Modifier.graphicsLayer { rotationZ = -45f },
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(cat.title, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            Text("الأقسام: ${cat.items.size}", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                        }
                        Text("‹", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
fun ToolsScreen(prefs: SharedPreferences) {
    var qadaCount by remember { mutableIntStateOf(prefs.getInt("qada", 0)) }
    var khatmahJuz by remember { mutableIntStateOf(prefs.getInt("juz", 0)) }
    var tawafCount by remember { mutableIntStateOf(0) }
    var cashInput by remember { mutableStateOf("") }
    var debtInput by remember { mutableStateOf("") }
    var zakatResult by remember { mutableStateOf("") }
    var quizIdx by remember { mutableIntStateOf(0) }
    var quizScore by remember { mutableIntStateOf(0) }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("متابعة قضاء الصلوات والختمة", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("الصلوات الفائتة المتبقية: $qadaCount", fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(onClick = { if (qadaCount > 0) { qadaCount--; prefs.edit().putInt("qada", qadaCount).apply() } }) { Text("-1") }
                            OutlinedButton(onClick = { qadaCount += 5; prefs.edit().putInt("qada", qadaCount).apply() }) { Text("+5") }
                        }
                    }
                    Text("تقدم الختمة: $khatmahJuz / 30 جزء", fontWeight = FontWeight.Bold)
                    LinearProgressIndicator(progress = { khatmahJuz / 30f }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = { if (khatmahJuz < 30) { khatmahJuz++; prefs.edit().putInt("juz", khatmahJuz).apply() } }, modifier = Modifier.fillMaxWidth()) {
                        Text("أتممت جزءاً جديداً (+1)")
                    }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("حاسبة الزكاة (2.5%)", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    OutlinedTextField(value = cashInput, onValueChange = { cashInput = it }, label = { Text("إجمالي المال والذهب") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = debtInput, onValueChange = { debtInput = it }, label = { Text("الديون المستحقة") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = {
                        val net = ((cashInput.toDoubleOrNull() ?: 0.0) - (debtInput.toDoubleOrNull() ?: 0.0)).coerceAtLeast(0.0)
                        zakatResult = "الزكاة الواجبة: ${"%.2f".format(net * 0.025)}"
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text("احسب الزكاة")
                    }
                    if (zakatResult.isNotBlank()) Text(zakatResult, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("عداد الطواف والسعي (الحج والعمرة)", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    Text("$tawafCount / 7", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                    Button(onClick = { tawafCount = if (tawafCount >= 7) 1 else tawafCount + 1 }, modifier = Modifier.fillMaxWidth()) {
                        Text("إتمام شوط")
                    }
                }
            }
        }

        item {
            val q = IslamicData.quizzes[quizIdx % IslamicData.quizzes.size]
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("اختبر معلوماتك", fontWeight = FontWeight.ExtraBold)
                        Text("$quizScore نقطة", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                    }
                    Text(q.question, fontWeight = FontWeight.Bold)
                    q.options.forEachIndexed { i, opt ->
                        OutlinedButton(onClick = {
                            if (i == q.correctIndex) quizScore += 10
                            quizIdx++
                        }, modifier = Modifier.fillMaxWidth()) {
                            Text(opt)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LessonsScreen() {
    val categories = listOf("", "قرآن وتفسير", "فقه وعبادات", "سيرة وتزكية", "حديث شريف")
    var modeTab by remember { mutableIntStateOf(0) }
    var selectedCat by remember { mutableStateOf("") }
    var lessons by remember { mutableStateOf(IslamicData.fallbackLessons) }
    var hadiths by remember { mutableStateOf(IslamicData.fallbackHadiths) }
    var loading by remember { mutableStateOf(false) }
    val ctx = LocalContext.current

    LaunchedEffect(selectedCat, modeTab) {
        loading = true
        if (modeTab == 0) lessons = ApiClient.fetchLessons(selectedCat)
        else hadiths = ApiClient.fetchHadiths()
        loading = false
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TabRow(selectedTabIndex = modeTab) {
                Tab(selected = modeTab == 0, onClick = { modeTab = 0 }, text = { Text("الدروس العلمية", fontWeight = FontWeight.Bold) })
                Tab(selected = modeTab == 1, onClick = { modeTab = 1 }, text = { Text("الأربعون النووية", fontWeight = FontWeight.Bold) })
            }
        }

        if (modeTab == 0) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCat == cat,
                            onClick = { selectedCat = cat },
                            label = { Text(if (cat.isEmpty()) "الكل" else cat, fontWeight = FontWeight.Bold) }
                        )
                    }
                }
            }
        }

        if (loading) {
            item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        }

        if (modeTab == 0) {
            items(lessons) { l ->
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(l.category, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(l.scholar, fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                        }
                        Text(l.title, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                        Text(l.summary, fontSize = 13.sp)
                        if (l.mediaUrl.isNotBlank()) {
                            TextButton(onClick = {
                                ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(l.mediaUrl)))
                            }) {
                                Text("استماع / مشاهدة ←", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        } else {
            items(hadiths) { h ->
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("الحديث رقم ${h.number}", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.secondary)
                        Text(h.text, fontSize = 14.sp, lineHeight = 22.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun AskAiScreen() {
    var question by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("المساعد الإسلامي الذكي", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Text("اطرح سؤالك في العبادات أو التفسير أو التجويد أو خطط الحفظ.", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
        OutlinedTextField(
            value = question,
            onValueChange = { question = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("اكتب سؤالك هنا") },
            minLines = 2
        )
        Button(
            onClick = {
                if (question.isBlank() || loading) return@Button
                loading = true
                scope.launch {
                    answer = ApiClient.askIslamicAi(question.trim())
                    loading = false
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading
        ) {
            Text(if (loading) "جاري البحث..." else "إرسال السؤال", fontWeight = FontWeight.Bold)
        }
        if (answer.isNotBlank()) {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Text(answer, modifier = Modifier.padding(16.dp), fontSize = 14.sp, lineHeight = 22.sp)
            }
        }
    }
}

@Composable
fun QiblaQuranScreen(lat: Double, lon: Double, locationName: String) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("alkafi_prefs", android.content.Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()
    val qibla = remember(lat, lon) { IslamicData.calculateQiblaFromCoords(lat, lon) }
    val kaabaKm = remember(lat, lon) { IslamicData.distanceToKaabaKm(lat, lon) }

    var searchQuery by remember { mutableStateOf("") }
    var filterMode by remember { mutableIntStateOf(0) } // 0=All, 1=Favs, 2=Offline
    var favSurahs by remember { mutableStateOf(prefs.getStringSet("fav_surahs", emptySet())?.toSet() ?: emptySet()) }
    var selectedSurah by remember { mutableStateOf<SurahItem?>(null) }
    var selectedReciter by remember { mutableStateOf("ar.alafasy") }
    var showTafsir by remember { mutableStateOf(false) }
    var ayahs by remember { mutableStateOf<List<String>>(emptyList()) }
    var loadingSurah by remember { mutableStateOf(false) }
    var downloadingAudio by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    DisposableEffect(Unit) {
        onDispose { runCatching { mediaPlayer?.release() } }
    }

    LaunchedEffect(selectedSurah, showTafsir) {
        val s = selectedSurah ?: return@LaunchedEffect
        loadingSurah = true
        ayahs = ApiClient.fetchSurahText(s.number, if (showTafsir) "ar.muyassar" else "ar.asad")
        loadingSurah = false
    }

    val filteredSurahs = remember(searchQuery, filterMode, favSurahs, selectedReciter, downloadingAudio) {
        IslamicData.surahs.filter { s ->
            val matchText = searchQuery.isBlank() || s.name.contains(searchQuery.trim())
            val matchFilter = when (filterMode) {
                1 -> favSurahs.contains(s.number.toString())
                2 -> ApiClient.getLocalSurahAudio(ctx, s.number, selectedReciter) != null
                else -> true
            }
            matchText && matchFilter
        }
    }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("اتجاه القبلة من $locationName", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("$qibla° شرق الشمال • $kaabaKm كم", color = Color(0xFFFDE68A), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        selectedSurah?.let { s ->
            val localFile = ApiClient.getLocalSurahAudio(ctx, s.number, selectedReciter)
            item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("سورة ${s.name} (${s.type})", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                            TextButton(onClick = { showTafsir = !showTafsir }) {
                                Text(if (showTafsir) "عرض الآيات" else "التفسير الميسر", fontWeight = FontWeight.Bold)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    if (isPlaying) {
                                        runCatching { mediaPlayer?.stop(); mediaPlayer?.release() }
                                        mediaPlayer = null
                                        isPlaying = false
                                    } else {
                                        val src = localFile?.absolutePath ?: "https://cdn.islamic.network/quran/audio-surah/128/$selectedReciter/${s.number}.mp3"
                                        runCatching {
                                            mediaPlayer?.release()
                                            mediaPlayer = MediaPlayer().apply {
                                                setDataSource(src)
                                                setOnPreparedListener { it.start(); isPlaying = true }
                                                setOnCompletionListener { isPlaying = false }
                                                prepareAsync()
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (isPlaying) "إيقاف التلاوة" else if (localFile != null) "تشغيل أوفلاين" else "تشغيل التلاوة", fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = {
                                    if (downloadingAudio || localFile != null) return@OutlinedButton
                                    downloadingAudio = true
                                    scope.launch {
                                        ApiClient.downloadSurahAudio(ctx, s.number, selectedReciter)
                                        downloadingAudio = false
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    when {
                                        localFile != null -> "محفوظة أوفلاين"
                                        downloadingAudio -> "جاري التحميل..."
                                        else -> "تحميل أوفلاين"
                                    },
                                    fontSize = 12.sp
                                )
                            }
                        }
                        if (loadingSurah) LinearProgressIndicator(Modifier.fillMaxWidth())
                        ayahs.forEach { line ->
                            Text(line, fontSize = 15.sp, lineHeight = 26.sp)
                        }
                    }
                }
            }
        }

        item {
            Text("القرآن الكريم كاملاً (114 سورة)", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("ابحث عن سورة...") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("كل السور", "المفضلة (${favSurahs.size})", "التحميلات").forEachIndexed { idx, lbl ->
                    FilterChip(
                        selected = filterMode == idx,
                        onClick = { filterMode = idx },
                        label = { Text(lbl, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                }
            }
        }
        items(filteredSurahs) { s ->
            val isFav = favSurahs.contains(s.number.toString())
            val isSavedOffline = ApiClient.getLocalSurahAudio(ctx, s.number, selectedReciter) != null
            Card(
                modifier = Modifier.fillMaxWidth().clickable { selectedSurah = s },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .graphicsLayer { rotationZ = 45f }
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "${s.number}",
                            modifier = Modifier.graphicsLayer { rotationZ = -45f },
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("سورة ${s.name}", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("${s.type} • ${s.ayahs} آية", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                            if (isSavedOffline) {
                                Text("أوفلاين", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                    TextButton(onClick = {
                        val key = s.number.toString()
                        val next = favSurahs.toMutableSet()
                        if (isFav) next.remove(key) else next.add(key)
                        favSurahs = next
                        prefs.edit().putStringSet("fav_surahs", next).apply()
                    }) {
                        Text(if (isFav) "★" else "☆", fontSize = 18.sp, color = if (isFav) Color(0xFFD97706) else MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        }
    }
}
