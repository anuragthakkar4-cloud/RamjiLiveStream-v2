package com.anuragvisuals.ramjilivestream.ui.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.anuragvisuals.ramjilivestream.R
import com.anuragvisuals.ramjilivestream.data.model.LiveAnalyticsData
import com.anuragvisuals.ramjilivestream.data.model.LiveStreamStatus
import com.anuragvisuals.ramjilivestream.data.model.StreamConnectionState
import com.anuragvisuals.ramjilivestream.data.model.StreamSettings
import com.anuragvisuals.ramjilivestream.data.model.YouTubeUserProfile
import com.anuragvisuals.ramjilivestream.ui.screens.AllAppsScreen
import com.anuragvisuals.ramjilivestream.ui.screens.AppInfoScreen
import com.anuragvisuals.ramjilivestream.ui.screens.DashboardScreen
import com.anuragvisuals.ramjilivestream.ui.screens.HelpScreen
import com.anuragvisuals.ramjilivestream.ui.screens.SettingsScreen
import com.anuragvisuals.ramjilivestream.ui.theme.BorderSubtle
import com.anuragvisuals.ramjilivestream.ui.theme.CrimsonLive
import com.anuragvisuals.ramjilivestream.ui.theme.ObsidianBackground
import com.anuragvisuals.ramjilivestream.ui.theme.RamjiGold
import com.anuragvisuals.ramjilivestream.ui.theme.SurfaceCard
import com.anuragvisuals.ramjilivestream.ui.theme.TextSecondary
import com.anuragvisuals.ramjilivestream.viewmodel.StreamViewModel
import kotlinx.coroutines.launch

sealed class ScreenRoute(val route: String, val title: String) {
    data object Dashboard : ScreenRoute("dashboard", "Ramji Live Stream")
    data object AllApps : ScreenRoute("all_apps", "All Apps")
    data object Settings : ScreenRoute("settings", "App Settings")
    data object AppInfo : ScreenRoute("app_info", "App Info")
    data object Help : ScreenRoute("help", "Help")
}

private data class DrawerMenuItem(
    val route: ScreenRoute,
    val label: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RamjiLiveRoot(
    viewModel: StreamViewModel,
    settings: StreamSettings,
    streamStatus: LiveStreamStatus,
    userProfile: YouTubeUserProfile,
    analytics: LiveAnalyticsData,
    hasAudioAndNotificationPerms: Boolean,
    hasOverlayPermission: Boolean,
    onRequestRuntimePerms: () -> Unit,
    onRequestOverlayPerm: () -> Unit,
    onGoogleSignInClick: () -> Unit,
    onRequestStartLive: () -> Unit
) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ScreenRoute.Dashboard.route

    // Exact 4 menu items specified
    val drawerItems = listOf(
        DrawerMenuItem(ScreenRoute.AllApps, "All Apps", Icons.Default.Apps),
        DrawerMenuItem(ScreenRoute.Settings, "App Settings", Icons.Default.Settings),
        DrawerMenuItem(ScreenRoute.AppInfo, "App Info", Icons.Default.Info),
        DrawerMenuItem(ScreenRoute.Help, "Help", Icons.Default.Help)
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = SurfaceCard
            ) {
                // Drawer Header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_ramji_logo),
                        contentDescription = "Ramji Live Stream Logo",
                        modifier = Modifier.size(68.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Ramji Live Stream",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = RamjiGold
                    )
                    Text(
                        text = "by Anurag Visuals • v1.0.0",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                HorizontalDivider(color = BorderSubtle)
                Spacer(modifier = Modifier.height(10.dp))

                drawerItems.forEach { item ->
                    val selected = currentRoute == item.route.route
                    NavigationDrawerItem(
                        label = { Text(item.label) },
                        selected = selected,
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        onClick = {
                            scope.launch { drawerState.close() }
                            navController.navigate(item.route.route) {
                                popUpTo(ScreenRoute.Dashboard.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = CrimsonLive.copy(alpha = 0.2f),
                            selectedIconColor = RamjiGold,
                            selectedTextColor = RamjiGold
                        ),
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }
            }
        }
    ) {
        Scaffold(
            containerColor = ObsidianBackground,
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (currentRoute == ScreenRoute.Dashboard.route) {
                                    "Ramji Live Stream"
                                } else {
                                    drawerItems.firstOrNull { it.route.route == currentRoute }?.label
                                        ?: "Ramji Live Stream"
                                },
                                fontWeight = FontWeight.Bold
                            )
                            if (streamStatus.connectionState == StreamConnectionState.LIVE) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(CrimsonLive)
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            if (currentRoute != ScreenRoute.Dashboard.route) {
                                navController.popBackStack(ScreenRoute.Dashboard.route, false)
                            } else {
                                scope.launch { drawerState.open() }
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Open navigation menu",
                                tint = RamjiGold
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = SurfaceCard
                    )
                )
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                NavHost(
                    navController = navController,
                    startDestination = ScreenRoute.Dashboard.route
                ) {
                    composable(ScreenRoute.Dashboard.route) {
                        DashboardScreen(
                            settings = settings,
                            streamStatus = streamStatus,
                            userProfile = userProfile,
                            analytics = analytics,
                            hasAudioAndNotificationPerms = hasAudioAndNotificationPerms,
                            hasOverlayPermission = hasOverlayPermission,
                            onRequestRuntimePerms = onRequestRuntimePerms,
                            onRequestOverlayPerm = onRequestOverlayPerm,
                            onGoogleSignInClick = onGoogleSignInClick,
                            onGoogleSignOutClick = { viewModel.signOutGoogle() },
                            onRefreshAnalytics = { viewModel.refreshAnalyticsOnce() },
                            onRtmpUrlChange = viewModel::setRtmpUrl,
                            onUseCustomRtmpChange = viewModel::setUseCustomRtmp,
                            onStreamKeyChange = viewModel::setStreamKey,
                            onQualityChange = viewModel::setQualityPreset,
                            onAudioModeChange = viewModel::setAudioSource,
                            onInternalVolumeChange = viewModel::setInternalVolume,
                            onMicVolumeChange = viewModel::setMicVolume,
                            onStartLiveClick = onRequestStartLive,
                            onStopLiveClick = { viewModel.stopStreaming() },
                            onToggleMuteClick = { viewModel.toggleMute() }
                        )
                    }
                    composable(ScreenRoute.AllApps.route) {
                        AllAppsScreen()
                    }
                    composable(ScreenRoute.Settings.route) {
                        SettingsScreen(
                            settings = settings,
                            onFloatingOverlayChange = viewModel::setFloatingOverlay,
                            onKeepScreenOnChange = viewModel::setKeepScreenOn,
                            onAutoReconnectChange = viewModel::setAutoReconnect
                        )
                    }
                    composable(ScreenRoute.AppInfo.route) {
                        AppInfoScreen()
                    }
                    composable(ScreenRoute.Help.route) {
                        HelpScreen()
                    }
                }
            }
        }
    }
}
