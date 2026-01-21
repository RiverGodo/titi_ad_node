package com.yhj.titiadnode.data.msg.adnodeToadHost;


import com.yhj.titiadnode.data.msg.BaseDevEntity;
import com.yhj.titiadnode.utils.Constants;

public class AuthenticationDevice extends BaseDevEntity {
    private byte cmdType = Constants.ELEVATOR_AUTHENTICATION;
    private String userName;
    private String password;
    private int adNodeNo = 0;//电梯广告机编号
    private String token;

    public AuthenticationDevice(String userName, String password, int adNodeNo) {
        this.userName = userName;
        this.password = password;
        this.adNodeNo = adNodeNo;
        dataType = cmdType;
    }

    public void setCmdType(byte cmdType) {
        this.cmdType = cmdType;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setAdNodeNo(int adNodeNo) {
        this.adNodeNo = adNodeNo;
    }

    public void setToken(String token) {
        this.token = token;
    }
}
