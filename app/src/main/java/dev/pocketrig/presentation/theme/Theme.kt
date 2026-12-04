package dev.pocketrig.presentation.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.expressiveLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val ExpressiveDarkColorScheme = darkColorScheme(
    primary = ExpressiveViolet80,
    onPrimary = ExpressiveViolet20,
    primaryContainer = ExpressiveViolet30,
    onPrimaryContainer = ExpressiveViolet90,
    secondary = ExpressiveMint80,
    onSecondary = ExpressiveMint20,
    secondaryContainer = ExpressiveMint20,
    onSecondaryContainer = ExpressiveMint90,
    tertiary = ExpressiveRose80,
    onTertiary = ExpressiveRose20,
    tertiaryContainer = ExpressiveRose20,
    onTertiaryContainer = ExpressiveRose90,
    error = ExpressiveAmber80,
    onError = ExpressiveAmber20,
    errorContainer = ExpressiveAmber20,
    onErrorContainer = ExpressiveAmber90,
    background = DarkBackground,
    onBackground = Color(0xFFF4F2F8),
    surface = DarkSurface,
    onSurface = Color(0xFFF4F2F8),
    surfaceVariant = DarkSurfaceContainerHigh,
    onSurfaceVariant = Color(0xFFBDB8C8),
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
)

private val ExpressiveLightColorScheme = expressiveLightColorScheme().copy(
    primary = ExpressiveViolet40,
    onPrimary = Color.White,
    primaryContainer = ExpressiveViolet90,
    onPrimaryContainer = ExpressiveViolet20,
    secondary = ExpressiveMint40,
    onSecondary = Color.White,
    secondaryContainer = ExpressiveMint90,
    onSecondaryContainer = ExpressiveMint20,
    tertiary = ExpressiveRose40,
    onTertiary = Color.White,
    tertiaryContainer = ExpressiveRose90,
    onTertiaryContainer = ExpressiveRose20,
    background = LightBackground,
    surface = LightSurface,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
)

val PocketRigShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun PocketRigTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> ExpressiveDarkColorScheme
        else -> ExpressiveLightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        shapes = PocketRigShapes,
        typography = PocketRigTypography,
        content = content,
    )
}
