package com.lck.gametool.di

import android.content.Context
import com.lck.gametool.data.AppDatabase
import com.lck.gametool.data.FriendDao
import com.lck.gametool.data.LotteryDao
import com.lck.gametool.data.LotteryRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getDatabase(context)
    }

    @Provides
    @Singleton
    fun provideLotteryDao(appDatabase: AppDatabase): LotteryDao {
        return appDatabase.lotteryDao()
    }

    @Provides
    @Singleton
    fun provideFriendDao(appDatabase: AppDatabase): FriendDao {
        return appDatabase.friendDao()
    }

    @Provides
    @Singleton
    fun provideLotteryRepository(lotteryDao: LotteryDao): LotteryRepository {
        return LotteryRepository(lotteryDao)
    }
}