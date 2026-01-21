package com.yhj.titiadnode.data.msg.adNodeToElevator;

import com.yhj.titiadnode.data.parsing.ObjectSerializer;
import com.yhj.titiadnode.utils.Constants;

/**
 * 故障上报指令
 */
public class BreakDownCommand extends BaseDevCommand {

    /**
     * 故障楼层
     */
    public byte breakDownFloor;
    /**
     * 故障类型
     */
    public byte breakDownType;

    public BreakDownCommand() {
        headCode = Constants.COMMAND_HEAD_CODE;
        commandType = Constants.BREAK_DOWN_COMMAND;
        dataLength = 2;
    }

    @Override
    public void serialize(ObjectSerializer ar) {
        serializeHead(ar);
        this.breakDownFloor = ar.sByte(this.breakDownFloor);
        this.breakDownType = ar.sByte(this.breakDownType);
        serializeTail(ar);
    }

    @Override
    public short calculateCheckCode() {
        // 前面的数据全部是加起来，然后抑或一个0xFF。^
        short dataLenTotal = (short) (getCommonDataLength() + breakDownFloor + breakDownType);
        commandCheckCode = (byte) (dataLenTotal ^ 0xff);
        return commandCheckCode;
    }

    public byte getBreakDownFloor() {
        return breakDownFloor;
    }

    public void setBreakDownFloor(byte breakDownFloor) {
        this.breakDownFloor = breakDownFloor;
    }

    public byte getBreakDownType() {
        return breakDownType;
    }

    public void setBreakDownType(byte breakDownType) {
        this.breakDownType = breakDownType;
    }
}
