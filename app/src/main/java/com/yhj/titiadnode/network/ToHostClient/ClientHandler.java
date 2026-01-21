package com.yhj.titiadnode.network.ToHostClient;

import android.util.Log;

import com.alibaba.fastjson.JSON;
import com.yhj.titiadnode.MyApplication;
import com.yhj.titiadnode.data.msg.adNodeToElevator.ElevatorInfo;
import com.yhj.titiadnode.data.msg.adnodeToadHost.AuthenticationDevice;
import com.yhj.titiadnode.data.msg.adnodeToadHost.HeartDataEntity;
import com.yhj.titiadnode.logic.ElevatorManager;
import com.yhj.titiadnode.logic.NettyDataManager;
import com.yhj.titiadnode.utils.Constants;
import com.yhj.titiadnode.utils.LogUtils;
import com.yhj.titiadnode.utils.SharedPreferenceUtil;

import java.util.concurrent.TimeUnit;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.EventLoop;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;

public class ClientHandler extends ChannelInboundHandlerAdapter {
    private static final String TAG = "ClientHandler";
    private NettyClient nettyClient;

    public ClientHandler(NettyClient nettyClient) {
        this.nettyClient = nettyClient;
    }

    //客户端读取到网络数据后的处理
    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        NettyDataBean nettyDataBean = (NettyDataBean) msg;
        //存入队列
        byte dataType = nettyDataBean.getDataType();
        LogUtils.i(TAG, " ClientHandler channelRead " + dataType + " " + ctx.channel().remoteAddress() + "  " + nettyDataBean.getDataStr());
        switch (dataType) {
            case Constants.ELEVATOR_AUTHENTICATION:
                //TODO 根据配置信息，发送deviceID,用户名，密码，设备编号
                NettyDataManager.getInstance().saveElevatorSession(ctx);
                String getConfigUserName = (String) SharedPreferenceUtil.getInstance().get(MyApplication.getApplicationCtx(), Constants.GET_CONFIG_USER_NAME_KEY, "");
                String getConfigPwd = (String) SharedPreferenceUtil.getInstance().get(MyApplication.getApplicationCtx(), Constants.GET_CONFIG_PASSWORD_KEY, "");

                NettyDataBean sendBean = new NettyDataBean();
                AuthenticationDevice authenticationDevice = new AuthenticationDevice(getConfigUserName, getConfigPwd, ElevatorManager.getInstance().elevatorProxy.getElevatorNum());
                sendBean.setReqTimestamp(System.currentTimeMillis());
                sendBean.setDataType(authenticationDevice.getDataType());
                sendBean.setDataStr(JSON.toJSONString(authenticationDevice));
                //直接发送
                ctx.write(sendBean);
                LogUtils.i(TAG, "ctx.write AuthenticationDevice" + dataType + " " + sendBean.getDataStr());
                ctx.flush();

                //存储会话
                break;
            default:
                NettyDataManager.getInstance().putNettyDataIn(nettyDataBean);
                break;

        }
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        NettyDataManager.getInstance().saveElevatorSession(ctx);
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        super.userEventTriggered(ctx, evt);

        if (evt instanceof IdleStateEvent) {
            if (((IdleStateEvent) evt).state() == IdleState.READER_IDLE) {
                ElevatorInfo elevatorInfo = ElevatorManager.getInstance().getElevator().getElevatorInfo();
                HeartDataEntity heartDataRequest = new HeartDataEntity();
                heartDataRequest.setElevatorEntity(elevatorInfo);
                NettyDataManager.getInstance().putNettyDataOut(heartDataRequest);
            }
        } else {
            super.userEventTriggered(ctx, evt);
        }
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        final EventLoop loop = ctx.channel().eventLoop();
        Log.d(TAG, "reConnect 11 " + loop.isShutdown());
        NettyDataManager.getInstance().removeElevatorSession(ctx);
        loop.schedule(() -> {
            Log.d(TAG, "channelInactive -reConnect " + ctx.channel().remoteAddress());
            try {
                nettyClient.connectServer();
            } catch (Exception e) {
                Log.d(TAG, "channelInactive -reConnect Exception " + e);
                e.printStackTrace();
            }
        }, 1L, TimeUnit.SECONDS);
        super.channelInactive(ctx);
    }


}
