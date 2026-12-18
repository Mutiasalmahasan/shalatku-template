
package com.example.shalatku

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shalatku.data.LocationProvider
import com.example.shalatku.data.PrayerLogDao
import com.example.shalatku.data.PrayerLogEntry
import com.example.shalatku.data.PrayerRepository
import com.example.shalatku.data.SettingsStore
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.time.LocalDate

class SalatKuViewModel(
    private val dao: PrayerLogDao,
    private val settingsRepository: SettingsStore,
    private val locationProvider: LocationProvider,
    private val repository: PrayerRepository = PrayerRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SalatKuUiState())
    val uiState: StateFlow<SalatKuUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private val today: String get() = LocalDate.now().toString()

    init {
        observePrayerLog()
        observeSettings()
    }

    // Tahap 2: Room
    private fun observePrayerLog() {
        viewModelScope.launch {
            dao.observeByDate(today).collect { entries ->
                val done = entries
                    .filter { it.isDone }
                    .map { it.prayerName }

                _uiState.update {
                    it.copy(donePrayers = done)
                }
            }
        }
    }

    // Tahap 3: DataStore
    private fun observeSettings() {
        viewModelScope.launch {
            settingsRepository.roundSize.collect { size ->
                _uiState.update {
                    it.copy(roundSize = size)
                }
            }
        }
    }

    fun onEvent(event: SalatKuEvent) {
        when (event) {
            SalatKuEvent.AppStarted -> Unit
            is SalatKuEvent.PrayerToggled -> togglePrayer(event.name)
            SalatKuEvent.PrayersCleared -> clearPrayers()
            is SalatKuEvent.DaySelected -> selectDay(event.index)
            SalatKuEvent.TasbihIncremented -> incrementTasbih()
            SalatKuEvent.TasbihReset -> resetTasbih()
            is SalatKuEvent.RoundSizeSelected -> setRoundSize(event.size)
            SalatKuEvent.PrayersLoadRequested -> loadPrayers()
            SalatKuEvent.PrayersLoadRequestedWithFailure ->
                loadPrayers(shouldFail = true)
            SalatKuEvent.PrayersLoadCancelled -> cancelLoading()
        }
    }

    // Tahap 4 dan 5: Jadwal salat + arah kiblat
    private fun loadPrayers(shouldFail: Boolean = false) {
        loadJob?.cancel()

        loadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null)
            }

            try {
                coroutineScope {
                    val reminderDeferred = async {
                        repository.getReminder()
                    }

                    if (shouldFail) {
                        repository.getPrayersWithFailure()
                    } else {
                        val (lat, lon) = locationProvider.getLastLocation()

                        val prayersDeferred = async {
                            repository.getPrayersFromApi(lat, lon)
                        }

                        val qiblaDeferred = async {
                            repository.getQiblaDirection(lat, lon)
                        }

                        val prayers = prayersDeferred.await()
                        val (direction, locationLabel) = qiblaDeferred.await()
                        val reminder = reminderDeferred.await()

                        _uiState.update {
                            it.copy(
                                prayers = prayers,
                                reminder = reminder,
                                qiblaDirection = direction,
                                locationLabel = locationLabel,
                                isLoading = false,
                                errorMessage = null
                            )
                        }
                    }
                }
            } catch (e: IOException) {
                showError(e.message)
            } catch (e: HttpException) {
                showError("Server error ${e.code()}")
            } catch (e: Exception) {
                showError(e.message ?: "Terjadi kesalahan")
            }
        }
    }

    private fun showError(message: String?) {
        _uiState.update {
            it.copy(
                isLoading = false,
                errorMessage = message
            )
        }
    }

    private fun cancelLoading() {
        loadJob?.cancel()
        _uiState.update {
            it.copy(isLoading = false)
        }
    }

    private fun togglePrayer(name: String) {
        val isDone = name in _uiState.value.donePrayers

        viewModelScope.launch {
            dao.upsert(
                PrayerLogEntry(
                    prayerName = name,
                    date = today,
                    isDone = !isDone
                )
            )
        }
    }

    private fun clearPrayers() {
        viewModelScope.launch {
            dao.clearDate(today)
        }
    }

    private fun selectDay(index: Int) {
        _uiState.update {
            it.copy(selectedDay = index)
        }
    }

    private fun incrementTasbih() {
        _uiState.update { state ->
            val next = state.tasbihCount + 1

            if (next == state.roundSize) {
                state.copy(
                    tasbihCount = 0,
                    completedRounds = state.completedRounds + 1
                )
            } else {
                state.copy(tasbihCount = next)
            }
        }
    }

    private fun resetTasbih() {
        _uiState.update {
            it.copy(
                tasbihCount = 0,
                completedRounds = 0
            )
        }
    }

    private fun setRoundSize(size: Int) {
        _uiState.update {
            it.copy(
                roundSize = size,
                tasbihCount = 0
            )
        }

        viewModelScope.launch {
            settingsRepository.setRoundSize(size)
        }
    }
}
