package com.yhj.titiadnode.data.msg.adnodeToadHost;

import com.yhj.titiadnode.data.msg.BaseDevEntity;
import com.yhj.titiadnode.data.msg.adNodeToElevator.ElevatorInfo;
import com.yhj.titiadnode.utils.Constants;


/**
 * 心跳包数据实体，用于向大厅广告机心跳数据传输
 */
public class HeartDataEntity extends BaseDevEntity {
    public ElevatorInfo elevatorInfo;
    public long timestamp;

    public HeartDataEntity() {
        super();
        dataType = Constants.HEART_DATA_TYPE;
        signToken = "token";
        timestamp = System.currentTimeMillis();

    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public ElevatorInfo getElevatorEntity() {
        return elevatorInfo;
    }

    public void setElevatorEntity(ElevatorInfo elevatorInfo) {
        this.elevatorInfo = elevatorInfo;
    }

    @Override
    public String toString() {
        return "HeartDataEntity{" +
                "requestHead=" + requestHead +
                ", requestType=" + dataType +
                ", signToken='" + signToken + '\'' +
                ", elevatorEntity=" + elevatorInfo +
                ", timestamp=" + timestamp +
                '}';
    }
}
