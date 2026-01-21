package com.yhj.titiadnode.network.Simulate.NettyServer.websocket;


import com.yhj.titiadnode.network.Simulate.MLDispatchLogic.MlUserManager;
import com.yhj.titiadnode.network.Simulate.NettyMessage.KickOutNotifyMsg;
import com.yhj.titiadnode.network.Simulate.service.MlUserHelper;

import io.netty.channel.Channel;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;

public  class BindUserTask implements Runnable {
    private String userId;

    public Channel _Channel=null;

    public BindUserTask(Channel pChannel, String puserId) {
        if(_Channel!=null&&!_Channel.equals(pChannel)&&_Channel.isActive())
        {
            //先关闭原来的会话和链接 KickOutNotifyMsg
            TextWebSocketFrame tws = new TextWebSocketFrame(new KickOutNotifyMsg().ToJosn());
            _Channel.writeAndFlush(tws);
            _Channel.close();
            _Channel=null;

        }
        _Channel=pChannel;
        this.userId = puserId;
    }

    @Override
    public void run() {
        MlUserHelper.getInstance().refreashMlUser(Integer.parseInt(userId),false);
        MlUserManager.Bind(Integer.parseInt(userId),_Channel);
    }
}