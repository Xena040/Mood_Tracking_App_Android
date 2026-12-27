package com.example.moodtracker.ui.settings;

import android.Manifest;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.Switch;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.moodtracker.R;

import com.example.moodtracker.ui.base.BaseDrawerActivity;
import com.example.moodtracker.ui.emotions.EmotionsActivity;

import java.util.Calendar;

public class SettingsActivity extends BaseDrawerActivity {

    @Override
    protected int getLayoutId() {
        return R.layout.activity_settings;
    }
    private Button btnSetTime;
    private Switch switchNotifications;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("settings", MODE_PRIVATE);

        btnSetTime = findViewById(R.id.btnSetTime);
        switchNotifications = findViewById(R.id.switchNotifications);

        // Восстанавливаем сохранённое состояние
        boolean enabled = prefs.getBoolean("notifications_enabled", false);
        int savedHour = prefs.getInt("alarm_hour", 9);
        int savedMinute = prefs.getInt("alarm_minute", 0);

        switchNotifications.setChecked(enabled);
        btnSetTime.setText("Время: " + String.format("%02d:%02d", savedHour, savedMinute));

        // Обработка кнопки выбора времени
        btnSetTime.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);

            TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                    (view, hourOfDay, minute1) -> setDailyAlarm(hourOfDay, minute1),
                    hour, minute, true);
            timePickerDialog.show();
        });

        // Обработка выключателя уведомлений
        switchNotifications.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    // На Android 13+ проверяем разрешение на уведомления
                    if (Build.VERSION.SDK_INT >= 33
                            && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                            != PackageManager.PERMISSION_GRANTED) {
                        requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 100);
                    }
                    prefs.edit().putBoolean("notifications_enabled", true).apply();
                    Toast.makeText(SettingsActivity.this,
                            "Напоминания включены. Не забудьте выбрать время.",
                            Toast.LENGTH_SHORT).show();
                } else {
                    prefs.edit().putBoolean("notifications_enabled", false).apply();

                    AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
                    Intent intent = new Intent(SettingsActivity.this, AlarmReceiver.class);
                    PendingIntent pendingIntent = PendingIntent.getBroadcast(
                            SettingsActivity.this, 0, intent,
                            PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);

                    if (pendingIntent != null && alarmManager != null) {
                        alarmManager.cancel(pendingIntent);
                    }
                    Toast.makeText(SettingsActivity.this,
                            "Напоминания отключены", Toast.LENGTH_SHORT).show();
                }
            }
        });

        Button btnManageEmotions = findViewById(R.id.btnManageEmotions);
        btnManageEmotions.setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, EmotionsActivity.class);
            startActivity(intent);
        });
    }

    private void setDailyAlarm(int hour, int minute) {
        prefs.edit()
                .putInt("alarm_hour", hour)
                .putInt("alarm_minute", minute)
                .putBoolean("notifications_enabled", true)
                .apply();

        btnSetTime.setText("Время: " + String.format("%02d:%02d", hour, minute));

        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);

        Intent intent = new Intent(this, AlarmReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);

        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        if (alarmManager != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                    && !alarmManager.canScheduleExactAlarms()) {
                Toast.makeText(this,
                        "Разрешите точные напоминания в настройках",
                        Toast.LENGTH_LONG).show();
                Intent intentSettings = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                intentSettings.setData(Uri.parse("package:" + getPackageName()));
                startActivity(intentSettings);
                return;
            }

            alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.getTimeInMillis(),
                    pendingIntent
            );
            Toast.makeText(this,
                    "Напоминание установлено на " + hour + ":" + String.format("%02d", minute),
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @androidx.annotation.NonNull String[] permissions,
                                           @androidx.annotation.NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 100) {
            boolean granted = grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED;

            if (!granted) {
                switchNotifications.setChecked(false);
                prefs.edit().putBoolean("notifications_enabled", false).apply();
                Toast.makeText(this,
                        "Без разрешения на уведомления напоминания не будут показываться",
                        Toast.LENGTH_LONG).show();
            }
        }
    }
}