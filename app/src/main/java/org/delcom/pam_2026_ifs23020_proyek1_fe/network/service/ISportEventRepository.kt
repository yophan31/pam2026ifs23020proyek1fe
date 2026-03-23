package org.delcom.pam_2026_ifs23020_proyek1_fe.network.service

import org.delcom.pam_2026_ifs23020_proyek1_fe.network.data.*
import okhttp3.MultipartBody

interface ISportEventRepository {
    suspend fun postRegister(request: RequestAuthRegister): ResponseMessage<ResponseAuthRegister?>
    suspend fun postLogin(request: RequestAuthLogin): ResponseMessage<ResponseAuthLogin?>
    suspend fun postLogout(request: RequestAuthLogout): ResponseMessage<String?>
    suspend fun postRefreshToken(request: RequestAuthRefreshToken): ResponseMessage<ResponseAuthLogin?>

    suspend fun getUserMe(authToken: String): ResponseMessage<ResponseUser?>
    suspend fun putUserMe(authToken: String, request: RequestUserChange): ResponseMessage<String?>
    suspend fun putUserMePassword(authToken: String, request: RequestUserChangePassword): ResponseMessage<String?>
    suspend fun putUserMePhoto(authToken: String, file: MultipartBody.Part): ResponseMessage<String?>

    suspend fun getSportEventStats(authToken: String): ResponseMessage<ResponseSportEventStats?>
    suspend fun getSportEvents(authToken: String, search: String? = null, page: Int = 1, perPage: Int = 10, status: String? = null, kategori: String? = null): ResponseMessage<ResponseSportEvents?>
    suspend fun getSportEventById(authToken: String, eventId: String): ResponseMessage<ResponseSportEvent?>
    suspend fun postSportEvent(authToken: String, request: RequestSportEvent): ResponseMessage<ResponseSportEventAdd?>
    suspend fun putSportEvent(authToken: String, eventId: String, request: RequestSportEvent): ResponseMessage<String?>
    suspend fun putSportEventCover(authToken: String, eventId: String, file: MultipartBody.Part): ResponseMessage<String?>
    suspend fun deleteSportEvent(authToken: String, eventId: String): ResponseMessage<String?>
}
