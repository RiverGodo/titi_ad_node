package com.yhj.titiadnode.thread;


import com.yhj.titiadnode.AdNodeAppContext;
import com.yhj.titiadnode.utils.LogUtils;

public class MonitorThread extends Thread{
    private static final String TAG = "MonitorThread";

    @Override
    public void run() {
        super.run();
        try{
            AdNodeAppContext.getInstance().getNettyDataManager().CheckTimeOut();
        }
        catch (Exception e){
            LogUtils.e(TAG , "NettyClientManager CheckTimeOut Exception "+e);
        }
        try{
//            AdNodeAppContext.getInstance().getElevatorManager().CheckTimeOut();
        }
        catch (Exception e){
            LogUtils.e(TAG , "ElevatorManager CheckTimeOut Exception "+e);
        }
        try
        {
            Thread.sleep(1000);
        }
        catch (Exception e){}

    }

}
