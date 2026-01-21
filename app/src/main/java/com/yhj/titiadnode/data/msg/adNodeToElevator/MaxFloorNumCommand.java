package com.yhj.titiadnode.data.msg.adNodeToElevator;

import com.yhj.titiadnode.data.parsing.ObjectSerializer;
import com.yhj.titiadnode.utils.Constants;

public class MaxFloorNumCommand extends BaseDevCommand {
    private byte maxFloorNum;

    public MaxFloorNumCommand() {
        headCode = Constants.COMMAND_HEAD_CODE;
        dispatchState = Constants.COMMAND_DISPATCH_DOWN;
        commandType = Constants.MAX_FLOOR_NUM_COMMAND;
        dataLength = 1;
    }

    public void setMaxFloorNum(byte maxFloorNum) {
        this.maxFloorNum = maxFloorNum;
    }

    @Override
    public void serialize(ObjectSerializer ar) {
        serializeHead(ar);
        this.maxFloorNum = ar.sByte(this.maxFloorNum);
        serializeTail(ar);
    }

    @Override
    public short calculateCheckCode() {
        // 前面的数据全部是加起来，然后抑或一个0xFF。^
        byte dataLenTotal = (byte) (getCommonDataLength() + maxFloorNum);
        commandCheckCode = (byte) (dataLenTotal ^ 0xff);
//        commandCheckCode = 16;
        return commandCheckCode;
    }
}
