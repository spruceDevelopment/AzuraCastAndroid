package com.larvey.azuracastplayer.hiltModules.singletons

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.larvey.azuracastplayer.classes.models.SavedStationsDB
import com.larvey.azuracastplayer.db.SavedStationsDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val MIGRATION_2_3 = object : Migration(2, 3) {
  override fun migrate(database: SupportSQLiteDatabase) {
    database.execSQL("ALTER TABLE savedstation ADD COLUMN username TEXT NOT NULL DEFAULT ''")
    database.execSQL("ALTER TABLE savedstation ADD COLUMN password TEXT NOT NULL DEFAULT ''")
  }
}

@Module
@InstallIn(SingletonComponent::class)
object SavedStationsDBModule {

  @Provides
  @Singleton
  fun provideSavedStationsDB(
    @ApplicationContext applicationContext: Context
  ): SavedStationsDB {
    val db = Room.databaseBuilder(
      context = applicationContext,
      klass = SavedStationsDatabase::class.java,
      name = "datamodel.db"
    ).addMigrations(MIGRATION_2_3).fallbackToDestructiveMigration().fallbackToDestructiveMigrationOnDowngrade().build()
    return SavedStationsDB(db.dao)
  }
}