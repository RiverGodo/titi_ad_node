package com.yhj.titiadnode.data.msg.adNodeToElevator;

import com.yhj.titiadnode.data.parsing.ObjectSerializer;
import com.yhj.titiadnode.utils.Constants;

/**
 * 打开门指令 包含上发与下发
 */
public class OpenDoorCommand extends BaseDevCommand {
    public byte currentFloor;

    public OpenDoorCommand() {
        headCode = Constants.COMMAND_HEAD_CODE;
        commandType = Constants.ELEVATOR_OPEN_DOOR;
    }

    @Override
    public void serialize(ObjectSerializer ar) {
        serializeHead(ar);
        this.currentFloor = ar.sByte(this.currentFloor);
        serializeTail(ar);
    }

    @Override
    public short calculateCheckCode() {
        // 前面的数据全部是加起来，然后抑或一个0xFF。^
        short dataLenTotal = (short) (getCommonDataLength() + currentFloor);
        commandCheckCode = (byte) (dataLenTotal ^ 0xff);
        return commandCheckCode;
    }

    public byte getCurrentFloor() {
        return currentFloor;
    }

    public void setCurrentFloor(byte currentFloor) {
        this.currentFloor = currentFloor;
    }

}
