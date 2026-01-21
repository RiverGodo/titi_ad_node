package com.yhj.serialportlib.listener;

import com.yhj.serialportlib.entity.SerialPortDataEntity;

/**
 * 串口数据回调
 */
public interface SerialPortDataCallback {

    /**
     * 发送命令
     * @param sendCom 串口发送的命令
     */
    void onSendData(SerialPortDataEntity sendCom);

    /**
     * 收到的数据
     * @param data 串口收到的数据
     */
    void onReceiveData(SerialPortDataEntity data);

    /**
     * 发送，收取完成
     */
    void onComplete();

    /**
     * 通信超时
     */
    void commTimeOut();

}
