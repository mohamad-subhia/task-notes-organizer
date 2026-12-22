package com.taskmanager.services;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;

public class SoundService {
    
    private static SoundService instance;
    private SoundPool soundPool;
    private int buttonSoundId;
    private Context context;
    private boolean isLoaded = false;
    
    private SoundService(Context context) {
        this.context = context.getApplicationContext();
        initSoundPool();
    }
    
    public static synchronized SoundService getInstance(Context context) {
        if (instance == null) {
            instance = new SoundService(context.getApplicationContext());
        }
        return instance;
    }
    
    private void initSoundPool() {
        AudioAttributes audioAttributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        
        soundPool = new SoundPool.Builder()
                .setMaxStreams(5)
                .setAudioAttributes(audioAttributes)
                .build();
        
        soundPool.setOnLoadCompleteListener((soundPool, sampleId, status) -> {
            isLoaded = (status == 0);
        });

        try {
            buttonSoundId = soundPool.load(context, 
                context.getResources().getIdentifier("button_sound", "raw", context.getPackageName()), 1);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void playButtonSound() {
        SettingsService settingsService = SettingsService.getInstance(context);
        if (settingsService.isSoundEnabled() && isLoaded && soundPool != null) {
            soundPool.play(buttonSoundId, 1.0f, 1.0f, 1, 0, 1.0f);
        }
    }

}