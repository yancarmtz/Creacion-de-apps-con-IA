package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.model.ProspectEntity
import com.example.data.model.WhatsAppTemplateEntity

@Database(
    entities = [ProspectEntity::class, WhatsAppTemplateEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(CrmConverters::class)
abstract class HogarCrmDatabase : RoomDatabase() {
    abstract fun prospectDao(): ProspectDao
    abstract fun templateDao(): WhatsAppTemplateDao

    companion object {
        @Volatile
        private var INSTANCE: HogarCrmDatabase? = null

        fun getInstance(context: Context): HogarCrmDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HogarCrmDatabase::class.java,
                    "hogar_es_vivir_crm.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = false)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
