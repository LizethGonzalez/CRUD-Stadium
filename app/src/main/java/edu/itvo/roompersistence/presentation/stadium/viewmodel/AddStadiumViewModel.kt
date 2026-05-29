package edu.itvo.roompersistence.presentation.stadium.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.itvo.roompersistence.domain.model.Stadium
import edu.itvo.roompersistence.domain.usecase.StadiumUseCases
import edu.itvo.roompersistence.presentation.stadium.event.AddStadiumEvent
import edu.itvo.roompersistence.presentation.stadium.event.AddStadiumUiEvent
import edu.itvo.roompersistence.presentation.stadium.state.AddStadiumUiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddStadiumViewModel @Inject constructor(
    private val useCases: StadiumUseCases
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddStadiumUiState())
    val uiState = _uiState.asStateFlow()

    private val _uiEvent = Channel<AddStadiumUiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    fun loadStadium(stadiumId: Long) {
        viewModelScope.launch {
            val stadium = useCases.getStadiumById(stadiumId) ?: return@launch
            _uiState.update {
                it.copy(
                    name = stadium.name,
                    city = stadium.city,
                    country = stadium.country,
                    capacity = stadium.capacity.toString(),
                    surface = stadium.surface,
                    photoUri = stadium.photo
                )
            }
        }
    }

    fun onEvent(event: AddStadiumEvent) {
        when (event) {
            is AddStadiumEvent.OnNameChanged     -> _uiState.update { it.copy(name = event.value) }
            is AddStadiumEvent.OnCityChanged     -> _uiState.update { it.copy(city = event.value) }
            is AddStadiumEvent.OnCountryChanged  -> _uiState.update { it.copy(country = event.value) }
            is AddStadiumEvent.OnCapacityChanged -> _uiState.update { it.copy(capacity = event.value) }
            is AddStadiumEvent.OnSurfaceChanged  -> _uiState.update { it.copy(surface = event.value) }
            is AddStadiumEvent.OnPhotoSelected   -> _uiState.update { it.copy(photoUri = event.value) }
            AddStadiumEvent.SaveStadium          -> saveStadium()
        }
    }

    private fun saveStadium(existingId: Long = 0L) {
        viewModelScope.launch {
            val state = uiState.value

            if (state.name.isBlank()) {
                _uiEvent.send(AddStadiumUiEvent.ShowSnackbar("El nombre es requerido"))
                return@launch
            }
            if (state.city.isBlank()) {
                _uiEvent.send(AddStadiumUiEvent.ShowSnackbar("La ciudad es requerida"))
                return@launch
            }
            if (state.capacity.toIntOrNull() == null) {
                _uiEvent.send(AddStadiumUiEvent.ShowSnackbar("La capacidad debe ser un número válido"))
                return@launch
            }

            val stadium = Stadium(
                id = existingId,
                name = state.name,
                city = state.city,
                country = state.country,
                capacity = state.capacity.toInt(),
                surface = state.surface,
                photo = state.photoUri
            )

            if (existingId == 0L) useCases.addStadium(stadium)
            else useCases.updateStadium(stadium)

            _uiEvent.send(
                AddStadiumUiEvent.ShowSnackbar(
                    message = "Estadio guardado exitosamente",
                    navigateBack = true
                )
            )
        }
    }
}