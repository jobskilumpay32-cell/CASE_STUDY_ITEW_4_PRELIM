package com.example.groupings.ui.model

/**
 * Data class representing a gas station UI model for PresyoGas.
 *
 * @param id Unique identifier for the station
 * @param name Gas station name (e.g., Petron, Shell)
 * @param address Station address or landmark
 * @param distanceKm Distance from current location in kilometers
 * @param unleadedPrice Price per liter for Unleaded fuel (PHP)
 * @param premiumPrice Price per liter for Premium fuel (PHP)
 * @param dieselPrice Price per liter for Diesel fuel (PHP)
 * @param lastUpdated Time string of last update (e.g. "2 hrs ago")
 * @param isFavorite Favorite status of the station
 */
data class StationUi(
    val id: String,
    val name: String,
    val address: String,
    val distanceKm: Double,
    val unleadedPrice: Double,
    val premiumPrice: Double,
    val dieselPrice: Double,
    val lastUpdated: String,
    val isFavorite: Boolean = false
) {
    /**
     * Helper function to retrieve the fuel price based on the selected [FuelType].
     */
    fun getPrice(fuelType: FuelType): Double = when (fuelType) {
        FuelType.UNLEADED -> unleadedPrice
        FuelType.PREMIUM -> premiumPrice
        FuelType.DIESEL -> dieselPrice
    }
}
