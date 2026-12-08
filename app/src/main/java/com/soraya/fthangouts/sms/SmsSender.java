package com.soraya.fthangouts.sms;

import android.content.Context;
import android.os.Build;
import android.telephony.SmsManager;

import java.util.ArrayList;

/**
 * Envía SMS. Los mensajes largos se trocean automáticamente.
 */
public final class SmsSender {

    private SmsSender() {
    }

    /** Devuelve true si el sistema ha aceptado el envío. */
    public static boolean send(Context context, String phone, String body) {
        try {
            SmsManager smsManager = getSmsManager(context);
            ArrayList<String> parts = smsManager.divideMessage(body);
            if (parts.size() > 1) {
                smsManager.sendMultipartTextMessage(phone, null, parts, null, null);
            } else {
                smsManager.sendTextMessage(phone, null, body, null, null);
            }
            return true;
        } catch (RuntimeException e) {
            // Sin SIM, sin permiso o número no válido
            return false;
        }
    }

    @SuppressWarnings("deprecation")
    private static SmsManager getSmsManager(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return context.getSystemService(SmsManager.class);
        }
        return SmsManager.getDefault();
    }
}
