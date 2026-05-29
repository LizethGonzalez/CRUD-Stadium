package edu.itvo.roompersistence.presentation.stadium.state

import edu.itvo.roompersistence.domain.model.Surface

data class AddStadiumUiState(
    val name: String = "",
    val city: String = "",
    val country: String = "",
    val capacity: String = "",
    val surface: Surface = Surface.NATURAL_GRASS,
    val photoUri: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)