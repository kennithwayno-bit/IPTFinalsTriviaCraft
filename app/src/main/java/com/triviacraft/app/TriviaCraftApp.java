package com.triviacraft.app;

import android.app.Application;
import com.triviacraft.app.audio.PixelSoundEngine;

public class TriviaCraftApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        PixelSoundEngine.getInstance(this);
    }
}
