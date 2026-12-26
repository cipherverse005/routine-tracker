package com.prem.routine;

import android.app.WallpaperManager;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.WindowManager;
import java.io.OutputStream;
import org.json.JSONArray;
import org.json.JSONObject;

/* loaded from: classes.dex */
public final class WallpaperMaker {
    private static final int COLS = 14;

    private WallpaperMaker() {
    }

    private static Bitmap render(Context context, String str) {
        float f;
        float f2;
        int i;
        int i2;
        Paint paint;
        Paint paint2;
        float f3;
        int i3;
        Canvas canvas;
        try {
            JSONObject jSONObject = new JSONObject(str);
            JSONArray optJSONArray = jSONObject.optJSONArray("days");
            int optInt = jSONObject.optInt("streak", 0);
            int optInt2 = jSONObject.optInt("best", 0);
            int optInt3 = jSONObject.optInt("todayIndex", -1);
            int parseColor = Color.parseColor(jSONObject.optString("color", "#F2C078"));
            int i4 = 1080;
            int i5 = 2340;
            try {
                Display defaultDisplay = ((WindowManager) context.getSystemService("window")).getDefaultDisplay();
                DisplayMetrics displayMetrics = new DisplayMetrics();
                defaultDisplay.getRealMetrics(displayMetrics);
                if (displayMetrics.widthPixels > 0 && displayMetrics.heightPixels > 0) {
                    i4 = displayMetrics.widthPixels;
                    i5 = displayMetrics.heightPixels;
                }
            } catch (Exception e) {
            }
            Bitmap createBitmap = Bitmap.createBitmap(i4, i5, Bitmap.Config.ARGB_8888);
            Canvas canvas2 = new Canvas(createBitmap);
            canvas2.drawColor(Color.parseColor("#0A0E13"));
            Paint paint3 = new Paint(1);
            float f4 = i4;
            float f5 = i5;
            paint3.setShader(new RadialGradient(f4 / 2.0f, f5 * 0.6f, f4 * 0.78f, new int[]{withAlpha(parseColor, 20), withAlpha(parseColor, 7), withAlpha(parseColor, 0)}, new float[]{0.0f, 0.5f, 1.0f}, Shader.TileMode.CLAMP));
            canvas2.drawRect(0.0f, 0.0f, f4, f5, paint3);
            int length = optJSONArray != null ? optJSONArray.length() : 365;
            float f6 = 0.756f * f4;
            float f7 = f6 / 19;
            float f8 = 1.57f * f7;
            float f9 = 0.28f * f7;
            float f10 = (f4 - f6) / 2.0f;
            float f11 = f5 * 0.254f;
            float ceil = (((int) Math.ceil(length / 20)) - 1) * f8;
            float f12 = (0.855f * f5) - f11;
            if (ceil > f12 && ceil > 0.0f) {
                float f13 = f12 / ceil;
                f9 *= Math.max(0.7f, f13);
                f = f8 * f13;
            } else {
                f = f8;
            }
            Paint paint4 = new Paint(1);
            paint4.setStyle(Paint.Style.FILL);
            Paint paint5 = new Paint(1);
            paint5.setStyle(Paint.Style.STROKE);
            paint5.setStrokeWidth(Math.max(1.4f, f9 * 0.22f));
            paint5.setColor(Color.parseColor("#2E3640"));
            int i6 = 0;
            while (i6 < length) {
                float f14 = f10 + ((i6 % 20) * f7);
                float f15 = f11 + ((i6 / 20) * f);
                if (optJSONArray != null) {
                    f2 = f;
                    i = optJSONArray.optInt(i6, 0);
                } else {
                    f2 = f;
                    i = 0;
                }
                JSONArray jSONArray = optJSONArray;
                if (i == 1) {
                    paint4.setColor(parseColor);
                    canvas2.drawCircle(f14, f15, f9, paint4);
                } else if (i == 2) {
                    paint4.setColor(withAlpha(parseColor, 110));
                    canvas2.drawCircle(f14, f15, f9, paint4);
                } else if (i == 3) {
                    paint4.setColor(Color.parseColor("#232A33"));
                    canvas2.drawCircle(f14, f15, f9, paint4);
                } else {
                    canvas2.drawCircle(f14, f15, f9, paint5);
                }
                if (i6 != optInt3) {
                    i2 = optInt3;
                    paint = paint5;
                    paint2 = paint4;
                    f3 = f9;
                    i3 = length;
                    canvas = canvas2;
                } else {
                    Paint paint6 = new Paint(1);
                    paint6.setStyle(Paint.Style.STROKE);
                    i2 = optInt3;
                    paint6.setStrokeWidth(Math.max(2.0f, 0.3f * f9));
                    paint6.setColor(parseColor);
                    paint6.setStrokeCap(Paint.Cap.ROUND);
                    float f16 = 1.5f * f9;
                    float f17 = f14 - f16;
                    float f18 = f15 - f16;
                    float f19 = f14 + f16;
                    float f20 = f16 + f15;
                    paint = paint5;
                    paint2 = paint4;
                    f3 = f9;
                    i3 = length;
                    canvas = canvas2;
                    canvas2.drawArc(f17, f18, f19, f20, -60.0f, 300.0f, false, paint6);
                }
                i6++;
                length = i3;
                f = f2;
                optJSONArray = jSONArray;
                optInt3 = i2;
                paint5 = paint;
                paint4 = paint2;
                f9 = f3;
                canvas2 = canvas;
            }
            Paint paint7 = new Paint(1);
            paint7.setTypeface(Typeface.create(Typeface.MONOSPACE, 0));
            paint7.setTextSize(0.03f * f4);
            paint7.setLetterSpacing(0.22f);
            paint7.setColor(Color.parseColor("#C3CCD6"));
            String str2 = "STREAK " + optInt + "  ·  BEST " + optInt2;
            canvas2.drawText(str2, (f4 - paint7.measureText(str2)) / 2.0f, f5 * 0.815f, paint7);
            return createBitmap;
        } catch (Exception e2) {
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Unreachable blocks removed: 1, instructions: 1 */
    public static String apply(Context context, String str) {
        boolean z;
        Bitmap render = render(context, str);
        if (render == null) {
            return "fail";
        }
        WallpaperManager wallpaperManager = WallpaperManager.getInstance(context);
        if (Build.VERSION.SDK_INT >= 24) {
            try {
                wallpaperManager.setBitmap(render, null, true, 2);
                z = true;
            } catch (Exception e) {
                z = false;
            }
            if (z && 0 != 0) {
                return "ok";
            }
            if (0 != 0) {
                return "home";
            }
            if (z) {
                return "lock";
            }
        } else {
            try {
                wallpaperManager.setBitmap(render);
                return "ok";
            } catch (Exception e2) {
            }
        }
        return "fail";
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String save(Context context, String str) {
        Bitmap render = render(context, str);
        return (render == null || saveUri(context, render) == null) ? "fail" : "saved";
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String share(Context context, String str) {
        Uri saveUri;
        Bitmap render = render(context, str);
        if (render == null || (saveUri = saveUri(context, render)) == null) {
            return "fail";
        }
        try {
            Intent intent = new Intent("android.intent.action.SEND");
            intent.setType("image/png");
            intent.putExtra("android.intent.extra.STREAM", saveUri);
            intent.addFlags(1);
            Intent createChooser = Intent.createChooser(intent, "Set as wallpaper");
            createChooser.addFlags(268435456);
            context.startActivity(createChooser);
            return "shared";
        } catch (Exception e) {
            return "fail";
        }
    }

    private static Uri saveUri(Context context, Bitmap bitmap) {
        String str = "routine-dots-" + System.currentTimeMillis() + ".png";
        try {
            ContentResolver contentResolver = context.getContentResolver();
            ContentValues contentValues = new ContentValues();
            contentValues.put("_display_name", str);
            contentValues.put("mime_type", "image/png");
            if (Build.VERSION.SDK_INT >= 29) {
                contentValues.put("relative_path", Environment.DIRECTORY_PICTURES + "/Routine");
            }
            Uri insert = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues);
            if (insert == null) {
                return null;
            }
            OutputStream openOutputStream = contentResolver.openOutputStream(insert);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, openOutputStream);
            if (openOutputStream != null) {
                openOutputStream.close();
            }
            return insert;
        } catch (Exception e) {
            return null;
        }
    }

    private static int withAlpha(int i, int i2) {
        return Color.argb(i2, Color.red(i), Color.green(i), Color.blue(i));
    }
}
