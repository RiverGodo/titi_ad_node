package com.yhj.titiadnode.network.Simulate.MLDispatchLogic.MlMessage;

import com.alibaba.fastjson.JSON;

public class UserInworkingMsg {

    private String action="user.action";//指令名称

    public UserInworkingMsg(int pppayType) {
        payType=pppayType;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    private  String cmd="cmd.working";
    public String getCmd() {
        return cmd;
    }

    private String msg="正在处理接单";

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public void setCmd(String cmd) {
        this.cmd = cmd;
    }

    private int payType=0;

    public String ToJosn()
    {
        String jsonStr= JSON.toJSONString(this);
        return jsonStr;
    }


    public int getPayType() {
        return payType;
    }

    public void setPayType(int payType) {
        this.payType = payType;
    }
}
