//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.lightColorScheme
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.CompositionLocalProvider
//import androidx.compose.ui.graphics.Color
//
//object AppColors {
//    val Primary = Color(0xFF101C28)
//    val TextSecondary = Color(0xFF99AFC5)
//    val OnPrimary = Color.White
//    val PrimaryContainer = Color(0xFFEADDFF)
//    val OnPrimaryContainer = Color(0xFF21005D)
//    val InputInactive = Color(0xFF182634)
//
//    val TourPrimary = Color(0xFF101828)
//
//    val Surface = Color.White
//    val OnSurface = Color(0xFF1C1B1F)
//    val OnSurfaceVariant = Color(0xFF49454F)
//    val SurfaceContainer = Color(0xFFF5F5F5)
//
//    val Outline = Color(0xFFE0E0E0)
//    val OutlineVariant = Color(0xFFCAC4D0)
//    val Subtle = Color(0xFF79747E)
//
//    val Success = Color(0xFF2E7D32)
//    val FocusedColor = Color(0xFF4EFDCE)
//    val Error = Color(0xFFB00020)
//}
//
//private val AppColorScheme = lightColorScheme(
//    primary = AppColors.Primary,
//    onPrimary = AppColors.OnPrimary,
//    primaryContainer = AppColors.PrimaryContainer,
//    onPrimaryContainer = AppColors.OnPrimaryContainer,
//    surface = AppColors.Surface,
//    onSurface = AppColors.OnSurface,
//    onSurfaceVariant = AppColors.OnSurfaceVariant,
//    outline = AppColors.OutlineVariant,
//    background = AppColors.Primary,
//    onBackground = AppColors.OnSurface,
//)
//
//@Composable
//fun AppTheme(content: @Composable () -> Unit) {
//    CompositionLocalProvider(
//        LocalTypography provides DefaultTypography,
//        LocalSpacing provides DefaultSpacing,
//    ) {
//        MaterialTheme(
//            colorScheme = AppColorScheme,
//            content = content,
//        )
//    }
//}
