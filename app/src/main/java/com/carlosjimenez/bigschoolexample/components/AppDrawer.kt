package com.carlosjimenez.bigschoolexample.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * App Drawer Content
 * 
 * Navigation drawer with settings and info
 */
@Composable
fun AppDrawerContent(
    isDarkMode: Boolean,
    onDarkModeToggle: () -> Unit,
    onAboutClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onCloseDrawer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ModalDrawerSheet(
        modifier = modifier.width(300.dp),
        drawerContainerColor = MaterialTheme.colorScheme.surface,
    ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)  // Simpsons yellow / dark yellow
                .padding(24.dp)
        ) {
            Text(
                text = "🍩",
                fontSize = 48.sp,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Simpsons Characters",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary,
            )
            Text(
                text = "v1.0.0",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Dark Mode Toggle
        NavigationDrawerItem(
            label = {
                Text(
                    text = "Dark Mode",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            },
            selected = false,
            onClick = { /* No op - handled by switch */ },
            badge = {
                Switch(
                    checked = isDarkMode,
                    onCheckedChange = { onDarkModeToggle() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.primary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                    ),
                )
            },
            modifier = Modifier.padding(horizontal = 12.dp),
            colors = NavigationDrawerItemDefaults.colors(
                unselectedContainerColor = Color.Transparent,
            ),
        )

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp),
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
        )

        // Settings
        NavigationDrawerItem(
            label = {
                Text(
                    text = "Settings",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            selected = false,
            onClick = {
                onSettingsClick()
                onCloseDrawer()
            },
            modifier = Modifier.padding(horizontal = 12.dp),
            colors = NavigationDrawerItemDefaults.colors(
                unselectedContainerColor = Color.Transparent,
            ),
        )

        // About
        NavigationDrawerItem(
            label = {
                Text(
                    text = "About",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "About",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            selected = false,
            onClick = {
                onAboutClick()
                onCloseDrawer()
            },
            modifier = Modifier.padding(horizontal = 12.dp),
            colors = NavigationDrawerItemDefaults.colors(
                unselectedContainerColor = Color.Transparent,
            ),
        )

        Spacer(modifier = Modifier.weight(1f))

        // Footer
        Text(
            text = "Made with ❤️ for learning",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        )
    }
}
