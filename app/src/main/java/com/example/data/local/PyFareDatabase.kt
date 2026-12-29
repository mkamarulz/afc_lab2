package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [Station::class, Fare::class],
    version = 1,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class PyFareDatabase : RoomDatabase() {
    abstract fun stationDao(): StationDao
    abstract fun fareDao(): FareDao

    companion object {
        private const val DATABASE_NAME = "py_fare_calculator.db"

        @Volatile
        private var instance: PyFareDatabase? = null

        fun getInstance(context: Context): PyFareDatabase {
            return instance ?: synchronized(this) {
                instance ?: buildDatabase(context.applicationContext).also { instance = it }
            }
        }

        private fun buildDatabase(appContext: Context): PyFareDatabase {
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
            return Room.databaseBuilder(
                appContext,
                PyFareDatabase::class.java,
                DATABASE_NAME,
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        scope.launch {
                            instance?.let { database ->
                                database.stationDao().insertAll(SeedData.stations)
                                database.fareDao().insertAll(SeedData.fares)
                            }
                        }
                    }
                })
                .build()
        }
    }
}
