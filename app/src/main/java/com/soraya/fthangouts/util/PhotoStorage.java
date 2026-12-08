package com.soraya.fthangouts.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.util.LruCache;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Copia las fotos de perfil a la memoria interna de la app, reducidas,
 * para no depender de la galería y no gastar memoria de más.
 */
public final class PhotoStorage {

    private static final String PHOTO_DIR = "photos";
    private static final int MAX_SIZE_PX = 512;
    private static final int JPEG_QUALITY = 85;
    private static final int CACHE_SIZE_BYTES = 4 * 1024 * 1024;

    // Pequeña caché para no decodificar la misma foto cada vez que se pinta la lista
    private static final LruCache<String, Bitmap> CACHE = new LruCache<String, Bitmap>(CACHE_SIZE_BYTES) {
        @Override
        protected int sizeOf(String key, Bitmap value) {
            return value.getByteCount();
        }
    };

    private PhotoStorage() {
    }

    /** Guarda la imagen elegida y devuelve la ruta del archivo creado. */
    public static String saveFromUri(Context context, Uri uri) throws IOException {
        // 1. Solo se leen las dimensiones para calcular cuánto reducir
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream in = open(context, uri)) {
            BitmapFactory.decodeStream(in, null, bounds);
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            throw new IOException("Formato de imagen no soportado");
        }

        // 2. Se decodifica ya reducida
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight);
        Bitmap bitmap;
        try (InputStream in = open(context, uri)) {
            bitmap = BitmapFactory.decodeStream(in, null, options);
        }
        if (bitmap == null) {
            throw new IOException("No se pudo leer la imagen");
        }

        bitmap = scaleDown(rotateIfNeeded(context, uri, bitmap));

        File dir = new File(context.getFilesDir(), PHOTO_DIR);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("No se pudo crear la carpeta de fotos");
        }
        File file = new File(dir, "contact_" + System.currentTimeMillis() + ".jpg");
        try (FileOutputStream out = new FileOutputStream(file)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out);
        }
        return file.getAbsolutePath();
    }

    /** Devuelve la foto o null si la ruta está vacía o el archivo no existe. */
    public static Bitmap load(String path) {
        if (path == null || path.isEmpty()) {
            return null;
        }
        Bitmap cached = CACHE.get(path);
        if (cached != null) {
            return cached;
        }
        Bitmap bitmap = BitmapFactory.decodeFile(path);
        if (bitmap != null) {
            CACHE.put(path, bitmap);
        }
        return bitmap;
    }

    public static void delete(String path) {
        if (path == null || path.isEmpty()) {
            return;
        }
        CACHE.remove(path);
        File file = new File(path);
        if (file.exists()) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }

    private static InputStream open(Context context, Uri uri) throws IOException {
        InputStream in = context.getContentResolver().openInputStream(uri);
        if (in == null) {
            throw new IOException("No se pudo abrir la imagen");
        }
        return in;
    }

    private static int sampleSize(int width, int height) {
        int sample = 1;
        while (width / (sample * 2) >= MAX_SIZE_PX && height / (sample * 2) >= MAX_SIZE_PX) {
            sample *= 2;
        }
        return sample;
    }

    private static Bitmap scaleDown(Bitmap bitmap) {
        int biggest = Math.max(bitmap.getWidth(), bitmap.getHeight());
        if (biggest <= MAX_SIZE_PX) {
            return bitmap;
        }
        float ratio = (float) MAX_SIZE_PX / biggest;
        return Bitmap.createScaledBitmap(bitmap,
                Math.round(bitmap.getWidth() * ratio),
                Math.round(bitmap.getHeight() * ratio), true);
    }

    // Las fotos de la cámara guardan su orientación en los datos EXIF
    private static Bitmap rotateIfNeeded(Context context, Uri uri, Bitmap bitmap) {
        int degrees;
        try (InputStream in = open(context, uri)) {
            int orientation = new ExifInterface(in).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            switch (orientation) {
                case ExifInterface.ORIENTATION_ROTATE_90:
                    degrees = 90;
                    break;
                case ExifInterface.ORIENTATION_ROTATE_180:
                    degrees = 180;
                    break;
                case ExifInterface.ORIENTATION_ROTATE_270:
                    degrees = 270;
                    break;
                default:
                    return bitmap;
            }
        } catch (IOException e) {
            return bitmap;
        }
        Matrix matrix = new Matrix();
        matrix.postRotate(degrees);
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
    }
}
