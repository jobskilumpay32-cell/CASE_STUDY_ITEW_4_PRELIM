package com.example.groupings.ui.stationlist

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.groupings.ui.components.StationCard
import com.example.groupings.ui.model.FuelType
import com.example.groupings.ui.model.StationUi
import com.example.groupings.ui.theme.PresyoGasTheme

/**
 * Available options for sorting the station list.
 */
enum class SortOption(val label: String) {
    PRICE("By Price"),
    DISTANCE("By Distance")
}

/**
 * Main station list screen composable for PresyoGas.
 *
 * This component is stateless regarding station data and callbacks.
 * It manages internal UI filter state (selected fuel type & sort option).
 *
 * @param stations List of [StationUi] items to display.
 * @param onStationClick Callback triggered when a station card is clicked.
 * @param onFavoriteClick Callback triggered when the favorite heart icon is clicked.
 * @param onReportClick Callback triggered when the "Report price" FAB is clicked.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StationListScreen(
    stations: List<StationUi>,
    onStationClick: (StationUi) -> Unit,
    onFavoriteClick: (StationUi) -> Unit,
    onReportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Selected fuel filter chip (defaults to Unleaded)
    var selectedFuelType by remember { mutableStateOf(FuelType.UNLEADED) }

    // Selected sort toggle (defaults to By Price)
    var selectedSortOption by remember { mutableStateOf(SortOption.PRICE) }

    // Dynamically sorted list based on filter and sort selection
    val sortedStations = remember(stations, selectedFuelType, selectedSortOption) {
        when (selectedSortOption) {
            SortOption.PRICE -> stations.sortedBy { it.getPrice(selectedFuelType) }
            SortOption.DISTANCE -> stations.sortedBy { it.distanceKm }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "PresyoGas",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onReportClick,
                icon = { Icon(Icons.Default.Add, contentDescription = "Report price icon") },
                text = { Text("Report price") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Filter and Sort Control Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                // Fuel Filter Chips Row
                Text(
                    text = "Fuel Type",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FuelType.entries.forEach { fuelType ->
                        FilterChip(
                            selected = (selectedFuelType == fuelType),
                            onClick = { selectedFuelType = fuelType },
                            label = { Text(fuelType.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Sort Options Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Sort:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(end = 8.dp)
                    )

                    SortOption.entries.forEach { sortOption ->
                        FilterChip(
                            selected = (selectedSortOption == sortOption),
                            onClick = { selectedSortOption = sortOption },
                            label = { Text(sortOption.label) },
                            modifier = Modifier.padding(end = 8.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        )
                    }
                }
            }

            // Station Cards List
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = sortedStations,
                    key = { station -> station.id }
                ) { station ->
                    StationCard(
                        station = station,
                        selectedFuelType = selectedFuelType,
                        onStationClick = { onStationClick(station) },
                        onFavoriteClick = { onFavoriteClick(station) }
                    )
                }
            }
        }
    }
}

/**
 * Preview with 5 Philippine gas stations (Petron, Shell, Caltex, Phoenix, Unioil).
 */
@Preview(showBackground = true, name = "Station List Screen")
@Composable
fun StationListScreenPreview() {
    val sampleStations = listOf(
        StationUi(
            id = "1",
            name = "Petron - EDSA Cubao",
            address = "EDSA cor. Main Ave, Quezon City",
            distanceKm = 0.8,
            unleadedPrice = 63.50,
            premiumPrice = 68.20,
            dieselPrice = 57.90,
            lastUpdated = "10 mins ago",
            isFavorite = true
        ),
        StationUi(
            id = "2",
            name = "Shell - Kalayaan",
            address = "Kalayaan Ave, Diliman, Quezon City",
            distanceKm = 1.5,
            unleadedPrice = 64.10,
            premiumPrice = 69.00,
            dieselPrice = 58.40,
            lastUpdated = "1 hr ago",
            isFavorite = false
        ),
        StationUi(
            id = "3",
            name = "Caltex - Kamias",
            address = "Kamias Rd, Quezon City",
            distanceKm = 2.3,
            unleadedPrice = 62.90,
            premiumPrice = 67.80,
            dieselPrice = 57.20,
            lastUpdated = "30 mins ago",
            isFavorite = true
        ),
        StationUi(
            id = "4",
            name = "Phoenix - Commonwealth",
            address = "Commonwealth Ave, Tandang Sora, QC",
            distanceKm = 3.1,
            unleadedPrice = 62.50,
            premiumPrice = 67.10,
            dieselPrice = 56.80,
            lastUpdated = "3 hrs ago",
            isFavorite = false
        ),
        StationUi(
            id = "5",
            name = "Unioil - Quezon Ave",
            address = "Quezon Ave cor. Banawe, Quezon City",
            distanceKm = 4.0,
            unleadedPrice = 63.00,
            premiumPrice = 67.50,
            dieselPrice = 57.00,
            lastUpdated = "5 hrs ago",
            isFavorite = false
        )
    )

    PresyoGasTheme {
        StationListScreen(
            stations = sampleStations,
            onStationClick = {},
            onFavoriteClick = {},
            onReportClick = {}
        )
    }
}
