package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RoyalLightColorScheme = lightColorScheme(
    primary = ObsidianBlack,
    onPrimary = PureWhite,
    primaryContainer = WarmBeige,
    onPrimaryContainer = ObsidianBlack,
    secondary = BurnishedGold,
    onSecondary = PureWhite,
    secondaryContainer = ChampagneTint,
    onSecondaryContainer = CharcoalInk,
    tertiary = HeritageEmerald,
    onTertiary = PureWhite,
    tertiaryContainer = SoftEmeraldContainer,
    onTertiaryContainer = HeritageEmerald,
    background = WarmAlabaster,
    onBackground = ObsidianBlack,
    surface = PureWhite,
    onSurface = ObsidianBlack,
    surfaceVariant = SoftCream,
    onSurfaceVariant = MutedTaupe,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = WarmAlabaster,
    surfaceContainer = SoftCream,
    surfaceContainerHigh = WarmBeige,
    surfaceContainerHighest = SandLinen,
    outline = StoneOutline,
    outlineVariant = WarmBeige,
    error = CrimsonAccent,
    onError = PureWhite,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonAccent
)

private val RoyalDarkColorScheme = darkColorScheme(
    primary = SoftChampagne,
    onPrimary = ObsidianBlack,
    primaryContainer = WarmEspresso,
    onPrimaryContainer = SoftCream,
    secondary = BurnishedGold,
    onSecondary = ObsidianBlack,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = SoftChampagne,
    tertiary = SoftEmeraldContainer,
    onTertiary = HeritageEmerald,
    tertiaryContainer = HeritageEmerald,
    onTertiaryContainer = PureWhite,
    background = DarkBackground,
    onBackground = WarmAlabaster,
    surface = DarkSurface,
    onSurface = WarmAlabaster,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceMuted,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceVariant,
    surfaceContainerHigh = WarmEspresso,
    surfaceContainerHighest = DarkOutline,
    outline = DarkOutline,
    outlineVariant = DarkSurfaceVariant,
    error = CrimsonContainer,
    onError = CrimsonAccent,
    errorContainer = CrimsonAccent,
    onErrorContainer = PureWhite
)

val RoyalFashionShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RoyalFashionTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) RoyalDarkColorScheme else RoyalLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = RoyalFashionShapes,
        content = content
    )
}
