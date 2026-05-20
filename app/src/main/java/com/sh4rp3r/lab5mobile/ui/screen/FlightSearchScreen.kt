package com.sh4rp3r.lab5mobile.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import com.sh4rp3r.lab5mobile.R
import com.sh4rp3r.lab5mobile.domain.model.Airport
import com.sh4rp3r.lab5mobile.domain.model.FavoriteFlight
import com.sh4rp3r.lab5mobile.domain.model.Flight
import com.sh4rp3r.lab5mobile.ui.state.FlightSearchUiState
import com.sh4rp3r.lab5mobile.ui.viewmodel.FlightSearchViewModel

@Composable
fun FlightSearchRoute(viewModel: FlightSearchViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    FlightSearchScreen(
        uiState = uiState,
        onQueryChanged = viewModel::onQueryChanged,
        onSearch = viewModel::onSearch,
        onAirportSelected = viewModel::onAirportSelected,
        onToggleFavorite = viewModel::onToggleFavorite,
        onRemoveFavorite = viewModel::onRemoveFavorite
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlightSearchScreen(
    uiState: FlightSearchUiState,
    onQueryChanged: (String) -> Unit,
    onSearch: () -> Unit,
    onAirportSelected: (Airport) -> Unit,
    onToggleFavorite: (Flight) -> Unit,
    onRemoveFavorite: (FavoriteFlight) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(text = stringResource(R.string.app_name)) })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(dimensionResource(R.dimen.screen_padding)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.medium_padding))
        ) {
            SearchPanel(
                query = uiState.query,
                suggestions = uiState.suggestions,
                onQueryChanged = onQueryChanged,
                onSearch = onSearch,
                onAirportSelected = onAirportSelected
            )
            if (uiState.hasStorageError) {
                Text(
                    text = stringResource(R.string.storage_error),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            if (uiState.isLoading) {
                LoadingContent()
            } else if (uiState.query.isBlank()) {
                FavoriteFlightsContent(
                    favoriteFlights = uiState.favoriteFlights,
                    onRemoveFavorite = onRemoveFavorite
                )
            } else {
                FlightsContent(
                    selectedAirportCode = uiState.selectedAirportCode,
                    query = uiState.query,
                    flights = uiState.flights,
                    suggestions = uiState.suggestions,
                    onToggleFavorite = onToggleFavorite
                )
            }
        }
    }
}

@Composable
fun SearchPanel(
    query: String,
    suggestions: List<Airport>,
    onQueryChanged: (String) -> Unit,
    onSearch: () -> Unit,
    onAirportSelected: (Airport) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.small_padding))) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.small_padding))
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChanged,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = dimensionResource(R.dimen.search_field_min_height)),
                label = { Text(text = stringResource(R.string.search_label)) },
                placeholder = { Text(text = stringResource(R.string.search_placeholder)) },
                singleLine = true,
                trailingIcon = {
                    if (query.isNotBlank()) {
                        IconButton(onClick = { onQueryChanged("") }) {
                            Icon(
                                imageVector = Icons.Filled.Clear,
                                contentDescription = stringResource(R.string.clear_search)
                            )
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() })
            )
            Button(
                onClick = onSearch,
                modifier = Modifier.height(dimensionResource(R.dimen.button_height)),
                contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.medium_padding))
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = stringResource(R.string.search_button)
                )
                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.small_padding)))
                Text(text = stringResource(R.string.search_button))
            }
        }
        if (suggestions.isNotEmpty()) {
            SuggestionsList(
                suggestions = suggestions,
                onAirportSelected = onAirportSelected
            )
        }
    }
}

@Composable
fun SuggestionsList(
    suggestions: List<Airport>,
    onAirportSelected: (Airport) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = dimensionResource(R.dimen.suggestions_max_height)),
        shape = RoundedCornerShape(dimensionResource(R.dimen.card_radius)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column {
            Text(
                text = stringResource(R.string.suggestions_title),
                modifier = Modifier.padding(
                    horizontal = dimensionResource(R.dimen.medium_padding),
                    vertical = dimensionResource(R.dimen.small_padding)
                ),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            LazyColumn {
                items(
                    items = suggestions,
                    key = { airport -> airport.id }
                ) { airport ->
                    SuggestionItem(
                        airport = airport,
                        onAirportSelected = onAirportSelected
                    )
                }
            }
        }
    }
}

@Composable
fun SuggestionItem(
    airport: Airport,
    onAirportSelected: (Airport) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onAirportSelected(airport) }
            .padding(dimensionResource(R.dimen.medium_padding))
    ) {
        Text(
            text = airport.iataCode,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = airport.name,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun FlightsContent(
    selectedAirportCode: String?,
    query: String,
    flights: List<Flight>,
    suggestions: List<Airport>,
    onToggleFavorite: (Flight) -> Unit
) {
    val titleCode = selectedAirportCode ?: query
    if (selectedAirportCode == null) {
        if (suggestions.isEmpty()) {
            EmptyContent(text = stringResource(R.string.empty_airports))
        }
        return
    }
    Text(
        text = stringResource(R.string.results_title, titleCode),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold
    )
    if (flights.isEmpty()) {
        EmptyContent(text = stringResource(R.string.empty_flights))
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.item_spacing)),
            contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.large_padding))
        ) {
            items(
                items = flights,
                key = { flight -> flight.flightId }
            ) { flight ->
                FlightItem(
                    flight = flight,
                    onToggleFavorite = onToggleFavorite
                )
            }
        }
    }
}

@Composable
fun FavoriteFlightsContent(
    favoriteFlights: List<FavoriteFlight>,
    onRemoveFavorite: (FavoriteFlight) -> Unit
) {
    Text(
        text = stringResource(R.string.favorites_title),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold
    )
    if (favoriteFlights.isEmpty()) {
        EmptyContent(text = stringResource(R.string.empty_favorites))
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.item_spacing)),
            contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.large_padding))
        ) {
            items(
                items = favoriteFlights,
                key = { favoriteFlight -> favoriteFlight.id }
            ) { favoriteFlight ->
                FavoriteFlightItem(
                    favoriteFlight = favoriteFlight,
                    onRemoveFavorite = onRemoveFavorite
                )
            }
        }
    }
}

@Composable
fun FlightItem(
    flight: Flight,
    onToggleFavorite: (Flight) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.card_radius)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.medium_padding)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.small_padding))
            ) {
                Text(
                    text = stringResource(R.string.flight_number_format, flight.flightId),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                AirportLine(
                    label = stringResource(R.string.departure_label),
                    code = flight.departureCode,
                    name = flight.departureName
                )
                AirportLine(
                    label = stringResource(R.string.arrival_label),
                    code = flight.arrivalCode,
                    name = flight.arrivalName
                )
            }
            FavoriteButton(
                isFavorite = flight.isFavorite,
                onClick = { onToggleFavorite(flight) }
            )
        }
    }
}

@Composable
fun FavoriteFlightItem(
    favoriteFlight: FavoriteFlight,
    onRemoveFavorite: (FavoriteFlight) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.card_radius)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.medium_padding)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.small_padding))
            ) {
                Text(
                    text = stringResource(
                        R.string.route_format,
                        favoriteFlight.departureCode,
                        favoriteFlight.destinationCode
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                AirportLine(
                    label = stringResource(R.string.departure_label),
                    code = favoriteFlight.departureCode,
                    name = favoriteFlight.departureName
                )
                AirportLine(
                    label = stringResource(R.string.arrival_label),
                    code = favoriteFlight.destinationCode,
                    name = favoriteFlight.destinationName
                )
            }
            IconButton(onClick = { onRemoveFavorite(favoriteFlight) }) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = stringResource(R.string.favorite_remove),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun AirportLine(
    label: String,
    code: String,
    name: String
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = stringResource(R.string.airport_line_format, code, name),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun FavoriteButton(
    isFavorite: Boolean,
    onClick: () -> Unit
) {
    val description = if (isFavorite) {
        stringResource(R.string.favorite_remove)
    } else {
        stringResource(R.string.favorite_add)
    }
    IconButton(onClick = onClick) {
        Icon(
            imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
            contentDescription = description,
            tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimensionResource(R.dimen.icon_size))
        )
    }
}

@Composable
fun EmptyContent(text: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimensionResource(R.dimen.card_radius))),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(dimensionResource(R.dimen.large_padding)),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun LoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}
