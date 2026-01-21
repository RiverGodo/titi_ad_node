package com.yhj.titiadnode.data.msg;


/**
 * 用户请求实体,从大厅广告机下发而来
 */
public class UserReqEntity extends BaseUserEntity {
    public String userId;
    public int currentFloor;
    public int targetFloor;
    public long reqTimestamp;
    //是否高峰期
    public boolean isBePeakPeriod = false;

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public int getCurrentFloor() {
        return currentFloor;
    }


    public int getTargetFloor() {
        return targetFloor;
    }

    public long getReqTimestamp() {
        return reqTimestamp;
    }


    public boolean isBePeakPeriod() {
        return isBePeakPeriod;
    }

    @Override
    public String toString() {
        return "UserRequestEntity{" +
                "requestHead=" + requestHead +
                ", requestType=" + dataType +
                ", signToken='" + signToken + '\'' +
                ", userId='" + userId + '\'' +
                ", currentFloor=" + currentFloor +
                ", targetFloor=" + targetFloor +
                ", reqTimestamp=" + reqTimestamp +
                '}';
    }
}
