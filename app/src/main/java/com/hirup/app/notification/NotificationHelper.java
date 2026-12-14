package com.hirup.app.notification;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.hirup.app.MainActivity;
import com.hirup.app.R;
import com.hirup.app.data.local.HirupDatabase;
import com.hirup.app.data.local.entity.AppNotificationEntity;

public final class NotificationHelper {

    public static final String CHANNEL_MORNING = "hirup_morning_summary";
    public static final String CHANNEL_REMINDER = "hirup_best_hour_reminder";
    public static final String CHANNEL_BAD_AIR = "hirup_bad_air_alert";

    private NotificationHelper() {
    }

    public static void ensureChannels(@NonNull Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager == null) return;

            NotificationChannel morning = new NotificationChannel(
                    CHANNEL_MORNING,
                    "Ringkasan Pagi",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            morning.setDescription("Rekomendasi jam terbaik olahraga setiap pagi.");

            NotificationChannel reminder = new NotificationChannel(
                    CHANNEL_REMINDER,
                    "Pengingat Jam Olahraga",
                    NotificationManager.IMPORTANCE_HIGH
            );
            reminder.setDescription("Pengingat 15 menit sebelum jam olahraga terbaik.");

            NotificationChannel badAir = new NotificationChannel(
                    CHANNEL_BAD_AIR,
                    "Peringatan Udara Buruk",
                    NotificationManager.IMPORTANCE_HIGH
            );
            badAir.setDescription("Peringatan ketika AQI melebihi batas aman (>150).");

            manager.createNotificationChannel(morning);
            manager.createNotificationChannel(reminder);
            manager.createNotificationChannel(badAir);
        }
    }

    public static void sendNotification(
            @NonNull Context context,
            @NonNull String channelId,
            int notificationId,
            @NonNull String title,
            @NonNull String message,
            @NonNull String type
    ) {
        ensureChannels(context);

        // Save to Room notification log regardless of OS permission
        HirupDatabase.DATABASE_EXECUTOR.execute(() ->
                HirupDatabase.getInstance(context).appNotificationDao().insert(
                        new AppNotificationEntity(title, message, type, System.currentTimeMillis(), false)
                )
        );

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }

        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                notificationId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_wind)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        NotificationManagerCompat.from(context).notify(notificationId, builder.build());
    }
}
