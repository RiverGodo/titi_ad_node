package com.yhj.titiadnode.network.Simulate.NettyServer.websocket;


import com.alibaba.fastjson.JSONObject;
import com.yhj.titiadnode.network.Simulate.MLDispatchLogic.KeFuChatTempUser;
import com.yhj.titiadnode.network.Simulate.MLDispatchLogic.MLUserService;
import com.yhj.titiadnode.network.Simulate.MLDispatchLogic.MlUserManager;
import com.yhj.titiadnode.thread.TaskThreadPool;

import io.netty.channel.Channel;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.*;

//消息分发
public class WebMessageManager {
    private static WebMessageManager manager;
    //    private ConcurrentLinkedQueue<WebMessage> mMessageQueue = new ConcurrentLinkedQueue<WebMessage>();
    //FixedThreadPool  适用场景：可用于Web服务瞬时削峰，但需注意长时间持续高峰情况造成的队列阻塞。
//    private ThreadPoolExecutor mPoolExecutor = new ThreadPoolExecutor(0, 1000, 1, TimeUnit.SECONDS, new LinkedBlockingQueue<Runnable>(), new ThreadPoolExecutor.AbortPolicy());
    private static final int CPU_COUNT = Runtime.getRuntime().availableProcessors();
    //CachedThreadPool 适用场景：快速处理大量耗时较短的任务，如Netty的NIO接受请求时，可使用CachedThreadPool。
//    private ThreadPoolExecutor mPoolExecutor = new ThreadPoolExecutor(0, Integer.MAX_VALUE, 20, TimeUnit.SECONDS, new SynchronousQueue<Runnable>(), new ThreadPoolExecutor.AbortPolicy());
//    private static final int CORE_POOL_SIZE = Math.max(2, Math.min(CPU_COUNT - 1, 5)) * 5;
//    BlockingQueue<Runnable> workQueue = new LinkedBlockingQueue<Runnable>(250);
//    private ThreadPoolExecutor mPoolExecutor = new ThreadPoolExecutor(CORE_POOL_SIZE, 120, 1000, TimeUnit.MILLISECONDS, workQueue);

//    private ThreadPoolExecutor mPoolExecutorSendMsg = new ThreadPoolExecutor(0, Integer.MAX_VALUE, 20, TimeUnit.SECONDS, new SynchronousQueue<Runnable>(), new ThreadPoolExecutor.AbortPolicy());

    //接收到的消息处理
//    private ConcurrentLinkedQueue<String> mRecQueue = new ConcurrentLinkedQueue<String>();
    private WebMessageManager() {
    }

    public static WebMessageManager getInstance() {
        if (manager == null) {
            synchronized (WebMessageManager.class) {
                if (manager == null) {
                    manager = new WebMessageManager();
                }
            }
        }
        return manager;
    }

    //TODO::要改造成按會話順序來處理
    public void BindUser(Channel ch, String userId) {
        TaskThreadPool.getInstance().createPool().execute(new BindUserTask(ch, userId));
    }

    public void recWebMessage(Channel ch, String message) {
        TaskThreadPool.getInstance().createPool().execute(new WebRecMessageTask(ch, message));
    }

    public void sendWebMessage(Channel ch, String message) {
        TaskThreadPool.getInstance().createPool().execute(() -> {
            TextWebSocketFrame tws = new TextWebSocketFrame(message);
            ch.writeAndFlush(tws);
            System.out.println("RRR: sendWebMessage " + message);
        });
    }

    public void putMessage(WebMessage message) {
        try {
            if (message != null) {
                MLUserService sv = MlUserManager.GetMLUserServiceByKey(message.getMlid());
                if (sv != null) {
                    new SendMessageTask(sv, message.ToJosn()).run();
                }
            }
//                mPoolExecutorSendMsg.execute(new SendMessageTask(message));

        } catch (Exception e) {
        }
//        mMessageQueue.add(message);
    }

    public void SendGetQrCodeUrl(String secret, int AccountType, String mlUid, String orderId, Double amt) {

        //发送抓码信息
        WebMessage msg = new WebMessage();
        msg.setMlid(mlUid);
        msg.setDesc(orderId);
        msg.setMoney(amt + "");
        boolean isNeedToSend = false;

        if (!isNeedToSend) return;

        Map<String, String> params = new HashMap<String, String>();
        params.put("money", msg.getMoney());
        params.put("mark", msg.getDesc());
//        String token = MD5Util.md5(MapUtil.createLinkString(params) + secret).toLowerCase();//客户端也要按这个来做签名修改，最好增加一个时间戳参数
//        msg.setToken(token);
        putMessage(msg);

    }

    //直接发送消息
    public void SendMessage(WebMessage message) {
        if (message != null) {
//            mPoolExecutorSendMsg.execute(new SendMessageTask(message));
            MLUserService sv = MlUserManager.GetMLUserServiceByKey(message.getMlid());
            if (sv != null) {
                new SendMessageTask(sv, message.ToJosn()).run();
            }

        }
    }

    public void SendMessageToAll(String message) {
        if (message != null) {
            for (Map.Entry<String, MLUserService> entry : MlUserManager.mluserList.entrySet()) {
                MLUserService mlUserSv = entry.getValue();
                if (mlUserSv._Session != null && mlUserSv._Session._Channel != null && mlUserSv._Session._Channel.isActive()) {
                    SendMessageTask ttt = new SendMessageTask(mlUserSv, message);
                    ttt.run();
                }
            }

        }
    }

    //
    public void SendMessage(KeFuChatTempUser mlUserSv, String message) {
        if (message != null) {
            SendKefuChatMessageTask ttt = new SendKefuChatMessageTask(mlUserSv, message);
//            mPoolExecutorSendMsg.execute(ttt);
            ttt.run();
        }
    }

    public void SendMessage(MLUserService mlUserSv, String message) {
        if (message != null) {
            SendMessageTask ttt = new SendMessageTask(mlUserSv, message);
//            mPoolExecutorSendMsg.execute(ttt);
            ttt.run();
        }
    }

//    public void SendMessage(Channel pChannel, WebMessage message) {
//        if (message != null) {
//            SendMessageTask ttt = new SendMessageTask(message);
//            if (ttt != null) {
//                ttt._Channel = pChannel;
//            }
////            mPoolExecutorSendMsg.execute(ttt);
//            ttt.run();
//        }
//    }
//    public void SendMessage(Channel pChannel, String messageJson) {
//        if (messageJson != null) {
//            SendMessageTask ttt = new SendMessageTask(messageJson);
//            if (ttt != null) {
//                ttt._Channel = pChannel;
//            }
////            mPoolExecutorSendMsg.execute(ttt);
//            ttt.run();
//        }
//    }

//    public void processMsg() {
//
//        try {
//            WebMessage message = mMessageQueue.remove();
//            if (message != null)
//                TaskThreadPool.getInstance().createPool().execute(new SendMessageTask(message));
//
//        }catch (Exception e) {
//        }
//
//    }
//    public void processRecMsg2() {
//        try {
//            String jsonTxt = mRecQueue.remove();
//            if (jsonTxt != null)
//                mPoolExecutor.execute(new WebRecMessageTask(jsonTxt));
//        }catch (Exception e) {
//        }
//    }

    public void stop() {
//        Log.debug("MessageManager-> stop()... ");
//        mMessageQueue.clear();
//        TaskThreadPool.getInstance().createPool().shutdownNow();
//        mPoolExecutorSendMsg.shutdownNow();
    }


}