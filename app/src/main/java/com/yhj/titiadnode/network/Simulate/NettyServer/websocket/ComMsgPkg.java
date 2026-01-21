package com.yhj.titiadnode.network.Simulate.NettyServer.websocket;

import com.alibaba.fastjson.JSON;

public class ComMsgPkg {
    public  String action;
    public String ToJosn() {
        return JSON.toJSONString(this);
    }
}
