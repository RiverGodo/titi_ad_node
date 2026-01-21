package com.yhj.serialportlib;

import android.util.Log;

/**
 * 串口读写线程
 */
public class SerialPortThreads {
    private static final String TAG = "SerialPortThreads";
    /**
     * 读写线程
     */
    private Thread readThread, writeThread;

    /**
     * 数据处理
     */
    private SerialPortDataHandle processingData;

    public SerialPortThreads(SerialPortDataHandle processingData) {
        this.processingData = processingData;
        readThread = new Thread(new ReadThread());
        readThread.start();
    }

    /**
     * 开启发送数据线程
     */
    public void startWriteThread() {
        if (writeThread == null) {
            writeThread = new Thread(new WriteThread());
            writeThread.start();
        }
    }

    /**
     * 数据读取线程
     */
    public class ReadThread implements Runnable {

        @Override
        public void run() {
            while (!readThread.isInterrupted()) {
                // 读取数据，暂定为512个byte数字
                byte[] bytes = SerialPortJNI.readPort(512);
                if (bytes != null) {
                    int revLength = bytes.length;
                    if (revLength > 0) {
                        processingData.processingRecData(bytes);
                    }
                }
            }
        }
    }

    /**
     * 数据写入线程
     */
    public class WriteThread implements Runnable {
        @Override
        public void run() {
            while (!writeThread.isInterrupted()) {
                processingData.writeData();
            }
        }
    }

    /**
     * 停止线程
     */
    public void stop() {
        Log.i(TAG ,  " stop--interrupt ");
        if (readThread != null) {
            readThread.interrupt();
        }
        if (writeThread != null) {
            writeThread.interrupt();
        }
    }
}
