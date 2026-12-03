package com.prasanth.focustracker;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.webkit.JavascriptInterface;

/** Methods the web page can call as window.AndroidApp. */
public class Bridge {
    private static final String NOTIFY_PERMISSION = "android.permission.POST_NOTIFICATIONS";
    private final Activity activity;

    Bridge(Activity activity) {
        this.activity = activity;
    }

    @JavascriptInterface
    public void setReminder(String slot, int lead, boolean on, String title, String body) {
        SharedPreferences.Editor e = activity.getSharedPreferences(Reminder.PREFS, Context.MODE_PRIVATE).edit();
        e.putString("slot", slot == null ? "21:00" : slot);
        e.putInt("lead", lead);
        e.putBoolean("on", on);
        e.putString("title", title == null ? "Focus slot" : title);
        e.putString("body", body == null ? "" : body);
        e.apply();
        Reminder.schedule(activity);
    }

    @JavascriptInterface
    public void notifyNow(String title, String body) {
        Reminder.show(activity, title, body);
    }

    @JavascriptInterface
    public boolean canNotify() {
        if (Build.VERSION.SDK_INT >= 33
                && activity.checkSelfPermission(NOTIFY_PERMISSION) != PackageManager.PERMISSION_GRANTED) {
            return false;
        }
        NotificationManager nm = (NotificationManager) activity.getSystemService(Context.NOTIFICATION_SERVICE);
        return nm == null || nm.areNotificationsEnabled();
    }

    @JavascriptInterface
    public void askNotify() {
        activity.runOnUiThread(() -> {
            if (Build.VERSION.SDK_INT >= 33
                    && activity.checkSelfPermission(NOTIFY_PERMISSION) != PackageManager.PERMISSION_GRANTED
                    && !activity.shouldShowRequestPermissionRationale(NOTIFY_PERMISSION)
                    && !activity.getSharedPreferences(Reminder.PREFS, Context.MODE_PRIVATE).getBoolean("asked", false)) {
                activity.getSharedPreferences(Reminder.PREFS, Context.MODE_PRIVATE).edit().putBoolean("asked", true).apply();
                activity.requestPermissions(new String[]{NOTIFY_PERMISSION}, 7);
            } else if (Build.VERSION.SDK_INT >= 33
                    && activity.checkSelfPermission(NOTIFY_PERMISSION) != PackageManager.PERMISSION_GRANTED
                    && activity.shouldShowRequestPermissionRationale(NOTIFY_PERMISSION)) {
                activity.requestPermissions(new String[]{NOTIFY_PERMISSION}, 7);
            } else {
                openAppNotificationSettings();
            }
        });
    }

    @JavascriptInterface
    public boolean exactAllowed() {
        if (Build.VERSION.SDK_INT < 31) return true;
        AlarmManager am = (AlarmManager) activity.getSystemService(Context.ALARM_SERVICE);
        return am != null && am.canScheduleExactAlarms();
    }

    @JavascriptInterface
    public void openExact() {
        activity.runOnUiThread(() -> {
            if (Build.VERSION.SDK_INT >= 31) {
                try {
                    Intent i = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                    i.setData(Uri.parse("package:" + activity.getPackageName()));
                    activity.startActivity(i);
                } catch (Exception ignored) {
                }
            }
        });
    }

    private void openAppNotificationSettings() {
        try {
            Intent i = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
            i.putExtra(Settings.EXTRA_APP_PACKAGE, activity.getPackageName());
            activity.startActivity(i);
        } catch (Exception e) {
            try {
                Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                i.setData(Uri.parse("package:" + activity.getPackageName()));
                activity.startActivity(i);
            } catch (Exception ignored) {
            }
        }
    }
}
