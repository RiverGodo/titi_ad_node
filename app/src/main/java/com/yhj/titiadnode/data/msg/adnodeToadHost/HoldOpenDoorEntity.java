package com.yhj.titiadnode.data.msg.adnodeToadHost;

import com.yhj.titiadnode.data.msg.BaseDevEntity;

public class HoldOpenDoorEntity extends BaseDevEntity {
    /**
     * 暂时理解为用户挡住电梯门，无法正常关门
     */
    private byte holdOpenState;

    public byte getHoldOpenState() {
        return holdOpenState;
    }
}
