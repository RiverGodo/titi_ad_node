package com.yhj.serialportlib;

import android.os.Message;
import android.util.Log;


import com.yhj.serialportlib.entity.SerialPortDataEntity;
import com.yhj.serialportlib.listener.SerialPortDataCallback;
import com.yhj.serialportlib.utils.SphConcurrentComUtils;

import java.util.HashMap;
import java.util.Map;


/**
 * 串口数据处理
 */
public class SerialPortDataHandle {
    private static final String TAG = "SerialPortDataHandle";
    /**
     * 当前处理中的命令
     */
    private SerialPortDataEntity currentCommand;

    /**
     * 下位机发送数据指令备份
     */
    private Map<Integer, SerialPortDataEntity> writeDataEntityList = new HashMap<>();
    /**
     * 数据回调
     */
    private SerialPortDataCallback onResultCallback;

    /**
     * 发送、接收串口超时控制
     */
    private SphHandler sphHandler;

    /**
     * 数据同步控制
     */
    private SphConcurrentComUtils concurrentCom;

    /**
     * 超时handle what值
     */
    private static final int TIMEOUT_WHAT = 1;
    /**
     * 发送命令
     */
    private static final int SENDCMD_WHAT = 2;
    /**
     * 接收命令
     */
    private static final int RECEIVECMD_WHAT = 3;
    /**
     * 完成
     */
    private static final int COMPLETECMD_WHAT = 4;

    /**
     * 心跳数据计时
     */
    private static final int DATA_COMM_CHECK_WHAT = 5;

    /**
     * 心跳数据check时间时长
     */
    private static final int DATA_COMM_CHECK_INTERVAL = 2000;

    public SerialPortDataHandle() {
        sphHandler = new SphHandler(this);
    }

    /**
     * 串口写入数据
     */
    public void writeData() {
        //CurrentCmdEntity 已被置空，需要重新去获取
//        if (concurrentCom.getCurrentCmdEntity() == null) {
        if (concurrentCom == null) {
            return;
        }
        if (!concurrentCom.isCmdEmpty()) {
            currentCommand = concurrentCom.get();
            writeDataEntityList.put(currentCommand.id, currentCommand);
            // 设置了超时时间，会在延时的超时时间再执行写数据一次，如果没有收到确认消息，会重复发送
            if (currentCommand.timeOut > 0) {
                Message message = new Message();
                message.what = TIMEOUT_WHAT;
                message.obj = currentCommand.id;
                if (!sphHandler.hasMessages(TIMEOUT_WHAT)) {
                    sphHandler.sendMessageDelayed(message, currentCommand.timeOut);
                }
//                sphHandler.sendEmptyMessageDelayed(TIMEOUT_WHAT, currentCommand.timeOut);
            }

            Log.i(TAG, " writeData SerialPortJNI writePort ");
            SerialPortJNI.writePort(currentCommand.commands);
            if (onResultCallback != null) {
                onResultCallback.onSendData(currentCommand);
            }
        }
//        }
    }


    /**
     * 根据配置对串口数据进行处理，已经读取到串口数据
     *
     * @param bytes 当前读取的数据字节数组
     */
    public void processingRecData(byte[] bytes) {
        resultCallback(bytes);
        sphHandler.sendEmptyMessageDelayed(DATA_COMM_CHECK_WHAT, DATA_COMM_CHECK_INTERVAL);
        //TODO 指令确认， [2] commandType [3]serialNum
//        if (bytes[2] == Constants.CONFIRM_COMMAND_TYPE) {
//        handleConfirmCmd(bytes);
//        }
    }

    /**
     * 指令确认，确认是否重发，确认逻辑：
     * 1：和上一条发出的指令type是否一致
     * 2：和上一条发出的指令的serialNum是否加1
     * [2] commandType [3]serialNum
     *
     * @param datas
     */
    private void handleConfirmCmd(byte[] datas) {
        SerialPortDataEntity serialPortData = null;
        for (Map.Entry<Integer, SerialPortDataEntity> entry : writeDataEntityList.entrySet()) {
            if (datas[2] == entry.getValue().commands[2]) {
                serialPortData = entry.getValue();
                if (datas[3] == entry.getValue().commands[3] + 1) {
                    break;
                }
            }
        }
        if (serialPortData != null) {
            writeDataEntityList.remove(serialPortData.id);
            resetReWriteFlags();
        }
    }


    /**
     * 判断数据是否读取完成，通过回调输出读取数据
     */
    private void resultCallback(byte[] resultBytes) {
        if (onResultCallback == null) {
            reInit();
            return;
        }
        sendMessage(new SerialPortDataEntity(resultBytes), RECEIVECMD_WHAT);
        reInit();
    }

    /**
     * 重置数据
     */
    private void reInit() {
        if (currentCommand == null) {
            return;
        }
        int receiveCount = currentCommand.receiveCount;
        if (receiveCount > 1) {
            currentCommand.receiveCount = receiveCount - 1;
            return;
        }
//        resetReWriteFlags();
    }

    /**
     * 数据接收完成，恢复写数据线程
     */
    private void resetReWriteFlags() {
        sphHandler.removeMessages(TIMEOUT_WHAT);
        if (onResultCallback != null) {
            sendMessage(null, COMPLETECMD_WHAT);
        }
    }


    /**
     * 添加串口发送命令
     *
     * @param command
     */
    public void addCommands(SerialPortDataEntity command) {
        // 初始化同步控制
        if (concurrentCom == null) {
            concurrentCom = new SphConcurrentComUtils();
        }
        concurrentCom.addCommands(command);
    }

    /**
     * 写入命令
     */
    private void reWriteCmdOrExit(Message msg) {
        int msgId = msg.arg1;
        SerialPortDataEntity currentCommand = getCommandInBackUp(msgId);
        if (currentCommand != null && currentCommand.reWriteCom) {
            // todo 重复次数
            int times = currentCommand.reWriteTimes;
            Log.i(TAG, " reWriteCmdOrExit " + times);
            if (times > 0) {
                // 这里让指令编号加 1,同时替换备份中数据
                currentCommand.commands[3] += 1;
                writeDataEntityList.put(currentCommand.id, currentCommand);
                SerialPortJNI.writePort(currentCommand.commands);
                //延迟指定时间执行times次数 reWriteCmdOrExit
                sphHandler.sendEmptyMessageDelayed(TIMEOUT_WHAT, currentCommand.timeOut);
                currentCommand.reWriteTimes = times - 1;
                if (onResultCallback != null) {
                    onResultCallback.onSendData(currentCommand);
                }
            } else {
                //times < 0，已经发送了规定的次数
//                resetReWriteFlags();
            }
        } else {
            //currentCommand 为空，已经删除了，可能已经收到确认指令
//            resetReWriteFlags();
        }
    }

    private SerialPortDataEntity getCommandInBackUp(int msgId) {
        return writeDataEntityList.get(msgId);
    }

    /**
     * 设置数据回调
     *
     * @param onResultCallback 数据回调
     */
    public void setSphResultCallback(SerialPortDataCallback onResultCallback) {
        this.onResultCallback = onResultCallback;
    }


    /**
     * 发送串口数据到主线程
     *
     * @param sphCmdEntity 串口数据
     * @param what         数据标识
     */
    private void sendMessage(SerialPortDataEntity sphCmdEntity, int what) {
        Message message = new Message();
        message.what = what;
        message.obj = sphCmdEntity;
        sphHandler.sendMessage(message);
    }


    /**
     * 数据通过Handler发送到主线程
     */
    private static class SphHandler extends android.os.Handler {
        private SerialPortDataHandle dataHandle;

        public SphHandler(SerialPortDataHandle dataHandle) {
            this.dataHandle = dataHandle;
        }

        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            dataHandle.handleMsg(msg);
        }
    }

    /**
     * 处理数据回调
     *
     * @param msg
     */
    private void handleMsg(Message msg) {
        switch (msg.what) {
            case TIMEOUT_WHAT:
                Log.i(TAG, " receiveData TIMEOUT_WHAT ");
                reWriteCmdOrExit(msg);
                break;
            case SENDCMD_WHAT:
                onResultCallback.onSendData((SerialPortDataEntity) msg.obj);
                break;
            case RECEIVECMD_WHAT:
                onResultCallback.onReceiveData((SerialPortDataEntity) msg.obj);
                break;
            case COMPLETECMD_WHAT:
                onResultCallback.onComplete();
                break;
            case DATA_COMM_CHECK_WHAT:
                onResultCallback.commTimeOut();
                break;

            default:
                break;
        }
    }
}
