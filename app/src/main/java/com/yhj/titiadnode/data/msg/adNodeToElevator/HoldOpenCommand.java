package com.yhj.titiadnode.data.msg.adNodeToElevator;

import com.yhj.titiadnode.data.parsing.ObjectSerializer;
import com.yhj.titiadnode.utils.Constants;

/**
 * 锁定开门 下发指令
 */
public class HoldOpenCommand extends BaseDevCommand {
    public byte holdDoorFloor;

    public HoldOpenCommand() {
        headCode = Constants.COMMAND_HEAD_CODE;
        commandType = Constants.HOLD_OPEN_COMMAND;
        dispatchState = Constants.COMMAND_DISPATCH_DOWN;
    }

    @Override
    public void serialize(ObjectSerializer ar) {
        serializeHead(ar);
        this.holdDoorFloor = ar.sByte(this.holdDoorFloor);
        serializeTail(ar);
    }


    @Override
    public short calculateCheckCode() {
        // 前面的数据全部是加起来，然后抑或一个0xFF。^
        short dataLenTotal = (short) (getCommonDataLength() + holdDoorFloor);
        commandCheckCode = (byte) (dataLenTotal ^ 0xff);
        return commandCheckCode;
    }

    public byte getHoldDoorFloor() {
        return holdDoorFloor;
    }

    public void setHoldDoorFloor(byte holdDoorFloor) {
        this.holdDoorFloor = holdDoorFloor;
    }
}
