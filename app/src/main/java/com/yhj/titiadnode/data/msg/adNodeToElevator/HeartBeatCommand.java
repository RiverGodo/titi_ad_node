package com.yhj.titiadnode.data.msg.adNodeToElevator;

import com.yhj.titiadnode.data.parsing.ObjectSerializer;
import com.yhj.titiadnode.utils.Constants;


public class HeartBeatCommand extends BaseDevCommand {
    public byte maxFloor;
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
     * 机械按键
     */
    public byte metalBtnState;
    /**
     * 红外开关状态
     */
    public byte infraredSwitchState;
    public byte accelerationValue;

    /**
     * 是否检修中
     */
    public byte beingRepaired;

    public HeartBeatCommand() {

        headCode = Constants.COMMAND_HEAD_CODE;
        commandType = Constants.HEART_BEAT_COMMAND;
    }

    @Override
    public void serialize(ObjectSerializer ar) {
        serializeHead(ar);
        this.maxFloor = ar.sByte(this.maxFloor);
        this.currentFloor = ar.sByte(this.currentFloor);
        this.elevatorRunningState = ar.sByte(this.elevatorRunningState);
        this.holdState = ar.sByte(this.holdState);
        this.physicalButtonsOpenDoor = ar.sByte(this.physicalButtonsOpenDoor);
        this.metalBtnState = ar.sByte(this.metalBtnState);
        this.infraredSwitchState = ar.sByte(this.infraredSwitchState);
        this.accelerationValue = ar.sByte(this.accelerationValue);
        serializeTail(ar);
    }


    @Override
    public short calculateCheckCode() {
        // 前面的数据全部是加起来，然后抑或一个0xFF。^
        short dataLenTotal = (short) (getCommonDataLength() + maxFloor + currentFloor +
                serialNum + elevatorRunningState + holdState + physicalButtonsOpenDoor +
                metalBtnState + infraredSwitchState + accelerationValue);
        commandCheckCode = (byte) (dataLenTotal ^ 0xff);
        return commandCheckCode;
    }

    /**
     * 电梯中乘梯人数
     */
    public byte peopleCountInside;

    public byte getMaxFloor() {
        return maxFloor;
    }

    public void setMaxFloor(byte maxFloor) {
        this.maxFloor = maxFloor;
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

    public byte getMetalBtnState() {
        return metalBtnState;
    }

    public void setMetalBtnState(byte metalBtnState) {
        this.metalBtnState = metalBtnState;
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

    @Override
    public String toString() {
        return "HeartBeatCommand{" +
                "headCode=" + headCode +
                ", dispatchState=" + dispatchState +
                ", dataLength=" + dataLength +
                ", commandType=" + commandType +
                ", commandCheckCode=" + commandCheckCode +
                ", dynamicCode=" + dynamicCode +
                ", maxFloor=" + maxFloor +
                ", currentFloor=" + currentFloor +
                ", serialNum=" + serialNum +
                ", elevatorRunningState=" + elevatorRunningState +
                ", upDownState=" + upDownState +
                ", holdState=" + holdState +
                ", physicalButtonsOpenDoor=" + physicalButtonsOpenDoor +
                ", metalBtnState=" + metalBtnState +
                ", infraredSwitchState=" + infraredSwitchState +
                ", accelerationValue=" + accelerationValue +
                ", beingRepaired=" + beingRepaired +
                '}';
    }
}

