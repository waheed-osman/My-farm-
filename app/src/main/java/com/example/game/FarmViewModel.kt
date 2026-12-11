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
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class WorldFloatingPopup(
    val id: Long,
    val text: String,
    val plotId: Int? = null,
    val animalId: String? = null
)

data class FarmUiState(
    val isLoaded: Boolean = false,
    val world: FarmWorldState = GameLogic.createInitialState(),
    val activeTab: BottomTab = BottomTab.NONE,
    val seedPickerPlotId: Int? = null,
    val feedbackMessage: String? = null,
    val feedbackIsWarning: Boolean = false,
    val floatingPopups: List<WorldFloatingPopup> = emptyList()
)

class FarmViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FarmRepository(application.applicationContext)
    private val soundPlayer = FarmSoundPlayer()

    private val _uiState = MutableStateFlow(FarmUiState())
    val uiState: StateFlow<FarmUiState> = _uiState.asStateFlow()

    private var toastJob: Job? = null
    private var popupSeq = 0L

    init {
        viewModelScope.launch {
            val saved = repository.loadWorldState()
            _uiState.update { it.copy(isLoaded = true, world = saved) }
            startRealTimeLoop()
        }
    }

    private fun startRealTimeLoop() {
        viewModelScope.launch {
            var tickCount = 0
            while (isActive) {
                delay(1000L)
                tickCount++
                var updatedState: FarmWorldState? = null
                _uiState.update { current ->
                    val ticked = GameLogic.advanceTimers(
                        state = current.world,
                        deltaSeconds = 1,
                        wanderAnimals = true
                    )
                    updatedState = ticked
                    current.copy(world = ticked)
                }
                if (tickCount % 5 == 0) {
                    updatedState?.let { repository.saveWorldState(it) }
                }
            }
        }
    }

    fun selectBottomTab(tab: BottomTab) {
        soundPlayer.playPlantPop(_uiState.value.world.isMuted)
        if (tab == BottomTab.EXPAND) {
            _uiState.update { current ->
                val nextExpand = !current.world.expandMode
                val nextTab = if (nextExpand) BottomTab.EXPAND else BottomTab.NONE
                current.copy(
                    world = current.world.copy(expandMode = nextExpand),
                    activeTab = nextTab
                )
            }
            if (_uiState.value.world.expandMode) {
                showFeedback("اضغط على أي قطعة أرض مقفلة على الخريطة لفتحها!", isWarning = false)
            }
        } else {
            _uiState.update { current ->
                val toggleOff = current.activeTab == tab
                current.copy(
                    world = current.world.copy(expandMode = false),
                    activeTab = if (toggleOff) BottomTab.NONE else tab
                )
            }
        }
    }

    fun dismissModal() {
        _uiState.update {
            it.copy(
                activeTab = if (it.world.expandMode) BottomTab.EXPAND else BottomTab.NONE,
                seedPickerPlotId = null
            )
        }
    }

    fun onPlotTapped(plotId: Int) {
        val current = _uiState.value.world
        val plot = current.plots.find { it.id == plotId } ?: return

        if (!plot.isUnlocked) {
            val outcome = GameLogic.unlockPlot(current, plotId)
            applyOutcome(current, outcome)
            return
        }

        if (plot.plantedCropId == null) {
            soundPlayer.playPlantPop(current.isMuted)
            _uiState.update { it.copy(seedPickerPlotId = plotId) }
            return
        }

        val outcome = GameLogic.harvestPlot(current, plotId)
        applyOutcome(current, outcome)
    }

    fun plantInSelectedPlot(cropId: CropId) {
        val plotId = _uiState.value.seedPickerPlotId ?: return
        val current = _uiState.value.world
        val outcome = GameLogic.plantCrop(current, plotId, cropId)
        applyOutcome(current, outcome)
        if (!outcome.isWarning) {
            _uiState.update { it.copy(seedPickerPlotId = null) }
        }
    }

    fun onAnimalTapped(animalId: String) {
        val current = _uiState.value.world
        val outcome = GameLogic.interactWithAnimal(current, animalId)
        applyOutcome(current, outcome)
    }

    fun buyAnimal(type: AnimalType) {
        val current = _uiState.value.world
        val outcome = GameLogic.buyAnimal(current, type)
        applyOutcome(current, outcome)
    }

    fun sellCrop(cropId: CropId, sellAll: Boolean) {
        val current = _uiState.value.world
        val outcome = GameLogic.sellCropFromBarn(current, cropId, sellAll)
        applyOutcome(current, outcome, isSell = true)
    }

    fun sellProduct(productId: ProductId, sellAll: Boolean) {
        val current = _uiState.value.world
        val outcome = GameLogic.sellProductFromBarn(current, productId, sellAll)
        applyOutcome(current, outcome, isSell = true)
    }

    fun toggleMute() {
        _uiState.update { current ->
            val nextMuted = !current.world.isMuted
            val nextWorld = current.world.copy(isMuted = nextMuted)
            persist(nextWorld)
            if (!nextMuted) soundPlayer.playPlantPop(false)
            current.copy(world = nextWorld)
        }
    }

    fun resetFarm() {
        viewModelScope.launch {
            val wasMuted = _uiState.value.world.isMuted
            val fresh = repository.resetWorldState().copy(isMuted = wasMuted)
            repository.saveWorldState(fresh)
            _uiState.update {
                it.copy(
                    world = fresh,
                    activeTab = BottomTab.NONE,
                    seedPickerPlotId = null
                )
            }
            showFeedback("تمت إعادة بدء المزرعة بنجاح!", isWarning = false)
        }
    }

    private fun applyOutcome(
        previous: FarmWorldState,
        outcome: WorldActionOutcome,
        isSell: Boolean = false
    ) {
        val muted = previous.isMuted
        if (outcome.newState != previous) {
            persist(outcome.newState)
        }

        when {
            isSell && outcome.newState.coins > previous.coins -> soundPlayer.playCoinSell(muted)
            outcome.floatingAnimalId != null -> soundPlayer.playAnimalCollect(muted)
            outcome.newState.totalHarvested > previous.totalHarvested -> soundPlayer.playHarvestChime(muted)
            else -> soundPlayer.playPlantPop(muted)
        }

        _uiState.update {
            it.copy(
                world = outcome.newState,
                seedPickerPlotId = outcome.openSeedPickerPlotId ?: it.seedPickerPlotId
            )
        }

        if (outcome.floatingText != null) {
            spawnFloatingPopup(
                text = outcome.floatingText,
                plotId = outcome.floatingPlotId,
                animalId = outcome.floatingAnimalId
            )
        }
        if (outcome.feedbackArabic.isNotBlank()) {
            showFeedback(outcome.feedbackArabic, outcome.isWarning)
        }
    }

    private fun spawnFloatingPopup(text: String, plotId: Int?, animalId: String?) {
        val id = ++popupSeq
        val popup = WorldFloatingPopup(id = id, text = text, plotId = plotId, animalId = animalId)
        _uiState.update { it.copy(floatingPopups = it.floatingPopups + popup) }
        viewModelScope.launch {
            delay(1100L)
            _uiState.update { state ->
                state.copy(floatingPopups = state.floatingPopups.filterNot { it.id == id })
            }
        }
    }

    private fun persist(state: FarmWorldState) {
        viewModelScope.launch {
            repository.saveWorldState(state)
        }
    }

    private fun showFeedback(message: String, isWarning: Boolean) {
        toastJob?.cancel()
        _uiState.update { it.copy(feedbackMessage = message, feedbackIsWarning = isWarning) }
        toastJob = viewModelScope.launch {
            delay(2500L)
            _uiState.update { it.copy(feedbackMessage = null) }
        }
    }
}
