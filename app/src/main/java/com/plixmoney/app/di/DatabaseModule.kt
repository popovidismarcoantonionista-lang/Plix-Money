package com.plixmoney.app.di

import android.content.Context
import com.plixmoney.app.data.local.dao.LoginSessionDao
import com.plixmoney.app.data.local.dao.UserDao
import com.plixmoney.app.data.local.database.PlixMoneyDatabase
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
    fun provideDatabase(@ApplicationContext context: Context): PlixMoneyDatabase {
        return PlixMoneyDatabase.getDatabase(context)
    }
    
    @Provides
    fun provideUserDao(database: PlixMoneyDatabase): UserDao {
        return database.userDao()
    }
    
    @Provides
    fun provideLoginSessionDao(database: PlixMoneyDatabase): LoginSessionDao {
        return database.loginSessionDao()
    }
}