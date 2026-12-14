package com.hirup.app.data.local;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.hirup.app.data.local.dao.AppNotificationDao;
import com.hirup.app.data.local.dao.HourlyForecastDao;
import com.hirup.app.data.local.dao.SavedLocationDao;
import com.hirup.app.data.local.dao.UserPreferencesDao;
import com.hirup.app.data.local.dao.WorkoutSessionDao;
import com.hirup.app.data.local.entity.AppNotificationEntity;
import com.hirup.app.data.local.entity.HourlyForecastEntity;
import com.hirup.app.data.local.entity.SavedLocationEntity;
import com.hirup.app.data.local.entity.UserPreferencesEntity;
import com.hirup.app.data.local.entity.WorkoutSessionEntity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
        entities = {
                UserPreferencesEntity.class,
                SavedLocationEntity.class,
                HourlyForecastEntity.class,
                WorkoutSessionEntity.class,
                AppNotificationEntity.class
        },
        version = 2,
        exportSchema = false
)
public abstract class HirupDatabase extends RoomDatabase {

    private static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE user_preferences ADD COLUMN tropicalClimateMode INTEGER NOT NULL DEFAULT 0");
        }
    };

    private static volatile HirupDatabase INSTANCE;

    public static final ExecutorService DATABASE_EXECUTOR = Executors.newFixedThreadPool(4);

    public abstract UserPreferencesDao userPreferencesDao();

    public abstract SavedLocationDao savedLocationDao();

    public abstract HourlyForecastDao hourlyForecastDao();

    public abstract WorkoutSessionDao workoutSessionDao();

    public abstract AppNotificationDao appNotificationDao();

    public static HirupDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (HirupDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    HirupDatabase.class,
                                    "hirup_database"
                            )
                            .addMigrations(MIGRATION_1_2)
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
