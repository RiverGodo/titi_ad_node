package com.yhj.titiadnode;

import android.os.Looper;

import com.alibaba.fastjson.JSON;
import com.yhj.titiadnode.data.msg.adNodeToElevator.ElevatorFloor;
import com.yhj.titiadnode.data.msg.adNodeToElevator.ElevatorJson;
import com.yhj.titiadnode.logic.ElevatorProxy;
import com.yhj.titiadnode.data.msg.adnodeToadHost.AdHostInfo;
import com.yhj.titiadnode.logic.ElevatorManager;
import com.yhj.titiadnode.logic.NettyDataManager;
import com.yhj.titiadnode.logic.SerialPortManager;
import com.yhj.titiadnode.logic.SerialPortProxy;
import com.yhj.titiadnode.network.Simulate.NettyListenerStart;
import com.yhj.titiadnode.network.ToHostClient.NettyClient;
import com.yhj.titiadnode.thread.MsgProcessThread;
import com.yhj.titiadnode.thread.SendMsgTread;
import com.yhj.titiadnode.thread.TaskThreadPool;
import com.yhj.titiadnode.utils.Constants;
import com.yhj.titiadnode.utils.LogUtils;
import com.yhj.titiadnode.utils.SharedPreferenceUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AdNodeAppContext {
    private static final String TAG = "AdNodeAppContext";
    private static AdNodeAppContext instance;
    private NettyDataManager nettyDataManager;
    private SerialPortManager serialPortManager;
    private SerialPortProxy serialPortProxy;
    private AdNodeConfig adNodeConfig = new AdNodeConfig();
    private ElevatorManager elevatorManager;
    private List<NettyClient> clientList;
    private MsgProcessThread msgProcessThread;
    private SendMsgTread sendMsgTread;
    public boolean mIsAppContextStart;

    private AdNodeAppContext() {

    }

    private void LoadConfig() {
        int adHostSize = (int) SharedPreferenceUtil.getInstance().get(MyApplication.context, Constants.AD_HOST_SIZE_KEY, 0);
        LogUtils.i(TAG, " LoadConfig adHostSize " + adHostSize);
        List<AdHostInfo> adHostInfos = new ArrayList<>();
        for (int i = 0; i < adHostSize; i++) {
            String adHostStr = (String) SharedPreferenceUtil.getInstance().get(MyApplication.context, Constants.AD_HOST_ID_KEY + i, "");
            AdHostInfo adHostInfo = JSON.parseObject(adHostStr, AdHostInfo.class);
            adHostInfos.add(adHostInfo);
        }
        adNodeConfig.adHostInfos = adHostInfos;
        String elevatorJson = (String) SharedPreferenceUtil.getInstance().get(MyApplication.context, Constants.ELEVATOR_STR_KEY, "");
        LogUtils.i(TAG, "LoadConfig  elevatorJson " + elevatorJson);
        if (!elevatorJson.equals("")) {
            ElevatorJson elevatorProxy = JSON.parseObject(elevatorJson, ElevatorJson.class);
            adNodeConfig.elevatorDevNum = elevatorProxy.getElevatorNum();
            adNodeConfig.mFloorList = elevatorProxy.getFloorList();
        }
    }

    public static synchronized AdNodeAppContext getInstance() {
        if (instance == null) {
            instance = new AdNodeAppContext();
        }
        return instance;
    }

    public void init() {
        //TODO 从配置信息中构建楼层数据
        nettyDataManager = NettyDataManager.getInstance();
        serialPortManager = SerialPortManager.getInstance();
        elevatorManager = ElevatorManager.getInstance();
        msgProcessThread = new MsgProcessThread();
        sendMsgTread = new SendMsgTread();
        elevatorManager.initElevatorFloor(adNodeConfig.mFloorList);
        elevatorManager.getElevator().setElevatorNum(adNodeConfig.elevatorDevNum);
        serialPortProxy = new SerialPortProxy();
        List<AdHostInfo> adHostInfoList = adNodeConfig.adHostInfos;
        clientList = new ArrayList<>();
        LogUtils.i(TAG, " init() adHostInfoList.size " + adHostInfoList.size());
        for (int i = 0; i < adHostInfoList.size(); i++) {
            NettyClient nettyClient = new NettyClient(adHostInfoList.get(i).getDeviceIP(), adHostInfoList.get(i).getNettyPort());
            clientList.add(nettyClient);
        }


    }

    public boolean isDebug = true;
    NettyListenerStart sim = new NettyListenerStart();

    public void start() {
        LoadConfig();
        init();
        LogUtils.i(TAG, " start  nettyClient size " + clientList.size());
        for (int i = 0; i < clientList.size(); i++) {
            NettyClient nettyClient = clientList.get(i);
            LogUtils.i(TAG, " nettyClient " + nettyClient.getHost() + " " + nettyClient.getPort());
            TaskThreadPool.getInstance().createPool().execute(() -> nettyClient.connectServer());
        }
        if (!isDebug) {
            TaskThreadPool.getInstance().createPool().execute(() -> {
                Looper.prepare();
                serialPortProxy.openSerialPort();
                Looper.loop();
            });
        }
        if (msgProcessThread == null) {
            msgProcessThread = new MsgProcessThread();
            sendMsgTread = new SendMsgTread();
        }
        msgProcessThread.start();
        sendMsgTread.start();
        if (isDebug) {
            sim.Start();
        }
        mIsAppContextStart = true;
    }

    public void stop() {
        sim.Stop();
        LogUtils.i(TAG, " AdNodeAppContext stop ");
        msgProcessThread.stopThread();
        sendMsgTread.stopThread();
        mIsAppContextStart = false;
        msgProcessThread = null;
        sendMsgTread = null;

    }

    public NettyDataManager getNettyDataManager() {
        return nettyDataManager;
    }

    public SerialPortManager getSerialPortManager() {
        return serialPortManager;
    }
}
