package com.soraya.fthangouts;

import android.app.Activity;
import android.app.Application;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import java.text.DateFormat;
import java.util.Date;

/**
 * Detecta cuándo la app pasa a segundo plano y cuándo vuelve.
 *
 * Se cuentan las actividades visibles: si llega a 0 la app se ha ido
 * a segundo plano (se guarda la hora) y al volver a 1 se muestra el Toast.
 */
public class HangoutsApp extends Application implements Application.ActivityLifecycleCallbacks {

    private static final String PREFS_NAME = "lifecycle";
    private static final String KEY_BACKGROUND_TIME = "background_time";
    private static final String KEY_PENDING_TOAST = "pending_toast";

    private int visibleActivities = 0;

    @Override
    public void onCreate() {
        super.onCreate();
        registerActivityLifecycleCallbacks(this);
    }

    @Override
    public void onActivityStarted(Activity activity) {
        visibleActivities++;
        if (visibleActivities == 1 && prefs().getBoolean(KEY_PENDING_TOAST, false)) {
            showBackgroundToast(activity);
        }
    }

    @Override
    public void onActivityStopped(Activity activity) {
        visibleActivities--;
        // Al girar la pantalla la actividad se para y se recrea: eso no es segundo plano
        if (visibleActivities == 0 && !activity.isChangingConfigurations()) {
            prefs().edit()
                    .putLong(KEY_BACKGROUND_TIME, System.currentTimeMillis())
                    .putBoolean(KEY_PENDING_TOAST, true)
                    .apply();
        }
    }

    private void showBackgroundToast(Activity activity) {
        long time = prefs().getLong(KEY_BACKGROUND_TIME, 0);
        prefs().edit().putBoolean(KEY_PENDING_TOAST, false).apply();

        String formatted = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.MEDIUM)
                .format(new Date(time));
        Toast.makeText(activity, getString(R.string.toast_last_background, formatted),
                Toast.LENGTH_LONG).show();
    }

    private SharedPreferences prefs() {
        return getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
    }

    @Override
    public void onActivityResumed(Activity activity) {
    }

    @Override
    public void onActivityPaused(Activity activity) {
    }

    @Override
    public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
    }
}
