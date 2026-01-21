package com.yhj.titiadnode.utils;


import android.util.Log;

import androidx.annotation.NonNull;

import com.yhj.titiadnode.MyApplication;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class UnCeHandler implements Thread.UncaughtExceptionHandler {
    private static String logPath = null;//log日志存放路径

    @Override
    public void uncaughtException(@NonNull Thread t, @NonNull Throwable throwable) {

        if (logPath != null) {
            File file = new File(logPath);
            if (!file.exists()) {
                file.mkdirs();
            }
            try {
                String logName = "AppError" + getNowDay() + ".log";
                FileWriter fw = new FileWriter(logPath + File.separator
                        + logName, true);
                String model = android.os.Build.MODEL; //型号
                String brand = android.os.Build.BRAND; //品牌
                String release = android.os.Build.VERSION.RELEASE; //版本
                fw.write("设备型号：" + model + "\n");
                fw.write("设备品牌：" + brand + "\n");
                fw.write("设备系统版本：" + release + "\n");
                fw.write(getNowTime() + "错误原因：");
                // 错误信息
                StackTraceElement[] stackTrace = throwable.getStackTrace();
                fw.write(throwable.getMessage() + "\n");
                for (StackTraceElement aStackTrace : stackTrace) {
                    fw.write(aStackTrace.getFileName() + " CLASS:"
                            + aStackTrace.getClassName() + " METHOD:"
                            + aStackTrace.getMethodName() + " LINE:"
                            + aStackTrace.getLineNumber() + "\n");
                }
                fw.write("\n");
                fw.close();


                // 上传错误信息到服务器
                // uploadToServer();
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                }

               MyApplication.restartActivity();

            } catch (IOException e) {
                Log.e("crash handler", "执行保存App运行报错信息加载文件失败...", e.getCause());
            }
        }
        throwable.printStackTrace();
        android.os.Process.killProcess(android.os.Process.myPid());
    }

    public void setLogPath(String logPath) {
        UnCeHandler.logPath = logPath;
    }

    /**
     * 获取当前时间
     *
     * @return 当前时间
     */
    private static String getNowTime() {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date curDate = new Date(System.currentTimeMillis());//获取当前时间
        return formatter.format(curDate);
    }

    /**
     * 获取当前日期
     *
     * @return 当前日期
     */
    private static String getNowDay() {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        Date curDate = new Date(System.currentTimeMillis());//获取当前时间
        return formatter.format(curDate);
    }
}
