package com.iaemtary.wamoledblack;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class DeepDarkHook implements IXposedHookLoadPackage {

    private static final String PKG_WHATSAPP = "com.whatsapp";
    private static final String PKG_WHATSAPP_BUSINESS = "com.whatsapp.w4b";

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        if (!lpparam.packageName.equals(PKG_WHATSAPP)
                && !lpparam.packageName.equals(PKG_WHATSAPP_BUSINESS)) return;

        final int pureBlack = Color.parseColor("#000000");
        final int darkGrey = Color.parseColor("#151515"); // Premium dark grey for bubbles/menus

        // The master color modifier
        XC_MethodHook colorInterceptHook = new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                if (param.args[0] == null) return;
                param.args[0] = getModifiedColor((int) param.args[0], pureBlack, darkGrey);
            }
        };

        XC_MethodHook returnColorHook = new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                if (param.getResult() == null) return;
                param.setResult(getModifiedColor((int) param.getResult(), pureBlack, darkGrey));
            }
        };

        // THE MAIN SCREEN FIX: Force the root window background of every screen to be black
        XposedHelpers.findAndHookMethod(Activity.class, "onCreate", Bundle.class, new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                Activity activity = (Activity) param.thisObject;
                try {
                    activity.getWindow().setBackgroundDrawable(new ColorDrawable(pureBlack));
                } catch (Throwable ignored) {}
            }
        });

        try {
            // Hook standard UI drawing
            XposedHelpers.findAndHookMethod(Paint.class, "setColor", int.class, colorInterceptHook);
            XposedHelpers.findAndHookMethod(Canvas.class, "drawColor", int.class, colorInterceptHook);
            XposedHelpers.findAndHookMethod(View.class, "setBackgroundColor", int.class, colorInterceptHook);
            
            // Hook Drawables
            XposedHelpers.findAndHookMethod(ColorDrawable.class, "setColor", int.class, colorInterceptHook);
            XposedHelpers.findAndHookConstructor(ColorDrawable.class, int.class, colorInterceptHook);
            
            // Hook XML colors
            XposedHelpers.findAndHookMethod(TypedArray.class, "getColor", int.class, int.class, returnColorHook);
            XposedHelpers.findAndHookMethod(ColorStateList.class, "getDefaultColor", returnColorHook);
            XposedHelpers.findAndHookMethod(ColorStateList.class, "getColorForState", int[].class, int.class, returnColorHook);

            // Hook Chat Bubble Filters
            XposedHelpers.findAndHookConstructor(android.graphics.PorterDuffColorFilter.class, int.class, android.graphics.PorterDuff.Mode.class, colorInterceptHook);
            if (android.os.Build.VERSION.SDK_INT >= 29) {
                XposedHelpers.findAndHookConstructor(android.graphics.BlendModeColorFilter.class, int.class, android.graphics.BlendMode.class, colorInterceptHook);
            }

            installFabThemer();

            XposedBridge.log("WAmoledBlack: Precise UI Targeting Active!");
        } catch (Throwable t) {
            XposedBridge.log("WAmoledBlack Error: " + t.getMessage());
        }
    }

    private static final int FAB_BACKGROUND = Color.BLACK; // #000000
    private static final int FAB_ICON = Color.WHITE;       // #FFFFFF
    private static final int FAB_TAG = 0x7fff0b1a;
    private static final int FAB_LISTENER_TAG = 0x7fff0b1b;

    private void installFabThemer() {
        XposedHelpers.findAndHookMethod(View.class, "onAttachedToWindow", new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                final View v = (View) param.thisObject;
                if (!v.isClickable()) return;
                v.post(new Runnable() {
                    @Override
                    public void run() {
                        themeFab(v);
                    }
                });
            }
        });
    }

    private void themeFab(final View v) {
        try {
            float d = v.getResources().getDisplayMetrics().density;
            int w = v.getWidth();
            int h = v.getHeight();
            boolean fabClass = isFabClass(v.getClass());
            boolean fabSized = w >= 44 * d && w <= 88 * d && h >= 44 * d && h <= 88 * d;

            if (!fabClass && !fabSized) return;
            if (!fabClass && !(v instanceof ImageView)) return;
            if (!fabClass && !isLightOrNeedsTheme(v)) return;

            applyFabColors(v);
            v.setTag(FAB_TAG, Boolean.TRUE);

            if (!Boolean.TRUE.equals(v.getTag(FAB_LISTENER_TAG))) {
                v.setTag(FAB_LISTENER_TAG, Boolean.TRUE);
                v.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
                    @Override
                    public boolean onPreDraw() {
                        try {
                            if (Boolean.TRUE.equals(v.getTag(FAB_TAG))) {
                                applyFabColors(v);
                            }
                        } catch (Throwable ignored) {}
                        return true;
                    }
                });
            }
        } catch (Throwable ignored) {}
    }

    private void applyFabColors(View v) {
        ColorStateList bgTint = ColorStateList.valueOf(FAB_BACKGROUND);
        ColorStateList iconTint = ColorStateList.valueOf(FAB_ICON);

        v.setBackgroundTintList(bgTint);
        v.setBackgroundTintMode(PorterDuff.Mode.SRC_IN);
        tintDrawable(v.getBackground(), FAB_BACKGROUND);

        Drawable fg = v.getForeground();
        if (fg != null) {
            Drawable mutatedFg = fg.mutate();
            if (mutatedFg instanceof GradientDrawable) {
                ((GradientDrawable) mutatedFg).setStroke(0, Color.TRANSPARENT);
            }
        }

        if (v instanceof ImageView) {
            ImageView iv = (ImageView) v;
            iv.setImageTintList(iconTint);
            iv.setImageTintMode(PorterDuff.Mode.SRC_IN);
            tintDrawable(iv.getDrawable(), FAB_ICON);
        } else if (v instanceof ViewGroup) {
            tintChildImages((ViewGroup) v, iconTint);
        }
    }

    private void tintChildImages(ViewGroup group, ColorStateList iconTint) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof ImageView) {
                ImageView iv = (ImageView) child;
                iv.setImageTintList(iconTint);
                iv.setImageTintMode(PorterDuff.Mode.SRC_IN);
                tintDrawable(iv.getDrawable(), FAB_ICON);
            } else if (child instanceof ViewGroup) {
                tintChildImages((ViewGroup) child, iconTint);
            }
        }
    }

    private void tintDrawable(Drawable d, int color) {
        if (d == null) return;
        Drawable mutated = d.mutate();
        if (mutated instanceof LayerDrawable) {
            LayerDrawable layer = (LayerDrawable) mutated;
            for (int i = 0; i < layer.getNumberOfLayers(); i++) {
                tintDrawable(layer.getDrawable(i), color);
            }
        } else if (mutated instanceof GradientDrawable) {
            ((GradientDrawable) mutated).setColor(color);
        } else {
            mutated.setTintList(ColorStateList.valueOf(color));
            mutated.setTintMode(PorterDuff.Mode.SRC_IN);
        }
    }

    private static boolean isFabClass(Class<?> c) {
        while (c != null && c != View.class) {
            String name = c.getName();
            if (name.contains("FloatingActionButton") || name.contains("WDSFab")) return true;
            c = c.getSuperclass();
        }
        return false;
    }

    private static boolean isLightOrNeedsTheme(View v) {
        if (Boolean.TRUE.equals(v.getTag(FAB_TAG))) return true;
        ColorStateList tint = v.getBackgroundTintList();
        if (tint == null) return false;
        int color = tint.getDefaultColor();
        if (Color.alpha(color) < 200) return false;
        double lum = (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) / 255.0;
        return lum > 0.5;
    }

    private int getModifiedColor(int originalColor, int pureBlack, int darkGrey) {
        int a = Color.alpha(originalColor);
        if (a == 0) return originalColor; // Ignore transparent pixels entirely

        int r = Color.red(originalColor);
        int g = Color.green(originalColor);
        int b = Color.blue(originalColor);

        // 1. Deep Backgrounds (#0b141a, #111b21) -> Turn Pure Black
        if (r >= 5 && r <= 25 && g >= 15 && g <= 35 && b >= 20 && b <= 40) {
            return (originalColor & 0xFF000000) | (pureBlack & 0x00FFFFFF);
        }
        
        // 2. Menus, App Bars, Nav Bars, Incoming Bubbles (#182229, #202c33, #233138) -> Turn Dark Grey
        if (r >= 20 && r <= 45 && g >= 30 && g <= 55 && b >= 35 && b <= 65) {
            return (originalColor & 0xFF000000) | (darkGrey & 0x00FFFFFF);
        }

        // 3. Outgoing Bubble (#005c4b) -> Turn Dark Grey
        if (r <= 20 && g >= 70 && g <= 110 && b >= 60 && b <= 90) {
            return (originalColor & 0xFF000000) | (darkGrey & 0x00FFFFFF);
        }

        return originalColor; // Leave all other colors (like green text/icons) alone
    }
}
