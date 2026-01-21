package com.yhj.titiadnode.network.Simulate.MLDispatchLogic.MlMessage;

import com.alibaba.fastjson.JSON;

public class UpdateUserQueueIndexMsg {

    public UpdateUserQueueIndexMsg(int pindex,int ppayType)
    {
        this.index=pindex;
        this.payType=ppayType;
    }

    private String action="user.action";//指令名称
    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    private  String cmd="cmd.position";
    public String getCmd() {
        return cmd;
    }
    private String msg="刷新排队位置";

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }
    public void setCmd(String cmd) {
        this.cmd = cmd;
    }
    private  int index=0;//位置
    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    private  int payType=0;
    public int getPayType() {
        return payType;
    }

    public void setPayType(int payType) {
        this.payType = payType;
    }

    public String ToJosn()
    {
        String jsonStr= JSON.toJSONString(this);
        return jsonStr;
    }


}
