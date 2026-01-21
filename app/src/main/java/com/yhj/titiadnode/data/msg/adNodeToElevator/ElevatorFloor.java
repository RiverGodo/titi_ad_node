package com.yhj.titiadnode.data.msg.adNodeToElevator;

import com.yhj.titiadnode.data.msg.UserReqEntity;
import com.yhj.titiadnode.utils.LogUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 楼层信息，记录要到本楼层的所有用户请求
 */
public class ElevatorFloor {
    private static final String TAG = "ElevatorFloor";
    public int lightenState;
    private String describe; //描述字符，可能是4A这样的，做展示用
    private int floorNumber;//楼层编号，真实值，对应第几层楼

    public int getFloorNumber() {
        return floorNumber;
    }

    //在本楼层等待电梯的用户列表
    private HashMap<String, UserReqEntity> waitElePassengerLists = new HashMap<>();

    public ElevatorFloor() {
    }

    public ElevatorFloor(int floorNumber, String describe) {
        this.floorNumber = floorNumber;
        this.describe = describe;
    }

    public void setFloorNumber(int floorNumber) {
        this.floorNumber = floorNumber;
    }

    public int getLightenState() {
        return lightenState;
    }

    public void setLightenState(int lightenState) {
        this.lightenState = lightenState;
    }


    public HashMap<String, UserReqEntity> getWaitElePassengerLists() {
        return waitElePassengerLists;
    }

    /**
     * 增加乘客排队
     *
     * @param entity
     */
    public void addPassengerQueue(UserReqEntity entity) {
        waitElePassengerLists.put(entity.getUserId(), entity);
        LogUtils.i(TAG, " addPassengerQueue " + " " + floorNumber + "  "  + " " + waitElePassengerLists.size());
    }

    /**
     * 清除乘客排队
     */
    public void clearPassengerQueue() {
        waitElePassengerLists.clear();
    }

    public HashMap<String, UserReqEntity> passengerEnterElevator(List<String> list) {
        //挑人上电梯
        LogUtils.i(TAG, " passengerEnterElevator floorNumber count " + " " + floorNumber + "  "  + " " + waitElePassengerLists.size());
        HashMap<String, UserReqEntity> returnList  = new HashMap<>();
        for (int i = 0; i < list.size(); i++) {
            String userId = list.get(i);
            if(waitElePassengerLists.containsKey(userId)){
                returnList.put(userId,waitElePassengerLists.get(userId));
            }
        }
        return returnList;
    }

    /**
     * 单独某个乘客取消乘梯
     * @param userId
     */
    public void passengerCancelQueue(String userId) {
        Object removeO = waitElePassengerLists.remove(userId);
        LogUtils.i(TAG ," passengerCancelQueue "+(removeO == null));
    }
}
