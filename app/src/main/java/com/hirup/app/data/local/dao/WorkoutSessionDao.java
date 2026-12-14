package com.hirup.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.hirup.app.data.local.entity.WorkoutSessionEntity;

import java.util.List;

@Dao
public interface WorkoutSessionDao {

    @Query("SELECT * FROM workout_sessions ORDER BY date DESC, startHour DESC, startMinute DESC")
    LiveData<List<WorkoutSessionEntity>> observeAllSessions();

    @Query("SELECT * FROM workout_sessions ORDER BY date DESC, startHour DESC, startMinute DESC")
    List<WorkoutSessionEntity> getAllSessionsSync();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(WorkoutSessionEntity session);

    @Update
    void update(WorkoutSessionEntity session);

    @Delete
    void delete(WorkoutSessionEntity session);

    @Query("SELECT COUNT(*) FROM workout_sessions")
    int countSync();
}
