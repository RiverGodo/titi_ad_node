package com.yhj.titiadnode.data.msg.adNodeToElevator;

import com.yhj.titiadnode.data.parsing.ObjectSerializer;
import com.yhj.titiadnode.utils.Constants;

public class WeightlessnessCommand extends BaseDevCommand {
    /**
     * 失重 上位机下发指令
     */
    public WeightlessnessCommand() {
        headCode = Constants.COMMAND_HEAD_CODE;
        commandType = Constants.WEIGHTLESSNESS_COMMAND;
        dispatchState = Constants.COMMAND_DISPATCH_DOWN;
        dataLength = 1;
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
