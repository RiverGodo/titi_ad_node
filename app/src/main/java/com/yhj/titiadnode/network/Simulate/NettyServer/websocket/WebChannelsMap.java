package com.yhj.titiadnode.network.Simulate.NettyServer.websocket;

import com.yhj.titiadnode.network.Simulate.NettyMessage.KickOutNotifyMsg;

import io.netty.channel.Channel;
import io.netty.channel.group.ChannelGroup;
import io.netty.channel.group.DefaultChannelGroup;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import io.netty.util.concurrent.GlobalEventExecutor;

import java.util.Hashtable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class WebChannelsMap {

    private static ConcurrentHashMap<String, Channel> channelMap = new ConcurrentHashMap<String, Channel>();
    private static ConcurrentHashMap<Channel, String> userMap = new ConcurrentHashMap<Channel, String>();

    public static final void add(String userId, Channel ch) {

//        if (channelMap.containsKey(userId)) {
//            Channel c = channelMap.get(userId);
//            System.out.println("g关闭一个连接：" + channelMap.size());
//            if (c != null) {
//                if (!c.equals(ch) && c.isActive())//踢出，并关闭原来的链接
//                {
//                    //先关闭原来的会话和链接 KickOutNotifyMsg
//                    TextWebSocketFrame tws = new TextWebSocketFrame(new KickOutNotifyMsg().ToJosn());
//                    c.writeAndFlush(tws);
//                    c.close();//关闭前面的
//                }
//
//                userMap.remove(c);
//                channelMap.remove(userId);
//            }
//        }

        channelMap.put(userId, ch);
        userMap.put(ch, userId);
        System.out.println("链接个数：" + channelMap.size());
    }

    public static Channel get(String userId) {

        return channelMap.get(userId);
    }

    public static String getuserid(Channel ch) {
        return userMap.get(ch);
    }

    public static boolean isExist(Channel ch) {
        return channelMap.containsValue(ch);
    }

    public static void remove(String userId) {
        if (channelMap.containsKey(userId)) {
            System.out.println("g移除一个连接：userId=" + userId);
            Channel ch = channelMap.remove(userId);
            if (ch != null)
                userMap.remove(ch);
        }
    }

    public static ChannelGroup addToGroup() {
        ChannelGroup group = new DefaultChannelGroup(GlobalEventExecutor.INSTANCE);
        for (String key : channelMap.keySet()) {
            group.add(channelMap.get(key));
        }
        return group;

    }

    public static Map<String, Channel> GetAll() {
        return channelMap;
    }
}
