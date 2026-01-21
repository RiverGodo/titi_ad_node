package com.yhj.titiadnode.network.Simulate.NettyServer.websocket;


import com.yhj.titiadnode.network.Simulate.MLDispatchLogic.MLUserService;

import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;

import java.util.Map;

public class SendMessageTask implements Runnable {
//    private WebMessage message;
//    public Channel _Channel = null;

    private MLUserService mlSv = null;
    private String msg = "";

    public SendMessageTask(MLUserService pSv, String pmsg) {
        this.mlSv = pSv;
        msg = pmsg;
    }

//    public SendMessageTask(WebMessage message) {
//        this.message = message;
//    }

//    public SendMessageTask(String pmsg) {
//        msg = pmsg;
//    }

    public  void WriteObject( Channel pChannel,final String msg)
    {
        ChannelFuture cf =pChannel.writeAndFlush(new TextWebSocketFrame(msg));
        //添加ChannelFutureListener以便在写操作完成后接收通知
        cf.addListener(new ChannelFutureListener() {
            @Override
            public void operationComplete(ChannelFuture future) throws Exception {
                //写操作完成，并没有错误发生
                if (future.isSuccess()){
//                    System.out.println("successful:"+msg);
                }else{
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
                Channel   _Channel = mlSv._Session._Channel;
                if (_Channel != null && _Channel.isActive()) {
//                    TextWebSocketFrame tws = new TextWebSocketFrame(msg);
//                    _Channel.writeAndFlush(tws);
                    WriteObject(_Channel,msg);
//                    try {
//                        Thread.sleep(2);
//                    } catch (InterruptedException e) {
//                        e.printStackTrace();
//                    }
                    return;
                }
            }
            return;
        }

//        if (message == null && (msg == null || msg.equals(""))) {
//            try {
//                Thread.sleep(2);
//            } catch (InterruptedException e) {
//                e.printStackTrace();
//            }
//            return;
//        }
//
//        String jsonStr = msg;
//        if (message != null) {
//            jsonStr = JSON.toJSONString(message);
//        }
//
//
//        if (_Channel != null && _Channel.isActive()) {
//            TextWebSocketFrame tws = new TextWebSocketFrame(jsonStr);
//            _Channel.writeAndFlush(tws);
//            try {
//                Thread.sleep(2);
//            } catch (InterruptedException e) {
//                e.printStackTrace();
//            }
//            return;
//        }

//
//        if (message != null && message.getMlid().length() > 2) {
//            Channel channel = WebChannelsMap.get(message.getMlid());
//
//            if (channel != null && channel.isActive()) {
//                TextWebSocketFrame tws = new TextWebSocketFrame(jsonStr);
//                channel.writeAndFlush(tws);
//                try {
//                    Thread.sleep(2);
//                } catch (InterruptedException e) {
//                    e.printStackTrace();
//                }
//            }
//        } else {
//            //广播到所有人
//            Map<String, Channel> channelMap = WebChannelsMap.GetAll();
//            for (String key : channelMap.keySet()) {
//                Channel channel = channelMap.get(key);
//                if (channel != null && channel.isActive()) {
//                    TextWebSocketFrame tws = new TextWebSocketFrame(jsonStr);
//                    channel.writeAndFlush(tws);
//                    try {
//                        Thread.sleep(2);
//                    } catch (InterruptedException e) {
//                        e.printStackTrace();
//                    }
//                }
//            }
//        }
    }
}