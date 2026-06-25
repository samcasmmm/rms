package com.tionix.rms.di

import android.content.Context
import androidx.room.Room
import com.tionix.rms.core.database.RmsDatabase
import com.tionix.rms.core.database.ScanLogDao
import com.tionix.rms.core.scanner.ScannerManager
import com.tionix.rms.core.scanner.ScannerManagerImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): RmsDatabase {
        return Room.databaseBuilder(
            context,
            RmsDatabase::class.java,
            "rms_database"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideScanLogDao(database: RmsDatabase): ScanLogDao {
        return database.scanLogDao()
    }

    @Provides
    @Singleton
    fun provideScannerManager(): ScannerManager {
        return ScannerManagerImpl()
    }
}
