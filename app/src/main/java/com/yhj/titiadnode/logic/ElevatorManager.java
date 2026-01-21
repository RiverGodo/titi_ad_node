package com.yhj.titiadnode.logic;

import android.os.Handler;

import com.yhj.titiadnode.data.msg.adNodeToElevator.ElevatorFloor;
import com.yhj.titiadnode.data.msg.adNodeToElevator.ElevatorInfo;
import com.yhj.titiadnode.data.msg.adNodeToElevator.HeartBeatCommand;
import com.yhj.titiadnode.utils.Constants;
import com.yhj.titiadnode.utils.LogUtils;

import java.util.LinkedHashMap;

/**
 * 电梯操作，电梯状态存储
 */
public class ElevatorManager {

    private static final String TAG = "ElevatorManager";
    private static ElevatorManager instance;
    private final ElevatorInfo elevatorInfo;
    public volatile ElevatorProxy elevatorProxy;
    private Handler mHandler;

    private ElevatorManager() {
        elevatorInfo = new ElevatorInfo();
        elevatorProxy = new ElevatorProxy(elevatorInfo);
    }

    public ElevatorProxy getElevator() {
        return elevatorProxy;
    }

    public void initElevatorFloor(LinkedHashMap<Integer, ElevatorFloor> floorList) {
        LogUtils.i(TAG , " initElevatorFloor floorList.SIZE "+floorList.size());
        elevatorProxy.setFloorList(floorList);
    }

    public void setHandler(Handler handler) {
        this.mHandler = handler;

    }

    public synchronized void updateElevatorState(HeartBeatCommand heartBeatCommand) {
        if (heartBeatCommand == null) {
            return;
        }
        elevatorProxy.updateElevatorInfo(heartBeatCommand);
        //实时更新 elevatorInfo
        sendUpdateElevatorMsg();
    }

    private void sendUpdateElevatorMsg() {
        if (mHandler != null) {
            mHandler.sendEmptyMessage(Constants.TARGET_FLOOR_COMMAND);
        }
    }

    public int getElevatorRestCount() {
        return Constants.ELEVATOR_MAX_PASSENGER_INSIDE - elevatorInfo.getPeopleInsideCount();
    }

    public static synchronized ElevatorManager getInstance() {
        if (instance == null) {
            instance = new ElevatorManager();
        }
        return instance;
    }

    public int getFloorIndex(int floor) {
        return elevatorProxy.getFloorRealValue(floor);
    }
    public int getFloorValue(int key) {
        return elevatorProxy.getFloorDescribe(key);
    }
}
