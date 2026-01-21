package com.yhj.titiadnode.network.Simulate.NettyMessage;

import com.alibaba.fastjson.JSON;

public class KickOutNotifyMsg {
    public String ToJosn() {
        return JSON.toJSONString(this);
    }
}
