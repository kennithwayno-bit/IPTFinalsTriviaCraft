package com.triviacraft.app.audio;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PixelSoundEngine {

    private static PixelSoundEngine instance;

    private static final int SAMPLE_RATE = 22050;
    private boolean sfxEnabled = true;

    private final ExecutorService executor = Executors.newCachedThreadPool();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private PixelSoundEngine(Context context) {
        // Singleton initialization
    }

    public static synchronized PixelSoundEngine getInstance(Context context) {
        if (instance == null) {
            instance = new PixelSoundEngine(context.getApplicationContext());
        }
        return instance;
    }

    public void setSfxEnabled(boolean enabled) {
        this.sfxEnabled = enabled;
    }

    public boolean isSfxEnabled() {
        return sfxEnabled;
    }

    // --- Sound Effects Generation ---

    public void playClick() {
        if (!sfxEnabled) return;
        executor.execute(() -> playTone(440, 0.05f, 0.5f, WaveType.SQUARE));
    }

    public void playBack() {
        if (!sfxEnabled) return;
        executor.execute(() -> playSweep(330, 220, 0.07f, 0.5f));
    }

    public void playToggle() {
        if (!sfxEnabled) return;
        executor.execute(() -> playTone(587, 0.06f, 0.5f, WaveType.SQUARE));
    }

    public void playCorrect() {
        if (!sfxEnabled) return;
        executor.execute(() -> {
            playTone(523, 0.08f, 0.6f, WaveType.SQUARE);
            playTone(659, 0.08f, 0.6f, WaveType.SQUARE);
            playTone(784, 0.15f, 0.7f, WaveType.SQUARE);
        });
    }

    public void playWrong() {
        if (!sfxEnabled) return;
        executor.execute(() -> {
            playTone(220, 0.12f, 0.6f, WaveType.SAWTOOTH);
            playTone(164, 0.20f, 0.6f, WaveType.SAWTOOTH);
        });
    }

    public void playTick() {
        if (!sfxEnabled) return;
        executor.execute(() -> playTone(880, 0.03f, 0.3f, WaveType.SQUARE));
    }

    public void playHint() {
        if (!sfxEnabled) return;
        executor.execute(() -> playSweep(440, 880, 0.12f, 0.5f));
    }

    public void playCoin() {
        if (!sfxEnabled) return;
        executor.execute(() -> {
            playTone(987, 0.07f, 0.6f, WaveType.SQUARE);
            playTone(1318, 0.18f, 0.7f, WaveType.SQUARE);
        });
    }

    public void playChirp() {
        if (!sfxEnabled) return;
        executor.execute(() -> playSweep(700, 1400, 0.08f, 0.4f));
    }

    public void playDelete() {
        if (!sfxEnabled) return;
        executor.execute(() -> playSweep(400, 150, 0.15f, 0.6f));
    }

    public void playVictory() {
        if (!sfxEnabled) return;
        executor.execute(() -> {
            int[] notes = {523, 659, 784, 1046};
            for (int note : notes) {
                playTone(note, 0.10f, 0.7f, WaveType.SQUARE);
            }
        });
    }

    public void playLevelUp() {
        if (!sfxEnabled) return;
        executor.execute(() -> {
            int[] notes = {440, 554, 659, 880, 1108};
            for (int note : notes) {
                playTone(note, 0.08f, 0.7f, WaveType.SQUARE);
            }
        });
    }

    // --- AudioTrack synthesis logic ---

    enum WaveType { SQUARE, TRIANGLE, SAWTOOTH, NOISE }

    private void playTone(float freqHz, float durationSec, float volume, WaveType type) {
        int numSamples = (int) (durationSec * SAMPLE_RATE);
        short[] sample = new short[numSamples];

        for (int i = 0; i < numSamples; i++) {
            float t = (float) i / SAMPLE_RATE;
            float wave = 0f;
            switch (type) {
                case SQUARE:
                    wave = Math.sin(2 * Math.PI * freqHz * t) >= 0 ? 1.0f : -1.0f;
                    break;
                case TRIANGLE:
                    wave = (float) (2.0 * Math.asin(Math.sin(2 * Math.PI * freqHz * t)) / Math.PI);
                    break;
                case SAWTOOTH:
                    wave = (float) (2.0 * (t * freqHz - Math.floor(t * freqHz + 0.5)));
                    break;
                case NOISE:
                    wave = (float) (Math.random() * 2.0 - 1.0);
                    break;
            }
            float envelope = 1.0f - ((float) i / numSamples);
            sample[i] = (short) (wave * envelope * volume * Short.MAX_VALUE);
        }

        try {
            AudioTrack track = createAudioTrack(numSamples);
            track.write(sample, 0, numSamples);
            track.play();
            mainHandler.postDelayed(track::release, (long) (durationSec * 1000) + 100);
        } catch (Exception ignored) {}
    }

    private void playSweep(float startFreq, float endFreq, float durationSec, float volume) {
        int numSamples = (int) (durationSec * SAMPLE_RATE);
        short[] sample = new short[numSamples];

        for (int i = 0; i < numSamples; i++) {
            float progress = (float) i / numSamples;
            float currentFreq = startFreq + (endFreq - startFreq) * progress;
            float t = (float) i / SAMPLE_RATE;
            float wave = Math.sin(2 * Math.PI * currentFreq * t) >= 0 ? 1.0f : -1.0f;
            float envelope = 1.0f - progress;
            sample[i] = (short) (wave * envelope * volume * Short.MAX_VALUE);
        }

        try {
            AudioTrack track = createAudioTrack(numSamples);
            track.write(sample, 0, numSamples);
            track.play();
            mainHandler.postDelayed(track::release, (long) (durationSec * 1000) + 100);
        } catch (Exception ignored) {}
    }

    private AudioTrack createAudioTrack(int bufferSize) {
        return new AudioTrack.Builder()
                .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build())
                .setAudioFormat(new AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build())
                .setBufferSizeInBytes(bufferSize * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build();
    }
}
