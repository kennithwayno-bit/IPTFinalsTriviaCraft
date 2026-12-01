package com.triviacraft.app.utils;

import android.content.Context;
import android.widget.Toast;

public class PixelToast {

    public static void show(Context context, String message) {
        if (context == null || message == null) return;
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }
}
