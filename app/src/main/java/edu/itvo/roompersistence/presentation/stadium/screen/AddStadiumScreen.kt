package edu.itvo.roompersistence.presentation.stadium.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import edu.itvo.roompersistence.domain.model.Surface
import edu.itvo.roompersistence.presentation.core.components.BaseCard
import edu.itvo.roompersistence.presentation.core.components.BaseScreen
import edu.itvo.roompersistence.presentation.stadium.event.AddStadiumEvent
import edu.itvo.roompersistence.presentation.stadium.event.AddStadiumUiEvent
import edu.itvo.roompersistence.presentation.stadium.viewmodel.AddStadiumViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddStadiumScreen(
    stadiumId: Long?,
    onNavigateBack: () -> Unit,
    viewModel: AddStadiumViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var surfaceExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(stadiumId) {
        stadiumId?.let { viewModel.loadStadium(it) }
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is AddStadiumUiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(event.message)
                    if (event.navigateBack) onNavigateBack()
                }
            }
        }
    }

    BaseScreen(
        title = if (stadiumId == null) "Agregar Estadio" else "Editar Estadio",
        snackbarHostState = snackbarHostState,
        topBarNavigationIcon = {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Regresar"
                )
            }
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            BaseCard {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    OutlinedTextField(
                        value = uiState.name,
                        onValueChange = { viewModel.onEvent(AddStadiumEvent.OnNameChanged(it)) },
                        label = { Text("Nombre del estadio") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = uiState.city,
                            onValueChange = { viewModel.onEvent(AddStadiumEvent.OnCityChanged(it)) },
                            label = { Text("Ciudad") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = uiState.country,
                            onValueChange = { viewModel.onEvent(AddStadiumEvent.OnCountryChanged(it)) },
                            label = { Text("País") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    OutlinedTextField(
                        value = uiState.capacity,
                        onValueChange = { viewModel.onEvent(AddStadiumEvent.OnCapacityChanged(it)) },
                        label = { Text("Capacidad") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    ExposedDropdownMenuBox(
                        expanded = surfaceExpanded,
                        onExpandedChange = { surfaceExpanded = !surfaceExpanded }
                    ) {
                        OutlinedTextField(
                            value = uiState.surface.displayName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Superficie") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(surfaceExpanded)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(
                                    type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                                    enabled = true
                                )
                        )
                        ExposedDropdownMenu(
                            expanded = surfaceExpanded,
                            onDismissRequest = { surfaceExpanded = false }
                        ) {
                            Surface.entries.forEach { surface ->
                                DropdownMenuItem(
                                    text = { Text(surface.displayName) },
                                    onClick = {
                                        viewModel.onEvent(AddStadiumEvent.OnSurfaceChanged(surface))
                                        surfaceExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = { viewModel.onEvent(AddStadiumEvent.SaveStadium) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (stadiumId == null) "Guardar Estadio" else "Actualizar Estadio")
                    }
                }
            }
        }
    }
}