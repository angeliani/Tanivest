package com.tanivest.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProfileResponse(
    @SerialName("id") val id: String = "",
    @SerialName("email") val email: String = "",
    @SerialName("saldo") val saldo: Long = 0L
)
