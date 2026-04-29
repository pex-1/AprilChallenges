import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aprilminichallenges.ui.theme.AprilChallengesTheme
import com.example.aprilminichallenges.ui.theme.TextPrimary

// ---------------------------------------------------------------------------
// Screen
// ---------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuidedTourScreen(vm: TourViewModel = viewModel()) {
    AprilChallengesTheme {
        val state by vm.state.collectAsStateWithLifecycle()

        var searchBounds by remember { mutableStateOf(ElementBounds()) }
        var filtersBounds by remember { mutableStateOf(ElementBounds()) }
        var taskListBounds by remember { mutableStateOf(ElementBounds()) }
        var fabBounds by remember { mutableStateOf(ElementBounds()) }

        Box(modifier = Modifier.fillMaxSize()) {

            Scaffold(
                topBar = {
                    TaskTopBar(onSearchBounds = { searchBounds = it })
                },
                floatingActionButton = {
                    FloatingActionButton(
                        onClick = {},
                        modifier = Modifier.tourTarget { fabBounds = it },
                        containerColor = TextPrimary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add task")
                    }
                },
                containerColor = MaterialTheme.colorScheme.background,
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    FilterRow(onBounds = { filtersBounds = it })
                    TaskListArea(onBounds = { taskListBounds = it })
                }
            }

            // Tour overlay
            val step = state.activeTourStep
            if (step != null) {
                val highlight = when (step) {
                    TourStep.SEARCH -> searchBounds
                    TourStep.FILTERS -> filtersBounds
                    TourStep.TASK_LIST -> taskListBounds
                    TourStep.FAB -> fabBounds
                }
                val (stepLabel, description, buttonLabel) = tourStepContent(step)

                TourOverlay(
                    highlightBounds = highlight,
                    stepLabel = stepLabel,
                    description = description,
                    buttonLabel = buttonLabel,
                    tooltipPlacement = if (step == TourStep.SEARCH) TooltipPlacement.LEFT
                    else TooltipPlacement.BELOW,
                    onAction = {
                        if (step == TourStep.FAB) vm.onFinish() else vm.onNext()
                    },
                )
            }

            // Bottom sheet
            if (state.showDialog) {
                val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                ModalBottomSheet(
                    onDismissRequest = {},
                    sheetState = sheetState,
                    containerColor = MaterialTheme.colorScheme.surface,
                    dragHandle = null,
                ) {
                    StartTourBottomSheetContent(
                        onSkip = vm::onSkip,
                        onStartTour = vm::onStartTour,
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Top bar
// ---------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskTopBar(onSearchBounds: (ElementBounds) -> Unit = {}) {
    TopAppBar(
        title = {
            Text(
                text = "My Tasks",
                style = LocalTypography.current.title,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        actions = {
            IconButton(
                onClick = {},
                modifier = Modifier.tourTarget { onSearchBounds(it) }
            ) {
                Icon(
                    Icons.Default.Search,
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
        )
    )
}

// ---------------------------------------------------------------------------
// Filter row — TabRow with underline indicator, matching the Figma design
// ---------------------------------------------------------------------------

@Composable
private fun FilterRow(onBounds: (ElementBounds) -> Unit = {}) {
    val filters = listOf("All", "Active", "Completed")
    var selectedIndex by remember { mutableStateOf(0) }

    TabRow(
        selectedTabIndex = selectedIndex,
        modifier = Modifier
            .fillMaxWidth()
            .tourTarget { onBounds(it) },
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        indicator = { tabPositions ->
            TabRowDefaults.SecondaryIndicator(
                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedIndex]),
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        divider = {},
    ) {
        filters.forEachIndexed { index, label ->
            Tab(
                selected = selectedIndex == index,
                onClick = { selectedIndex = index },
                text = {
                    Text(
                        text = label,
                        style = LocalTypography.current.body,
                        color = if (selectedIndex == index)
                            MaterialTheme.colorScheme.onSurface
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Task list empty state
// ---------------------------------------------------------------------------

@Composable
private fun TaskListArea(onBounds: (ElementBounds) -> Unit = {}) {
    val typography = LocalTypography.current
    val spacing = LocalSpacing.current

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.large)
                .tourTarget { onBounds(it) },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.small),
        ) {
            Text(
                text = "No tasks yet",
                style = typography.title,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Tap the + button to create your first task",
                style = typography.body,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Bottom sheet content
// ---------------------------------------------------------------------------

@Composable
private fun StartTourBottomSheetContent(
    onSkip: () -> Unit = {},
    onStartTour: () -> Unit = {},
) {
    val typography = LocalTypography.current

    Column(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            modifier = Modifier.padding(top = 24.dp, bottom = 6.dp),
            text = "Take a quick tour",
            style = typography.title,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = "Learn how to manage your tasks in just a few steps",
            style = typography.body,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = onStartTour,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onSurface,
                    contentColor = MaterialTheme.colorScheme.surface,
                )
            ) {
                Text("Start Tour")
            }
            OutlinedButton(
                onClick = onStartTour,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    containerColor = Color.Transparent
                )
            ) {
                Text("Skip")
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Step content data
// ---------------------------------------------------------------------------

private data class StepContent(val label: String, val description: String, val button: String)

private fun tourStepContent(step: TourStep) = when (step) {
    TourStep.SEARCH -> StepContent("Step 1/4", "Use search to quickly find your tasks", "Next")
    TourStep.FILTERS -> StepContent("Step 2/4", "Filter your tasks by status", "Next")
    TourStep.TASK_LIST -> StepContent("Step 3/4", "Your tasks will appear here", "Next")
    TourStep.FAB -> StepContent("Step 4/4", "Tap here to create a new task", "Finish")
}

// ---------------------------------------------------------------------------
// Previews
// ---------------------------------------------------------------------------

@Preview(showBackground = true, name = "Main Screen")
@Composable
private fun PreviewMainScreen() {
    AprilChallengesTheme {
        Scaffold(
            topBar = { TaskTopBar() },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {},
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(16.dp),
                ) { Icon(Icons.Default.Add, contentDescription = null) }
            },
            containerColor = MaterialTheme.colorScheme.background,
        ) { padding ->
            Column(Modifier
                .fillMaxSize()
                .padding(padding)) {
                FilterRow()
                TaskListArea()
            }
        }
    }
}

@Preview(showBackground = true, name = "Bottom Sheet")
@Composable
private fun PreviewBottomSheet() {
    AprilChallengesTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            StartTourBottomSheetContent()
        }
    }
}

@Preview(showBackground = true, name = "Tour Step 1 - Search", showSystemUi = true)
@Composable
private fun PreviewTourStep1() {
    AprilChallengesTheme {
        Box(Modifier.fillMaxSize()) {
            Scaffold(
                topBar = { TaskTopBar() },
                floatingActionButton = {
                    FloatingActionButton(
                        onClick = {},
                        containerColor = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(16.dp),
                    ) { Icon(Icons.Default.Add, contentDescription = null) }
                },
                containerColor = MaterialTheme.colorScheme.background,
            ) { padding ->
                Column(Modifier
                    .fillMaxSize()
                    .padding(padding)) {
                    FilterRow()
                    TaskListArea()
                }
            }
            // Simulate search icon bounds (top-right area)
            TourOverlay(
                highlightBounds = ElementBounds(
                    left = 330f,
                    top = 90f,
                    right = 390f,
                    bottom = 150f
                ),
                stepLabel = "Step 1/4",
                description = "Use search to quickly find your tasks",
                buttonLabel = "Next",
                tooltipPlacement = TooltipPlacement.LEFT,
                onAction = {},
            )
        }
    }
}

@Preview(showBackground = true, name = "Tour Step 2 - Filters", showSystemUi = true)
@Composable
private fun PreviewTourStep2() {
    AprilChallengesTheme {
        Box(Modifier.fillMaxSize()) {
            Scaffold(
                topBar = { TaskTopBar() },
                floatingActionButton = {
                    FloatingActionButton(
                        onClick = {},
                        containerColor = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(16.dp),
                    ) { Icon(Icons.Default.Add, contentDescription = null) }
                },
                containerColor = MaterialTheme.colorScheme.background,
            ) { padding ->
                Column(Modifier
                    .fillMaxSize()
                    .padding(padding)) {
                    FilterRow()
                    TaskListArea()
                }
            }
            TourOverlay(
                highlightBounds = ElementBounds(left = 0f, top = 156f, right = 390f, bottom = 204f),
                stepLabel = "Step 2/4",
                description = "Filter your tasks by status",
                buttonLabel = "Next",
                tooltipPlacement = TooltipPlacement.BELOW,
                onAction = {},
            )
        }
    }
}

@Preview(showBackground = true, name = "Tour Step 4 - FAB", showSystemUi = true)
@Composable
private fun PreviewTourStep4() {
    AprilChallengesTheme {
        Box(Modifier.fillMaxSize()) {
            Scaffold(
                topBar = { TaskTopBar() },
                floatingActionButton = {
                    FloatingActionButton(
                        onClick = {},
                        containerColor = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(16.dp),
                    ) { Icon(Icons.Default.Add, contentDescription = null) }
                },
                containerColor = MaterialTheme.colorScheme.background,
            ) { padding ->
                Column(Modifier
                    .fillMaxSize()
                    .padding(padding)) {
                    FilterRow()
                    TaskListArea()
                }
            }
            TourOverlay(
                highlightBounds = ElementBounds(
                    left = 310f,
                    top = 1650f,
                    right = 390f,
                    bottom = 1730f
                ),
                stepLabel = "Step 4/4",
                description = "Tap here to create a new task",
                buttonLabel = "Finish",
                tooltipPlacement = TooltipPlacement.BELOW,
                onAction = {},
            )
        }
    }
}
