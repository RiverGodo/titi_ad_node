package com.yhj.titiadnode.utils;

import android.util.Log;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 作用： Android日志工具类  （支持打印重要日志，报错信息，到指定文件）
 */

public class LogUtils {

    private static boolean isOpen; //是否打印日志
    private static boolean isSave; //是否保存日志到文件
    private static String logPath = null;//log日志存放路径
    private static String logName = null;//日志文件名
    private static Thread.UncaughtExceptionHandler mHandler;
    private static LogUtils instance;

    public static LogUtils getInstance() {
        if (instance == null) {
            instance = new LogUtils();
        }
        return instance;
    }

    /**
     * 设置异常捕捉器
     *
     * @return LogCook
     */
    public LogUtils setUncaughtExceptionHandler(Thread.UncaughtExceptionHandler handler) {
        LogUtils.mHandler = handler;
        return this;
    }

    /**
     * 初始化异常奔溃信息监听
     */
    public void initialize() {
        Thread.setDefaultUncaughtExceptionHandler(mHandler);
    }

    /**
     * 是否开启输出日志功能
     *
     * @param isOpen isOpen
     * @return LogCook
     */
    public LogUtils isOpen(boolean isOpen) {
        LogUtils.isOpen = isOpen;
        return this;
    }

    /**
     * 是否保存日志到文件
     *
     * @param isSave isSave
     * @return LogCook
     */
    public LogUtils isSave(boolean isSave) {
        LogUtils.isSave = isSave;
        return this;
    }

    /**
     * 设置保存log的文件路径
     *
     * @param logPath 路径
     * @return LogCook
     */
    public LogUtils setLogPath(String logPath) {
        LogUtils.logPath = logPath;
        return this;
    }

    /**
     * 设置保存log的文件名称
     *
     * @param logName 文件名称  如：xxxx_xx_xx.log
     * @return LogCook
     */
    public LogUtils setLogName(String logName) {
        LogUtils.logName = logName;
        return this;
    }

    public static void v(String tag, String msg) {
        if (isOpen)
            Log.v(tag, msg);
        if (isSave)
            writeToFile(tag, msg);
    }

    public static void d(String tag, String msg) {
        if (isOpen)
            Log.d(tag, msg);
        if (isSave)
            writeToFile(tag, msg);
    }

    public static void i(String tag, String msg) {
        if (isOpen)
            Log.i(tag, msg);
        if (isSave)
            writeToFile(tag, msg);
    }

    public static void w(String tag, String msg) {
        if (isOpen)
            Log.w(tag, msg);
        if (isSave)
            writeToFile(tag, msg);
    }

    public static void e(String tag, String msg) {
        if (isOpen)
            Log.e(tag, msg);
        if (isSave)
            writeToFile(tag, msg);
    }

    public static void log(String log) {
        if (isOpen)
            Log.i("", log);
        if (isSave)
            writeToFile(log);
    }

    public static void f(String tag, String msg) {
        if (isSave) {
            writeToFile(tag, msg);
        }
    }


    /**
     * 将log信息写入文件中
     *
     * @param tag TAG
     * @param msg MSG
     */
    private static void writeToFile(String tag, String msg) {
        String info = tag + " " + msg;
        writeToFile(info);
    }

    /**
     * 将log信息写入文件中
     *
     * @param info info
     */
    private static void writeToFile(String info) {
        if (null == logPath) {
            return;
        }

        String log = getNowTime() + ":" + info + "\n";//log日志内容，可以自行定制
        //如果父路径不存在
        File dir = new File(logPath);
        if (!dir.exists()) {
            boolean mkdirs = dir.mkdirs();//创建父路径
            if (!mkdirs) {
                return;
            }
        }
        File file = new File(dir, logName);
        if (!file.exists()) {
            boolean mkFiles = false;//创建父路径
            try {
                mkFiles = file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
            if (!mkFiles) {
                return;
            }
        }

        FileWriter fw = null;
        try {
            fw = new FileWriter(logPath + File.separator
                    + logName, true);

            fw.write(log);
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (fw != null) {
                    fw.close();//关闭缓冲流
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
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
