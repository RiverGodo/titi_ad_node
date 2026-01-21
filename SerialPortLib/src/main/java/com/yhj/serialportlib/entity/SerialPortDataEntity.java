package com.yhj.serialportlib.entity;


import com.yhj.common.Utils.ByteUtil;

/**
 * 串口命令
 *
 * @author：fery
 * @date：2019/3/30 18:35
 */
public class SerialPortDataEntity {
    public int id;

    public SerialPortDataEntity() {
    }

    public SerialPortDataEntity(byte[] commands) {
        id = (int) System.currentTimeMillis();
        this.commands = commands;
        this.commandsHex = ByteUtil.encodeHexString(commands);
    }

    /**
     * 串口发送或者返回的命令
     */
    public byte[] commands;

    /**
     * 串口发送或者返回的命令(hex)
     */
    public String commandsHex;

    /**
     * 发送命令超时时间，根据协议设定间隔发送时间
     */
    public long timeOut = 0;

    /**
     * 是否重复发送命令
     */
    public boolean reWriteCom = false;

    /**
     * 数据重发次数，如果没有收到确认数据，确认重复发送的次数
     */
    public int reWriteTimes = 0;

    /**
     * 备用标识
     */
    public int flag;

    /**
     * 串口回复数据条数
     */
    public int receiveCount = 1;

}
