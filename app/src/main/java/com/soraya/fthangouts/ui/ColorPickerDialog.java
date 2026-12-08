package com.soraya.fthangouts.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.soraya.fthangouts.R;
import com.soraya.fthangouts.util.HeaderColor;

/**
 * Diálogo con la paleta de colores disponibles para la cabecera.
 */
final class ColorPickerDialog {

    interface OnColorPickedListener {
        void onColorPicked(int color);
    }

    private ColorPickerDialog() {
    }

    static void show(Context context, int currentColor, OnColorPickedListener listener) {
        new AlertDialog.Builder(context)
                .setTitle(R.string.choose_color_title)
                .setAdapter(new ColorAdapter(context, currentColor),
                        (dialog, which) -> listener.onColorPicked(HeaderColor.COLORS[which]))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private static final class ColorAdapter extends BaseAdapter {

        private final LayoutInflater inflater;
        private final int currentColor;

        ColorAdapter(Context context, int currentColor) {
            this.inflater = LayoutInflater.from(context);
            this.currentColor = currentColor;
        }

        @Override
        public int getCount() {
            return HeaderColor.COLORS.length;
        }

        @Override
        public Object getItem(int position) {
            return HeaderColor.COLORS[position];
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View view = convertView != null
                    ? convertView
                    : inflater.inflate(R.layout.item_color, parent, false);

            int color = HeaderColor.COLORS[position];
            view.findViewById(R.id.color_swatch).setBackgroundTintList(ColorStateList.valueOf(color));
            ((TextView) view.findViewById(R.id.color_name)).setText(HeaderColor.NAMES[position]);

            ImageView check = view.findViewById(R.id.color_check);
            check.setVisibility(color == currentColor ? View.VISIBLE : View.INVISIBLE);
            check.setImageTintList(ColorStateList.valueOf(color));
            return view;
        }
    }
}
