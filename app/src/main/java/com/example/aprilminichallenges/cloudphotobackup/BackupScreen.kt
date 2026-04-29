//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.height
//import androidx.compose.foundation.layout.heightIn
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material3.Button
//import androidx.compose.material3.ButtonDefaults
//import androidx.compose.material3.Card
//import androidx.compose.material3.CardDefaults
//import androidx.compose.material3.LinearProgressIndicator
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.Surface
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.getValue
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.draw.clip
//import androidx.compose.ui.graphics.StrokeCap
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.tooling.preview.Preview
//import androidx.compose.ui.unit.dp
//import androidx.lifecycle.compose.collectAsStateWithLifecycle
//import androidx.lifecycle.viewmodel.compose.viewModel
//import com.example.aprilminichallenges.ui.theme.AprilChallengesTheme
//import com.example.aprilminichallenges.ui.theme.TextPrimary
//import com.example.aprilminichallenges.ui.theme.TextSecondary
//
//@Composable
//fun BackupScreen(vm: BackupViewModel = viewModel()) {
//    val state by vm.uiState.collectAsStateWithLifecycle()
//    BackupScreenContent(
//        state = state,
//        onStartBackup = vm::startBackup,
//        onReset = vm::reset,
//    )
//}
//
//@Composable
//private fun BackupScreenContent(
//    state: BackupUiState,
//    onStartBackup: () -> Unit,
//    onReset: () -> Unit,
//) {
//
//    AprilChallengesTheme {
//        Surface(
//            modifier = Modifier.fillMaxSize(),
//            color = MaterialTheme.colorScheme.background
//        ) {
//            Column(
//                modifier = Modifier
//                    .fillMaxSize()
//                    .padding(horizontal = 16.dp),
//                horizontalAlignment = Alignment.CenterHorizontally,
//                verticalArrangement = Arrangement.Center
//            ) {
//                Text(
//                    text = "Cloud Photo Backup",
//                    style = MaterialTheme.typography.titleLarge,
//                    color = MaterialTheme.colorScheme.onSurface
//                )
//
//                BackupStatusCard(state = state)
//
//                BackupButton(state = state, onStartBackup = onStartBackup, onReset = onReset)
//            }
//        }
//    }
//}
//
//@Preview
//@Composable
//private fun BackupScreenContentPreview() {
//    AprilChallengesTheme {
//        BackupScreenContent(
//            state = BackupUiState.BackingUp(75),
//            onStartBackup = {},
//            onReset = {},
//        )
//    }
//}
//
//@Composable
//private fun BackupStatusCard(state: BackupUiState) {
//
//    Card(
//        modifier = Modifier
//            .fillMaxWidth()
//            .padding(vertical = 20.dp)
//            .heightIn(min = 100.dp),
//        shape = RoundedCornerShape(16.dp),
//        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
//        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
//    ) {
//        Column(
//            modifier = Modifier
//                .fillMaxWidth()
//                .heightIn(min = 100.dp)
//                .padding(horizontal = 16.dp),
//            horizontalAlignment = Alignment.CenterHorizontally,
//            verticalArrangement = Arrangement.spacedBy(4.dp, alignment = Alignment.CenterVertically)
//        ) {
//            when (state) {
//                is BackupUiState.Ready -> {
//                    Text(
//                        text = "Ready to backup 200 photos",
//                        style = MaterialTheme.typography.titleMedium,
//                        color = MaterialTheme.colorScheme.onSurface,
//                        textAlign = TextAlign.Center
//                    )
//                }
//
//                is BackupUiState.BackingUp -> {
//                    Text(
//                        text = "Backing up photos…",
//                        style = MaterialTheme.typography.bodyLarge,
//                        color = TextSecondary,
//                        textAlign = TextAlign.Center
//                    )
//                    Text(
//                        text = "${state.uploaded} / ${BackupWorker.TOTAL_PHOTOS} photos uploaded",
//                        style = MaterialTheme.typography.titleMedium,
//                        color = TextPrimary,
//                        textAlign = TextAlign.Center
//                    )
//                    LinearProgressIndicator(
//                        progress = { state.uploaded / BackupWorker.TOTAL_PHOTOS.toFloat() },
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .height(10.dp)
//                            .clip(RoundedCornerShape(10.dp)),
//                        strokeCap = StrokeCap.Butt,
//                        gapSize = 0.dp,
//                        color = MaterialTheme.colorScheme.primary,
//                        drawStopIndicator = {}
//                    )
//                }
//
//                is BackupUiState.Paused -> {
//                    Text(
//                        text = "Backup paused",
//                        style = MaterialTheme.typography.bodyLarge,
//                        color = MaterialTheme.colorScheme.onSurface,
//                        textAlign = TextAlign.Center
//                    )
//                    Text(
//                        text = "Waiting for internet connection",
//                        style = MaterialTheme.typography.bodyLarge,
//                        color = MaterialTheme.colorScheme.onSurfaceVariant,
//                        textAlign = TextAlign.Center
//                    )
//                    LinearProgressIndicator(
//                        progress = { state.uploaded / BackupWorker.TOTAL_PHOTOS.toFloat() },
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .height(10.dp)
//                            .clip(RoundedCornerShape(10.dp)),
//                        strokeCap = StrokeCap.Butt,
//                        gapSize = 0.dp,
//                        color = AppColors.Subtle,
//                        drawStopIndicator = {}
//                    )
//                }
//
//                is BackupUiState.Completed -> {
//                    Text(
//                        text = "Backup completed",
//                        style = MaterialTheme.typography.bodyLarge,
//                        color = AppColors.Success,
//                        textAlign = TextAlign.Center
//                    )
//                    Text(
//                        text = "${state.total} photos successfully uploaded",
//                        style = MaterialTheme.typography.bodyLarge,
//                        color = MaterialTheme.colorScheme.onSurfaceVariant,
//                        textAlign = TextAlign.Center
//                    )
//                }
//            }
//        }
//    }
//}
//
//@Composable
//private fun BackupButton(
//    state: BackupUiState,
//    onStartBackup: () -> Unit,
//    onReset: () -> Unit,
//) {
//    val isEnabled = state is BackupUiState.Ready || state is BackupUiState.Completed
//    val label = when (state) {
//        is BackupUiState.Ready -> "Start Backup"
//        is BackupUiState.BackingUp -> "Backup in progress"
//        is BackupUiState.Paused -> "Backup in progress"
//        is BackupUiState.Completed -> "✓ Backup completed"
//    }
//    val containerColor = when (state) {
//        is BackupUiState.Completed -> AppColors.Success
//        else -> MaterialTheme.colorScheme.primary
//    }
//
//    Button(
//        onClick = { if (state is BackupUiState.Completed) onReset() else onStartBackup() },
//        enabled = isEnabled,
//        modifier = Modifier.fillMaxWidth(),
//        shape = RoundedCornerShape(12.dp),
//        colors = ButtonDefaults.buttonColors(
//            containerColor = containerColor,
//            contentColor = AppColors.OnPrimary,
//            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
//            disabledContentColor = MaterialTheme.colorScheme.outline,
//        )
//    ) {
//        Text(text = label, style = LocalTypography.current.body)
//    }
//}
