package com.yhj.titiadnode.logic;


import android.os.Handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yhj.titiadnode.data.msg.adNodeToElevator.CloseDoorCommand;
import com.yhj.titiadnode.utils.DataUtils;
import com.yhj.titiadnode.data.msg.adNodeToElevator.BaseDevCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.BreakDownCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.HeartBeatCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.ElevatorHeldCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.OpenDoorCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.TargetFloorCommand;
import com.yhj.titiadnode.data.msg.adnodeToadHost.BreakDownEntity;
import com.yhj.titiadnode.data.msg.adnodeToadHost.ElevatorHeldEntity;
import com.yhj.titiadnode.network.Simulate.NettyServer.websocket.WebChannelsMap;
import com.yhj.titiadnode.network.Simulate.NettyServer.websocket.WebMessageManager;
import com.yhj.titiadnode.thread.TaskThreadPool;
import com.yhj.titiadnode.utils.Constants;
import com.yhj.titiadnode.utils.LogUtils;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import io.netty.channel.Channel;

public class SerialPortManager {
    private static final String TAG = "SerialPortManager";
    private static final byte EXECUTE_SUCCEED = 0;
    public static SerialPortManager instance;
    private String userId = "100";

    /**
     * 从下位机接收到的数据
     */
    private Queue<BaseDevCommand> inSerialMsgList = new ConcurrentLinkedQueue<>();
    /**
     * 从大厅广告机收到用户请求乘梯数据
     */
    private Queue<BaseDevCommand> outSerialMsgList = new ConcurrentLinkedQueue<>();
    private ElevatorManager mElevatorManager;
    private Handler mHandler;
    /**
     * 协议数据编号
     */
    private int mSerialNum;

    private SerialPortManager() {
        mElevatorManager = ElevatorManager.getInstance();
    }

    public static synchronized SerialPortManager getInstance() {
        if (instance == null) {
            instance = new SerialPortManager();
        }
        return instance;
    }

    public void setHandler(Handler handler) {
        this.mHandler = handler;

    }

    public synchronized int getSerialNum() {
        mSerialNum++;
        if (mSerialNum == 255) {
            mSerialNum = 0;
        }
        return mSerialNum;
    }

    public void receiveSerialData(BaseDevCommand baseDevCommand) {
        inSerialMsgList.add(baseDevCommand);
        //TODO 数据解析,串口未调通，暂时数据模拟


    }

    public void processMessage() {
        if (inSerialMsgList.size() > 0) {
            for (int i = 0; i < inSerialMsgList.size(); i++) {
                BaseDevCommand baseDevCommand = inSerialMsgList.poll();
                TaskThreadPool.getInstance().createPool().execute(() -> handlerSerialData(baseDevCommand));
            }
        }
    }

    public void flushMessage() {
        if (outSerialMsgList.size() > 0) {
            LogUtils.i(TAG, "flushMessage " + outSerialMsgList.size());
            for (int i = 0; i < outSerialMsgList.size(); i++) {
                BaseDevCommand baseDevCommand = outSerialMsgList.poll();
                TaskThreadPool.getInstance().createPool().execute(() -> {
                    byte commandType = baseDevCommand.getCommandType();
                    switch (commandType) {
                        case Constants.TARGET_FLOOR_COMMAND:
                            TargetFloorCommand targetFloorCommand = (TargetFloorCommand) baseDevCommand;
                            byte[] datas = targetFloorCommand.getTargetFloorValue();
                            LogUtils.i(TAG, "send getTargetFloorValue " + DataUtils.byteArrayToIntList(datas));
                            Channel channel = WebChannelsMap.get(userId);//关闭，并踢出原来的链接

                            if (channel != null) {
                                JSONObject jsonObject = new JSONObject();
                                jsonObject.put("cmdObject", JSON.toJSONString(targetFloorCommand));
                                LogUtils.i(TAG, "flushMessage == " + jsonObject.toJSONString());
                                WebMessageManager.getInstance().sendWebMessage(channel, jsonObject.toJSONString());
                            } else {
                                LogUtils.i(TAG, "channel == NULL");
                            }
                            break;

                        default:
                            break;
                    }
//                    if (serialData != null) {
//                        SerialPortHelper.getInstance().addCommands(serialData);
//                    }
                });
            }
        }
    }

    public void putSerialData(BaseDevCommand baseDevCommand) {
        outSerialMsgList.add(baseDevCommand);
    }

    private void handlerSerialData(BaseDevCommand BaseDevCommand) {
//        LogUtils.i(TAG, " handlerSerialData getCommandType " + BaseDevCommand.getCommandType());
        switch (BaseDevCommand.getCommandType()) {
            case Constants.HEART_BEAT_COMMAND:
                //心跳数据，更新电梯基本状态信息
                HeartBeatCommand heartBeatCommand = (HeartBeatCommand) BaseDevCommand;
                mElevatorManager.updateElevatorState(heartBeatCommand);
                sendUpdateElevatorMsg();
                break;

            case Constants.ELEVATOR_OPEN_DOOR:
                OpenDoorCommand openDoorCommand = (OpenDoorCommand) BaseDevCommand;
                byte currentFloor = openDoorCommand.getCurrentFloor();
                mElevatorManager.getElevator().elevatorOpenDoor(currentFloor);
                NettyDataManager.getInstance().handlerElevatorArrive(currentFloor);
                break;

            case Constants.TARGET_FLOOR_COMMAND:
                //已点亮的楼层确认,上发，进行存储，将结果返回主界面刷新UI
                TargetFloorCommand targetFloorCommand = (TargetFloorCommand) BaseDevCommand;
                mElevatorManager.getElevator().getElevatorInfo().updateLightedKey(targetFloorCommand.getTargetFloorValue());
                mElevatorManager.getElevator().updateLightenFloor(targetFloorCommand.getTargetFloorValue());
                sendUpdateElevatorMsg();
                break;
            case Constants.BREAK_DOWN_COMMAND:
                //故障，将结果上发大厅服务器
                BreakDownCommand breakDownCommand = (BreakDownCommand) BaseDevCommand;
                mElevatorManager.getElevator().getElevatorInfo().setBreakDownType(breakDownCommand.getBreakDownType());
                BreakDownEntity breakDown = new BreakDownEntity();
                breakDown.setBreakDownType(breakDownCommand.getBreakDownType());
                breakDown.setFloorNum((byte) ElevatorManager.getInstance().getFloorValue(breakDownCommand.getBreakDownFloor()));
                NettyDataManager.getInstance().putNettyDataOut(breakDown);
                break;
            case Constants.HOLD_ELEVATOR_COMMAND:
                //有被hold
                ElevatorHeldCommand elevatorHeldCommand = (ElevatorHeldCommand) BaseDevCommand;
                mElevatorManager.getElevator().getElevatorInfo().setHoldState(elevatorHeldCommand.getHoldState());
                ElevatorHeldEntity elevatorHeldEntity = new ElevatorHeldEntity();
                elevatorHeldEntity.setHoldState(elevatorHeldCommand.getHoldState());
                NettyDataManager.getInstance().putNettyDataOut(elevatorHeldEntity);
                break;
            case Constants.CLOSE_DOOR_COMMAND:
                //有被hold
                CloseDoorCommand closeDoorCommand = (CloseDoorCommand) BaseDevCommand;
                LogUtils.i(TAG, " handlerSerialData CLOSE_DOOR_COMMAND " + closeDoorCommand.getCloseDoorFloor());
                NettyDataManager.getInstance().startNewSchedule((byte) ElevatorManager.getInstance().getFloorValue(closeDoorCommand.getCloseDoorFloor()));
                break;


        }
        //下发确认指令
//        ConfirmCommand confirmCommand = new ConfirmCommand();
//        confirmCommand.setExecutingState(EXECUTE_SUCCEED);
//        putSerialData(confirmCommand);
    }

    private void sendUpdateElevatorMsg() {
        if (mHandler != null) {
            mHandler.sendEmptyMessage(Constants.TARGET_FLOOR_COMMAND);
        }
    }

}

