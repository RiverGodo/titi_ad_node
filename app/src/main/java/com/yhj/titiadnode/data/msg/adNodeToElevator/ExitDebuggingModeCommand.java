package com.yhj.titiadnode.data.msg.adNodeToElevator;

import com.yhj.titiadnode.utils.Constants;

public class ExitDebuggingModeCommand extends BaseDevCommand {
    public ExitDebuggingModeCommand() {
        headCode = Constants.COMMAND_HEAD_CODE;
        commandType = Constants.EXIT_DEBUGGING_MODE_COMMAND;
        dispatchState = Constants.COMMAND_DISPATCH_DOWN;
    }


    @Override
    public short calculateCheckCode() {
        short dataLenTotal = (short) (getCommonDataLength());
        commandCheckCode = (byte) (dataLenTotal ^ 0xff);
        return commandCheckCode;
    }

}
