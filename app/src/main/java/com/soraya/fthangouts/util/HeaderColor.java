package com.soraya.fthangouts.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

import com.soraya.fthangouts.R;

/**
 * Paleta de colores de la cabecera y preferencia guardada por el usuario.
 */
public final class HeaderColor {

    private static final String PREFS_NAME = "settings";
    private static final String KEY_HEADER_COLOR = "header_color";

    public static final int[] COLORS = {
            0xFF7E57C2, // morado
            0xFFFF7043, // coral
            0xFFEC407A, // rosa
            0xFF26A69A, // turquesa
            0xFF42A5F5, // azul
            0xFFFFA726, // naranja
            0xFF66BB6A, // verde
            0xFF5C6BC0  // índigo
    };

    public static final int[] NAMES = {
            R.string.color_purple,
            R.string.color_coral,
            R.string.color_pink,
            R.string.color_teal,
            R.string.color_blue,
            R.string.color_orange,
            R.string.color_green,
            R.string.color_indigo
    };

    private static final int DEFAULT_COLOR = COLORS[0];

    private HeaderColor() {
    }

    public static int get(Context context) {
        return prefs(context).getInt(KEY_HEADER_COLOR, DEFAULT_COLOR);
    }

    public static void set(Context context, int color) {
        prefs(context).edit().putInt(KEY_HEADER_COLOR, color).apply();
    }

    /** Versión más oscura del color, para la barra de estado. */
    public static int darken(int color) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        hsv[2] *= 0.8f;
        return Color.HSVToColor(hsv);
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
}
