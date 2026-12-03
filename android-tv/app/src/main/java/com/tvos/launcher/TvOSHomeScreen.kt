package com.tvos.launcher

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TvOSHomeScreen(
    displayInfo: TvDisplayInfo,
    scaleMode: ResolutionScaleMode,
    onScaleModeChange: (ResolutionScaleMode) -> Unit,
    menuTriggerCount: Int,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var allApps by remember { mutableStateOf<List<TvAppEntry>>(emptyList()) }
    var focusedDockIndex by remember { mutableIntStateOf(2) }
    var glassTheme by remember { mutableStateOf(GlassTheme.LIQUID) }
    var dockLayout by remember { mutableStateOf(DockLayout.STANDARD_6) }
    var overscanPct by remember { mutableIntStateOf(0) }

    var showAllApps by remember { mutableStateOf(false) }
    var showControlCenter by remember { mutableStateOf(false) }
    var showScreensaver by remember { mutableStateOf(false) }
    var selectedHero by remember { mutableStateOf<HeroCardItem?>(null) }
    var selectedMissingApp by remember { mutableStateOf<TvAppEntry?>(null) }
    var ramMessage by remember { mutableStateOf<String?>(null) }
    var updateState by remember { mutableStateOf<UpdateState>(UpdateState.Idle) }

    var currentTimeText by remember { mutableStateOf(formatTime()) }
    val dockFocusRequesters = remember { List(9) { FocusRequester() } }
    var initialFocusRequested by remember { mutableStateOf(false) }

    // Load installed apps + check GitHub Releases for OTA update on startup
    LaunchedEffect(Unit) {
        allApps = AppRepository.loadApps(context)
        updateState = UpdateChecker.checkForUpdate()
    }

    // Open Control Center when TV remote MENU button is pressed
    LaunchedEffect(menuTriggerCount) {
        if (menuTriggerCount > 0) {
            showControlCenter = !showControlCenter
        }
    }

    // Live clock ticker
    LaunchedEffect(Unit) {
        while (true) {
            currentTimeText = formatTime()
            delay(10_000L)
        }
    }

    // Focus Apple TV (index 2) by default on launch just like the reel
    LaunchedEffect(allApps.size) {
        if (allApps.isNotEmpty() && !initialFocusRequested) {
            initialFocusRequested = true
            delay(80L)
            runCatching { dockFocusRequesters[2].requestFocus() }
        }
    }

    // Handle Android TV Back button cleanly without exiting the Home launcher
    BackHandler(enabled = true) {
        when {
            showScreensaver -> showScreensaver = false
            selectedHero != null -> selectedHero = null
            selectedMissingApp != null -> selectedMissingApp = null
            showControlCenter -> showControlCenter = false
            showAllApps -> {
                showAllApps = false
                scope.launch {
                    delay(60L)
                    runCatching { dockFocusRequesters[focusedDockIndex.coerceIn(0, 5)].requestFocus() }
                }
            }
            else -> {
                runCatching { dockFocusRequesters[2].requestFocus() }
            }
        }
    }

    val dockApps = remember(allApps, dockLayout) {
        allApps.take(dockLayout.count)
    }
    val activeDockApp = dockApps.getOrNull(focusedDockIndex) ?: allApps.firstOrNull()
    val heroItems = activeDockApp?.heroItems ?: AppRepository.defaultAppleTvHeroItems
    val shelfTitle = activeDockApp?.shelfTitle ?: "Apple Original Shows and Movies"

    fun launchOrShowModal(app: TvAppEntry) {
        if (app.id == "settings") {
            showControlCenter = true
            return
        }
        val launched = AppRepository.launchApp(context, app.packageName)
        if (!launched) {
            selectedMissingApp = app
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF06080D)),
    ) {
        // Atmospheric multi-stop radial ambient backdrop matching the reel (zero GPU blur lag)
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF101622), Color(0xFF080B12), Color(0xFF050609)),
                ),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x3838BDF8), Color(0x141E293B), Color.Transparent),
                    center = Offset(size.width * 0.78f, size.height * 0.16f),
                    radius = size.width * 0.50f,
                ),
                center = Offset(size.width * 0.78f, size.height * 0.16f),
                radius = size.width * 0.50f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x286366F1), Color.Transparent),
                    center = Offset(size.width * 0.22f, size.height * 0.45f),
                    radius = size.width * 0.45f,
                ),
                center = Offset(size.width * 0.22f, size.height * 0.45f),
                radius = size.width * 0.45f,
            )
        }

        // Main Home Screen Content with automatic overscan safe-area padding
        val safePadH = (44 + overscanPct * 8).dp
        val safePadV = (26 + overscanPct * 5).dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = safePadH, vertical = safePadV),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // 1. TOP BAR: Update pill (left, only when available) + Frosted Clock & Control Center Pill (right)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Optional OTA Update pill if GitHub has a newer APK
                Box {
                    val avail = updateState as? UpdateState.Available
                    val downloading = updateState as? UpdateState.Downloading
                    if (avail != null || downloading != null) {
                        var updateFocused by remember { mutableStateOf(false) }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(Color(0xFF0284C7).copy(alpha = 0.85f))
                                .border(
                                    width = if (updateFocused) 2.dp else 1.dp,
                                    color = if (updateFocused) Color.White else Color.White.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(99.dp),
                                )
                                .onFocusChanged { updateFocused = it.isFocused }
                                .focusable()
                                .clickable {
                                    if (avail != null) {
                                        scope.launch {
                                            updateState = UpdateState.Downloading(0)
                                            val res = UpdateChecker.downloadAndInstallApk(
                                                context = context,
                                                apkUrl = avail.apkUrl,
                                                onProgress = { pct ->
                                                    updateState = UpdateState.Downloading(pct)
                                                },
                                            )
                                            if (res.isFailure) {
                                                updateState = UpdateState.Error("Download failed")
                                            }
                                        }
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 7.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudDownload,
                                contentDescription = "Update",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (downloading != null) {
                                    "Downloading ${downloading.progressPercent}%"
                                } else {
                                    "Update v${avail?.versionName} Ready • Install"
                                },
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }

                // Top-Right Clock + Blue Control Center Pill (Exact match to reel_thumb.jpg)
                TopRightStatusPill(
                    timeText = currentTimeText,
                    onClick = { showControlCenter = true },
                )
            }

            // 2. TOP SHELF: "Apple Original Shows and Movies" + 2 huge side-by-side Hero Cards
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = shelfTitle,
                    color = Color.White.copy(alpha = 0.92f),
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 12.dp),
                )

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val cardGap = 20.dp
                    val twoCardWidth = (maxWidth - cardGap) / 2f

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(cardGap),
                        contentPadding = PaddingValues(vertical = 8.dp),
                    ) {
                        itemsIndexed(heroItems, key = { _, item -> item.id }) { _, item ->
                            HeroCardTile(
                                item = item,
                                cardWidth = twoCardWidth,
                                onClick = { selectedHero = item },
                            )
                        }
                    }
                }
            }

            // 3. UPWARD CHEVRON + LIQUID GLASS BOTTOM DOCK
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                var chevronFocused by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(
                            if (chevronFocused) Color.White.copy(alpha = 0.18f) else Color.Transparent,
                        )
                        .onFocusChanged { chevronFocused = it.isFocused }
                        .focusable()
                        .clickable { showAllApps = true }
                        .padding(horizontal = 14.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowUp,
                        contentDescription = "All Apps",
                        tint = Color.White.copy(alpha = if (chevronFocused) 1f else 0.55f),
                        modifier = Modifier.size(22.dp),
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Liquid Glass Dock Container
                val dockBg = when (glassTheme) {
                    GlassTheme.LIQUID -> Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.24f),
                            Color.White.copy(alpha = 0.12f),
                            Color.White.copy(alpha = 0.16f),
                        ),
                    )
                    GlassTheme.FROSTED -> Brush.verticalGradient(
                        listOf(Color(0x992D323E), Color(0x991E222B)),
                    )
                    GlassTheme.OLED -> Brush.verticalGradient(
                        listOf(Color(0xE00C0D12), Color(0xE007080B)),
                    )
                }

                val dockBorderColor = when (glassTheme) {
                    GlassTheme.LIQUID -> Color.White.copy(alpha = 0.36f)
                    GlassTheme.FROSTED -> Color.White.copy(alpha = 0.22f)
                    GlassTheme.OLED -> Color.White.copy(alpha = 0.14f)
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 1040.dp)
                        .clip(RoundedCornerShape(34.dp))
                        .background(dockBg)
                        .border(1.2.dp, dockBorderColor, RoundedCornerShape(34.dp))
                        .padding(horizontal = 24.dp, vertical = 18.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(
                            if (dockLayout == DockLayout.COMPACT_9) 12.dp else 18.dp,
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        dockApps.forEachIndexed { idx, app ->
                            DockAppTile(
                                app = app,
                                focusRequester = dockFocusRequesters[idx],
                                onFocused = { focusedDockIndex = idx },
                                onDownPressed = { showAllApps = true },
                                onClick = { launchOrShowModal(app) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }

        // ALL INSTALLED APPS & FASTWAY DRAWER
        AnimatedVisibility(
            visible = showAllApps,
            enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut(),
        ) {
            AllAppsOverlay(
                apps = allApps,
                displayInfo = displayInfo,
                ramMessage = ramMessage,
                onCleanMemory = {
                    val freed = AppRepository.cleanBackgroundMemory(context)
                    ramMessage = "Freed $freed MB"
                },
                onLaunchApp = { app ->
                    showAllApps = false
                    launchOrShowModal(app)
                },
                onClose = {
                    showAllApps = false
                    scope.launch {
                        delay(50L)
                        runCatching { dockFocusRequesters[focusedDockIndex.coerceIn(0, 5)].requestFocus() }
                    }
                },
            )
        }

        // CONTROL CENTER OVERLAY
        AnimatedVisibility(
            visible = showControlCenter,
            enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
            exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut(),
        ) {
            ControlCenterOverlay(
                context = context,
                glassTheme = glassTheme,
                dockLayout = dockLayout,
                scaleMode = scaleMode,
                overscanPct = overscanPct,
                displayInfo = displayInfo,
                updateState = updateState,
                ramMessage = ramMessage,
                onGlassThemeChange = { glassTheme = it },
                onDockLayoutChange = { dockLayout = it },
                onScaleModeChange = onScaleModeChange,
                onOverscanChange = { overscanPct = it },
                onCleanMemory = {
                    val freed = AppRepository.cleanBackgroundMemory(context)
                    ramMessage = "Freed $freed MB"
                },
                onTriggerStandby = {
                    showControlCenter = false
                    showScreensaver = true
                },
                onCheckOrInstallUpdate = {
                    scope.launch {
                        when (val current = updateState) {
                            is UpdateState.Available -> {
                                updateState = UpdateState.Downloading(0)
                                val res = UpdateChecker.downloadAndInstallApk(
                                    context = context,
                                    apkUrl = current.apkUrl,
                                    onProgress = { pct -> updateState = UpdateState.Downloading(pct) },
                                )
                                if (res.isFailure) {
                                    updateState = UpdateState.Error("Download failed")
                                }
                            }
                            is UpdateState.Downloading -> Unit
                            else -> {
                                updateState = UpdateState.Checking
                                updateState = UpdateChecker.checkForUpdate()
                            }
                        }
                    }
                },
                onClose = { showControlCenter = false },
            )
        }

        // HERO SHOW DETAIL MODAL
        selectedHero?.let { hero ->
            HeroDetailModal(
                item = hero,
                onDismiss = { selectedHero = null },
            )
        }

        // MISSING APP FALLBACK MODAL
        selectedMissingApp?.let { app ->
            MissingAppModal(
                app = app,
                onOpenPlayStore = {
                    selectedMissingApp = null
                    AppRepository.launchApp(context, "com.android.vending")
                },
                onDismiss = { selectedMissingApp = null },
            )
        }

        // AERIAL STANDBY SCREENSAVER
        AnimatedVisibility(
            visible = showScreensaver,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            AerialStandbyScreen(
                timeText = currentTimeText,
                onWake = { showScreensaver = false },
            )
        }
    }
}

@Composable
private fun TopRightStatusPill(
    timeText: String,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.07f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "topPillScale",
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(99.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.11f)),
                ),
            )
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) Color.White else Color.White.copy(alpha = 0.30f),
                shape = RoundedCornerShape(99.dp),
            )
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(start = 15.dp, end = 5.dp, top = 5.dp, bottom = 5.dp),
    ) {
        Text(
            text = timeText,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFF0369A1)),
                    ),
                )
                .border(0.8.dp, Color.White.copy(alpha = 0.45f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = "Control Center",
                tint = Color.White,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

@Composable
private fun HeroCardTile(
    item: HeroCardItem,
    cardWidth: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.032f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "heroScale",
    )

    Box(
        modifier = Modifier
            .width(cardWidth)
            .aspectRatio(16f / 9f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (focused) 18.dp else 8.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = Color.Black,
                spotColor = Color.Black,
            )
            .clip(RoundedCornerShape(22.dp))
            .border(
                width = if (focused) 2.2.dp else 1.dp,
                color = if (focused) Color.White else Color.White.copy(alpha = 0.16f),
                shape = RoundedCornerShape(22.dp),
            )
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
    ) {
        HeroCardPoster(item = item)
    }
}

@Composable
private fun DockAppTile(
    app: TvAppEntry,
    focusRequester: FocusRequester,
    onFocused: () -> Unit,
    onDownPressed: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.14f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "dockScale",
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationY = if (focused) -6f else 0f
                    }
                    .shadow(
                        elevation = if (focused) 18.dp else 6.dp,
                        shape = RoundedCornerShape(18.dp),
                        ambientColor = Color.Black,
                        spotColor = Color.Black,
                    )
                    .clip(RoundedCornerShape(18.dp))
                    .border(
                        width = if (focused) 2.dp else 0.9.dp,
                        color = if (focused) Color.White else Color.White.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(18.dp),
                    )
                    .focusRequester(focusRequester)
                    .onFocusChanged {
                        focused = it.isFocused
                        if (it.isFocused) onFocused()
                    }
                    .onKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown && event.key == Key.DirectionDown) {
                            onDownPressed()
                            true
                        } else {
                            false
                        }
                    }
                    .focusable()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClick,
                    ),
            ) {
                TvAppTileArt(app = app)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (focused) app.name else " ",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun AllAppsOverlay(
    apps: List<TvAppEntry>,
    displayInfo: TvDisplayInfo,
    ramMessage: String?,
    onCleanMemory: () -> Unit,
    onLaunchApp: (TvAppEntry) -> Unit,
    onClose: () -> Unit,
) {
    val gridFocusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(60L)
        runCatching { gridFocusRequester.requestFocus() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xEB07090F))
            .padding(horizontal = 44.dp, vertical = 28.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "All Installed TV Apps",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${displayInfo.label} (${displayInfo.physicalWidth}×${displayInfo.physicalHeight} • ${displayInfo.refreshRate}Hz)",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TvActionButton(
                    label = ramMessage ?: "Clean TV RAM",
                    icon = Icons.Rounded.CleaningServices,
                    onClick = onCleanMemory,
                )
                TvActionButton(
                    label = "Back Home",
                    icon = Icons.Rounded.Close,
                    onClick = onClose,
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(6),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            items(apps, key = { it.id }) { app ->
                var focused by remember { mutableStateOf(false) }
                val scale by animateFloatAsState(
                    targetValue = if (focused) 1.09f else 1f,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "gridTile",
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 10f)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                width = if (focused) 2.2.dp else 1.dp,
                                color = if (focused) Color.White else Color.White.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(16.dp),
                            )
                            .then(
                                if (apps.firstOrNull()?.id == app.id) {
                                    Modifier.focusRequester(gridFocusRequester)
                                } else {
                                    Modifier
                                },
                            )
                            .onFocusChanged { focused = it.isFocused }
                            .focusable()
                            .clickable { onLaunchApp(app) },
                    ) {
                        TvAppTileArt(app = app)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = app.name,
                        color = if (focused) Color.White else Color.White.copy(alpha = 0.78f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun ControlCenterOverlay(
    context: Context,
    glassTheme: GlassTheme,
    dockLayout: DockLayout,
    scaleMode: ResolutionScaleMode,
    overscanPct: Int,
    displayInfo: TvDisplayInfo,
    updateState: UpdateState,
    ramMessage: String?,
    onGlassThemeChange: (GlassTheme) -> Unit,
    onDockLayoutChange: (DockLayout) -> Unit,
    onScaleModeChange: (ResolutionScaleMode) -> Unit,
    onOverscanChange: (Int) -> Unit,
    onCleanMemory: () -> Unit,
    onTriggerStandby: () -> Unit,
    onCheckOrInstallUpdate: () -> Unit,
    onClose: () -> Unit,
) {
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(60L)
        runCatching { firstFocus.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.50f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose,
            ),
        contentAlignment = Alignment.CenterEnd,
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(370.dp)
                .padding(18.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xEE141822))
                .border(1.2.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(28.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Control Center",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "v${BuildConfig.VERSION_NAME} • ${displayInfo.label} ${displayInfo.refreshRate}Hz",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 11.sp,
                    )
                }
                TvActionButton(
                    label = "Close",
                    icon = Icons.Rounded.Close,
                    onClick = onClose,
                    modifier = Modifier.focusRequester(firstFocus),
                )
            }

            // Quick Android Settings Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TvActionButton(
                    label = "Wi-Fi",
                    icon = Icons.Rounded.Wifi,
                    onClick = { AppRepository.openAndroidSettings(context, "wifi") },
                    modifier = Modifier.weight(1f),
                )
                TvActionButton(
                    label = "Bluetooth",
                    icon = Icons.Rounded.Bluetooth,
                    onClick = { AppRepository.openAndroidSettings(context, "bluetooth") },
                    modifier = Modifier.weight(1f),
                )
                TvActionButton(
                    label = "Android",
                    icon = Icons.Rounded.Settings,
                    onClick = { AppRepository.openAndroidSettings(context, "all") },
                    modifier = Modifier.weight(1f),
                )
            }

            // Glass Style
            SectionLabel("Dock Glass Style")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GlassTheme.entries.forEach { theme ->
                    SelectableChip(
                        label = theme.label,
                        selected = glassTheme == theme,
                        onClick = { onGlassThemeChange(theme) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Dock Layout
            SectionLabel("Dock Layout")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DockLayout.entries.forEach { layout ->
                    SelectableChip(
                        label = layout.label,
                        selected = dockLayout == layout,
                        onClick = { onDockLayoutChange(layout) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // TV Resolution Auto-Scaling
            SectionLabel("TV Resolution Scaling (${displayInfo.physicalWidth}×${displayInfo.physicalHeight})")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ResolutionScaleMode.entries.forEach { mode ->
                    SelectableChip(
                        label = mode.label,
                        selected = scaleMode == mode,
                        onClick = { onScaleModeChange(mode) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // TV Overscan Safe-Area
            SectionLabel("TV Overscan Safe-Area")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(0, 2, 4).forEach { pct ->
                    SelectableChip(
                        label = "$pct%",
                        selected = overscanPct == pct,
                        onClick = { onOverscanChange(pct) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Utilities & GitHub Auto-Update
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TvActionButton(
                    label = ramMessage ?: "Clean RAM",
                    icon = Icons.Rounded.CleaningServices,
                    onClick = onCleanMemory,
                    modifier = Modifier.weight(1f),
                )
                TvActionButton(
                    label = "Standby",
                    icon = Icons.Rounded.NightsStay,
                    onClick = onTriggerStandby,
                    modifier = Modifier.weight(1f),
                )
            }

            val updateLabel = when (updateState) {
                is UpdateState.Checking -> "Checking GitHub..."
                is UpdateState.Available -> "Install Update v${updateState.versionName}"
                is UpdateState.Downloading -> "Downloading ${updateState.progressPercent}%..."
                is UpdateState.UpToDate -> "Up to date (v${updateState.versionName}) • Recheck"
                is UpdateState.Error -> "Retry Update Check"
                UpdateState.Idle -> "Check GitHub Updates"
            }

            TvActionButton(
                label = updateLabel,
                icon = Icons.Rounded.CloudDownload,
                onClick = onCheckOrInstallUpdate,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun HeroDetailModal(
    item: HeroCardItem,
    onDismiss: () -> Unit,
) {
    val closeFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(60L)
        runCatching { closeFocus.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.78f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .width(620.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFF131620))
                .border(1.2.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(28.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f),
            ) {
                HeroCardPoster(item = item)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${item.title} • ${item.year ?: "2026"}",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.description,
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                TvActionButton(
                    label = "Watch",
                    icon = Icons.Rounded.PlayArrow,
                    onClick = onDismiss,
                    modifier = Modifier.focusRequester(closeFocus),
                )
            }
        }
    }
}

@Composable
private fun MissingAppModal(
    app: TvAppEntry,
    onOpenPlayStore: () -> Unit,
    onDismiss: () -> Unit,
) {
    val okFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(60L)
        runCatching { okFocus.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.78f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .width(460.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFF131620))
                .border(1.2.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(28.dp))
                .padding(26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .aspectRatio(16f / 10f)
                    .clip(RoundedCornerShape(16.dp)),
            ) {
                TvAppTileArt(app = app)
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = app.name,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${app.name} is not installed on this Fastway TV box yet. Install it from Play Store or open All Apps to launch your installed apps.",
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 13.sp,
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TvActionButton(
                    label = "Play Store",
                    icon = Icons.Rounded.PlayArrow,
                    onClick = onOpenPlayStore,
                    modifier = Modifier.focusRequester(okFocus),
                )
                TvActionButton(
                    label = "Close",
                    icon = Icons.Rounded.Close,
                    onClick = onDismiss,
                )
            }
        }
    }
}

@Composable
private fun AerialStandbyScreen(
    timeText: String,
    onWake: () -> Unit,
) {
    val wakeFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { wakeFocus.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF04060B))
            .focusRequester(wakeFocus)
            .focusable()
            .clickable(onClick = onWake)
            .padding(48.dp),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x4038BDF8), Color.Transparent),
                    center = Offset(size.width * 0.25f, size.height * 0.25f),
                    radius = size.width * 0.45f,
                ),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x388B5CF6), Color.Transparent),
                    center = Offset(size.width * 0.80f, size.height * 0.75f),
                    radius = size.width * 0.50f,
                ),
            )
        }

        Text(
            text = "Aerial Standby • Press Back or OK to wake",
            color = Color.White.copy(alpha = 0.48f),
            fontSize = 12.sp,
            modifier = Modifier.align(Alignment.BottomStart),
        )

        Text(
            text = timeText,
            color = Color.White.copy(alpha = 0.92f),
            fontSize = 54.sp,
            fontWeight = FontWeight.Light,
            modifier = Modifier.align(Alignment.BottomEnd),
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        color = Color.White.copy(alpha = 0.55f),
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
private fun SelectableChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                when {
                    selected -> Color.White
                    focused -> Color.White.copy(alpha = 0.22f)
                    else -> Color.White.copy(alpha = 0.11f)
                },
            )
            .border(
                width = if (focused) 2.dp else 0.dp,
                color = if (focused) Color(0xFF38BDF8) else Color.Transparent,
                shape = RoundedCornerShape(12.dp),
            )
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (selected) Color(0xFF0F172A) else Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TvActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (focused) Color.White else Color.White.copy(alpha = 0.14f),
            )
            .border(
                width = if (focused) 2.dp else 0.8.dp,
                color = if (focused) Color.White else Color.White.copy(alpha = 0.2f),
                shape = RoundedCornerShape(14.dp),
            )
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (focused) Color(0xFF0F172A) else Color.White,
            modifier = Modifier.size(15.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = if (focused) Color(0xFF0F172A) else Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun formatTime(): String =
    SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date()).lowercase(Locale.getDefault())
