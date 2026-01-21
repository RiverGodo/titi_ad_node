package com.yhj.titiadnode.data.msg.adNodeToElevator;

import com.yhj.titiadnode.data.parsing.ObjectSerializer;
import com.yhj.titiadnode.utils.Constants;

/**
 * hold整部电梯指令 可能下发 也可能是上发
 */
public class ElevatorHeldCommand extends BaseDevCommand {
    /**
     * hold所在楼层
     */
    public byte holdFloor;
    public byte holdState;

    public ElevatorHeldCommand() {
        headCode = Constants.COMMAND_HEAD_CODE;
        commandType = Constants.HOLD_ELEVATOR_COMMAND;
        dispatchState = Constants.COMMAND_DISPATCH_DOWN;
    }

    @Override
    public void serialize(ObjectSerializer ar) {
        serializeHead(ar);
        this.holdFloor = ar.sByte(this.holdFloor);
        this.holdState = ar.sByte(this.holdState);
        serializeTail(ar);
    }

    public byte getHoldState() {
        return holdState;
    }

    public void setHoldState(byte holdState) {
        this.holdState = holdState;
    }


    @Override
    public short calculateCheckCode() {
        // 前面的数据全部是加起来，然后抑或一个0xFF。^
        short dataLenTotal = (short) (getCommonDataLength() + holdFloor + holdState);
        commandCheckCode = (byte) (dataLenTotal ^ 0xff);
        return commandCheckCode;
    }

    public byte getHoldFloor() {
        return holdFloor;
    }

    public void setHoldFloor(byte holdFloor) {
        this.holdFloor = holdFloor;
    }
}
