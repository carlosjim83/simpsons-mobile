package com.carlosjimenez.bigschoolexample.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Simpsons Light Color Scheme
private val SimpsonsLightColorScheme = lightColorScheme(
    primary = SimpsonsYellow,
    onPrimary = SimpsonsBlack,
    primaryContainer = SimpsonsYellow.copy(alpha = 0.3f),
    onPrimaryContainer = SimpsonsBlack,
    
    secondary = SimpsonsBlue,
    onSecondary = Color.White,
    secondaryContainer = SimpsonsBlue.copy(alpha = 0.3f),
    onSecondaryContainer = SimpsonsBlack,
    
    tertiary = SimpsonsBlue,
    onTertiary = Color.White,
    
    background = SimpsonsWhite,
    onBackground = SimpsonsBlack,
    
    surface = SimpsonsWhite,
    onSurface = SimpsonsBlack,
    
    surfaceVariant = SimpsonsLightGray,
    onSurfaceVariant = SimpsonsDarkGray,
    
    error = Color(0xFFB00020),
    onError = Color.White,
)

// Simpsons Dark Color Scheme
private val SimpsonsDarkColorScheme = darkColorScheme(
    primary = SimpsonsDarkYellow,
    onPrimary = SimpsonsBlack,
    primaryContainer = SimpsonsDarkYellow.copy(alpha = 0.3f),
    onPrimaryContainer = Color.White,
    
    secondary = SimpsonsDarkBlue,
    onSecondary = SimpsonsBlack,
    secondaryContainer = SimpsonsDarkBlue.copy(alpha = 0.3f),
    onSecondaryContainer = Color.White,
    
    tertiary = SimpsonsDarkBlue,
    onTertiary = SimpsonsBlack,
    
    background = SimpsonsDarkBackground,  // Casi negro #121212
    onBackground = Color.White,
    
    surface = SimpsonsDarkSurface,  // Cards más claras #1E1E1E
    onSurface = Color.White,
    
    surfaceVariant = SimpsonsDarkGray,  // TopBar/BottomBar #2C2C2C
    onSurfaceVariant = Color.White.copy(alpha = 0.7f),
    
    error = Color(0xFFCF6679),
    onError = SimpsonsBlack,
)

@Composable
fun BigSchoolExampleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color disabled for custom Simpsons theme
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> SimpsonsDarkColorScheme
        else -> SimpsonsLightColorScheme
    }
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            @Suppress("DEPRECATION")
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
