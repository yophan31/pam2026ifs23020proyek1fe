package org.delcom.pam_2026_ifs23020_proyek1_fe.network.service

import org.delcom.pam_2026_ifs23020_proyek1_fe.network.data.*
import okhttp3.MultipartBody
import retrofit2.http.*

interface SportEventApiService {

    @POST("auth/register")
    suspend fun postRegister(@Body request: RequestAuthRegister): ResponseMessage<ResponseAuthRegister?>

    @POST("auth/login")
    suspend fun postLogin(@Body request: RequestAuthLogin): ResponseMessage<ResponseAuthLogin?>

    @POST("auth/logout")
    suspend fun postLogout(@Body request: RequestAuthLogout): ResponseMessage<String?>

    @POST("auth/refresh-token")
    suspend fun postRefreshToken(@Body request: RequestAuthRefreshToken): ResponseMessage<ResponseAuthLogin?>

    @GET("users/me")
    suspend fun getUserMe(@Header("Authorization") token: String): ResponseMessage<ResponseUser?>

    @PUT("users/me")
    suspend fun putUserMe(@Header("Authorization") token: String, @Body request: RequestUserChange): ResponseMessage<String?>

    @PUT("users/me/password")
    suspend fun putUserMePassword(@Header("Authorization") token: String, @Body request: RequestUserChangePassword): ResponseMessage<String?>

    @Multipart
    @PUT("users/me/photo")
    suspend fun putUserMePhoto(@Header("Authorization") token: String, @Part file: MultipartBody.Part): ResponseMessage<String?>

    // Sport Events - route: /sport-events (sesuai backend Routing.kt)
    @GET("sport-events/stats")
    suspend fun getSportEventStats(@Header("Authorization") token: String): ResponseMessage<ResponseSportEventStats?>

    @GET("sport-events")
    suspend fun getSportEvents(
        @Header("Authorization") token: String,
        @Query("search")   search: String?   = null,
        @Query("page")     page: Int         = 1,
        @Query("perPage")  perPage: Int      = 10,
        @Query("status")   status: String?   = null,
        @Query("kategori") kategori: String? = null
    ): ResponseMessage<ResponseSportEvents?>

    @GET("sport-events/{id}")
    suspend fun getSportEventById(@Header("Authorization") token: String, @Path("id") id: String): ResponseMessage<ResponseSportEvent?>

    @POST("sport-events")
    suspend fun postSportEvent(@Header("Authorization") token: String, @Body request: RequestSportEvent): ResponseMessage<ResponseSportEventAdd?>

    @PUT("sport-events/{id}")
    suspend fun putSportEvent(@Header("Authorization") token: String, @Path("id") id: String, @Body request: RequestSportEvent): ResponseMessage<String?>

    @Multipart
    @PUT("sport-events/{id}/cover")
    suspend fun putSportEventCover(@Header("Authorization") token: String, @Path("id") id: String, @Part file: MultipartBody.Part): ResponseMessage<String?>

    @DELETE("sport-events/{id}")
    suspend fun deleteSportEvent(@Header("Authorization") token: String, @Path("id") id: String): ResponseMessage<String?>
}
