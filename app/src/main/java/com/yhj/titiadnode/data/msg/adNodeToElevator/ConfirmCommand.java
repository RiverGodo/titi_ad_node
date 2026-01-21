package com.yhj.titiadnode.data.msg.adNodeToElevator;


import com.yhj.titiadnode.data.parsing.ObjectSerializer;
import com.yhj.titiadnode.utils.Constants;

/**
 * 下位机收到指令，确认指令
 */
public class ConfirmCommand extends BaseDevCommand {
    /**
     * 成功/失败 执行
     */
    public byte executingState;
    /**
     * 收到的命令
     */
    public byte receivedCommandType;


    public ConfirmCommand() {
        headCode = Constants.COMMAND_HEAD_CODE;
        commandType = Constants.CONFIRM_COMMAND;
    }

    @Override
    public void serialize(ObjectSerializer ar) {
        serializeHead(ar);
        this.executingState = ar.sByte(this.executingState);
        this.receivedCommandType = ar.sByte(this.receivedCommandType);
        serializeTail(ar);
    }


    @Override
    public short calculateCheckCode() {
        // 前面的数据全部是加起来，然后抑或一个0xFF。^
        short dataLenTotal = (short) (getCommonDataLength() + receivedCommandType + executingState);
        commandCheckCode = (byte) (dataLenTotal ^ 0xff);
        return commandCheckCode;
    }

    public byte getExecutingState() {
        return executingState;
    }

    public void setExecutingState(byte executingState) {
        this.executingState = executingState;
    }

    public byte getReceivedCommandType() {
        return receivedCommandType;
    }

    public void setReceivedCommandType(byte receivedCommandType) {
        this.receivedCommandType = receivedCommandType;
    }
}
