package com.plixmoney.app.data.local.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import android.content.Context
import com.plixmoney.app.data.local.dao.LoginSessionDao
import com.plixmoney.app.data.local.dao.UserDao
import com.plixmoney.app.data.local.entity.LoginSessionEntity
import com.plixmoney.app.data.local.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        LoginSessionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PlixMoneyDatabase : RoomDatabase() {
    
    abstract fun userDao(): UserDao
    abstract fun loginSessionDao(): LoginSessionDao
    
    companion object {
        private const val DATABASE_NAME = "plix_money_database"
        
        @Volatile
        private var INSTANCE: PlixMoneyDatabase? = null
        
        fun getDatabase(context: Context): PlixMoneyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PlixMoneyDatabase::class.java,
                    DATABASE_NAME
                )
                    .addCallback(DatabaseCallback())
                    .fallbackToDestructiveMigration() // Para desenvolvimento - remover em produção
                    .build()
                INSTANCE = instance
                instance
            }
        }
        
        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                // Criar índices adicionais para performance
                db.execSQL("CREATE INDEX IF NOT EXISTS index_users_email ON users(email)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_users_active ON users(isActive)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_login_sessions_user_device ON login_sessions(userId, deviceId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_login_sessions_expires ON login_sessions(expiresAt)")
            }
        }
    }
}