package org.delcom.pam_2026_ifs23020_proyek1_fe.network.service

import org.delcom.pam_2026_ifs23020_proyek1_fe.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

interface IAppContainer {
    val repository: ISportEventRepository
}

class AppContainer : IAppContainer {
    private val logging = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(logging)
        .connectTimeout(2, TimeUnit.MINUTES)
        .readTimeout(2, TimeUnit.MINUTES)
        .writeTimeout(2, TimeUnit.MINUTES)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .client(client)
        .build()

    private val apiService: SportEventApiService by lazy {
        retrofit.create(SportEventApiService::class.java)
    }

    override val repository: ISportEventRepository by lazy {
        SportEventRepository(apiService)
    }
}
