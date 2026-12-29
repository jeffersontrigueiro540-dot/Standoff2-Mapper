package com.jefferson.standoffmapper.di

import android.content.Context
import com.jefferson.standoffmapper.data.local.DataStoreManager
import com.jefferson.standoffmapper.service.FloatingWindowStateManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class DiModule{

    @Provides
    @Singleton
    fun provideDatastoreManager(@ApplicationContext context: Context): DataStoreManager {
        return DataStoreManager(context)
    }
    @Provides
    fun provideFloatingWindowStateManager(@ApplicationContext context: Context,dataStoreManager: DataStoreManager):FloatingWindowStateManager{
        return FloatingWindowStateManager(context,dataStoreManager)
    }
}

