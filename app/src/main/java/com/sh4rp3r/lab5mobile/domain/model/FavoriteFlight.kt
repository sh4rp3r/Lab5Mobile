package com.sh4rp3r.lab5mobile.domain.model

data class FavoriteFlight(
    val id: Int,
    val departureCode: String,
    val destinationCode: String,
    val departureName: String,
    val destinationName: String
)
