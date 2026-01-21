package com.yhj.titiadnode.service;

import android.app.IntentService;
import android.content.Intent;
import android.util.Log;

import androidx.annotation.Nullable;

public class AlarmService extends IntentService {
    public AlarmService() {
        super("");
    }

    /**
     * Creates an IntentService.  Invoked by your subclass's constructor.
     *
     * @param name Used to name the worker thread, important only for debugging.
     */
    public AlarmService(String name) {
        super(name);
    }

    @Override
    protected void onHandleIntent(@Nullable Intent intent) {
         //执行日志文件上传 上传完后设备重启
        Log.i("AlarmService ","onHandleIntent ");

    }
}
