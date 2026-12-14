package com.elkafi.islamic

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.elkafi.islamic.data.IslamicData
import com.elkafi.islamic.ui.*
import com.elkafi.islamic.ui.theme.ElkafiIslamicTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("elkafi_islamic", Context.MODE_PRIVATE)

        setContent {
            var darkTheme by remember { mutableStateOf(prefs.getBoolean("dark", false)) }
            var selectedCity by remember { mutableIntStateOf(prefs.getInt("city", 0)) }
            var gpsCoords by remember { mutableStateOf<Triple<Double, Double, String>?>(null) }
            var tasbihTotal by remember { mutableIntStateOf(prefs.getInt("tasbih", 0)) }
            // 0..4 = 5 bottom tabs; 5 = Library screen opened from Side Drawer
            var currentScreen by remember { mutableIntStateOf(0) }

            val drawerState = rememberDrawerState(DrawerValue.Closed)
            val scope = rememberCoroutineScope()

            val activeLat = gpsCoords?.first ?: IslamicData.cities[selectedCity.coerceIn(0, IslamicData.cities.lastIndex)].lat
            val activeLon = gpsCoords?.second ?: IslamicData.cities[selectedCity.coerceIn(0, IslamicData.cities.lastIndex)].lon
            val activeLabel = gpsCoords?.third ?: IslamicData.cities[selectedCity.coerceIn(0, IslamicData.cities.lastIndex)].name

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                ElkafiIslamicTheme(darkTheme = darkTheme) {
                    ModalNavigationDrawer(
                        drawerState = drawerState,
                        drawerContent = {
                            ModalDrawerSheet(modifier = Modifier.width(280.dp)) {
                                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("الكافي", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                                    Text("منصة إسلامية شاملة لكل مسلم", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                                }
                                HorizontalDivider()
                                Spacer(Modifier.height(8.dp))
                                NavigationDrawerItem(
                                    label = { Text("الدروس العلمية والأربعون النووية", fontWeight = FontWeight.Bold) },
                                    selected = currentScreen == 5,
                                    icon = { Icon(painterResource(R.drawable.ic_book_lessons), contentDescription = null, modifier = Modifier.size(20.dp)) },
                                    onClick = {
                                        currentScreen = 5
                                        scope.launch { drawerState.close() }
                                    },
                                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                                )
                                NavigationDrawerItem(
                                    label = { Text("الأذكار وأسماء الله الحسنى", fontWeight = FontWeight.Bold) },
                                    selected = currentScreen == 1,
                                    icon = { Icon(painterResource(R.drawable.ic_tasbih), contentDescription = null, modifier = Modifier.size(20.dp)) },
                                    onClick = {
                                        currentScreen = 1
                                        scope.launch { drawerState.close() }
                                    },
                                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                                )
                                NavigationDrawerItem(
                                    label = { Text("القرآن الكريم والقبلة", fontWeight = FontWeight.Bold) },
                                    selected = currentScreen == 2,
                                    icon = { Icon(painterResource(R.drawable.ic_qibla_compass), contentDescription = null, modifier = Modifier.size(20.dp)) },
                                    onClick = {
                                        currentScreen = 2
                                        scope.launch { drawerState.close() }
                                    },
                                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                                )
                                NavigationDrawerItem(
                                    label = { Text("حاسبة الزكاة والمحاسبة والطواف", fontWeight = FontWeight.Bold) },
                                    selected = currentScreen == 3,
                                    icon = { Icon(painterResource(R.drawable.ic_tools), contentDescription = null, modifier = Modifier.size(20.dp)) },
                                    onClick = {
                                        currentScreen = 3
                                        scope.launch { drawerState.close() }
                                    },
                                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                                )
                                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                                NavigationDrawerItem(
                                    label = { Text(if (darkTheme) "التبديل إلى الوضع النهاري" else "التبديل إلى الوضع الليلي", fontWeight = FontWeight.Bold) },
                                    selected = false,
                                    icon = { Icon(if (darkTheme) Icons.Default.LightMode else Icons.Default.DarkMode, contentDescription = null) },
                                    onClick = {
                                        darkTheme = !darkTheme
                                        prefs.edit().putBoolean("dark", darkTheme).apply()
                                    },
                                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                                )
                            }
                        }
                    ) {
                        Scaffold(
                            topBar = {
                                @OptIn(ExperimentalMaterial3Api::class)
                                TopAppBar(
                                    navigationIcon = {
                                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                            Icon(painterResource(R.drawable.ic_menu), contentDescription = "القائمة الجانبية")
                                        }
                                    },
                                    title = { Text("الكافي", fontWeight = FontWeight.ExtraBold, fontSize = 21.sp) },
                                    actions = {
                                        IconButton(onClick = {
                                            darkTheme = !darkTheme
                                            prefs.edit().putBoolean("dark", darkTheme).apply()
                                        }) {
                                            Icon(
                                                if (darkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                                contentDescription = "تبديل المظهر"
                                            )
                                        }
                                    }
                                )
                            },
                            bottomBar = {
                                NavigationBar {
                                    val navItems = listOf(
                                        Triple("الصلاة", R.drawable.ic_prayer_mosque, 0),
                                        Triple("الأذكار", R.drawable.ic_tasbih, 1),
                                        Triple("القرآن", R.drawable.ic_qibla_compass, 2),
                                        Triple("أدواتي", R.drawable.ic_tools, 3),
                                        Triple("اسأل AI", R.drawable.ic_spark_ai, 4)
                                    )
                                    navItems.forEach { (label, iconRes, idx) ->
                                        NavigationBarItem(
                                            selected = currentScreen == idx,
                                            onClick = { currentScreen = idx },
                                            icon = {
                                                Icon(
                                                    painter = painterResource(id = iconRes),
                                                    contentDescription = label,
                                                    modifier = Modifier.size(21.dp)
                                                )
                                            },
                                            label = { Text(label, fontSize = 11.sp, maxLines = 1) }
                                        )
                                    }
                                }
                            }
                        ) { innerPadding ->
                            Box(Modifier.padding(innerPadding)) {
                                when (currentScreen) {
                                    0 -> HomeScreen(
                                        selectedCityIndex = selectedCity,
                                        gpsLocation = gpsCoords,
                                        onCityChange = { idx ->
                                            gpsCoords = null
                                            selectedCity = idx
                                            prefs.edit().putInt("city", idx).apply()
                                        },
                                        onGpsLocation = { lat, lon, name ->
                                            gpsCoords = Triple(lat, lon, name)
                                        }
                                    )
                                    1 -> AzkarScreen(tasbihTotal) {
                                        tasbihTotal++
                                        prefs.edit().putInt("tasbih", tasbihTotal).apply()
                                    }
                                    2 -> QiblaQuranScreen(activeLat, activeLon, activeLabel)
                                    3 -> ToolsScreen(prefs)
                                    4 -> AskAiScreen()
                                    5 -> LessonsScreen()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
