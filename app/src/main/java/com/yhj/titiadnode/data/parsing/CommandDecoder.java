package com.yhj.titiadnode.data.parsing;

import com.yhj.titiadnode.data.msg.adNodeToElevator.BaseDevCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.BreakDownCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.CloseDoorCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.ConfirmCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.EnterDebuggingCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.ExitDebuggingModeCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.HeartBeatCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.ElevatorHeldCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.HoldOpenCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.InfraredStateCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.RepairCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.TargetFloorCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.WeightlessnessCommand;
import com.yhj.titiadnode.utils.Constants;

import org.apache.mina.core.buffer.IoBuffer;

import java.nio.ByteOrder;

/**
 * 指令解码类，将byte[]转化位指令对象
 */
public class CommandDecoder {
    public static final ByteOrder GAME_ENCODER_ENDIAN = ByteOrder.LITTLE_ENDIAN;

    public static BaseDevCommand decodeCmd(byte[] bufer) {
        IoBuffer buf = IoBuffer.allocate(bufer.length);
        buf.order(GAME_ENCODER_ENDIAN);
        buf.put(bufer);
        if (buf == null) {
            return null;
        }
        buf.position(0);
        ObjectSerializer objSerializer = new ObjectSerializer(true, buf);
        BaseDevCommand cmd = null;
        byte commandType = bufer[2];
        switch (commandType) {
            case Constants.BREAK_DOWN_COMMAND:
                cmd = new BreakDownCommand();
                break;
            case Constants.CLOSE_DOOR_COMMAND:
                cmd = new CloseDoorCommand();
                break;
            case Constants.CONFIRM_COMMAND:
                cmd = new ConfirmCommand();
                break;
            case Constants.HOLD_ELEVATOR_COMMAND:
                cmd = new ElevatorHeldCommand();
                break;
            case Constants.HOLD_OPEN_COMMAND:
                cmd = new HoldOpenCommand();
                break;
            case Constants.ENTER_DEBUGGING_MODE_COMMAND:
                cmd = new EnterDebuggingCommand();
                break;
            case Constants.EXIT_DEBUGGING_MODE_COMMAND:
                cmd = new ExitDebuggingModeCommand();
                break;
            case Constants.REPAIR_COMMAND:
                cmd = new RepairCommand();
                break;
            case Constants.TARGET_FLOOR_COMMAND:
                cmd = new TargetFloorCommand();
                break;
            case Constants.INFRARED_SWITCH_COMMAND:
                cmd = new InfraredStateCommand();
                break;
            case Constants.HEART_BEAT_COMMAND:
                cmd = new HeartBeatCommand();
                break;
            case Constants.WEIGHTLESSNESS_COMMAND:
                cmd = new WeightlessnessCommand();
                break;
        }

        // 根据type new具体的cmd实体
        if (cmd != null) {
            cmd.serialize(objSerializer);
        }
        return cmd;
    }

}
