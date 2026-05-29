package edu.itvo.roompersistence.presentation.stadium.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import edu.itvo.roompersistence.presentation.core.components.BaseScreen
import edu.itvo.roompersistence.presentation.stadium.components.StadiumItem
import edu.itvo.roompersistence.presentation.stadium.event.StadiumListEvent
import edu.itvo.roompersistence.presentation.stadium.viewmodel.StadiumListViewModel

@Composable
fun StadiumListScreen(
    onNavigateToEditStadium: (Long) -> Unit,
    viewModel: StadiumListViewModel = hiltViewModel()
) {

    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    BaseScreen(
        title = "Estadios",
        snackbarHostState = snackbarHostState
    ) { innerPadding ->

        if (uiState.stadiums.isEmpty()) {

            EmptyStadiumScreen(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )

        } else {

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(
                    items = uiState.stadiums,
                    key = { it.id }
                ) { stadium ->

                    StadiumItem(
                        stadium = stadium,
                        onEditClick = onNavigateToEditStadium,
                        onDeleteClick = { s ->
                            viewModel.onEvent(StadiumListEvent.DeleteStadium(s))
                        }
                    )
                }
            }
        }
    }
}