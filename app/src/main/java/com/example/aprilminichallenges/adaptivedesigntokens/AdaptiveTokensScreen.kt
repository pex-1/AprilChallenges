import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.aprilminichallenges.ui.theme.AprilChallengesTheme

// --- UI Mode ---

enum class UiMode { Compact, Comfortable, Expanded }

// --- Screen ---

@Composable
fun AdaptiveTokensScreen() {
    var selectedMode by remember { mutableStateOf(UiMode.Comfortable) }

    val typography = when (selectedMode) {
        UiMode.Compact -> CompactTypography
        UiMode.Comfortable -> ComfortableTypography
        UiMode.Expanded -> ExpandedTypography
    }
    val spacing = when (selectedMode) {
        UiMode.Compact -> CompactSpacing
        UiMode.Comfortable -> ComfortableSpacing
        UiMode.Expanded -> ExpandedSpacing
    }

    CompositionLocalProvider(
        LocalTypography provides typography,
        LocalSpacing provides spacing,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F5F5))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ModeSelector(selectedMode = selectedMode, onModeSelected = { selectedMode = it })
            CreatorCard()
        }
    }
}

@Preview
@Composable
private fun TokensScreenPreview() {
    AprilChallengesTheme {
        AdaptiveTokensScreen()
    }
}

// --- Mode Selector ---

@Composable
fun ModeSelector(selectedMode: UiMode, onModeSelected: (UiMode) -> Unit) {
    val modes = UiMode.entries

    Row(
        modifier = Modifier
            .padding(top = 150.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .padding(4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        modes.forEach { mode ->
            val selected = mode == selectedMode
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) Color(0xFF6750A4) else Color.Transparent)
                    .clickable { onModeSelected(mode) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = mode.name,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) Color.White else Color(0xFF6750A4),
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}

// --- Creator Card ---

@Composable
fun CreatorCard() {
    val typography = LocalTypography.current
    val spacing = LocalSpacing.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.large),
            verticalArrangement = Arrangement.spacedBy(spacing.medium)
        ) {
            UserInfo()

            StatsRow()
            FollowButton()
        }
    }
}

@Preview
@Composable
private fun CreatorCardPreview() {
    AprilChallengesTheme {
        CreatorCard()
    }
}

@Composable
fun UserInfo() {
    val typography = LocalTypography.current
    val spacing = LocalSpacing.current

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.medium)
    ) {
        // Avatar placeholder
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color(0xFF6750A4)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "AM", color = Color.White, style = typography.body)
        }

        Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
            Text(text = "Alex Morgan", style = typography.title, color = Color(0xFF1C1B1F))
            Text(text = "Android Developer", style = typography.body, color = Color(0xFF49454F))
        }
    }
}

@Composable
fun StatsRow() {
    val typography = LocalTypography.current
    val spacing = LocalSpacing.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        StatItem(label = "FOLLOWERS", value = "1.2K")

        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(Color(0xFFE0E0E0))
        )

        StatItem(label = "POSTS", value = "120")
    }
}

@Preview
@Composable
private fun Preview() {
    AprilChallengesTheme {
        StatsRow()
    }
}

@Composable
fun StatItem(label: String, value: String) {
    val typography = LocalTypography.current
    val spacing = LocalSpacing.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.small)
    ) {
        Text(text = label, style = typography.caption, color = Color(0xFF79747E))
        Text(text = value, style = typography.title, color = Color(0xFF1C1B1F))
    }
}

@Composable
fun FollowButton() {
    val spacing = LocalSpacing.current

    Button(
        onClick = {},
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.small),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
    ) {
        Text(text = "Follow", color = Color.White)
    }
}
