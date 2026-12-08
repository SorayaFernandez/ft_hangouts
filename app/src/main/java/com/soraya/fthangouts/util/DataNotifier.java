package com.soraya.fthangouts.util;

import android.content.Context;
import android.content.Intent;

/**
 * Avisa a las pantallas abiertas de que los datos han cambiado
 * (por ejemplo, cuando llega un SMS nuevo).
 */
public final class DataNotifier {

    public static final String ACTION_DATA_CHANGED = "com.soraya.fthangouts.DATA_CHANGED";

    private DataNotifier() {
    }

    public static void notifyChanged(Context context) {
        Intent intent = new Intent(ACTION_DATA_CHANGED);
        // Solo lo recibe nuestra propia app
        intent.setPackage(context.getPackageName());
        context.sendBroadcast(intent);
    }
}
