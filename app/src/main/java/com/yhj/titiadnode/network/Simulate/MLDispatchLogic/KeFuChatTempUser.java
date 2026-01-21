package com.yhj.titiadnode.network.Simulate.MLDispatchLogic;


import com.yhj.titiadnode.network.Simulate.NettyServer.websocket.WebMessageManager;

import io.netty.channel.Channel;


import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class KeFuChatTempUser {


    public TempIoSession _Session=null;

    public void Bind(Channel _Channel)
    {
        if(_Channel==null)
            return;
        if(_Session==null)
        {
            _Session=new TempIoSession();
        }
        _Session._UserSV=this;
        _Session._Channel=_Channel;
    }

    public void UnBind(String userId) {
        _Session._Channel=null;
    }

    /**
     * 最后心跳时间
     */
    private Date lastHertDate = new Date();  //当前的时间0秒
    //关联码农
    private MlUser user;

    public MlUser getMlUser() {
        return user;
    }

    public Date getUpdated() {
        if (user != null)
            return this.user.getUpdated();
        return new Date();
    }


    public void init(MlUser puser) {
        user = puser;
    }


    public int timeoutcount = 0;

    public boolean IsTimeOut() {

        //没有会话，通道被关闭，通道不是在活跃状态
//        if(_Session==null||_Session._Channel==null||!_Session._Channel.isActive())
//        {
//            return true;
//        }
        //心跳超过当前时间6秒，设置为停止状态
        //毫秒ms
        long diff = new Date().getTime() - lastHertDate.getTime();
        long diffSeconds = diff / 1000;

//        long diffMinutes = diff / (60 * 1000) % 60;
//        long diffHours = diff / (60 * 60 * 1000) % 24;
//        long diffDays = diff / (24 * 60 * 60 * 1000);

//        System.out.print("两个时间相差：");
//        System.out.print(diffDays + " 天, ");
//        System.out.print(diffHours + " 小时, ");
//        System.out.print(diffMinutes + " 分钟, ");
//        System.out.print(diffSeconds + " 秒.");
//等待21秒内没有重连成功的客户端
        if (diffSeconds > 31)//心跳超过30秒判断为断线，测试阶段 31 秒定义为掉线，这里要按心跳时间调整
        {
            timeoutcount++;
//            log.info("会话 id=" + this.user.getMlid() + "  心跳超时，不在提供服务！！！");
            return true;
        }

        return false;//
    }


    public void SetMlUser(MlUser mlUser) {
        user = mlUser;
    }
    public void setUpdated(Date date) {
        lastHertDate = date;
        timeoutcount = 0;//重置超时次数
        if (user != null) {
            user.setUpdated(date);
        }
    }



    //这里要改造成一个消息队列，按顺序发送，要不同一个会话，会有问题
    public void SendMsg(String msg)
    {
        if(_Session!=null&&_Session._Channel!=null&&_Session._Channel.isActive())
        {
            WebMessageManager.getInstance().SendMessage(this,msg);
        }
        else
        {
//            log.error("客服会话 id=" + this.user.getMlid() + "  发送消息失败，没有Bind 绑定消息通道 ... ");
        }
    }
}
