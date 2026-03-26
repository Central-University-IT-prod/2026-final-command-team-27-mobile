@file:OptIn(ExperimentalUuidApi::class)

package com.prod.match.navigation

import kotlin.uuid.ExperimentalUuidApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.prod.chatlist.presentation.ChatListScreen
import com.prod.debugpanel.presentation.DebugPanelScreen
import com.prod.designkit.DesignKitTheme
import com.prod.match.R
import com.prod.matching.presentation.MatchingScreen
import com.prod.navigation.Route
import com.prod.profile.presentation.ProfileScreen

internal data class MainTab(
    val route: Route,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val labelResId: Int
)

internal val MAIN_TABS = listOf(
    MainTab(
        route = Route.Main.Matching,
        selectedIcon = Icons.Filled.Search,
        unselectedIcon = Icons.Outlined.Search,
        labelResId = R.string.tab_search
    ),
    MainTab(
        route = Route.Main.Chats,
        selectedIcon = Icons.Filled.ChatBubble,
        unselectedIcon = Icons.Outlined.ChatBubbleOutline,
        labelResId = R.string.tab_chats
    ),
    MainTab(
        route = Route.Main.Profile,
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person,
        labelResId = R.string.tab_profile
    ),
)

@Composable
fun MainBottomBar(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar(
        modifier = modifier,
        containerColor = DesignKitTheme.color.surface,
        tonalElevation = DesignKitTheme.elevation.none
    ) {
        MAIN_TABS.forEach { tab ->
            val selected = currentDestination?.hasRoute(tab.route::class) == true

            NavigationBarItem(
                selected = selected,
                onClick = {
                    if (!selected) {
                        navController.navigate(tab.route) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon
                            else tab.unselectedIcon,
                        contentDescription = stringResource(tab.labelResId)
                    )
                },
                label = {
                    Text(
                        text = stringResource(tab.labelResId),
                        style = DesignKitTheme.typography.labelSmall
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = DesignKitTheme.color.secondary,
                    selectedTextColor = DesignKitTheme.color.secondary,
                    unselectedIconColor = DesignKitTheme.color.onSurfaceVariant,
                    unselectedTextColor = DesignKitTheme.color.onSurfaceVariant,
                    indicatorColor = Color.Transparent
                )
            )
        }
    }
}

@Composable
fun MainTabsScreen(
    onChatClick: (matchId: kotlin.uuid.Uuid) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tabNavController = rememberNavController()

    Scaffold(
        modifier = modifier,
        containerColor = DesignKitTheme.color.background,
        bottomBar = {
            MainBottomBar(navController = tabNavController)
        }
    ) { padding ->
        NavHost(
            navController = tabNavController,
            startDestination = Route.Main.Matching
        ) {
            composable<Route.Main.Matching> {
                MatchingScreen(
                    modifier = Modifier.padding(padding),
                    onOpenMatchedChat = onChatClick
                )
            }

            composable<Route.Main.Chats> {
                ChatListScreen(
                    modifier = Modifier.padding(padding),
                    onChatClick = onChatClick
                )
            }

            composable<Route.Main.Profile> {
                ProfileScreen(
                    onLogout = onLogout,
                    onOpenDebugPanel = {
                        tabNavController.navigate(Route.Main.DebugPanel)
                    },
                    modifier = Modifier.padding(padding)
                )
            }

            composable<Route.Main.DebugPanel> {
                DebugPanelScreen(
                    onBackClick = { tabNavController.popBackStack() },
                    modifier = Modifier.padding(padding)
                )
            }
        }
    }
}

@Composable
fun PlaceholderTab(
    title: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DesignKitTheme.color.background),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            style = DesignKitTheme.typography.headlineMedium,
            color = DesignKitTheme.color.onSurfaceVariant
        )
    }
}
