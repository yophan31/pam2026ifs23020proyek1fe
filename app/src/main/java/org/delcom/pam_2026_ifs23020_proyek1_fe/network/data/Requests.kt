package org.delcom.pam_2026_ifs23020_proyek1_fe.network.data

data class RequestAuthRegister(val name: String, val username: String, val password: String)
data class RequestAuthLogin(val username: String, val password: String)
data class RequestAuthLogout(val authToken: String)
data class RequestAuthRefreshToken(val authToken: String, val refreshToken: String)

data class RequestUserChange(val name: String, val username: String, val about: String? = null)
data class RequestUserChangePassword(val password: String, val newPassword: String)

// matches backend SportEventRequest fields exactly
data class RequestSportEvent(
    val title: String,
    val description: String,
    val kategori: String,
    val tanggalEvent: String,
    val lokasi: String,
    val status: String = "akan datang",
    val penyelenggara: String
)
