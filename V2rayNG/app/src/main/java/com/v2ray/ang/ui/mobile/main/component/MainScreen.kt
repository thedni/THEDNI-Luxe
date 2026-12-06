package com.v2ray.ang.ui.mobile.main.component

import android.net.TrafficStats
import android.os.Process
import android.os.SystemClock
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.v2ray.ang.R
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.ui.mobile.compose.QRCodeDialog
import com.v2ray.ang.ui.mobile.compose.SubscriptionUpdateDialog
import com.v2ray.ang.ui.mobile.main.MainAction
import com.v2ray.ang.ui.mobile.main.MainStatus
import com.v2ray.ang.vm.MainViewModel
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val COMPACT_HEIGHT = 560.dp
private const val PING_INTERVAL_MILLIS = 500L
private const val SPEED_INTERVAL_MILLIS = 300L
private const val AUTO_PING_DELAY_MILLIS = 800L

@Composable
fun MainScreen(
    mainViewModel: MainViewModel,
    onAction: (MainAction) -> Unit,
    onNavigate: (MainDestination) -> Unit,
) {
    val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()
    val groups = uiState.groups
    val isLoading by mainViewModel.isLoading.collectAsStateWithLifecycle()
    val isRunning = uiState.isRunning
    val displayText = mainViewModel.formatStatus(uiState.status)
    val selectedGuid = uiState.selectedGuid
    val confirmRemove = uiState.confirmRemove
    val shareQRCodeBitmap = uiState.shareQRCodeBitmap

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var showDelAllConfirm by remember { mutableStateOf(false) }
    var showDelDuplicateConfirm by remember { mutableStateOf(false) }
    var showDelInvalidConfirm by remember { mutableStateOf(false) }
    var showSubscriptionUpdateDialog by remember { mutableStateOf(false) }
    var showRemoveConfirm by rememberSaveable(stateSaver = ServerDeleteTarget.Saver) {
        mutableStateOf<ServerDeleteTarget?>(null)
    }

    var shareTarget by remember { mutableStateOf<Triple<String, ProfileItem, Boolean>?>(null) }
    val removeServer: (String, String) -> Unit = { guid, profileName ->
        if (confirmRemove) {
            showRemoveConfirm = ServerDeleteTarget(guid, profileName)
        } else {
            onAction(MainAction.RemoveServer(guid))
        }
    }

    val currentGroupFlow = remember(uiState.selectedGroupId, mainViewModel) {
        mainViewModel.serverGroupState(uiState.selectedGroupId)
    }
    val currentGroup by currentGroupFlow.collectAsStateWithLifecycle()
    val selectedName = rememberServerName(selectedGuid, currentGroup.rows)
    val countryCode = displayedCountryCode(isRunning, uiState.status, selectedName)

    var tab by rememberSaveable { mutableStateOf(LuxeTab.Servers) }
    val pings = remember { mutableStateListOf<Float>() }
    val down = remember { mutableStateListOf<Float>() }
    val up = remember { mutableStateListOf<Float>() }

    // Every server shows a ping without the user asking: one test of the whole group at start.
    var autoPinged by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(currentGroup.rows.isNotEmpty()) {
        if (!autoPinged && currentGroup.rows.isNotEmpty()) {
            autoPinged = true
            delay(AUTO_PING_DELAY_MILLIS)
            onAction(MainAction.TestAllServers)
        }
    }

    // Live ping: one small request through the proxy, back to back, while the signal page is open.
    LaunchedEffect(tab, isRunning) {
        if (tab != LuxeTab.Signal || !isRunning) return@LaunchedEffect
        withContext(Dispatchers.IO) {
            while (isActive) {
                val started = SystemClock.elapsedRealtime()
                val delayMillis = probeDelayMillis()
                if (delayMillis != null) {
                    withContext(Dispatchers.Main) {
                        pings.add(delayMillis.toFloat())
                        while (pings.size > MAX_SAMPLES) pings.removeAt(0)
                    }
                }
                delay((PING_INTERVAL_MILLIS - (SystemClock.elapsedRealtime() - started)).coerceAtLeast(0))
            }
        }
    }
    // Speed from this app's own traffic counters, which cover the connection to the server.
    LaunchedEffect(tab, isRunning) {
        if (tab != LuxeTab.Signal || !isRunning) return@LaunchedEffect
        val uid = Process.myUid()
        var lastRx = TrafficStats.getUidRxBytes(uid)
        var lastTx = TrafficStats.getUidTxBytes(uid)
        var lastTime = SystemClock.elapsedRealtime()
        while (isActive) {
            delay(SPEED_INTERVAL_MILLIS)
            val now = SystemClock.elapsedRealtime()
            val rx = TrafficStats.getUidRxBytes(uid)
            val tx = TrafficStats.getUidTxBytes(uid)
            val seconds = (now - lastTime) / 1000f
            val supported = rx != TrafficStats.UNSUPPORTED.toLong() && lastRx != TrafficStats.UNSUPPORTED.toLong()
            if (supported && seconds > 0f) {
                down.add(((rx - lastRx) / 1024f / seconds).coerceAtLeast(0f))
                up.add(((tx - lastTx) / 1024f / seconds).coerceAtLeast(0f))
                while (down.size > MAX_SAMPLES) down.removeAt(0)
                while (up.size > MAX_SAMPLES) up.removeAt(0)
            }
            lastRx = rx
            lastTx = tx
            lastTime = now
        }
    }

    MainDialogs(
        showDelAllConfirm = showDelAllConfirm,
        onDismissDelAll = { showDelAllConfirm = false },
        onConfirmDelAll = { showDelAllConfirm = false; onAction(MainAction.RemoveAllServers) },
        showDelDuplicateConfirm = showDelDuplicateConfirm,
        onDismissDelDuplicate = { showDelDuplicateConfirm = false },
        onConfirmDelDuplicate = { showDelDuplicateConfirm = false; onAction(MainAction.RemoveDuplicateServers) },
        showDelInvalidConfirm = showDelInvalidConfirm,
        onDismissDelInvalid = { showDelInvalidConfirm = false },
        onConfirmDelInvalid = { showDelInvalidConfirm = false; onAction(MainAction.RemoveInvalidServers) },
        showRemoveConfirm = showRemoveConfirm,
        onDismissRemove = { showRemoveConfirm = null },
        onConfirmRemove = { guid -> showRemoveConfirm = null; onAction(MainAction.RemoveServer(guid)) }
    )

    if (shareTarget != null) {
        val (guid, profile, more) = shareTarget!!
        ShareMethodDialog(
            guid = guid,
            profile = profile,
            more = more,
            onDismiss = { shareTarget = null },
            onAction = onAction,
            onRemove = removeServer,
        )
    }
    if (shareQRCodeBitmap != null) {
        QRCodeDialog(bitmap = shareQRCodeBitmap, onDismiss = { onAction(MainAction.DismissQRCodeDialog) })
    }
    if (showSubscriptionUpdateDialog) {
        SubscriptionUpdateDialog(
            onLoadingStateChanged = { loading -> mainViewModel.setLoading(loading) },
            onUpdated = {
                onAction(MainAction.RefreshGroups)
                mainViewModel.refreshSelectedGuid()
            },
            onDismiss = { showSubscriptionUpdateDialog = false }
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            MainDrawerContent(
                drawerState = drawerState,
                onNavigate = { route ->
                    scope.launch { drawerState.close() }
                    onNavigate(route)
                }
            )
        }
    ) {
        Box(Modifier.fillMaxSize()) {
            LuxeBackdrop(countryCode)
            Scaffold(
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.onBackground,
                contentWindowInsets = ScaffoldDefaults.contentWindowInsets,
                topBar = { MainTopBar(isLoading = isLoading) },
                bottomBar = {
                    LuxeBottomNav(
                        selected = tab,
                        onSelect = { tab = it },
                        onSettings = { scope.launch { drawerState.open() } },
                        onImport = onAction,
                        onMore = { action ->
                            when (action) {
                                MainMoreMenuAction.RestartService -> onAction(MainAction.RestartService)
                                MainMoreMenuAction.DeleteAll -> showDelAllConfirm = true
                                MainMoreMenuAction.DeleteDuplicate -> showDelDuplicateConfirm = true
                                MainMoreMenuAction.DeleteInvalid -> showDelInvalidConfirm = true
                                MainMoreMenuAction.ExportAll -> onAction(MainAction.ExportAll)
                                MainMoreMenuAction.LocateSelected -> {
                                    tab = LuxeTab.Servers
                                    onAction(MainAction.LocateSelectedServer)
                                }
                                MainMoreMenuAction.SortByTestResults -> onAction(MainAction.SortByTestResults)
                                MainMoreMenuAction.TestAll -> onAction(MainAction.TestAllServers)
                                MainMoreMenuAction.TestAllRealPing -> onAction(MainAction.TestRealAllServers)
                                MainMoreMenuAction.UpdateSubscriptions -> onAction(MainAction.UpdateSubscriptions)
                                MainMoreMenuAction.UpdateSubscriptionsMore -> showSubscriptionUpdateDialog = true
                            }
                        }
                    )
                },
            ) { innerPadding ->
                val layoutDirection = LocalLayoutDirection.current
                BoxWithConstraints(
                    Modifier
                        .fillMaxSize()
                        .padding(
                            start = innerPadding.calculateStartPadding(layoutDirection),
                            top = innerPadding.calculateTopPadding(),
                            end = innerPadding.calculateEndPadding(layoutDirection),
                            bottom = innerPadding.calculateBottomPadding()
                        )
                ) {
                    val compact = maxHeight < COMPACT_HEIGHT
                    when (tab) {
                        LuxeTab.Signal -> LuxeSignal(isRunning, pings.toList(), down.toList(), up.toList())
                        LuxeTab.Map -> LuxeMap(countryCode)
                        LuxeTab.Servers -> Column(Modifier.fillMaxSize()) {
                            LuxeHero(
                                countryCode = countryCode,
                                serverName = selectedName,
                                statusText = if (!isRunning && uiState.status == MainStatus.Disconnected) {
                                    stringResource(R.string.luxe_ready)
                                } else {
                                    displayText
                                },
                                isRunning = isRunning,
                                compact = compact,
                                onToggle = { onAction(MainAction.ToggleService) },
                                onStatusClick = { onAction(MainAction.TestCurrentServer) }
                            )
                            Spacer(Modifier.weight(1f))
                            if (groups.size > 1) {
                                GroupTabBar(
                                    groups = groups,
                                    selectedTabIndex = groups.indexOfFirst { it.id == uiState.selectedGroupId }
                                        .coerceAtLeast(0),
                                    mainViewModel = mainViewModel,
                                    onTabClick = { index -> onAction(MainAction.SelectGroup(groups[index].id)) }
                                )
                            }
                            ServerChipRow(
                                rows = currentGroup.rows,
                                selectedGuid = selectedGuid,
                                locateTarget = uiState.locateTarget?.takeIf { it.groupId == uiState.selectedGroupId },
                                onLocateHandled = { uiState.locateTarget?.let { onAction(MainAction.LocateHandled(it)) } },
                                onSelect = { guid -> onAction(MainAction.SelectServer(guid)) },
                                onMore = { guid, profile -> shareTarget = Triple(guid, profile, true) }
                            )
                        }
                    }
                }
            }
        }
    }
}
