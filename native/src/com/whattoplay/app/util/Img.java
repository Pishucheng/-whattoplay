package com.whattoplay.app.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.util.Base64;
import android.widget.ImageView;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/**
 * 配图的读取、落地与导出。
 * 内置图放在 res/drawable-nodpi/pN.jpg（PNG 名 pNt.jpg 是缩略图）。
 */
public class Img {

    public static int resId(Context c, String img, boolean thumb) {
        if (img == null || !img.startsWith("res:")) return 0;
        String name = img.substring(4);
        if (thumb) name = name + "t";
        return c.getResources().getIdentifier(name, "drawable", c.getPackageName());
    }

    /** 列表、卡片里的图：解到指定宽度后切圆角 */
    public static void load(ImageView iv, String img, boolean thumb, int reqWidth) {
        Context c = iv.getContext();
        if (img == null || img.length() == 0) {
            iv.setVisibility(ImageView.GONE);
            return;
        }
        Bitmap bm = null;
        int rid = resId(c, img, thumb);
        if (rid != 0) {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeResource(c.getResources(), rid, o);
            o.inSampleSize = sample(o.outWidth, reqWidth);
            o.inJustDecodeBounds = false;
            try {
                bm = BitmapFactory.decodeResource(c.getResources(), rid, o);
            } catch (OutOfMemoryError ignored) {
            }
        } else {
            bm = bitmap(c, img, reqWidth);
        }
        if (bm == null) {
            iv.setVisibility(ImageView.GONE);
            return;
        }
        iv.setVisibility(ImageView.VISIBLE);
        iv.setImageBitmap(round(bm, Ui.dp(c, 12)));
    }

    /** 圆角裁剪，给缩略图用 */
    public static Bitmap round(Bitmap src, int radius) {
        try {
            int w = src.getWidth();
            int h = src.getHeight();
            Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(out);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(0xFFFFFFFF);
            canvas.drawRoundRect(new RectF(0, 0, w, h), radius, radius, p);
            p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
            canvas.drawBitmap(src, 0, 0, p);
            return out;
        } catch (Exception e) {
            return src;
        }
    }

    public static Bitmap bitmap(Context c, String img, int reqWidth) {
        if (img == null || img.length() == 0) return null;
        if (img.startsWith("res:")) {
            int rid = resId(c, img, false);
            if (rid == 0) return null;
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeResource(c.getResources(), rid, o);
            o.inSampleSize = sample(o.outWidth, reqWidth);
            o.inJustDecodeBounds = false;
            return BitmapFactory.decodeResource(c.getResources(), rid, o);
        }
        if (img.startsWith("data:")) {
            try {
                byte[] bytes = Base64.decode(img.substring(img.indexOf(',') + 1), Base64.DEFAULT);
                return decode(bytes, reqWidth);
            } catch (Exception e) {
                return null;
            }
        }
        String path = img.startsWith("file:") ? img.substring(5) : img;
        File f = new File(path);
        if (!f.exists()) return null;
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, o);
        o.inSampleSize = sample(o.outWidth, reqWidth);
        o.inJustDecodeBounds = false;
        try {
            return BitmapFactory.decodeFile(path, o);
        } catch (OutOfMemoryError e) {
            return null;
        }
    }

    private static Bitmap decode(byte[] data, int reqWidth) {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(data, 0, data.length, o);
        o.inSampleSize = sample(o.outWidth, reqWidth);
        o.inJustDecodeBounds = false;
        return BitmapFactory.decodeByteArray(data, 0, data.length, o);
    }

    private static int sample(int w, int reqWidth) {
        if (reqWidth <= 0 || w <= 0) return 1;
        int s = 1;
        while (w / s > reqWidth * 2 && s < 16) s *= 2;
        return s;
    }

    /** 把 dataURL 存成本地文件，返回 "file:/..."；失败返回空串 */
    public static String saveDataUrl(Context c, String dataUrl) {
        try {
            int comma = dataUrl.indexOf(',');
            if (comma < 0) return "";
            byte[] bytes = Base64.decode(dataUrl.substring(comma + 1), Base64.DEFAULT);
            String name = "img_" + System.currentTimeMillis() + "_" + (int) (Math.random() * 10000) + ".jpg";
            File f = new File(c.getFilesDir(), name);
            FileOutputStream out = new FileOutputStream(f);
            out.write(bytes);
            out.close();
            return "file:" + f.getAbsolutePath();
        } catch (Exception e) {
            return "";
        }
    }

    /** 从相册选的图，读进来压缩后存本地，返回 "file:/..." */
    public static String saveStream(Context c, InputStream in, int maxSide) {
        try {
            Bitmap bm = BitmapFactory.decodeStream(in);
            if (bm == null) return "";
            int w = bm.getWidth();
            int h = bm.getHeight();
            int longest = Math.max(w, h);
            if (longest > maxSide) {
                float k = maxSide / (float) longest;
                bm = Bitmap.createScaledBitmap(bm, Math.round(w * k), Math.round(h * k), true);
            }
            String name = "img_" + System.currentTimeMillis() + ".jpg";
            File f = new File(c.getFilesDir(), name);
            FileOutputStream out = new FileOutputStream(f);
            bm.compress(Bitmap.CompressFormat.JPEG, 86, out);
            out.close();
            if (bm.getWidth() != w) bm.recycle();
            return "file:" + f.getAbsolutePath();
        } catch (Exception e) {
            return "";
        } catch (OutOfMemoryError e) {
            return "";
        }
    }

    /** 导出用：内置图转回 "img/pN.jpg"，用户图压成 dataURL，和网页版的备份格式一致 */
    public static String toExport(Context c, String img) {
        if (img == null || img.length() == 0) return "";
        if (img.startsWith("res:")) return "img/" + img.substring(4) + ".jpg";
        Bitmap bm = bitmap(c, img, 1400);
        if (bm == null) return "";
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        bm.compress(Bitmap.CompressFormat.JPEG, 85, bos);
        String b64 = Base64.encodeToString(bos.toByteArray(), Base64.NO_WRAP);
        return "data:image/jpeg;base64," + b64;
    }

    /** 导入用：把备份里的 img 字段换成 App 内部的表示 */
    public static String normalizeIncoming(Context c, String img) {
        if (img == null || img.length() == 0) return "";
        if (img.startsWith("img/p")) {
            String n = img.substring(5);
            int dot = n.indexOf('.');
            if (dot > 0) n = n.substring(0, dot);
            return "res:" + n;
        }
        if (img.startsWith("data:")) return saveDataUrl(c, img);
        if (img.startsWith("file:")) {
            File f = new File(img.substring(5));
            return f.exists() ? img : "";
        }
        return "";
    }
}
