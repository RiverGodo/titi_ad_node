package com.yhj.titiadnode.data.msg.adNodeToElevator;

import com.yhj.titiadnode.data.parsing.ObjectSerializer;
import com.yhj.titiadnode.utils.Constants;

/**
 * 关门指令 下发
 */
public class CloseDoorCommand extends BaseDevCommand {

    public byte closeDoorFloor;

    public CloseDoorCommand() {
        headCode = Constants.COMMAND_HEAD_CODE;
        commandType = Constants.CLOSE_DOOR_COMMAND;
        dispatchState = Constants.COMMAND_DISPATCH_DOWN;
        dataLength = 1;
    }

    @Override
    public void serialize(ObjectSerializer ar) {
        serializeHead(ar);
        this.closeDoorFloor = ar.sByte(this.closeDoorFloor);
        serializeTail(ar);
    }


    @Override
    public short calculateCheckCode() {
        // 前面的数据全部是加起来，然后抑或一个0xFF。^
        short dataLenTotal = (short) (getCommonDataLength() + closeDoorFloor);
        commandCheckCode = (byte) (dataLenTotal ^ 0xff);
        return commandCheckCode;
    }

    public byte getCloseDoorFloor() {
        return closeDoorFloor;
    }

    public void setCloseDoorFloor(byte closeDoorFloor) {
        this.closeDoorFloor = closeDoorFloor;
    }
}
