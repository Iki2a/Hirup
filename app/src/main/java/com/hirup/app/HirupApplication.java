package com.hirup.app;

import android.app.Application;

import com.hirup.app.data.local.HirupDatabase;
import com.hirup.app.data.local.entity.UserPreferencesEntity;
import com.hirup.app.data.repository.HirupRepository;
import com.hirup.app.notification.NotificationHelper;
import com.hirup.app.worker.WorkScheduler;

public class HirupApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        NotificationHelper.ensureChannels(this);

        HirupDatabase.DATABASE_EXECUTOR.execute(() -> {
            HirupRepository repo = new HirupRepository(this);
            repo.ensureSeedDataSync();
            UserPreferencesEntity prefs = repo.getPreferencesSync();
            WorkScheduler.updateMorningSummarySchedule(this, prefs.morningSummaryEnabled);
        });
    }
}
