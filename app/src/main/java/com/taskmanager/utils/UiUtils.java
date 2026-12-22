package com.taskmanager.utils;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.TextView;

/** Small helpers for the shared visual language: rounded surfaces and soft pills. */
public final class UiUtils {

    private UiUtils() { }

    public static float dp(View view, float value) {
        return value * view.getResources().getDisplayMetrics().density;
    }

    /** Solid rounded background in the given colour. */
    public static void rounded(View view, int color, float radiusDp) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(view, radiusDp));
        view.setBackground(shape);
    }

    /** Mixes the colour with white; amount 0 = colour, 1 = white. */
    public static int lighten(int color, float amount) {
        int r = Math.round(Color.red(color) + (255 - Color.red(color)) * amount);
        int g = Math.round(Color.green(color) + (255 - Color.green(color)) * amount);
        int b = Math.round(Color.blue(color) + (255 - Color.blue(color)) * amount);
        return Color.rgb(r, g, b);
    }

    /** Soft press feedback: the view shrinks slightly while touched. */
    @android.annotation.SuppressLint("ClickableViewAccessibility")
    public static void pressable(View view) {
        view.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case android.view.MotionEvent.ACTION_DOWN:
                    v.animate().scaleX(0.96f).scaleY(0.96f).setDuration(120).start();
                    break;
                case android.view.MotionEvent.ACTION_UP:
                case android.view.MotionEvent.ACTION_CANCEL:
                    v.animate().scaleX(1f).scaleY(1f).setDuration(180)
                            .setInterpolator(new android.view.animation.OvershootInterpolator(2f)).start();
                    break;
            }
            return false;
        });
    }

    /** Children slide up and fade in one after another. */
    public static void staggerIn(android.view.ViewGroup group) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            child.setAlpha(0f);
            child.setTranslationY(dp(child, 22));
            child.animate().alpha(1f).translationY(0f).setStartDelay(60L * i).setDuration(420)
                    .setInterpolator(new android.view.animation.DecelerateInterpolator(2f)).start();
        }
    }

    /** Counts a number up from zero. */
    public static void countUp(TextView view, int target, String suffix) {
        android.animation.ValueAnimator animator = android.animation.ValueAnimator.ofInt(0, target);
        animator.setDuration(900);
        animator.setInterpolator(new android.view.animation.DecelerateInterpolator(1.6f));
        animator.addUpdateListener(a -> view.setText(a.getAnimatedValue() + suffix));
        animator.start();
    }

    /** Pill with a light tint of the colour and the full colour as text. */
    public static void pill(TextView view, int color) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.argb(30, Color.red(color), Color.green(color), Color.blue(color)));
        shape.setCornerRadius(dp(view, 999));
        view.setBackground(shape);
        view.setTextColor(color);
    }
}
