package com.yhj.titiadnode.thread;


import com.yhj.titiadnode.AdNodeAppContext;
import com.yhj.titiadnode.utils.LogUtils;

public class SendMsgTread extends Thread {
    private static final String TAG = "SendTreadPool";
    private boolean threadRunningFlag = true;

    @Override
    public void run() {
        super.run();
        while (threadRunningFlag) {
            try {
                AdNodeAppContext.getInstance().getNettyDataManager().flushMessage();
            } catch (Exception e) {
                LogUtils.e(TAG, "getNettyDataManager flushMessage Exception " + e);
            }
            try {
                AdNodeAppContext.getInstance().getSerialPortManager().flushMessage();
            } catch (Exception e) {
                LogUtils.e(TAG, "getSerialPortManager flushMessage Exception " + e);
            }
            try {
                Thread.sleep(20);
            } catch (Exception e) {
            }
        }
        LogUtils.i(TAG, "SendMsgTread end ");
    }

    public void stopThread() {
        LogUtils.i(TAG, "ElevatorManager processMessage stopThread ");
        threadRunningFlag = false;
    }
}
