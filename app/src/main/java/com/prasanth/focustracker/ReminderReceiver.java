package com.prasanth.focustracker;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

public class ReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        SharedPreferences p = context.getSharedPreferences(Reminder.PREFS, Context.MODE_PRIVATE);
        if (p.getBoolean("on", true)) {
            Reminder.show(context, p.getString("title", "Focus slot soon"), p.getString("body", "Time to focus"));
        }
        Reminder.schedule(context);
    }
}
