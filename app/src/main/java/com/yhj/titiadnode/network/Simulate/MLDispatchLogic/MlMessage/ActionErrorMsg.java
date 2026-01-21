package com.yhj.titiadnode.network.Simulate.MLDispatchLogic.MlMessage;

import com.alibaba.fastjson.JSON;

public class ActionErrorMsg {

    private   String error;
    private String action="user.action";//指令名称

    public ActionErrorMsg(String msg) {
        error=msg;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    private  String cmd="cmd.error";
    public String getCmd() {
        return cmd;
    }

    public void setCmd(String cmd) {
        this.cmd = cmd;
    }



    public String ToJosn()
    {
        String jsonStr= JSON.toJSONString(this);
        return jsonStr;
    }


    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
