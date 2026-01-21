package com.yhj.titiadnode.data.msg.adNodeToElevator;

import java.util.LinkedHashMap;

public class ElevatorJson {
    private LinkedHashMap<Integer, ElevatorFloor> mFloorList = new LinkedHashMap<>();
    private int elevatorNum;

    public void setFloorList(LinkedHashMap<Integer, ElevatorFloor> elevatorFloorList) {
        this.mFloorList = elevatorFloorList;
    }

    public void setElevatorNum(int devNum) {
        this.elevatorNum = devNum;
    }

    public LinkedHashMap<Integer, ElevatorFloor> getFloorList() {
        return mFloorList;
    }

    public int getElevatorNum() {
        return elevatorNum;
    }
}
