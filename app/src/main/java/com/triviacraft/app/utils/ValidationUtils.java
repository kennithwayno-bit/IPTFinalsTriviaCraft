package com.triviacraft.app.utils;

import android.content.Context;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;

import com.triviacraft.app.audio.PixelSoundEngine;

public class ValidationUtils {

    public static boolean isValidEmail(String email) {
        if (TextUtils.isEmpty(email)) return false;
        return Patterns.EMAIL_ADDRESS.matcher(email).matches() && email.contains("@") && email.contains(".");
    }

    public static boolean isValidPassword(String password) {
        return !TextUtils.isEmpty(password) && password.length() >= 6;
    }

    public static boolean doPasswordsMatch(String p1, String p2) {
        if (p1 == null || p2 == null) return false;
        return p1.equals(p2);
    }

    public static void shakeView(Context context, View view) {
        if (view == null) return;
        Animation shake = new TranslateAnimation(0, 15, 0, 0);
        shake.setDuration(50);
        shake.setRepeatCount(5);
        shake.setRepeatMode(Animation.REVERSE);
        view.startAnimation(shake);

        if (context != null) {
            PixelSoundEngine.getInstance(context).playWrong();
        }
    }
}
