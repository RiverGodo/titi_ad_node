package com.yhj.titiadnode.data.msg.adnodeToadHost;


import com.yhj.titiadnode.data.msg.BaseUserEntity;
import com.yhj.titiadnode.utils.Constants;

public class CancelQueueUpEntity extends BaseUserEntity {
    public int startFloor;
    public int targetFloor;

    public CancelQueueUpEntity() {
        dataType = Constants.USER_CANCEL_QUEUE_UP_ELEVATOR;
    }

    public int getStartFloor() {
        return startFloor;
    }

    public int getTargetFloor() {
        return targetFloor;
    }
}
