package com.yhj.titiadnode.network.Simulate.NettyServer.websocket;

import com.alibaba.fastjson.JSON;

public class WebMessage {

    private String mlid="";

    public String getMlid() {
        return mlid;
    }
    public void setMlid(String mlid) {
        this.mlid = mlid;
    }

    private String action="";//指令名称
    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }
    private String code="";
    public String getCode() {
        return code;
    }
    public void setCode(String code) {
        this.code = code;
    }

    private String desc="";//订单编号

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    private  String money="";

    public String getMoney() {
        return money;
    }

    public void setMoney(String money) {
        this.money = money;
    }

    private  String al_id="";//阿里账户id？？？主动收款专用字段
    public String getAl_id() {
        return al_id;
    }

    public void setAl_id(String al_id) {
        this.al_id = al_id;
    }

    private String token="";
    public String getToken() {
        return token;
    }
    public void setToken(String token) {
        this.token = token;
    }

    public String getOrderType() {
        return orderType;
    }

    public void setOrderType(String orderType) {
        this.orderType = orderType;
    }

    private String orderType;

    public String ToJosn()
    {
        String jsonStr= JSON.toJSONString(this);
        return jsonStr;
    }


}
