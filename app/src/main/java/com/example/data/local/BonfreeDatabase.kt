package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        StampTransactionEntity::class,
        RewardEntity::class,
        OfferEntity::class,
        ProductEntity::class,
        LoyaltyRuleEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BonfreeDatabase : RoomDatabase() {
    abstract fun bonfreeDao(): BonfreeDao

    companion object {
        @Volatile
        private var INSTANCE: BonfreeDatabase? = null

        fun getInstance(context: Context): BonfreeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BonfreeDatabase::class.java,
                    "bonfree_hub.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
