package com.kristinakoneva.nutritective.ui.shared.composables

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.kristinakoneva.nutritective.R
import com.kristinakoneva.nutritective.ui.shared.navigation.BottomNavTab
import com.kristinakoneva.nutritective.ui.theme.bottom_nav_unselected
import com.kristinakoneva.nutritective.ui.theme.md_theme_dark_primary
import com.kristinakoneva.nutritective.ui.theme.spacing_0_5
import com.kristinakoneva.nutritective.ui.theme.spacing_1
import com.kristinakoneva.nutritective.ui.theme.spacing_2

private val navigationMinHeight = 80.dp
private val sideItemMinHeight = 56.dp
private val sideNavigationMaxWidth = 280.dp

private fun navigateToTab(navController: NavController, route: String) {
    navController.navigate(route) {
        popUpTo(navController.graph.startDestinationId) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

/** Portrait: app name and the settings button. It replaces the floating button, which covered content at large text sizes. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(onOpenSettings: () -> Unit) {
    TopAppBar(
        navigationIcon = {
            Image(
                painter = painterResource(id = R.mipmap.ic_launcher_round),
                contentDescription = null,
                modifier = Modifier
                    .padding(start = spacing_1)
                    .size(40.dp)
            )
        },
        title = {
            Text(
                text = stringResource(R.string.app_name),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        actions = {
            IconButton(onClick = onOpenSettings) {
                Icon(imageVector = Icons.Default.Settings, contentDescription = stringResource(R.string.cd_open_settings))
            }
        }
    )
}

/**
 * Portrait: four tabs whose labels wrap at word boundaries and whose bar grows with the text size,
 * so no label is cut off at 200% text (the Material bar has a fixed height).
 */
@Composable
fun BottomNavigationBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    Surface(color = NavigationBarDefaults.containerColor, tonalElevation = NavigationBarDefaults.Elevation) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(NavigationBarDefaults.windowInsets)
                .heightIn(min = navigationMinHeight)
                .selectableGroup(),
            verticalAlignment = Alignment.Top
        ) {
            BottomNavTab.entries.forEach { tab ->
                BottomBarItem(tab = tab, selected = currentRoute == tab.route) {
                    navigateToTab(navController, tab.route)
                }
            }
        }
    }
}

@Composable
private fun RowScope.BottomBarItem(tab: BottomNavTab, selected: Boolean, onClick: () -> Unit) {
    val contentColor = if (selected) Color.White else bottom_nav_unselected
    Column(
        modifier = Modifier
            .weight(1f)
            .heightIn(min = navigationMinHeight)
            .selectable(selected = selected, onClick = onClick, role = Role.Tab)
            .padding(top = 12.dp, bottom = spacing_1, start = spacing_0_5, end = spacing_0_5),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing_0_5)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(if (selected) md_theme_dark_primary else Color.Transparent)
                .padding(horizontal = 20.dp, vertical = spacing_0_5),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = tab.icon, contentDescription = null, tint = contentColor)
        }
        Text(
            text = stringResource(id = tab.label),
            color = contentColor,
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
        )
    }
}

/** Landscape: the tabs and settings in a side column, so the screen keeps its full height for content. */
@Composable
fun SideNavigation(navController: NavController, onOpenSettings: () -> Unit) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    Surface(color = NavigationBarDefaults.containerColor, tonalElevation = NavigationBarDefaults.Elevation) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Start + WindowInsetsSides.Vertical))
                .widthIn(max = sideNavigationMaxWidth)
                .width(IntrinsicSize.Max)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing_1, vertical = spacing_2),
            verticalArrangement = Arrangement.spacedBy(spacing_0_5)
        ) {
            SideNavigationItem(
                icon = Icons.Default.Settings,
                label = stringResource(R.string.cd_open_settings),
                selected = false,
                modifier = Modifier.clickable(role = Role.Button, onClick = onOpenSettings)
            )
            HorizontalDivider(
                color = bottom_nav_unselected.copy(alpha = 0.4f),
                modifier = Modifier.padding(vertical = spacing_1)
            )
            Column(
                modifier = Modifier.selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(spacing_0_5)
            ) {
                BottomNavTab.entries.forEach { tab ->
                    val selected = currentRoute == tab.route
                    SideNavigationItem(
                        icon = tab.icon,
                        label = stringResource(id = tab.label),
                        selected = selected,
                        modifier = Modifier.selectable(
                            selected = selected,
                            role = Role.Tab,
                            onClick = { navigateToTab(navController, tab.route) }
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun SideNavigationItem(icon: ImageVector, label: String, selected: Boolean, modifier: Modifier) {
    val contentColor = if (selected) Color.White else bottom_nav_unselected
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = sideItemMinHeight)
            .clip(RoundedCornerShape(28.dp))
            .background(if (selected) md_theme_dark_primary else Color.Transparent)
            .then(modifier)
            .padding(horizontal = spacing_2, vertical = spacing_1),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = contentColor)
        Text(
            text = label,
            color = contentColor,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
        )
    }
}
