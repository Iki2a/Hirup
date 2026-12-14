package com.hirup.app.worker;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.hirup.app.data.local.ActiveReminderStore;
import com.hirup.app.notification.NotificationHelper;

public class BestHourReminderWorker extends Worker {

    public static final String KEY_TITLE = "title";
    public static final String KEY_MESSAGE = "message";

    public BestHourReminderWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        String title = getInputData().getString(KEY_TITLE);
        String message = getInputData().getString(KEY_MESSAGE);

        if (title == null || title.isEmpty()) {
            title = "Waktunya bersiap olahraga!";
        }
        if (message == null || message.isEmpty()) {
            message = "15 menit lagi masuk jam terbaik untuk olahraga di luar.";
        }

        NotificationHelper.sendNotification(
                getApplicationContext(),
                NotificationHelper.CHANNEL_REMINDER,
                2001,
                title,
                message,
                "REMINDER"
        );
        ActiveReminderStore.clear(getApplicationContext());
        return Result.success();
    }
}
