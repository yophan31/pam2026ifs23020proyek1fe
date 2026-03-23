package org.delcom.pam_2026_ifs23020_proyek1_fe.network.service

import com.google.gson.Gson
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.data.*
import okhttp3.MultipartBody
import retrofit2.HttpException

class SportEventRepository(private val api: SportEventApiService) : ISportEventRepository {

    private suspend fun <T> safe(call: suspend () -> ResponseMessage<T?>): ResponseMessage<T?> {
        return try {
            call()
        } catch (e: HttpException) {
            val json = Gson().fromJson(e.response()?.errorBody()?.string(), ResponseMessage::class.java)
            ResponseMessage(status = "error", message = json?.message ?: "Server error")
        } catch (e: Exception) {
            e.printStackTrace()
            ResponseMessage(status = "error", message = e.message ?: "Unknown error")
        }
    }

    override suspend fun postRegister(request: RequestAuthRegister) = safe { api.postRegister(request) }
    override suspend fun postLogin(request: RequestAuthLogin) = safe { api.postLogin(request) }
    override suspend fun postLogout(request: RequestAuthLogout) = safe { api.postLogout(request) }
    override suspend fun postRefreshToken(request: RequestAuthRefreshToken) = safe { api.postRefreshToken(request) }

    override suspend fun getUserMe(authToken: String) = safe { api.getUserMe("Bearer $authToken") }
    override suspend fun putUserMe(authToken: String, request: RequestUserChange) = safe { api.putUserMe("Bearer $authToken", request) }
    override suspend fun putUserMePassword(authToken: String, request: RequestUserChangePassword) = safe { api.putUserMePassword("Bearer $authToken", request) }
    override suspend fun putUserMePhoto(authToken: String, file: MultipartBody.Part) = safe { api.putUserMePhoto("Bearer $authToken", file) }

    override suspend fun getSportEventStats(authToken: String) = safe { api.getSportEventStats("Bearer $authToken") }
    override suspend fun getSportEvents(authToken: String, search: String?, page: Int, perPage: Int, status: String?, kategori: String?) =
        safe { api.getSportEvents("Bearer $authToken", search, page, perPage, status, kategori) }
    override suspend fun getSportEventById(authToken: String, eventId: String) = safe { api.getSportEventById("Bearer $authToken", eventId) }
    override suspend fun postSportEvent(authToken: String, request: RequestSportEvent) = safe { api.postSportEvent("Bearer $authToken", request) }
    override suspend fun putSportEvent(authToken: String, eventId: String, request: RequestSportEvent) = safe { api.putSportEvent("Bearer $authToken", eventId, request) }
    override suspend fun putSportEventCover(authToken: String, eventId: String, file: MultipartBody.Part) = safe { api.putSportEventCover("Bearer $authToken", eventId, file) }
    override suspend fun deleteSportEvent(authToken: String, eventId: String) = safe { api.deleteSportEvent("Bearer $authToken", eventId) }
}
