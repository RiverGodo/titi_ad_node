package com.yhj.titiadnode.data.msg.adnodeToadHost;

import com.yhj.titiadnode.data.msg.BaseDevEntity;
import com.yhj.titiadnode.utils.Constants;

import java.util.ArrayList;

public class PassengerDataEntity extends BaseDevEntity {
    /**
     * 当前楼层
     */
    public int curFloorNum;
    /**
     * 楼层中排队的乘客数据
     */
    public ArrayList[][] floorPassenger;
    /**
     * 已经在电梯中的乘客数据
     */
    public int[] elePassenger;
    /**
     * 进入电梯乘客ID信息
     */
    public ArrayList<String> enterElePassengers;
    /**
     * 出电梯乘客ID信息
     */
    public ArrayList<String> exitElePassengers;
    /**
     * 暂时未处理的用户请求数量
     */
    public int unDisposedPassengerCount;

    public PassengerDataEntity() {
        dataType = Constants.PASSENGER_DATA_TYPE;
    }

    public void setCurFloorNum(int curFloorNum) {
        this.curFloorNum = curFloorNum;
    }

    public void setFloorPassenger(ArrayList[][] floorPassenger) {
        this.floorPassenger = floorPassenger;
    }

    public void setElePassenger(int[] elePassenger) {
        this.elePassenger = elePassenger;
    }

    public void setEnterElePassengers(ArrayList<String> enterElePassengers) {
        this.enterElePassengers = enterElePassengers;
    }

    public void setExitElePassengers(ArrayList<String> exitElePassengers) {
        this.exitElePassengers = exitElePassengers;
    }

    public void setUnDisposedPassengerCount(int unDisposedPassengerCount) {
        this.unDisposedPassengerCount = unDisposedPassengerCount;
    }
}
