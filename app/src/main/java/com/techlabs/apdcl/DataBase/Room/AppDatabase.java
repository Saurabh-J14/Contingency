package com.techlabs.apdcl.DataBase.Room;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import android.content.Context;

@Database(entities = {CustomerData.class}, version = 3, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    public abstract CustomerDataDao customerDataDao();

    private static volatile AppDatabase MIN_VALUE = null;

    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE CustomerData ADD COLUMN oldColumn TEXT");
        }
    };

    static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE CustomerData ADD COLUMN customerNumber TEXT");
        }
    };

    public static AppDatabase getInstance(Context context) {
        if (MIN_VALUE == null) {
            synchronized (AppDatabase.class) {
                if (MIN_VALUE == null) {
                    MIN_VALUE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "customer_database")
                            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                            // .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return MIN_VALUE;
    }
}

