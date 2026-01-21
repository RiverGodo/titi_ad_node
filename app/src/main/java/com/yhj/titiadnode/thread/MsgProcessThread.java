package com.yhj.titiadnode.thread;


import com.yhj.titiadnode.AdNodeAppContext;
import com.yhj.titiadnode.utils.LogUtils;

public class MsgProcessThread extends Thread {
    private static final String TAG = "MsgProcessThread";
    private boolean threadRunningFlag = true;

    @Override
    public void run() {
        super.run();
        while (threadRunningFlag) {
            try {
                AdNodeAppContext.getInstance().getNettyDataManager().processMessage();
            } catch (Exception e) {
                LogUtils.e(TAG, "getNettyDataManager processMessage Exception " + e);
            }
            try {
                AdNodeAppContext.getInstance().getSerialPortManager().processMessage();
            } catch (Exception e) {
                LogUtils.e(TAG, "getSerialPortManager processMessage Exception " + e);

            }
            try {
                Thread.sleep(15);
            } catch (Exception e) {
            }
        }
        LogUtils.i(TAG, "MsgProcessThread end ");
    }

    public void stopThread() {
        LogUtils.i(TAG, "MsgProcessThread ");
        threadRunningFlag = false;
    }
}
