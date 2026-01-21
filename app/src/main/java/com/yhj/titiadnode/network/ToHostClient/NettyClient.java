package com.yhj.titiadnode.network.ToHostClient;

import android.util.Log;


import com.yhj.titiadnode.utils.DataUtils;

import java.util.concurrent.TimeUnit;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import io.netty.handler.codec.LengthFieldPrepender;
import io.netty.handler.timeout.IdleStateHandler;

public class NettyClient {
    private static final String TAG = "Client";
    private String host;
    private int port;
    private Bootstrap bootstrap;
    private EventLoopGroup group;

    public NettyClient(String host, int port) {
        this.host = host;
        this.port = port;
        init();
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    private void init() {
        group = new NioEventLoopGroup();
        //客户端必备
        bootstrap = new Bootstrap();
        try {
            bootstrap.group(group)//将线程组传入
                    .channel(NioSocketChannel.class)//指定使用NIO进行网络传输
//                    .remoteAddress(new InetSocketAddress(host, port))//配置要连接服务器的ip地址和端口
                    .handler(new ChannelInitializer<Channel>() {
                        @Override
                        protected void initChannel(Channel channel) throws Exception {
                            //通过LengthFieldPrepender计算报文长度，把这个值存入报文头，并指定大小2字节，2的16次方，即长度不能超过65536
                            channel.pipeline().addLast(new LengthFieldPrepender(2));
                            //TODO 心跳数据发送时间后续确定
                            channel.pipeline().addLast(new IdleStateHandler(1, 0, 0));
                            //对发送的数据做编码-序列化
                            channel.pipeline().addLast(new MsgPackEncoder());

                            //最大长度65536，偏移量0，长度值长度2字节，长度修正值0，丢弃2字节（把存放长度值的2字节消息头丢弃）
                            channel.pipeline().addLast(new LengthFieldBasedFrameDecoder(65536,
                                    0, 2, 0, 2));//
                            //解码
                            channel.pipeline().addLast(new MsgPackDecoder());
                            channel.pipeline().addLast(new ClientHandler(NettyClient.this));
                        }
                    });
        } catch (Exception e) {
            Log.e(TAG, "init Exception 。。。" + e.toString());
        }
    }

    public void connectServer() {
        try {
            if (!DataUtils.isValidIp(host)) {
                return;
            }
            ChannelFuture future = bootstrap.connect(host, port);
            future.addListener((ChannelFutureListener) channelFuture -> {
                if (!channelFuture.isSuccess()) {
                    //重连交给后端线程执行
                    channelFuture.channel().eventLoop().schedule(() -> {
                        System.err.println("重连服务端..." + host);
                        try {
                            connectServer();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }, 3000, TimeUnit.MILLISECONDS);
                } else {
                    System.out.println("服务端连接成功..." + host);
                }
            });
            //对通道关闭进行监听
//            Log.i(TAG, "已连接到服务器。。。"+host);
            future.channel().closeFuture().sync();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
