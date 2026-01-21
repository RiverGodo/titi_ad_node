package com.yhj.titiadnode.logic;

import android.util.Log;

import com.yhj.serialportlib.entity.SerialPortConfig;
import com.yhj.serialportlib.entity.SerialPortDataEntity;
import com.yhj.serialportlib.listener.SerialPortDataCallback;
import com.yhj.serialportlib.utils.SerialPortHelper;
import com.yhj.titiadnode.data.msg.adNodeToElevator.BaseDevCommand;
import com.yhj.titiadnode.data.parsing.CommandDecoder;

public class SerialPortProxy {
    private static final String TAG = "SerialPortProxy";
    private final int baudRate = 115200;
    private final int dataBits = 8;
    private final char checkBits = 'N';
    private final int stopBits = 1;
    private String path = "/dev/ttyS9";
    private SerialPortHelper mSerialPortHelper;
    private boolean isOpen;

    public void openSerialPort() {
        /**
         * 串口参数
         */
        SerialPortConfig serialPortConfig = new SerialPortConfig();
        serialPortConfig.mode = 0;
        serialPortConfig.path = path;
        serialPortConfig.baudRate = baudRate;
        serialPortConfig.dataBits = dataBits;
        serialPortConfig.parity = checkBits;
        serialPortConfig.stopBits = stopBits;

        // 初始化串口
        mSerialPortHelper = SerialPortHelper.getInstance();
        // 设置串口参数
        mSerialPortHelper.setConfigInfo(serialPortConfig);
        // 开启串口
        isOpen = mSerialPortHelper.openDevice();
        if (!isOpen) {
            Log.i(TAG, "串口打开失败！");
            return;
        }
        Log.i(TAG, "串口打开成功！");
        mSerialPortHelper.setSphResultCallback(new SerialPortDataCallback() {
            @Override
            public void onSendData(SerialPortDataEntity sendCom) {
                Log.d(TAG, "发送命令：" + sendCom.commandsHex);

            }

            @Override
            public void onReceiveData(SerialPortDataEntity data) {
                Log.d(TAG, "收到命令：" + data.commandsHex);
                //收到指令，解析并处理,解析有效长度
                byte[] dataByte = data.commands;
                BaseDevCommand baseCommand = CommandDecoder.decodeCmd(dataByte);
                //TODO  模拟设置数据类型
                SerialPortManager.getInstance().receiveSerialData(baseCommand);

            }

            @Override
            public void onComplete() {
                Log.d(TAG, "完成");
            }

            @Override
            public void commTimeOut() {

            }
        });

    }

    public void closeSerialPort() {
        if (isOpen) {
            mSerialPortHelper.closeDevice();
        }
    }

}
