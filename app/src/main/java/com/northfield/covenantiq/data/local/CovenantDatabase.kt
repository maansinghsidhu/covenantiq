package com.northfield.covenantiq.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PropertyBinderEntity::class,
        CcrSectionEntity::class,
        CcrSectionFtsEntity::class,
        ComplianceCaseEntity::class,
        ChecklistStepEntity::class,
        AiAnalysisHistoryEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class CovenantDatabase : RoomDatabase() {
    abstract fun covenantDao(): CovenantDao

    companion object {
        @Volatile
        private var instance: CovenantDatabase? = null

        fun getInstance(context: Context): CovenantDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    CovenantDatabase::class.java,
                    "covenantiq_folio.db",
                ).build().also { instance = it }
            }
        }
    }
}
