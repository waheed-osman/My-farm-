package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FarmUiState(
    val isLoaded: Boolean = false,
    val gameState: FarmGameState = GameLogic.createInitialState(),
    val inspectedPlotIndex: Int? = null,
    val showSettingsModal: Boolean = false,
    val feedbackMessage: String? = null,
    val feedbackIsWarning: Boolean = false
)

class FarmViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FarmRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(FarmUiState())
    val uiState: StateFlow<FarmUiState> = _uiState.asStateFlow()

    private var toastJob: Job? = null

    init {
        viewModelScope.launch {
            val saved = repository.loadGameState()
            _uiState.update {
                it.copy(
                    isLoaded = true,
                    gameState = saved
                )
            }
        }
    }

    fun selectTool(tool: FarmActionTool) {
        _uiState.update { current ->
            val updated = current.gameState.copy(selectedTool = tool)
            persist(updated)
            current.copy(gameState = updated)
        }
    }

    fun selectSeed(cropId: CropId) {
        _uiState.update { current ->
            val updated = current.gameState.copy(
                selectedTool = FarmActionTool.PLANT,
                selectedSeed = cropId
            )
            persist(updated)
            current.copy(gameState = updated)
        }
    }

    fun onPlotTapped(plotIndex: Int) {
        val current = _uiState.value.gameState
        val outcome = GameLogic.handlePlotTap(current, plotIndex)
        if (outcome.newState != current) {
            persist(outcome.newState)
        }
        _uiState.update {
            it.copy(
                gameState = outcome.newState,
                inspectedPlotIndex = outcome.openDetailPlotIndex ?: it.inspectedPlotIndex
            )
        }
        if (outcome.feedbackArabic.isNotBlank()) {
            showFeedback(outcome.feedbackArabic, outcome.isWarning)
        }
    }

    fun inspectPlot(plotIndex: Int) {
        _uiState.update { it.copy(inspectedPlotIndex = plotIndex) }
    }

    fun dismissPlotInspection() {
        _uiState.update { it.copy(inspectedPlotIndex = null) }
    }

    fun waterInspectedPlot() {
        val idx = _uiState.value.inspectedPlotIndex ?: return
        val outcome = GameLogic.waterPlot(_uiState.value.gameState, idx)
        if (outcome.newState != _uiState.value.gameState) {
            persist(outcome.newState)
        }
        _uiState.update { it.copy(gameState = outcome.newState) }
        showFeedback(outcome.feedbackArabic, outcome.isWarning)
    }

    fun harvestInspectedPlot() {
        val idx = _uiState.value.inspectedPlotIndex ?: return
        val outcome = GameLogic.harvestPlot(_uiState.value.gameState, idx)
        if (outcome.newState != _uiState.value.gameState) {
            persist(outcome.newState)
        }
        val harvestedSuccessfully = outcome.newState.totalHarvested > _uiState.value.gameState.totalHarvested
        _uiState.update {
            it.copy(
                gameState = outcome.newState,
                inspectedPlotIndex = if (harvestedSuccessfully) null else idx
            )
        }
        showFeedback(outcome.feedbackArabic, outcome.isWarning)
    }

    fun plantInInspectedPlot(cropId: CropId) {
        val idx = _uiState.value.inspectedPlotIndex ?: return
        val outcome = GameLogic.plantSeed(_uiState.value.gameState, idx, cropId)
        if (outcome.newState != _uiState.value.gameState) {
            persist(outcome.newState)
        }
        _uiState.update {
            it.copy(
                gameState = outcome.newState,
                inspectedPlotIndex = if (outcome.isWarning) idx else null
            )
        }
        showFeedback(outcome.feedbackArabic, outcome.isWarning)
    }

    fun advanceDay() {
        val nextState = GameLogic.advanceDay(_uiState.value.gameState)
        persist(nextState)
        _uiState.update { it.copy(gameState = nextState) }

        val summary = nextState.lastDaySummary
        if (summary != null) {
            val parts = mutableListOf<String>()
            parts.add("بدأ اليوم ${summary.dayNumber}")
            if (summary.cropsGrownCount > 0) parts.add("نما ${summary.cropsGrownCount}")
            if (summary.newlyReadyCount > 0) parts.add("جاهز للحصاد: ${summary.newlyReadyCount}")
            if (summary.pestOutbreakCount > 0) parts.add("تنبيه آفات: ${summary.pestOutbreakCount}")
            if (summary.dryWarningCount > 0) parts.add("تربة جافة: ${summary.dryWarningCount}")
            if (summary.waterRefilled > 0) parts.add("+${summary.waterRefilled} ماء")
            showFeedback(parts.joinToString(" • "), isWarning = summary.pestOutbreakCount > 0 || summary.dryWarningCount > 0)
        }
    }

    fun openSettings() {
        _uiState.update { it.copy(showSettingsModal = true) }
    }

    fun dismissSettings() {
        _uiState.update { it.copy(showSettingsModal = false) }
    }

    fun resetFarm() {
        viewModelScope.launch {
            val fresh = repository.resetGameState()
            _uiState.update {
                it.copy(
                    gameState = fresh,
                    inspectedPlotIndex = null,
                    showSettingsModal = false
                )
            }
            showFeedback("تمت إعادة تعيين المزرعة بنجاح!", isWarning = false)
        }
    }

    private fun persist(state: FarmGameState) {
        viewModelScope.launch {
            repository.saveGameState(state)
        }
    }

    private fun showFeedback(message: String, isWarning: Boolean) {
        toastJob?.cancel()
        _uiState.update {
            it.copy(
                feedbackMessage = message,
                feedbackIsWarning = isWarning
            )
        }
        toastJob = viewModelScope.launch {
            delay(3000)
            _uiState.update { it.copy(feedbackMessage = null) }
        }
    }
}
