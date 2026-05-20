package com.sh4rp3r.lab5mobile.data.local.model

data class FlightRouteLocal(
    val departureAirportId: Int,
    val departureCode: String,
    val departureName: String,
    val arrivalAirportId: Int,
    val arrivalCode: String,
    val arrivalName: String,
    val favoriteId: Int?
)
