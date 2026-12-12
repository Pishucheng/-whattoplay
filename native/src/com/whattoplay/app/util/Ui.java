package com.whattoplay.app.util;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.TextView;

import com.whattoplay.app.R;
import com.whattoplay.app.model.Faction;

public class Ui {

    public static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    public static GradientDrawable roundRect(int color, int radiusPx) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setColor(color);
        d.setCornerRadius(radiusPx);
        return d;
    }

    /** 阵营小标签，颜色跟阵营走 */
    public static TextView chip(Context c, Faction f, boolean small) {
        TextView t = new TextView(c);
        t.setText(f.label);
        t.setTextSize(small ? 11f : 13f);
        t.setTextColor(c.getColor(R.color.chipText));
        t.setBackground(roundRect(f.color(), dp(c, small ? 7f : 9f)));
        int px = dp(c, small ? 8f : 12f);
        int py = dp(c, small ? 3f : 6f);
        t.setPadding(px, py, px, py);
        t.setIncludeFontPadding(false);
        return t;
    }

    public static void haptic(View v) {
        try {
            v.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY);
        } catch (Exception ignored) {
        }
    }

    /** 按下缩小、松开回弹，和原版的手感一致 */
    public static void press(final View v) {
        v.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent e) {
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        view.animate().scaleX(0.97f).scaleY(0.97f)
                                .setDuration(90).setInterpolator(new DecelerateInterpolator()).start();
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        view.animate().scaleX(1f).scaleY(1f)
                                .setDuration(220).setInterpolator(new OvershootInterpolator(1.6f)).start();
                        break;
                }
                return false;
            }
        });
    }
}
