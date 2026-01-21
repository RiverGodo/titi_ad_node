package com.yhj.titiadnode.service;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

import androidx.annotation.Nullable;

import com.yhj.titiadnode.AdNodeAppContext;

public class AdNodeContextService extends Service {

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        AdNodeAppContext.getInstance().start();
        return START_NOT_STICKY;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        AdNodeAppContext.getInstance().stop();
    }

}
