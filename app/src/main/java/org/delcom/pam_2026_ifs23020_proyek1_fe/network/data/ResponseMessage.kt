package org.delcom.pam_2026_ifs23020_proyek1_fe.network.data

data class ResponseMessage<T>(
    val status: String,
    val message: String,
    val data: T? = null
)
