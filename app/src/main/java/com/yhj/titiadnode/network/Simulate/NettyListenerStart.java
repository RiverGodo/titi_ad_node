package com.yhj.titiadnode.network.Simulate;


import com.yhj.titiadnode.network.Simulate.NettyServer.websocket.NettyWebsocketServer;
import com.yhj.titiadnode.network.Simulate.NettyServer.websocket.WebMessageManager;

public class NettyListenerStart {
    static NettyWebsocketServer _webServer = null;
    public static int _Web_Port = 9899;

    public void Start() {

        System.err.println("nettyListener Startup!");

        new Thread() {

            @Override

            public void run() {

                try {
                    _webServer = new NettyWebsocketServer(NettyListenerStart._Web_Port);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }.start();

        System.err.println("nettyListener end!");
    }

    public void Stop() {
        if (_webServer != null)
            _webServer.stop();
        WebMessageManager.getInstance().stop();
        try {
            Thread.sleep(100);//停止100毫秒，等待数据处理完毕，临时解决办法
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
