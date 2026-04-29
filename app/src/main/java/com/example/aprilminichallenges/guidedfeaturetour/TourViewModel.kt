import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class TourStep { SEARCH, FILTERS, TASK_LIST, FAB }

data class TourUiState(
    val showDialog: Boolean = false,
    val activeTourStep: TourStep? = null,   // null = tour not running
)

class TourViewModel(private val app: Application) : AndroidViewModel(app) {

    private val _state = MutableStateFlow(TourUiState())
    val state: StateFlow<TourUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            tourShouldShowDialog(app)
                .first()
                .let { should -> _state.update { it.copy(showDialog = should) } }
        }
    }

    fun onSkip() {
        viewModelScope.launch {
            markTourSkipped(app)
            _state.update { it.copy(showDialog = false) }
        }
    }

    fun onStartTour() {
        // Do NOT persist anything — if the app is killed mid-tour, dialog shows again
        _state.update { it.copy(showDialog = false, activeTourStep = TourStep.SEARCH) }
    }

    fun onNext() {
        val next = when (_state.value.activeTourStep) {
            TourStep.SEARCH    -> TourStep.FILTERS
            TourStep.FILTERS   -> TourStep.TASK_LIST
            TourStep.TASK_LIST -> TourStep.FAB
            TourStep.FAB, null -> null
        }
        _state.update { it.copy(activeTourStep = next) }
    }

    fun onFinish() {
        viewModelScope.launch {
            markTourCompleted(app)
            _state.update { it.copy(activeTourStep = null) }
        }
    }
}
