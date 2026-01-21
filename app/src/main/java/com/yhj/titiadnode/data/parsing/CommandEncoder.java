package com.yhj.titiadnode.data.parsing;

import com.yhj.titiadnode.data.msg.adNodeToElevator.BaseDevCommand;
import com.yhj.titiadnode.utils.LogUtils;

import org.apache.mina.core.buffer.IoBuffer;

import java.nio.ByteOrder;

/**
 * 指令编码类，将指令对象转化位byte[]
 */
public class CommandEncoder {
    public static final ByteOrder GAME_ENCODER_ENDIAN = ByteOrder.BIG_ENDIAN;
    private static final String TAG = "CommandEncoder ";

    public static byte[] encodeCmd(BaseDevCommand msg) {
        if (msg == null) {
            return null;
        }
        IoBuffer buf = IoBuffer.allocate(msg.dataLength);
        buf.order(GAME_ENCODER_ENDIAN);
        ByteOrder bo = buf.order();
        ObjectSerializer objSerializer = new ObjectSerializer(false, buf);
        msg.serialize(objSerializer);
        buf.position(0);
        if (buf.limit() > 32000) {
            System.out.println("encode len=" + buf.limit() + ",cmd=" + Integer.toHexString(msg.commandType));
        }
        byte[] buffer = buf.array();
        LogUtils.i(TAG, "CommandEncoder "+ buffer.length+" "+buf.getHexDump());
        return buffer;
    }

}
