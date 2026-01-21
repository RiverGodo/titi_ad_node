package com.yhj.titiadnode.data.msg.adNodeToElevator;

import com.yhj.titiadnode.MyApplication;
import com.yhj.titiadnode.utils.DataUtils;
import com.yhj.titiadnode.logic.ElevatorManager;
import com.yhj.titiadnode.utils.LogUtils;

import java.util.Arrays;
import java.util.HashMap;

/**
 * 电梯对象，存储电梯基本状态数据
 */
public class ElevatorInfo {
    private static final String TAG = "ElevatorInfo";
    /**
     * 电梯设备Id
     */
    public String deviceId;

    public byte currentFloor;
    /**
     * 电梯运行状态 运行或者暂停
     */
    public byte elevatorRunningState;

    /**
     * 电梯上下行状态
     */
    public byte upDownState;
    public byte holdState;
    /**
     * 本地按键开/关门状态
     */
    public byte physicalButtonsOpenDoor;
    /**
     * 红外开关状态
     */
    public byte infraredSwitchState;
    public byte accelerationValue;


    /**
     * 电梯中乘梯人数，目前放在心跳包中
     */
    public byte peopleCountInside;

    /**
     * 是否检修中
     */
    public byte beingRepaired;
    /**
     * 故障类型
     */
    public byte breakDownType = -1;
    //点亮的楼层按钮
    public byte[] lightedKey = new byte[16];

    public byte[] getLightedKey() {
        //必要的话做一次排序
        return lightedKey;
    }

    /**
     * 当前电梯是否可服务，根据Elevator中去获取
     */
    private boolean isAvailable = false;

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public byte getBreakDownType() {
        return breakDownType;
    }

    public void setBreakDownType(byte breakDownType) {
        this.breakDownType = breakDownType;
    }


    public byte getPeopleInsideCount() {
        return peopleCountInside;
    }

    /**
     * 更新电梯中点亮的
     *
     * @param targetFloorValue
     */
    public void updateLightedKey(byte[] targetFloorValue) {
        LogUtils.i(TAG, " updateLightedKey targetFloorValue " + DataUtils.byteArrayToIntList(targetFloorValue));
        //先清零
        Arrays.fill(lightedKey, (byte) 0);
        if (targetFloorValue.length == 0) {
            return;
        }

        for (int i = 0; i < targetFloorValue.length; i++) {
            //只有包含有的楼层才做处理
            HashMap<Integer, ElevatorFloor> hashMap = ElevatorManager.getInstance().getElevator().getFloors();
            if (hashMap.containsKey((int) targetFloorValue[i])) {
                lightedKey[i] = targetFloorValue[i];
            }

        }
//        LogUtils.i(TAG, " updateLightedKey lightedKey " + DataUtils.byteArrayToIntList(lightedKey));
    }

    public byte getCurrentFloor() {
        return currentFloor;
    }

    public void setCurrentFloor(byte currentFloor) {
        this.currentFloor = currentFloor;
    }

    public byte getElevatorRunningState() {
        return elevatorRunningState;
    }

    public void setElevatorRunningState(byte elevatorRunningState) {
        this.elevatorRunningState = elevatorRunningState;
    }

    public byte getUpDownState() {
        return upDownState;
    }

    public void setUpDownState(byte upDownState) {
        this.upDownState = upDownState;
    }

    public byte getHoldState() {
        return holdState;
    }

    public void setHoldState(byte holdState) {
        this.holdState = holdState;
    }

    public byte getPhysicalButtonsOpenDoor() {
        return physicalButtonsOpenDoor;
    }

    public void setPhysicalButtonsOpenDoor(byte physicalButtonsOpenDoor) {
        this.physicalButtonsOpenDoor = physicalButtonsOpenDoor;
    }

    public byte getInfraredSwitchState() {
        return infraredSwitchState;
    }

    public void setInfraredSwitchState(byte infraredSwitchState) {
        this.infraredSwitchState = infraredSwitchState;
    }

    public byte getAccelerationValue() {
        return accelerationValue;
    }

    public void setAccelerationValue(byte accelerationValue) {
        this.accelerationValue = accelerationValue;
    }

    public byte getBeingRepaired() {
        return beingRepaired;
    }

    public void setBeingRepaired(byte beingRepaired) {
        this.beingRepaired = beingRepaired;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public ElevatorInfo() {
        this.deviceId = MyApplication.getDeviceId();
    }

}
