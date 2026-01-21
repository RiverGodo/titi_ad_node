package com.yhj.titiadnode.data.msg.adnodeToadHost;

public class AdHostInfo {
    private int deviceNum;
    private String deviceID;
    private String deviceIP;
    private int nettyPort;

    public AdHostInfo() {
    }

    public AdHostInfo(int deviceNum, String deviceID, String deviceIP, int nettyPort) {
        this.deviceNum = deviceNum;
        this.deviceID = deviceID;
        this.deviceIP = deviceIP;
        this.nettyPort = nettyPort;
    }

    public int getDeviceNum() {
        return deviceNum;
    }

    public void setDeviceNum(int deviceNum) {
        this.deviceNum = deviceNum;
    }

    public String getDeviceID() {
        return deviceID;
    }

    public void setDeviceID(String deviceID) {
        this.deviceID = deviceID;
    }

    public String getDeviceIP() {
        return deviceIP;
    }

    public void setDeviceIP(String deviceIP) {
        this.deviceIP = deviceIP;
    }

    public int getNettyPort() {
        return nettyPort;
    }

    public void setNettyPort(int nettyPort) {
        this.nettyPort = nettyPort;
    }
}
