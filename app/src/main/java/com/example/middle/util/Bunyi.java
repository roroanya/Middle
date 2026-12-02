package com.example.middle.util;

import android.content.Context;
import android.media.MediaPlayer;
import android.media.RingtoneManager;

public final class Bunyi {
    private Bunyi() {}

    public static void putar(Context c) {
        MediaPlayer mp = MediaPlayer.create(c.getApplicationContext(),
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION));
        if (mp == null) return;
        mp.setOnCompletionListener(MediaPlayer::release);
        mp.start();
    }
}