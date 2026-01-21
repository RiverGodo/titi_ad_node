package com.yhj.titiadnode.data.msg.adNodeToElevator;

import com.yhj.titiadnode.data.parsing.ObjectSerializer;
import com.yhj.titiadnode.utils.Constants;

/**
 * 维修指令上报
 */
public class RepairCommand extends BaseDevCommand {

    public RepairCommand(){
        headCode = Constants.COMMAND_HEAD_CODE;
        commandType = Constants.REPAIR_COMMAND;
        dispatchState = Constants.COMMAND_DISPATCH_UP;
    }

    @Override
    public void serialize(ObjectSerializer ar) {
        super.serialize(ar);
    }


    @Override
    public short calculateCheckCode() {
        // 前面的数据全部是加起来，然后抑或一个0xFF。^
        short dataLenTotal = (short) (getCommonDataLength());
        commandCheckCode = (byte) (dataLenTotal ^ 0xff);
        return commandCheckCode;
    }

}
