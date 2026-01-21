package com.yhj.titiadnode.data.msg.adnodeToadHost;

import com.yhj.titiadnode.data.msg.BaseDevEntity;
import com.yhj.titiadnode.utils.Constants;

public class BreakDownEntity extends BaseDevEntity {
    /**
     * 故障类型
     */
    public byte breakDownType;
    /**
     * 电梯所在楼层
     */
    public byte floorNum;

    public BreakDownEntity() {
        super();
        dataType = Constants.BREAK_DOWN_COMMAND;
    }

    public void setBreakDownType(byte breakDownType) {
        this.breakDownType = breakDownType;
    }

    public void setFloorNum(byte floorNum) {
        this.floorNum = floorNum;
    }
}
