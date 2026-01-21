package com.yhj.titiadnode.data.msg.adNodeToElevator;

import com.yhj.titiadnode.data.parsing.BaseObject;
import com.yhj.titiadnode.data.parsing.ObjectSerializer;
import com.yhj.titiadnode.logic.SerialPortManager;

import java.util.Random;

/**
 * 指令父类集
 */
public abstract class BaseDevCommand extends BaseObject {
    public byte headCode;
    /**
     * 上报/下发
     */
    public byte dispatchState;
    /**
     * 数据长度 16位
     */
    public short dataLength;
    /**
     * 命令类型
     */
    public byte commandType;
    /**
     * 校验码
     */
    public short commandCheckCode;
//    /**
//     * 16位签名值
//     */
//    public short commandSignatureCode;
    /**
     * 动态码
     */
    public byte dynamicCode;

    /**
     * 指令编号--  每下发一条指令，编号都要加1，
     */
    public byte serialNum;

    /**
     * 16位签名值计算
     *
     * @return
     */

//    public short calculateSignatureCode() {
////        （头码*编号 +上报/下发）异或编号+校验码+动态码*0x7c
////        commandSignatureCode = (short) ((headCode + dispatchState) ^ serialNum + calculateCheckCode() + dynamicCode * 0x7c);
//        commandSignatureCode = 125;
//        return commandSignatureCode;
//    }

    /**
     * 校验码计算
     *
     * @return byte数值
     */
    public abstract short calculateCheckCode();

    public byte setDynamicCode() {
        Random random = new Random();
        dynamicCode = (byte) random.nextInt(128);
        return dynamicCode;
    }

    /**
     * 协议编号  用于确认与下位机确认回应对接
     * 需要设置全局，每条指令累计加1  0 -- 255
     */
    public void setSerialNum() {
//        serialNum = (byte) SerialPortManager.getInstance().getSerialNum();
    }

    public short getCommonDataLength() {
        short length = (short) (dataLength + serialNum + commandType + dispatchState + headCode);
        return length;
    }

    public void serializeHead(ObjectSerializer ar) {
        this.headCode = ar.sByte(this.headCode);
        this.dispatchState = ar.sByte(this.dispatchState);
        this.commandType = ar.sByte(this.commandType);
        this.serialNum = ar.sByte(this.serialNum);
        this.dataLength = ar.sShort(this.dataLength);
    }

    public void serializeTail(ObjectSerializer ar) {
        this.commandCheckCode = ar.sShort(this.commandCheckCode);
        this.dynamicCode = ar.sByte(this.dynamicCode);
//        this.commandSignatureCode = ar.sShort(this.commandSignatureCode);
    }

    @Override
    public void serialize(ObjectSerializer ar) {
        //必须按协议的顺序
        serializeHead(ar);
        serializeTail(ar);
    }

    public void initialize() {
        setSerialNum();
        calculateCheckCode();
        setDynamicCode();
//        calculateSignatureCode();
    }

    public byte getHeadCode() {
        return headCode;
    }

    public void setHeadCode(byte headCode) {
        this.headCode = headCode;
    }

    public byte getDispatchState() {
        return dispatchState;
    }

    public void setDispatchState(byte dispatchState) {
        this.dispatchState = dispatchState;
    }

    public short getDataLength() {
        return dataLength;
    }

    public void setDataLength(short dataLength) {
        this.dataLength = dataLength;
    }

    public byte getCommandType() {
        return commandType;
    }

    public void setCommandType(byte commandType) {
        this.commandType = commandType;
    }

    public short getCommandCheckCode() {
        return commandCheckCode;
    }

    public void setCommandCheckCode(byte commandCheckCode) {
        this.commandCheckCode = commandCheckCode;
    }


}
