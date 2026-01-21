package com.yhj.titiadnode.network.Simulate.MLDispatchLogic.MlMessage;

import com.alibaba.fastjson.JSON;

public class OrderNotifyMsg {

    public static final String Pay="Pay";//支付订单通知
    public static  final String Proxy="Proxy";//代付订单通知
    public static  final String Received="Received";//到款确认通知
    public static  final String ProxyAudited="ProxyAudited";//代付审核通过通知
    public static  final String ProxyGrab="ProxyGrab";//代付抢单通知


    private String action="OrderNotify";//指令名称

    public static  OrderNotifyMsg CreateOrderNotifyMsg_Pay(String pdesc,int pppayType)
    {
        OrderNotifyMsg msg=new OrderNotifyMsg(  pdesc,OrderNotifyMsg.Pay,  pppayType);
        return msg;
    }
    public static  OrderNotifyMsg CreateOrderNotifyMsg_Proxy(String pdesc,int pppayType)
    {
        OrderNotifyMsg msg=new OrderNotifyMsg(  pdesc,OrderNotifyMsg.Proxy,  pppayType);
        return msg;
    }
    public static  OrderNotifyMsg CreateOrderNotifyMsg_Received(String pdesc,int pppayType)
    {
        OrderNotifyMsg msg=new OrderNotifyMsg(  pdesc,OrderNotifyMsg.Received,  pppayType);
        return msg;
    }
    public static  OrderNotifyMsg CreateOrderNotifyMsg_ProxyAudited(String pdesc,int pppayType)
    {
        OrderNotifyMsg msg=new OrderNotifyMsg(  pdesc,OrderNotifyMsg.ProxyAudited,  pppayType);
        return msg;
    }
    public static  OrderNotifyMsg CreateOrderNotifyMsg_ProxyGrab(String pdesc,int pppayType)
    {
        OrderNotifyMsg msg=new OrderNotifyMsg(  pdesc,OrderNotifyMsg.ProxyGrab,  pppayType);
        return msg;
    }

    private  String desc="";
    public OrderNotifyMsg(String pdesc,String pcmd,int pppayType) {
        desc=pdesc;
        cmd=pcmd;
        payType=pppayType;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    private  String cmd=Pay;
    public String getCmd() {
        return cmd;
    }

    private String msg="订单通知!";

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


    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public int getPayType() {
        return payType;
    }

    public void setPayType(int payType) {
        this.payType = payType;
    }
}
