package com.yhj.titiadnode.data.msg;

/**
 * 与用户app通信实体
 */
public class BaseUserEntity {
    public byte requestHead = (byte) 0xBB;
    /**
     * 唯一标识id
     */
    public String userId;
    public byte dataType;
    public String signToken;

    /**
     * 请求指令时间戳
     */
    public long reqTimestamp;

    public long getReqTimestamp() {
        return reqTimestamp;
    }

    public void setReqTimestamp(long reqTimestamp) {
        this.reqTimestamp = reqTimestamp;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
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
