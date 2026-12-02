package com.deapm.pasoavoz.data;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.UUID;

/** Guarda las fotos de las tarjetas (reducidas) en la memoria privada de la app. */
public final class ImageStore {

    private static final int MAX_SIDE = 512;

    private ImageStore() {}

    /** @return ruta del archivo guardado, o "" si falló. */
    public static String save(Context ctx, Uri uri) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream in = ctx.getContentResolver().openInputStream(uri)) {
                BitmapFactory.decodeStream(in, null, bounds);
            }
            int sample = 1;
            int biggest = Math.max(bounds.outWidth, bounds.outHeight);
            while (biggest / sample > MAX_SIDE * 2) sample *= 2;

            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            Bitmap bmp;
            try (InputStream in = ctx.getContentResolver().openInputStream(uri)) {
                bmp = BitmapFactory.decodeStream(in, null, opts);
            }
            if (bmp == null) return "";

            float scale = Math.min(1f, (float) MAX_SIDE / Math.max(bmp.getWidth(), bmp.getHeight()));
            if (scale < 1f) {
                bmp = Bitmap.createScaledBitmap(bmp,
                        Math.round(bmp.getWidth() * scale), Math.round(bmp.getHeight() * scale), true);
            }

            File dir = new File(ctx.getFilesDir(), "cards");
            dir.mkdirs();
            File file = new File(dir, UUID.randomUUID() + ".jpg");
            try (FileOutputStream out = new FileOutputStream(file)) {
                bmp.compress(Bitmap.CompressFormat.JPEG, 85, out);
            }
            return file.getAbsolutePath();
        } catch (Exception e) {
            return "";
        }
    }

    public static void delete(String path) {
        if (path != null && !path.isEmpty()) {
            new File(path).delete();
        }
    }
}
