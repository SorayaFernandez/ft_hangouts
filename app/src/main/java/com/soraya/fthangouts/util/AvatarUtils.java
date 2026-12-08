package com.soraya.fthangouts.util;

import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.util.TypedValue;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.soraya.fthangouts.R;
import com.soraya.fthangouts.data.Contact;

/**
 * Pinta el avatar de un contacto: su foto si la tiene,
 * o sus iniciales sobre un círculo de color si no.
 */
public final class AvatarUtils {

    private static final int[] AVATAR_COLORS = {
            0xFF7E57C2, 0xFFEC407A, 0xFF26A69A, 0xFFFF7043,
            0xFF42A5F5, 0xFF66BB6A, 0xFFFFA726, 0xFF5C6BC0
    };

    private AvatarUtils() {
    }

    /**
     * @param avatarRoot vista inflada desde view_avatar.xml
     * @param textSizeSp tamaño de las iniciales
     */
    public static void bind(View avatarRoot, Contact contact, float textSizeSp) {
        ImageView photo = avatarRoot.findViewById(R.id.avatar_photo);
        TextView initials = avatarRoot.findViewById(R.id.avatar_initials);

        // Recorta la imagen con la forma circular del fondo
        photo.setClipToOutline(true);

        Bitmap bitmap = PhotoStorage.load(contact.getPhotoPath());
        if (bitmap != null) {
            photo.setImageBitmap(bitmap);
            photo.setVisibility(View.VISIBLE);
            initials.setVisibility(View.GONE);
            return;
        }

        photo.setImageDrawable(null);
        photo.setVisibility(View.GONE);
        initials.setVisibility(View.VISIBLE);
        initials.setText(getInitials(contact));
        initials.setTextSize(TypedValue.COMPLEX_UNIT_SP, textSizeSp);
        initials.setBackgroundTintList(ColorStateList.valueOf(colorFor(contact.getDisplayName())));
    }

    static String getInitials(Contact contact) {
        String first = contact.getFirstName();
        String last = contact.getLastName();

        // Contactos creados a partir de un número desconocido
        if (first.isEmpty() || !Character.isLetter(first.charAt(0))) {
            return "#";
        }
        StringBuilder initials = new StringBuilder();
        initials.append(first.charAt(0));
        if (!last.isEmpty() && Character.isLetter(last.charAt(0))) {
            initials.append(last.charAt(0));
        }
        return initials.toString().toUpperCase();
    }

    // El mismo nombre siempre recibe el mismo color
    private static int colorFor(String key) {
        return AVATAR_COLORS[Math.floorMod(key.hashCode(), AVATAR_COLORS.length)];
    }
}
