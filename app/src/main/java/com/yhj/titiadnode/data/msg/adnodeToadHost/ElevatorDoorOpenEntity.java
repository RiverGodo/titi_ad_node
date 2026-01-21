package com.yhj.titiadnode.data.msg.adnodeToadHost;

import com.yhj.titiadnode.data.msg.BaseDevEntity;
import com.yhj.titiadnode.utils.Constants;

/**
 * 电梯开门指令实体
 */
public class ElevatorDoorOpenEntity extends BaseDevEntity {
    public byte reachFloorNum;

    public void setReachFloorNum(byte reachFloorNum) {
        this.reachFloorNum = reachFloorNum;
    }

    public ElevatorDoorOpenEntity() {
        super();
        dataType = Constants.ELEVATOR_OPEN_DOOR;
    }
}
