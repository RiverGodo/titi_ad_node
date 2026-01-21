package com.yhj.titiadnode.data.msg.adnodeToadHost;

import com.yhj.titiadnode.data.msg.BaseDevEntity;
import com.yhj.titiadnode.utils.Constants;

public class ElevatorHeldEntity extends BaseDevEntity {
    /**
     * hold状态，hold住或者解除hold
     */
    public byte holdState;

    public void setHoldState(byte holdState) {
        this.holdState = holdState;
    }

    public ElevatorHeldEntity() {
        super();
        dataType = Constants.HOLD_ELEVATOR_COMMAND;
    }
}
