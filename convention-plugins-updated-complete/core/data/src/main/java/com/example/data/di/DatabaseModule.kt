package com.example.data.di

import android.content.Context
import androidx.room.Room
import com.example.data.local.ItemDao
import com.example.data.local.MyDatabase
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
    fun provideMyDatabase(
        @ApplicationContext context: Context
    ): MyDatabase {
        return Room.databaseBuilder(
            context,
            MyDatabase::class.java,
            "mydatabase"
        ).build()
    }

    @Provides
    fun provideItemDao(database: MyDatabase): ItemDao {
        return database.itemDao()
    }
}
