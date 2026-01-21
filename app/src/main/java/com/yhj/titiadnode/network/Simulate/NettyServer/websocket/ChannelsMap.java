package com.yhj.titiadnode.network.Simulate.NettyServer.websocket;

import io.netty.channel.Channel;
import io.netty.channel.group.ChannelGroup;
import io.netty.channel.group.DefaultChannelGroup;
import io.netty.util.concurrent.GlobalEventExecutor;

import java.util.Hashtable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ChannelsMap {

    private static Map<String, Channel> channelMap=new ConcurrentHashMap<String, Channel>();
	private static Map<Channel,String> userMap=new ConcurrentHashMap<Channel,String>();
    
    public static final void add(String userId,Channel ch){

    	if(channelMap.containsKey(userId)){
    		Channel c=channelMap.get(userId);
    		c.close();//关闭前面的
    	}
    	
    	channelMap.put(userId, ch);
		userMap.put(ch,userId);
    	System.out.println("链接个数："+channelMap.size());
    }
    
    public static Channel get(String userId){

    	return channelMap.get(userId);
    }

	public static String getuserid(Channel ch){
		return userMap.get(ch);
	}
    
    public static boolean isExist(Channel ch){
    	return channelMap.containsValue(ch);
    }
    
    public static void remove(String userId){
    	if (channelMap.containsKey(userId)) {
			Channel ch=channelMap.remove(userId);
			if(ch!=null)
				userMap.remove(ch);
		}    	
    }
    
    public static ChannelGroup addToGroup(){
    	ChannelGroup group = new DefaultChannelGroup(GlobalEventExecutor.INSTANCE);  
    	for (String key : channelMap.keySet()) {
			group.add(channelMap.get(key));
		}
    	return group;

    }
    public static Map<String, Channel> GetAll()
	{
		return channelMap;
	}
}
