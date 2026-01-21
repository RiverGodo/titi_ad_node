package com.yhj.serialportlib.utils;


import com.yhj.serialportlib.entity.SerialPortDataEntity;

import java.util.ArrayList;

/**
 * 串口读写命令线程同步控制
 */
public class SphConcurrentComUtils {

    private SerialPortDataEntity currentCmdEntity;

    /**
     * 串口发送命令集合
     */
    private ArrayList<SerialPortDataEntity> mEntryList = new ArrayList<>();

    /**
     * 添加串口发送命令
     * @param command 命令数据
     */
    public void addCommands(SerialPortDataEntity command) {
        this.mEntryList.add(command);
    }

    /**
     * 获取当前命令
     * @return currentCmdEntity
     */
    public SerialPortDataEntity getCurrentCmdEntity() {
        return currentCmdEntity;
    }

    /**
     * 判断命令是否为空
     * @return
     */
    public boolean isCmdEmpty() {
        return mEntryList.isEmpty();
    }

    /**
     * 从命令集合中取命令数据
     * @return currentCmdEntity
     */
    public synchronized SerialPortDataEntity get() {
        currentCmdEntity = mEntryList.remove(0);
        return currentCmdEntity;
    }


}
