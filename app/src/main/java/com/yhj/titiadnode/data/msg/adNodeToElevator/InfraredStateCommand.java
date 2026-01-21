package com.yhj.titiadnode.data.msg.adNodeToElevator;


import com.yhj.titiadnode.data.parsing.ObjectSerializer;
import com.yhj.titiadnode.utils.Constants;

/**
 * 红外开关下发指令
 */
public class InfraredStateCommand extends BaseDevCommand {

    public byte infraredState;

    public InfraredStateCommand(){
        headCode = Constants.COMMAND_HEAD_CODE;
        commandType = Constants.INFRARED_SWITCH_COMMAND;
        dispatchState = Constants.COMMAND_DISPATCH_DOWN;
    }

    @Override
    public void serialize(ObjectSerializer ar) {
        serializeHead(ar);
        this.infraredState = ar.sByte(this.infraredState);
        serializeTail(ar);

    }


    @Override
    public short calculateCheckCode() {
        // 前面的数据全部是加起来，然后抑或一个0xFF。^
        short dataLenTotal = (short) (getCommonDataLength() + infraredState);
        commandCheckCode = (byte) (dataLenTotal ^ 0xff);
        return commandCheckCode;
    }


    public byte getInfraredState() {
        return infraredState;
    }

    public void setInfraredState(byte infraredState) {
        this.infraredState = infraredState;
    }
}
