package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProductEntity::class,
        CartItemEntity::class,
        WishlistItemEntity::class,
        StoreInfoEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class RoyalFashionDatabase : RoomDatabase() {
    abstract fun fashionDao(): FashionDao

    companion object {
        @Volatile
        private var instance: RoyalFashionDatabase? = null

        fun getInstance(context: Context): RoyalFashionDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    RoyalFashionDatabase::class.java,
                    "royal_fashion_demo.db"
                ).build().also { instance = it }
            }
        }

        fun createInMemory(context: Context): RoyalFashionDatabase {
            return Room.inMemoryDatabaseBuilder(
                context.applicationContext,
                RoyalFashionDatabase::class.java
            )
                .allowMainThreadQueries()
                .setQueryExecutor { it.run() }
                .setTransactionExecutor { it.run() }
                .build()
        }
    }
}
