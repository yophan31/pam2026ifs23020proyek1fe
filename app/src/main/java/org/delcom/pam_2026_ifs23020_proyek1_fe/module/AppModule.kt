package org.delcom.pam_2026_ifs23020_proyek1_fe.module

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.service.AppContainer
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.service.IAppContainer
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.service.ISportEventRepository
import org.delcom.pam_2026_ifs23020_proyek1_fe.prefs.AuthTokenPref

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    fun provideAppContainer(): IAppContainer = AppContainer()

    @Provides
    fun provideRepository(container: IAppContainer): ISportEventRepository = container.repository

    @Provides
    fun provideAuthTokenPref(@ApplicationContext context: Context): AuthTokenPref = AuthTokenPref(context)
}
