package com.yhj.titiadnode.network.Simulate.MLDispatchLogic;



import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class WorkingQueueManager {

    private static ConcurrentHashMap<String, WorkingQueue> WorkingQueuelist = new ConcurrentHashMap<String, WorkingQueue>();


    public static List<Map<String, Object>> getOnLineMlUserList(Integer accountType) {
        List<Map<String, Object>> mlUserList = new ArrayList<>();

        for (Map.Entry<String, WorkingQueue> entry : WorkingQueuelist.entrySet()) {
            WorkingQueue tqueue = entry.getValue();
            List<Map<String, Object>> workingList= tqueue.getWorkingMlUserList(accountType);
            mlUserList.addAll(workingList);
        }

        return mlUserList;
    }


    public static boolean UserEnter(int payType, int mlid) {
        //mlid
        WorkingQueue wq = GetWorkingQueue(payType);
        MLUserService mlS = MlUserManager.GetMLUserService(mlid);
        if (mlS == null) {
            return false;
        }
        wq.EnterUser(mlS, payType);
//        WorkingRoomManager.UserEnter((mlid));  //登录上来就必须要这个
        return true;
    }

    public static boolean UserLeave(int payType, int mlid) {
        WorkingQueue wq = GetWorkingQueue(payType);
        MLUserService mlS = MlUserManager.GetMLUserService(mlid);
        if (mlS == null) {
            return false;
        }
        wq.UserLeave(mlS, payType);
//        WorkingRoomManager.UserLeave(mlid); // 离开就接收不到消息了
        return true;
    }

    public static MlQrcodes QueryMlQrcode(String shopID, boolean isprivate, String orderId, Integer accountType, Double pAmt) {
        WorkingQueue workQueue = GetWorkingQueue(accountType);
        if (workQueue != null) {
            return workQueue.QueryMlQrcode(shopID, isprivate, orderId, accountType, pAmt);
        }
        return null;
    }

    public static MlQrcodes LockMlQrcode(String ShopID, boolean isprivate, String orderId, Integer accountType, Double pAmt) {
        WorkingQueue workQueue = GetWorkingQueue(accountType);
        if (workQueue != null) {
            return workQueue.LockMlQrcode(ShopID, isprivate, orderId, accountType, pAmt);
        }
        return null;
    }

    public static boolean UnlockMlQrcode(String orderId, Integer mlId, String account, Integer accountType, Double pAmt) {
        WorkingQueue workQueue = GetWorkingQueue(accountType);
        if (workQueue != null) {
            WorkingRoomManager.RemoveOrder(mlId, orderId);
            return workQueue.UnlockMlQrcode(orderId, mlId, account, accountType, pAmt);
        }
        return true;
    }

    private static WorkingQueue GetWorkingQueue(Integer AcctountType) {

        WorkingQueue tempQueue = null;
        String key = AcctountType.intValue() + "";
        if (WorkingQueuelist.containsKey(key)) {
            return WorkingQueuelist.get(key);
        } else {
            tempQueue = new WorkingQueue(AcctountType);
            WorkingQueuelist.put(key, tempQueue);
        }
        return tempQueue;
    }


    public static void UpdateUserPositon(int mlid) {

        //限制最后刷新时间，不能重复刷

        //客户端也要限制3秒内，只能刷一次

        //刷新用户权重，重新排序，重新排名
        for (Map.Entry<String, WorkingQueue> entry : WorkingQueuelist.entrySet()) {
            WorkingQueue tqueue = entry.getValue();
            tqueue.UpdateUserPositon(mlid);
        }

    }

    public static void ReConnect(int mlid) {
//
        for (Map.Entry<String, WorkingQueue> entry : WorkingQueuelist.entrySet()) {
            WorkingQueue tqueue = entry.getValue();
            tqueue.ReConnect(mlid);
        }
    }


}
