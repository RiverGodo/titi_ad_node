package com.yhj.titiadnode.network.Simulate.NettyServer.websocket;


import com.yhj.titiadnode.network.Simulate.MLDispatchLogic.KeFuChatTempUser;

import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;

public class SendKefuChatMessageTask implements Runnable {
//    private WebMessage message;
//    public Channel _Channel = null;

    private KeFuChatTempUser mlSv = null;
    private String msg = "";

    public SendKefuChatMessageTask(KeFuChatTempUser pSv, String pmsg) {
        this.mlSv = pSv;
        msg = pmsg;
    }

    public void WriteObject(Channel pChannel, final String msg) {
        ChannelFuture cf = pChannel.writeAndFlush(new TextWebSocketFrame(msg));
        //添加ChannelFutureListener以便在写操作完成后接收通知
        cf.addListener(new ChannelFutureListener() {
            @Override
            public void operationComplete(ChannelFuture future) throws Exception {
                //写操作完成，并没有错误发生
                if (future.isSuccess()) {
//                    System.out.println("successful:"+msg);
                } else {
                    //记录错误
//                    System.out.println("error:"+msg);
                    future.cause().printStackTrace();
                }
            }
        });
    }

    @Override
    public void run() {

        if (mlSv != null && msg != null && msg.length() > 0) {
            if (mlSv._Session != null) {
                Channel _Channel = mlSv._Session._Channel;
                if (_Channel != null && _Channel.isActive()) {

                    WriteObject(_Channel, msg);

                    return;
                }
            }
            return;
        }
    }
}