package com.example.groupings

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.groupings.ui.model.StationUi
import com.example.groupings.ui.stationlist.StationListScreen
import com.example.groupings.ui.theme.PresyoGasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PresyoGasTheme {
                StationListScreen(
                    stations = sampleStations,
                    onStationClick = {},
                    onFavoriteClick = {},
                    onReportClick = {}
                )
            }
        }
    }
}

// Sample data for MainActivity preview and initial launch display
private val sampleStations = listOf(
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

@Preview(showBackground = true)
@Composable
fun MainPreview() {
    PresyoGasTheme {
        StationListScreen(
            stations = sampleStations,
            onStationClick = {},
            onFavoriteClick = {},
            onReportClick = {}
        )
    }
}
