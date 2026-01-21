package com.yhj.titiadnode;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.Application;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import com.yhj.titiadnode.utils.DataUtils;
import com.yhj.titiadnode.utils.LogUtils;
import com.yhj.titiadnode.utils.UnCeHandler;
import com.yhj.titiadnode.views.MainActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class MyApplication extends Application {
    public static Context context;
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("YYYY_MM_dd_HH_mm");
    private static MyApplication instance;
    private static String deviceId;
    private static ArrayList<Activity> list = new ArrayList<>();

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        deviceId = DataUtils.getUniqueIdentificationCode();
        context = getApplicationContext();
        String logPath = getFilesDir().getAbsolutePath() + "/log";
        String logName = "AdNode_" + DATE_FORMAT.format(new Date()) + ".txt";
        UnCeHandler unCeHandler = new UnCeHandler();
        unCeHandler.setLogPath(logPath);
        LogUtils.getInstance()
//                .setUncaughtExceptionHandler(unCeHandler)
                .setLogPath(logPath)
                .setLogName(logName)
                .isOpen(true)
                .isSave(true)
                .initialize();
    }

    /**
     * 关闭Activity列表中的所有Activity
     */
    public static void finishActivity() {
        for (Activity activity : list) {
            if (null != activity) {
                activity.finish();
            }
        }
    }

    public void removeActivity(Activity a) {
        list.remove(a);
    }

    /**
     * 向Activity列表中添加Activity对象
     */
    public void addActivity(Activity a) {
        list.add(a);
    }

    // 获取Application
    public static Context getApplicationCtx() {
        return instance;
    }

    public static String getDeviceId() {
        return deviceId;
    }

    public static void restartActivity() {
        Intent intent = new Intent(getApplicationCtx(), MainActivity.class);
        PendingIntent restartIntent = PendingIntent.getActivity(
                getApplicationCtx(), 0, intent,
                PendingIntent.FLAG_CANCEL_CURRENT);
        //退出程序
        AlarmManager mgr = (AlarmManager) getApplicationCtx().getSystemService(Context.ALARM_SERVICE);
        mgr.set(AlarmManager.RTC, System.currentTimeMillis() + 1500,
                restartIntent); // 1秒钟后重启应用
        finishActivity();
    }
}
