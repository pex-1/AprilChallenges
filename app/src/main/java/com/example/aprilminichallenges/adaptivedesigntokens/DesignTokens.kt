import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class TypographyTokens(
    val title: TextStyle,
    val body: TextStyle,
    val caption: TextStyle,
)

data class SpacingTokens(
    val small: Dp,
    val medium: Dp,
    val large: Dp,
)

// --- Token sets per mode ---

val CompactTypography = TypographyTokens(
    title = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
    body = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal),
    caption = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Normal),
)

val ComfortableTypography = TypographyTokens(
    title = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
    body = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal),
    caption = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal),
)

val ExpandedTypography = TypographyTokens(
    title = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold),
    body = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Normal),
    caption = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal),
)

val CompactSpacing = SpacingTokens(small = 4.dp, medium = 8.dp, large = 12.dp)
val ComfortableSpacing = SpacingTokens(small = 8.dp, medium = 16.dp, large = 24.dp)
val ExpandedSpacing = SpacingTokens(small = 12.dp, medium = 24.dp, large = 36.dp)

// --- CompositionLocals ---

val LocalTypography = compositionLocalOf { ComfortableTypography }
val LocalSpacing = compositionLocalOf { ComfortableSpacing }
