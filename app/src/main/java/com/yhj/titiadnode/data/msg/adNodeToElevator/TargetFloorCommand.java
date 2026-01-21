package com.yhj.titiadnode.data.msg.adNodeToElevator;


import com.yhj.titiadnode.data.parsing.ObjectSerializer;
import com.yhj.titiadnode.utils.Constants;

/**
 * 去的楼层指令和楼梯点亮楼层一致 下发或者上发指令
 */
public class TargetFloorCommand extends BaseDevCommand {

    public byte[] targetFloorValue;

    public TargetFloorCommand() {
        headCode = Constants.COMMAND_HEAD_CODE;
        commandType = Constants.TARGET_FLOOR_COMMAND;
    }

    @Override
    public void serialize(ObjectSerializer ar) {
        serializeHead(ar);
        this.targetFloorValue = ar.sBytes(this.targetFloorValue);
        serializeTail(ar);
    }


    @Override
    public short calculateCheckCode() {
        // 前面的数据全部是加起来，然后抑或一个0xFF。^
//        byte targetFloorTotal = 0;
//        for (int i = 0; i < targetFloorValue.length; i++) {
//            if (targetFloorValue[i] != 0xff) {
//                targetFloorTotal += targetFloorValue[i];
//            }
//        }
//        short dataLenTotal = (short) (getCommonDataLength() + targetFloorTotal);
//        commandCheckCode = (byte) (dataLenTotal ^ 0xff);
        commandCheckCode = 100;
        return commandCheckCode;
    }

    public byte[] getTargetFloorValue() {
        return targetFloorValue;
    }

    public void setTargetFloorValue(byte[] targetFloorValue) {
        this.targetFloorValue = targetFloorValue;
    }

}
