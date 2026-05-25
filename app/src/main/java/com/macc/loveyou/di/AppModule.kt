package com.macc.loveyou.di

import com.macc.loveyou.data.repository.HeartRepository
import com.macc.loveyou.domain.dao.HeartDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideHeartRepository(): HeartDao {
        return HeartRepository()
    }
}