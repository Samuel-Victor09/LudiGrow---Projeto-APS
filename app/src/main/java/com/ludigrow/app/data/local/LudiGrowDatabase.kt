package com.ludigrow.app.data.local

import android.content.Context
import androidx.room.*
import com.ludigrow.app.data.local.dao.*
import com.ludigrow.app.data.local.entity.*
import com.ludigrow.app.domain.model.UserRole

class LudiGrowConverters {
    @TypeConverter
    fun fromUserRole(role: UserRole): String = role.name

    @TypeConverter
    fun toUserRole(value: String): UserRole = UserRole.valueOf(value)
}

@Database(
    entities = [
        UserEntity::class,
        CriancaEntity::class,
        AlvoAbaEntity::class,
        SessaoAbaEntity::class,
        AtividadeSessaoEntity::class,
        RotinaEntity::class,
        MapaSensorialEntity::class
    ],
    version = 4,
    exportSchema = true
)
@TypeConverters(LudiGrowConverters::class)
abstract class LudiGrowDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun criancaDao(): CriancaDao
    abstract fun alvoAbaDao(): AlvoAbaDao
    abstract fun sessaoAbaDao(): SessaoAbaDao
    abstract fun rotinaDao(): RotinaDao
    abstract fun mapaSensorialDao(): MapaSensorialDao

    companion object {
        @Volatile
        private var INSTANCE: LudiGrowDatabase? = null

        fun getInstance(context: Context): LudiGrowDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LudiGrowDatabase::class.java,
                    "ludigrow_offline.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}