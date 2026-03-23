package org.delcom.pam_2026_ifs23020_proyek1_fe.network.data

data class ResponseAuthRegister(val userId: String)
data class ResponseAuthLogin(val authToken: String, val refreshToken: String)

data class ResponseUser(val user: ResponseUserData)
data class ResponseUserData(
    val id: String,
    val name: String,
    val username: String,
    val about: String? = null,
    val createdAt: String,
    val updatedAt: String
)

// matches backend: mapOf("sportEvents" to events)
data class ResponseSportEvents(val sportEvents: List<ResponseSportEventData>)
// matches backend: mapOf("sportEvent" to event)
data class ResponseSportEvent(val sportEvent: ResponseSportEventData)

data class ResponseSportEventData(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val cover: String? = null,
    val kategori: String = "",
    val tanggalEvent: String = "",     // backend field: tanggalEvent
    val lokasi: String = "",
    val status: String = "akan datang",
    val penyelenggara: String = "",
    val createdAt: String = "",
    var updatedAt: String = ""
)

// matches backend: mapOf("sportEventId" to eventId)
data class ResponseSportEventAdd(val sportEventId: String)

// matches backend: mapOf("stats" to stats)
data class ResponseSportEventStats(val stats: ResponseSportEventStatsData)

// matches backend keys: total, akanDatang, berlangsung, selesai
data class ResponseSportEventStatsData(
    val total: Long = 0,
    val akanDatang: Long = 0,
    val berlangsung: Long = 0,
    val selesai: Long = 0
)
