package com.yhj.titiadnode.utils;


import com.yhj.titiadnode.data.msg.adNodeToElevator.BaseDevCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.BreakDownCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.CloseDoorCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.ConfirmCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.EnterDebuggingCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.ExitDebuggingModeCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.HeartBeatCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.ElevatorHeldCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.HoldOpenCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.OpenDoorCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.RepairCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.TargetFloorCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.WeightlessnessCommand;

import java.util.Random;

public class GetCommandDataTest {

    public static BaseDevCommand getSerialCommand() {
        Random random = new Random();
        BaseDevCommand command;
        int randomInt = random.nextInt(15);
        switch (randomInt) {
            case 0:
                command = new HeartBeatCommand();
                break;
            case 1:
                command = new BreakDownCommand();
                break;
            case 2:
                command = new CloseDoorCommand();
                break;
            case 3:
                command = new ConfirmCommand();
                break;
            case 4:
                command = new HoldOpenCommand();
                break;
            case 5:
                command = new OpenDoorCommand();
                break;
            case 6:
                command = new ExitDebuggingModeCommand();
                break;
            case 7:
                command = new WeightlessnessCommand();
                break;
            case 8:
                command = new ElevatorHeldCommand();
                break;
            case 9:
                command = new EnterDebuggingCommand();
                break;
            case 10:
                command = new RepairCommand();
                break;
            case 11:
                command = new TargetFloorCommand();
                break;
            default:
                command = new HeartBeatCommand();
                break;

        }
        return command;
    }
}
