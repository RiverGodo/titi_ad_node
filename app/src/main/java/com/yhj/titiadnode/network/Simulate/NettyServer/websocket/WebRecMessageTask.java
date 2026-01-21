package com.yhj.titiadnode.network.Simulate.NettyServer.websocket;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yhj.titiadnode.data.msg.adNodeToElevator.CloseDoorCommand;
import com.yhj.titiadnode.utils.DataUtils;
import com.yhj.titiadnode.data.msg.adNodeToElevator.BaseDevCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.HeartBeatCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.OpenDoorCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.TargetFloorCommand;
import com.yhj.titiadnode.logic.ElevatorManager;
import com.yhj.titiadnode.logic.SerialPortManager;
import com.yhj.titiadnode.network.Simulate.MLDispatchLogic.MlUserManager;
import com.yhj.titiadnode.network.Simulate.MLDispatchLogic.WorkingQueueManager;
import com.yhj.titiadnode.network.Simulate.service.MlUserHelper;
import com.yhj.titiadnode.utils.Constants;
import com.yhj.titiadnode.utils.LogUtils;

import java.util.HashSet;
import java.util.Set;

import io.netty.channel.Channel;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;

public class WebRecMessageTask implements Runnable {
    private static final String TAG = "WebRecMessageTask";
    private String message;

    public Channel _Channel = null;

    public WebRecMessageTask(Channel pChannel, String message) {
        _Channel = pChannel;
        this.message = message;
    }

    @Override
    public void run() {
        JSONObject jsonObject = new JSONObject();
//        System.out.println("WebRecMessageTask RRR:" + message);
//处理心跳刷新码农在线时间
        if (message.equals("HeartBeat")) {
            String userId = WebChannelsMap.getuserid(_Channel);
            if (_Channel == null || userId == null) {
                return;
            }

            int account = Integer.parseInt(userId);
            if (account <= 0)
                return;

            System.out.println("Received heart Message - " + message);
            TextWebSocketFrame tws = new TextWebSocketFrame("response heart");
            _Channel.writeAndFlush(tws);
//            System.out.println("RRR: writeAndFlush response heart ");

            MlUserHelper.getInstance().refreashMlUser(account, false);
            MlUserManager.Bind(account, _Channel);

            return;
        }
        try {
            jsonObject = JSON.parseObject(message);
        } catch (Exception ex) {
            System.out.println(message);
            System.out.println(ex);
            return;
        }
        String action = jsonObject.getString("action");
        if (action.equals("bind"))//
        {
            int account = jsonObject.getIntValue("account");
            if (account <= 0)
                return;
//            //刷新码农账户信息
            MlUserHelper.getInstance().refreashMlUser(account, false);
//            //自动添加抢单支付账号
////            MlUserManager.AddQrCode(account, MlBindedAccountTypeDict.UpGrabSheet);
//            //目前先实现默认抓取云闪付，后续要客户端定期检测，支付宝，云闪付，微信的云心状态，主动通知服务端，掉线，离线等等状态
//            //綁定會話
            MlUserManager.Bind(account, _Channel);

            //恢复场景
            WorkingQueueManager.ReConnect(account);
            //反馈参数设置消息包
            //发送消息包 robots
//            var message3 = new { action = "cmd.comdata", cmdObject = msg };
//            string json = message3.ToJson();
            ComMsgPkg pkg = new ComMsgPkg();

        } else if (action.equals("error"))//获取错误编码
        {
            String code = jsonObject.getString("code");

        } else if (action.equals("bye"))//登录退出
        {
            int account = jsonObject.getIntValue("account");
            if (account <= 0)
                return;
            MlUserManager.UnBind(account + "");
            WorkingQueueManager.UserLeave(11, account);
            WorkingQueueManager.UserLeave(44, account);
        } else if (action.equals("codeRes"))//抓到了二维码？
        {
            String mark = jsonObject.getString("mark");
            String money = jsonObject.getString("money");
            String payUrl = jsonObject.getString("code");
            String type = jsonObject.getString("type");
            String account = jsonObject.getString("account");
            MlUserManager.PutQrCodeUrl(mark, payUrl);//刷新订单二维码

        } else if (action.equals("test"))//获取错误编码
        {
        }
        //
        else if (action.equals("user.action.enter_queue"))//用户申请排队
        {
            int payType = jsonObject.getIntValue("payType");
            int mlid = jsonObject.getIntValue("mlid");
            MlUserHelper.getInstance().refreashMlUser(mlid, false);
            //綁定會話
            MlUserManager.Bind(mlid, _Channel);
            WorkingQueueManager.UserEnter(payType, mlid);
        } else if (action.equals("user.action.leave_queue"))//用户申请离队
        {
            int payType = jsonObject.getIntValue("payType");
            int mlid = jsonObject.getIntValue("mlid");
            WorkingQueueManager.UserLeave(payType, mlid);
        } else if (action.equals("user.action.update_queue"))//刷新用户排名权重
        {
            int mlid = jsonObject.getIntValue("mlid");
            WorkingQueueManager.UpdateUserPositon(mlid);
        } else if (action.equals("cmd.comdata"))//电梯模拟数据包
        {
            //推入处理队列
            String cmdObject = jsonObject.getString("cmdObject");
            JSONObject jsoncmdObject = JSON.parseObject(cmdObject);
            byte commandType = jsoncmdObject.getByte("commandType");
//            System.out.println("RRR: Received  " + commandType+"  "+cmdObject);
            BaseDevCommand baseDevCommand = null;
            if (commandType == Constants.HEART_BEAT_COMMAND) {
                baseDevCommand = JSON.parseObject(cmdObject, HeartBeatCommand.class);
            } else if (commandType == Constants.ELEVATOR_OPEN_DOOR) {
                baseDevCommand = JSON.parseObject(cmdObject, OpenDoorCommand.class);
                OpenDoorCommand openDoorCommand = (OpenDoorCommand) baseDevCommand;
                LogUtils.i(TAG, "OpenDoorCommand == " + openDoorCommand.getCurrentFloor());
            } else if (commandType == Constants.TARGET_FLOOR_COMMAND) {
                //直接处理,暂时不丢到队列中
                BaseDevCommand baseDevCommandTemp = JSON.parseObject(cmdObject, TargetFloorCommand.class);
                TargetFloorCommand targetFloorCommand = (TargetFloorCommand) baseDevCommandTemp;
                LogUtils.i(TAG, "targetFloorCommand == " + DataUtils.byteArrayToIntList(targetFloorCommand.getTargetFloorValue()));
                //因有时间差 先直接更新 ==》在这里将数据去重复
                byte[] targetFloorOrigin = targetFloorCommand.getTargetFloorValue();
                Object[] targetFloors = ifRepeat(targetFloorOrigin);
                byte[] targetFloorsBytes = new byte[targetFloors.length];
                for (int i = 0; i < targetFloors.length; i++) {
                    targetFloorsBytes[i] = (byte) targetFloors[i];
                }
                LogUtils.i(TAG, "targetFloorCommand ==去重复 " + DataUtils.byteArrayToIntList(targetFloorsBytes));
                ElevatorManager.getInstance().getElevator().getElevatorInfo().updateLightedKey(targetFloorsBytes);
                ElevatorManager.getInstance().getElevator().updateLightenFloor(targetFloorsBytes);

            }else if(commandType == Constants.CLOSE_DOOR_COMMAND){
                baseDevCommand = JSON.parseObject(cmdObject, CloseDoorCommand.class);
            }

            if (baseDevCommand != null) {
                SerialPortManager.getInstance().receiveSerialData(baseDevCommand);
            }
        }
    }

    public Object[] ifRepeat(byte[] arr) {
        //实例化一个set集合
        Set<Byte> set = new HashSet<Byte>();
        //遍历数组并存入集合,如果元素已存在则不会重复存入
        for (int i = 0; i < arr.length; i++) {
            if (arr[i] != 0) {
                set.add(arr[i]);
            }
        }

        //返回Set集合的数组形式
        return set.toArray();
    }
}