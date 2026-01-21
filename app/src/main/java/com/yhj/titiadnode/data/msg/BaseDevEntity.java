package com.yhj.titiadnode.data.msg;

import com.yhj.titiadnode.MyApplication;

/**
 * 与下位机网络通信基类
 */
public class BaseDevEntity {
    public byte requestHead = (byte) 0xBB;
    public byte dataType;
    public String signToken;

    public String deviceId;

    public BaseDevEntity() {
        deviceId = MyApplication.getDeviceId();
    }

    public byte getRequestHead() {
        return requestHead;
    }

    public void setRequestHead(byte requestHead) {
        this.requestHead = requestHead;
    }

    public byte getDataType() {
        return dataType;
    }

    public void setDataType(byte dataType) {
        this.dataType = dataType;
    }

    public String getSignToken() {
        return signToken;
    }

    public void setSignToken(String signToken) {
        this.signToken = signToken;
    }
}
