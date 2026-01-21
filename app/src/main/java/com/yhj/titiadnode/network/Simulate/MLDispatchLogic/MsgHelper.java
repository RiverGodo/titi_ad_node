package com.yhj.titiadnode.network.Simulate.MLDispatchLogic;

import com.yhj.titiadnode.network.Simulate.MLDispatchLogic.MlMessage.ActionErrorMsg;
import com.yhj.titiadnode.network.Simulate.MLDispatchLogic.MlMessage.OrderNotifyMsg;
import com.yhj.titiadnode.network.Simulate.MLDispatchLogic.MlMessage.UpdateUserQueueIndexMsg;
import com.yhj.titiadnode.network.Simulate.MLDispatchLogic.MlMessage.UserLeaveMsg;

public class MsgHelper {

    public static  boolean SendMsg_Pay(MLUserService mlSv,String pdesc,int pppayType)
    {
        OrderNotifyMsg msg=new OrderNotifyMsg(  pdesc,OrderNotifyMsg.Pay,  pppayType);
        return SendMsg(mlSv,msg.ToJosn());
    }

    public static  boolean SendMsg_Proxy(MLUserService mlSv,String pdesc,int pppayType)
    {
        OrderNotifyMsg msg=new OrderNotifyMsg(  pdesc,OrderNotifyMsg.Proxy,  pppayType);
        return SendMsg(mlSv,msg.ToJosn());
    }

    public static  boolean SendMsg_Received(MLUserService mlSv,String pdesc,int pppayType)
    {
        OrderNotifyMsg msg=new OrderNotifyMsg(  pdesc,OrderNotifyMsg.Received,  pppayType);
        return SendMsg(mlSv,msg.ToJosn());
    }

    public static  boolean SendMsg_ProxyAudited(MLUserService mlSv,String pdesc,int pppayType)
    {
        OrderNotifyMsg msg=new OrderNotifyMsg(  pdesc,OrderNotifyMsg.ProxyAudited,  pppayType);
        return SendMsg(mlSv,msg.ToJosn());
    }

    public static  boolean SendMsg_ProxyGrab(MLUserService mlSv,String pdesc,int pppayType)
    {
        OrderNotifyMsg msg=new OrderNotifyMsg(  pdesc,OrderNotifyMsg.ProxyGrab,  pppayType);
        return SendMsg(mlSv,msg.ToJosn());
    }

    public static boolean SendMsg(MLUserService mlSv,String msgJson) {
        mlSv.SendMsg(msgJson);
        return  true;
    }
    //发送位置通知
    public static void SendMlUserQuequeIndex(MLUserService mlSv,int position,int payType) {

        UpdateUserQueueIndexMsg msg=new UpdateUserQueueIndexMsg(position,payType);
        msg.setAction("user.action");
        msg.setCmd("cmd.position");
        msg.setPayType(payType);
        mlSv.SendMsg(msg.ToJosn());

    }
    public static void SendError(MLUserService mlSv,String msgtxt) {

        ActionErrorMsg msg=new ActionErrorMsg(msgtxt);
        msg.setAction("user.action");
        msg.setCmd("cmd.error");
        msg.setError(msgtxt);
        mlSv.SendMsg(msg.ToJosn());

    }
    //发送位置通知
    public  static   void SendQuequeIndex(MLUserService mlSv,int pindex,int ppayType)
    {
        if(mlSv!=null)
        {UpdateUserQueueIndexMsg msg=new UpdateUserQueueIndexMsg(pindex,ppayType);
            mlSv.SendMsg(msg.ToJosn());
        }
    }
    public static   void SendErrorMsg(MLUserService mlSv,String msg)
    {
        if(mlSv!=null)
        {
            mlSv.SendMsg(new ActionErrorMsg(msg).ToJosn());
        }
    }

    public static void SendUserLeve(MLUserService mlSv,int payType) {
        if(mlSv!=null)
        {
            mlSv.SendMsg(new UserLeaveMsg(payType).ToJosn());
        }
    }
}
