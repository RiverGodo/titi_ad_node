package com.yhj.titiadnode.network.ToHostClient;

import org.msgpack.annotation.Message;

@Message
public class NettyDataBean {
    private byte dataType;
    private String dataStr;

    /**
     * 请求指令时间戳
     */
    public long reqTimestamp;

    public NettyDataBean() {
    }

    public NettyDataBean(byte dataType, String dataStr) {
        this.dataType = dataType;
        this.dataStr = dataStr;
    }

    public long getReqTimestamp() {
        return reqTimestamp;
    }

    public void setReqTimestamp(long reqTimestamp) {
        this.reqTimestamp = reqTimestamp;
    }

    public byte getDataType() {
        return dataType;
    }

    public void setDataType(byte dataType) {
        this.dataType = dataType;
    }

    public String getDataStr() {
        return dataStr;
    }

    public void setDataStr(String dataStr) {
        this.dataStr = dataStr;
    }

    @Override
    public String toString() {
        return "NettyDataBean{" +
                "dataType=" + dataType +
                ", dataStr='" + dataStr + '\'' +
                '}';
    }
}
