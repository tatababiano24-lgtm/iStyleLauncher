package com.istyle.launcher

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
private val Context.launcherDataStore by preferencesDataStore(name = "istyle_launcher_prefs")
private val KEY_WALLPAPER_ID = stringPreferencesKey("selected_wallpaper_id")

data class AppEntry(
    val label: String,
    val packageName: String,
    val activityName: String,
    val icon: ImageBitmap
)

data class DepthWallpaperTheme(
    val id: String,
    val name: String,
    val skyTop: Color,
    val skyMid: Color,
    val skyBottom: Color,
    val orbPrimary: Color,
    val orbSecondary: Color,
    val peakHighlight: Color,
    val peakMid: Color,
    val peakShadow: Color,
    val peakRim: Color,
    val accent: Color
)

private val depthWallpapers = listOf(
    DepthWallpaperTheme(
        id = "obsidian",
        name = "Obsidian Peak",
        skyTop = Color(0xFF283568),
        skyMid = Color(0xFF121730),
        skyBottom = Color(0xFF06070E),
        orbPrimary = Color(0xFF6E8EFB),
        orbSecondary = Color(0xFFA777E3),
        peakHighlight = Color(0xFF394885),
        peakMid = Color(0xFF161C38),
        peakShadow = Color(0xFF060811),
        peakRim = Color(0xFFB8CEFF),
        accent = Color(0xFF6E8EFB)
    ),
    DepthWallpaperTheme(
        id = "aurora",
        name = "Aurora Borealis",
        skyTop = Color(0xFF114D4A),
        skyMid = Color(0xFF0A2129),
        skyBottom = Color(0xFF04080C),
        orbPrimary = Color(0xFF2DD4BF),
        orbSecondary = Color(0xFF38BDF8),
        peakHighlight = Color(0xFF1E6363),
        peakMid = Color(0xFF0B2228),
        peakShadow = Color(0xFF040B0E),
        peakRim = Color(0xFF7AF5E3),
        accent = Color(0xFF2DD4BF)
    ),
    DepthWallpaperTheme(
        id = "crimson",
        name = "Crimson Dusk",
        skyTop = Color(0xFF6B1836),
        skyMid = Color(0xFF290B1C),
        skyBottom = Color(0xFF0A0408),
        orbPrimary = Color(0xFFFB7185),
        orbSecondary = Color(0xFFF59E0B),
        peakHighlight = Color(0xFF6E223D),
        peakMid = Color(0xFF240B16),
        peakShadow = Color(0xFF0B0408),
        peakRim = Color(0xFFFDA4AF),
        accent = Color(0xFFF43F5E)
    ),
    DepthWallpaperTheme(
        id = "nebula",
        name = "Cyber Nebula",
        skyTop = Color(0xFF471C8C),
        skyMid = Color(0xFF1D123E),
        skyBottom = Color(0xFF070510),
        orbPrimary = Color(0xFFC084FC),
        orbSecondary = Color(0xFFF472B6),
        peakHighlight = Color(0xFF532B94),
        peakMid = Color(0xFF190F36),
        peakShadow = Color(0xFF080513),
        peakRim = Color(0xFFE2BFFF),
        accent = Color(0xFFC084FC)
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFF6E8EFB),
                    background = Color(0xFF06070D),
                    surface = Color(0xFF101320)
                )
            ) {
                IStyleLauncherRoot()
            }
        }
    }
}

@Composable
private fun IStyleLauncherRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var installedApps by remember { mutableStateOf<List<AppEntry>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    var showThemePicker by remember { mutableStateOf(false) }
    var isMusicPlaying by remember { mutableStateOf(true) }

    val drawerProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        installedApps = loadInstalledApps(context)
    }

    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(1000L)
        }
    }

    var rawTiltX by remember { mutableFloatStateOf(0f) }
    var rawTiltY by remember { mutableFloatStateOf(0f) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val gravitySensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val x = (event.values[0] / 9.81f).coerceIn(-1f, 1f)
                val y = ((event.values[1] - 4.5f) / 9.81f).coerceIn(-1f, 1f)
                rawTiltX = -x
                rawTiltY = y
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (gravitySensor != null) {
            sensorManager.registerListener(listener, gravitySensor, SensorManager.SENSOR_DELAY_GAME)
        }

        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    val smoothTiltX by animateFloatAsState(
        targetValue = rawTiltX,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "tiltX"
    )
    val smoothTiltY by animateFloatAsState(
        targetValue = rawTiltY,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "tiltY"
    )

    val dockApps = remember(installedApps) {
        pickDockApps(installedApps)
    }

    val homeApps = remember(installedApps, dockApps) {
        val dockPkgs = dockApps.map { it.packageName }.toSet()
        installedApps.filterNot { it.packageName in dockPkgs }.take(8)
    }

    val filteredDrawerApps = remember(installedApps, searchQuery) {
        if (searchQuery.isBlank()) {
            installedApps
        } else {
            val q = searchQuery.trim().lowercase(Locale.getDefault())
            installedApps.filter { it.label.lowercase(Locale.getDefault()).contains(q) }
        }
    }

    BackHandler(enabled = drawerProgress.value > 0.05f || showThemePicker) {
        scope.launch {
            if (showThemePicker) {
                showThemePicker = false
            } else {
                drawerProgress.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
                )
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF05060B))
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = {
                        if (drawerProgress.value < 0.1f) {
                            showThemePicker = true
                        }
                    }
                )
            }
    ) {
        val density = LocalDensity.current
        val screenHeightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
        val openProgress = drawerProgress.value.coerceIn(0f, 1f)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(screenHeightPx) {
                    detectVerticalDragGestures(
                        onDragEnd = {
                            scope.launch {
                                val target = if (drawerProgress.value > 0.28f) 1f else 0f
                                drawerProgress.animateTo(
                                    targetValue = target,
                                    animationSpec = spring(
                                        dampingRatio = 0.84f,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
                            }
                        },
                      onDragCancel = {
                            scope.launch {
                                drawerProgress.animateTo(0f)
                            }
                        }
                    ) { _, dragAmount ->
                        scope.launch {
                            val delta = -dragAmount / screenHeightPx
                            drawerProgress.snapTo((drawerProgress.value + delta).coerceIn(0f, 1f))
                        }
                    }
                }
        ) {
            // 3D Depth Wallpaper + Clock + Home Screen Content
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val scale = 1f - (openProgress * 0.06f)
                        scaleX = scale
                        scaleY = scale
                        alpha = 1f - (openProgress * 0.45f)
                    }
                    .blur((openProgress * 22f).dp)
            ) {
                DepthWallpaperStage(
                    theme = currentTheme,
                    now = now,
                    tiltX = smoothTiltX,
                    tiltY = smoothTiltY
                )

                // Home Screen Foreground UI
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top Quick Customize Pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.10f))
                                .border(
                                    width = 1.dp,
                                    color = Color.White.copy(alpha = 0.18f),
                                    shape = CircleShape
                                )
                                .clickable { showThemePicker = true }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Palette,
                                    contentDescription = "Customize Theme",
                                    tint = Color.White.copy(alpha = 0.9f),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "iTheme",
                                    color = Color.White.copy(alpha = 0.92f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Translucent Glass Widgets Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        WeatherGlassWidget(
                            accent = currentTheme.accent,
                            modifier = Modifier.weight(1.25f)
                        )
                        MediaGlassWidget(
                            accent = currentTheme.accent,
                            isPlaying = isMusicPlaying,
                            onTogglePlay = { isMusicPlaying = !isMusicPlaying },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Home Screen Rounded Square App Grid (2 x 4)
                    if (homeApps.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            homeApps.chunked(4).forEach { rowApps ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    for (i in 0 until 4) {
                                        if (i < rowApps.size) {
                                            val app = rowApps[i]
                                            LauncherAppIcon(
                                                app = app,
                                                showLabel = true,
                                                iconSize = 58.dp,
                                                modifier = Modifier.weight(1f),
                                                onClick = { launchApp(context, app) }
                                            )
                                        } else {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
Spacer(modifier = Modifier.height(12.dp))

                    // Swipe-up Hint Pill
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.10f))
                                .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                                .clickable {
                                    scope.launch {
                                        drawerProgress.animateTo(
                                            targetValue = 1f,
                                            animationSpec = spring(
                                                dampingRatio = 0.84f,
                                                stiffness = Spring.StiffnessMediumLow
                                            )
                                        )
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowUp,
                                contentDescription = "Open App Drawer",
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Apps",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Glass-Style Bottom Dock (4 Apps)
                    GlassBottomDock(
                        apps = dockApps,
                        onAppClick = { launchApp(context, it) }
                    )
                }
            }

            // Swipe-Up App Drawer Sheet
            if (openProgress > 0.005f) {
                AppDrawerOverlay(
                    apps = filteredDrawerApps,
                    searchQuery = searchQuery,
                    onSearchChange = { searchQuery = it },
                    accent = currentTheme.accent,
                    onAppClick = { app ->
                        launchApp(context, app)
                        scope.launch { drawerProgress.snapTo(0f) }
                    },
                    onClose = {
                        scope.launch {
                            drawerProgress.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = 0.86f,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationY = (1f - openProgress) * screenHeightPx
                            alpha = (openProgress * 1.4f).coerceIn(0f, 1f)
                        }
                )
            }

            // Customizable Wallpaper Theme Sheet
            AnimatedVisibility(
                visible = showThemePicker,
                enter = fadeIn() + scaleIn(initialScale = 0.94f),
                exit = fadeOut() + scaleOut(targetScale = 0.94f),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                WallpaperCustomizerOverlay(
                    themes = depthWallpapers,
                    selectedId = currentTheme.id,
                    onSelectTheme = { theme ->
                        scope.launch {
                            context.launcherDataStore.edit { prefs ->
                                prefs[KEY_WALLPAPER_ID] = theme.id
                            }
                        }
                    },
                    onDismiss = { showThemePicker = false }
                )
            }
        }
    }
}

@Composable
private fun DepthWallpaperStage(
    theme: DepthWallpaperTheme,
    now: LocalDateTime,
    tiltX: Float,
    tiltY: Float
) {
    val dateFormatter = remember { DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()) }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()) }

    Box(modifier = Modifier.fillMaxSize()) {
        // LAYER 1: Atmospheric Sky & Glowing Orbs
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = -tiltX * 16f
                    translationY = -tiltY * 14f
                    scaleX = 1.08f
                    scaleY = 1.08f
                }
        ) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(theme.skyTop, theme.skyMid, theme.skyBottom)
                )
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(theme.orbPrimary.copy(alpha = 0.55f), Color.Transparent),
                    center = Offset(size.width * 0.22f, size.height * 0.18f),
                    radius = size.width * 0.62f
                ),
                center = Offset(size.width * 0.22f, size.height * 0.18f),
                radius = size.width * 0.62f
            )
drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(theme.orbSecondary.copy(alpha = 0.45f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.28f),
                    radius = size.width * 0.58f
                ),
                center = Offset(size.width * 0.85f, size.height * 0.28f),
                radius = size.width * 0.58f
            )
        }

        // LAYER 2: Large Digital Clock (sandwiched behind foreground peak for iOS 3D Depth Effect)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 34.dp)
                .graphicsLayer {
                    translationX = tiltX * 10f
                    translationY = tiltY * 8f
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = now.format(dateFormatter).uppercase(Locale.getDefault()),
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp
            )
            Text(
                text = now.format(timeFormatter),
                style = TextStyle(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White, Color.White.copy(alpha = 0.58f))
                    ),
                    fontSize = 96.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-3).sp
                )
            )
        }

        // LAYER 3: Foreground Sculpted 3D Mountain Cutout (Overlaps lower clock edge)
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = tiltX * 28f
                    translationY = tiltY * 20f
                    scaleX = 1.07f
                    scaleY = 1.07f
                }
        ) {
            val w = size.width
            val h = size.height

            // Distant background ridge
            val backRidge = Path().apply {
                moveTo(-w * 0.05f, h * 0.44f)
                lineTo(w * 0.22f, h * 0.30f)
                lineTo(w * 0.46f, h * 0.41f)
                lineTo(w * 0.78f, h * 0.27f)
                lineTo(w * 1.05f, h * 0.42f)
                lineTo(w * 1.05f, h * 1.05f)
                lineTo(-w * 0.05f, h * 1.05f)
                close()
            }
            drawPath(
                path = backRidge,
                color = theme.skyBottom.copy(alpha = 0.65f)
            )

            // Main foreground peak overlapping bottom of digital clock
            val mainPeak = Path().apply {
                moveTo(-w * 0.05f, h * 0.50f)
                lineTo(w * 0.23f, h * 0.36f)
                lineTo(w * 0.35f, h * 0.39f)
                lineTo(w * 0.51f, h * 0.245f)
                lineTo(w * 0.70f, h * 0.38f)
                lineTo(w * 0.85f, h * 0.33f)
                lineTo(w * 1.05f, h * 0.48f)
                lineTo(w * 1.05f, h * 1.05f)
                lineTo(-w * 0.05f, h * 1.05f)
                close()
            }
            drawPath(
                path = mainPeak,
                brush = Brush.verticalGradient(
                    colors = listOf(theme.peakHighlight, theme.peakMid, theme.peakShadow),
                    startY = h * 0.24f,
                    endY = h * 0.95f
                )
            )

            // Shaded right facet for 3D sculpted depth
            val rightFacet = Path().apply {
                moveTo(w * 0.51f, h * 0.245f)
                lineTo(w * 0.70f, h * 0.38f)
                lineTo(w * 0.85f, h * 0.33f)
                lineTo(w * 1.05f, h * 0.48f)
                lineTo(w * 1.05f, h * 1.05f)
                lineTo(w * 0.51f, h * 1.05f)
                lineTo(w * 0.56f, h * 0.52f)
                close()
            }
            drawPath(
                path = rightFacet,
                brush = Brush.verticalGradient(
                    colors = listOf(theme.peakMid.copy(alpha = 0.85f), theme.peakShadow),
                    startY = h * 0.24f,
                    endY = h * 0.9f
                )
            )

            // Specular moonlight edge highlight
            val rimPath = Path().apply {
                moveTo(-w * 0.02f, h * 0.485f)
                lineTo(w * 0.23f, h * 0.36f)
                lineTo(w * 0.35f, h * 0.39f)
                lineTo(w * 0.51f, h * 0.245f)
                lineTo(w * 0.59f, h * 0.302f)
            }
            drawPath(
                path = rimPath,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        theme.peakRim.copy(alpha = 0.2f),
                        theme.peakRim.copy(alpha = 0.85f),
                        Color.Transparent
                    )
                ),
                style = Stroke(width = 4f, cap = StrokeCap.Round)
            )
        }

        // Bottom Contrast Scrim for crisp icon & dock legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.45f to Color.Transparent,
                        0.78f to Color(0x9904050B),
                        1.0f to Color(0xDD04050B)
                    )
                )
        )
    }
}
@Composable
private fun WeatherGlassWidget(
    accent: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier.height(128.dp)) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "Manila",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "28°",
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = (-1).sp
                    )
                    Text(
                        text = "Clear Night",
                        color = Color.White.copy(alpha = 0.68f),
                        fontSize = 11.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WbSunny,
                        contentDescription = "Weather",
                        tint = Color(0xFFFDE047),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf("18h" to "27°", "20h" to "26°", "22h" to "25°", "00h" to "24°").forEach { (hr, temp) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = hr,
                            color = Color.White.copy(alpha = 0.55f),
                            fontSize = 10.sp
                        )
                        Text(
                            text = temp,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MediaGlassWidget(
    accent: Color,
    isPlaying: Boolean,
    onTogglePlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier.height(128.dp)) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(accent, Color(0xFFA777E3))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = "Music",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Midnight",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Spatial Audio",
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }
            }

            // Progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.62f)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
            }
Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipPrevious,
                    contentDescription = "Previous",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(20.dp)
                )
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f))
                        .clickable { onTogglePlay() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Play or Pause",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = "Next",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .shadow(16.dp, shape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0x8A1A1E2E),
                        Color(0x720E111C)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.28f),
                        Color.White.copy(alpha = 0.07f)
                    )
                ),
                shape = shape
            )
            .padding(13.dp)
    ) {
        content()
    }
}

@Composable
private fun GlassBottomDock(
    apps: List<AppEntry>,
    onAppClick: (AppEntry) -> Unit
) {
    val dockShape = RoundedCornerShape(30.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(20.dp, dockShape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(dockShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0x9A1D2134),
                        Color(0x88101320)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.30f),
                        Color.White.copy(alpha = 0.08f)
                    )
                ),
                shape = dockShape
            )
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        apps.take(4).forEach { app ->
            LauncherAppIcon(
                app = app,
                showLabel = false,
                iconSize = 54.dp,
                modifier = Modifier.weight(1f),
                onClick = { onAppClick(app) }
            )
        }
    }
}

@Composable
private fun LauncherAppIcon(
    app: AppEntry,
    showLabel: Boolean,
    iconSize: Dp,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "iconScale"
    )
    val iconShape = RoundedCornerShape(16.dp)

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .shadow(10.dp, iconShape, ambientColor = Color.Black, spotColor = Color.Black)
                .clip(iconShape)
                .background(Color(0xFF1A1E2E))
                .border(
                    width = 0.75.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.34f),
                            Color.White.copy(alpha = 0.06f)
                        )
                    ),
                    shape = iconShape
                )
        ) {
          Image(
                bitmap = app.icon,
                contentDescription = app.label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = app.label,
                color = Color.White.copy(alpha = 0.94f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

@Composable
private fun AppDrawerOverlay(
    apps: List<AppEntry>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    accent: Color,
    onAppClick: (AppEntry) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xE80A0C14),
                        Color(0xF507080F)
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        // Drag / Tap Handle
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClose() }
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .width(44.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.35f))
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Glass Search Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = 0.09f))
                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(18.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Search",
                tint = Color.White.copy(alpha = 0.6f),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = "Search installed apps...",
                        color = Color.White.copy(alpha = 0.45f),
                        fontSize = 14.sp
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    singleLine = true,
                    cursorBrush = SolidColor(accent),
                    textStyle = TextStyle(
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (searchQuery.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Clear Search",
                    tint = Color.White.copy(alpha = 0.65f),
                    modifier = Modifier
                        .size(18.dp)
                        .clickable { onSearchChange("") }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ALL APPS (${apps.size})",
                color = Color.White.copy(alpha = 0.58f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )
            Text(
                text = "Close",
                color = accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onClose() }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(
                items = apps,
                key = { "${it.packageName}/${it.activityName}" }
            ) { app ->
                LauncherAppIcon(
                    app = app,
                    showLabel = true,
                    iconSize = 56.dp,
                    onClick = { onAppClick(app) }
                )
            }
        }
    }
}

@Composable
private fun WallpaperCustomizerOverlay(
    themes: List<DepthWallpaperTheme>,
    selectedId: String,
    onSelectTheme: (DepthWallpaperTheme) -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        val sheetShape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(sheetShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xF0181C2E), Color(0xFA0C0E18))
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.16f), sheetShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "iTheme Depth Studio",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Select a 3D parallax wallpaper preset",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 12.sp
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                themes.forEach { theme ->
                    val selected = theme.id == selectedId
                    val cardShape = RoundedCornerShape(18.dp)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(cardShape)
                            .background(Color.White.copy(alpha = if (selected) 0.14f else 0.06f))
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) theme.accent else Color.White.copy(alpha = 0.12f),
                                shape = cardShape
                            )
                            .clickable { onSelectTheme(theme) }
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(68.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(theme.skyTop, theme.peakHighlight, theme.peakShadow)
                                    )
                                )
                        ) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 8.dp)
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(theme.orbPrimary.copy(alpha = 0.85f))
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = theme.name.substringBefore(" "),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

private suspend fun loadInstalledApps(context: Context): List<AppEntry> = withContext(Dispatchers.IO) {
    val pm = context.packageManager
    val intent = Intent(Intent.ACTION_MAIN, null).apply {
        addCategory(Intent.CATEGORY_LAUNCHER)
    }

    val resolveInfos: List<ResolveInfo> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
    } else {
        @Suppress("DEPRECATION")
        pm.queryIntentActivities(intent, 0)
    }

    resolveInfos
        .asSequence()
        .filter { it.activityInfo.packageName != context.packageName }
        .distinctBy { "${it.activityInfo.packageName}/${it.activityInfo.name}" }
        .mapNotNull { info ->
            runCatching {
                val label = info.loadLabel(pm)?.toString()?.trim().orEmpty()
                if (label.isEmpty()) return@runCatching null
                val bitmap = info.loadIcon(pm).toBitmap(width = 144, height = 144).asImageBitmap()
                AppEntry(
                    label = label,
                    packageName = info.activityInfo.packageName,
                    activityName = info.activityInfo.name,
                    icon = bitmap
                )
            }.getOrNull()
        }
        .sortedBy { it.label.lowercase(Locale.getDefault()) }
        .toList()
}

private fun pickDockApps(apps: List<AppEntry>): List<AppEntry> {
    if (apps.size <= 4) return apps
    val preferredKeywords = listOf(
        listOf("dialer", "phone", "contacts"),
        listOf("messaging", "messages", "mms", "sms", "whatsapp"),
        listOf("chrome", "browser", "firefox", "opera", "brave"),
        listOf("camera", "gallery", "photos")
    )
    val chosen = mutableListOf<AppEntry>()
    preferredKeywords.forEach { keywords ->
        val match = apps.firstOrNull { app ->
            app !in chosen && keywords.any { kw ->
                app.packageName.lowercase(Locale.getDefault()).contains(kw) ||
                    app.label.lowercase(Locale.getDefault()).contains(kw)
            }
        }
        if (match != null) chosen.add(match)
    }
    for (app in apps) {
        if (chosen.size >= 4) break
        if (app !in chosen) chosen.add(app)
    }
    return chosen.take(4)
}

private fun launchApp(context: Context, app: AppEntry) {
    runCatching {
        val launchIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            component = ComponentName(app.packageName, app.activityName)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
        }
        context.startActivity(launchIntent)
    }
}
