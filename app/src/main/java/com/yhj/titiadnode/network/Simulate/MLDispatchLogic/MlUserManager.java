package com.yhj.titiadnode.network.Simulate.MLDispatchLogic;


import io.netty.channel.Channel;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class MlUserManager {

    //全部在线码农队列，有码的，没额度的，全部的队列
    public static ConcurrentHashMap<String, MLUserService> mluserList = new ConcurrentHashMap<String, MLUserService>();//迭代所有合集，找出按排序规则游戏的码农


//    private static final Logger log = LoggerFactory.getLogger(MlUserManager.class);


    static ConcurrentHashMap<String, String> orderList = new ConcurrentHashMap<String, String>();//

    public static String QueryQrCodeUrl(String orderId) {
        if (orderList.containsKey(orderId))
            return orderList.get(orderId);
        return "";
    }

    public static String PutQrCodeUrl(String orderId, String url) {
        orderList.put(orderId, url);
        return "";
    }

    public static boolean UnlockMlQrcode(String orderId, Integer mlId, String account, Integer accountType, Double pAmt) {
        if (orderList.containsKey(orderId))
            orderList.remove(orderId);

        WorkingQueueManager.UnlockMlQrcode(orderId, mlId, account, accountType, pAmt);

        String key = mlId.intValue() + "";
        if (mluserList.containsKey(key)) {
            unlockokcount++;//解锁次数
            MLUserService tempSv = mluserList.get(key);
            return tempSv.unlockQrCode(orderId, account, accountType, pAmt);
        }
        return false;
    }

    public static boolean SendMsg(String msgJson) {
        for (Map.Entry<String, MLUserService> entry : mluserList.entrySet()) {
            MLUserService tUser = entry.getValue();
            tUser.SendMsg(msgJson);
        }
        return true;
    }


    public static MlQrcodes QueryMlQrcode(String shopID, boolean isprivate, String orderId, Integer accountType, Double pAmt) {

        return null;
    }

    public static MlQrcodes LockMlQrcode(String ShopID, boolean isprivate, String orderId, Integer accountType, Double pAmt) {

        orderList.put(orderId, "");

        return null;
    }

    public static void ClearGrabSheet(String mlid) {
        if (mluserList.containsKey(mlid)) {
//            MLUserService mlUser = mluserList.get(mlid);
//            mlUser.ClearGrabSheet();
        }
    }

    public static void AddQrCode(String mlid, int AccountType) {
        if (mluserList.containsKey(mlid)) {
            MLUserService mlUser = mluserList.get(mlid);
            mlUser.AddQrCode(mlUser.getMlUser(), AccountType);
        }
    }

    public static int lockokcount = 0;
    public static int unlockokcount = 0;
    public static int lockokcount_req = 0;


    public static boolean UpdateOnlineTime(Integer mlid) {
        String key = mlid.intValue() + "";
        if (mluserList.containsKey(key)) {
            MLUserService mlUser = mluserList.get(key);
//            mlUser.setUpdated(new Date());
            mlUser.setUpdated(new Date());//这里必须要刷新时间
//            log.error("检查超时！！！！！！！！！！！！！！！！！！！");

            boolean is = mlUser.IsTimeOut();

            return true;
        }


        return false;
    }

//    public static void RemoveMl(Integer mlIdKey) {
//        String key = mlIdKey.intValue() + "";
//        if (mluserList.containsKey(key)) {
//            mluserList.remove(key);
//        }
//    }


    public static void Bind(int mlid, Channel _Channel) {
        MLUserService ml = GetMLUserService(mlid);
        if (ml != null) {
            ml.Bind(_Channel);
        }
    }

    public static MLUserService GetMLUserServiceByKey(String key) {

        if (mluserList.containsKey(key)) {
//            log.info("码农已经存在服务队列中！！！！mlIdKey="+mlIdKey);
            return mluserList.get(key);
        }
        return null;
    }

    public static MLUserService GetMLUserService(int mlid) {
        String key = mlid + "";
        if (mluserList.containsKey(key)) {
//            log.info("码农已经存在服务队列中！！！！mlIdKey="+mlIdKey);
            return mluserList.get(key);
        }
        return null;
    }

    public static boolean IsMlInService(Integer mlIdKey) {
        String key = mlIdKey.intValue() + "";
        if (mluserList.containsKey(key)) {
//            log.info("码农已经存在服务队列中！！！！mlIdKey="+mlIdKey);
            return true;
        }
        return false;
    }

    public static int qrcount = 0;
    public static int lockedqrcount = 0;
    public static int qrcountall = 0;

    //MlQrcodes
    public static List<MlQrcodes> GetQrCodeList(Integer AccountType, Double tvalue) {
        List<MlQrcodes> qrcodes = new ArrayList<MlQrcodes>();


        qrcountall = lockedqrcount + qrcount;
        return qrcodes;
    }

    public static List<MlUser> GetMlUserList() {

        TreeSet<MLUserService> model = new TreeSet<MLUserService>(new MyMlCompare());//自动排序合集,按时间排序

        for (Map.Entry<String, MLUserService> entry : mluserList.entrySet()) {
            MLUserService tUserSv = entry.getValue();

            model.add(tUserSv);
            MlUser tuser = tUserSv.getMlUser();
            //最近日期在前面
            if (tUserSv.CanForService()) {
                //标记为在线
                tuser.setOnline(true);
            } else {
                //标记为离线
                tuser.setOnline(false);
            }

        }
        List<MlUser> rt = new ArrayList<MlUser>();
        if (model.size() > 0) {
            //匹配是否是指定商户是否使用私有码池，如果是，那么只匹配私有码农 ShopID
            //循环lock,第一个lock成功，那么就不继续
            for (Iterator iter = model.iterator(); iter.hasNext(); ) {
                MLUserService tMlService = (MLUserService) iter.next();
                rt.add(tMlService.getMlUser());
            }
        }
        return rt;
    }

    public static List<Map<String, Object>> getOnLineMlUserList(Integer accountType) {
        return WorkingQueueManager.getOnLineMlUserList(accountType);
    }


    public static boolean IsStringEmpty(String s) {
        if (s == null || s.length() <= 0) {
            return true;
        }
        return false;
    }

    public static boolean StopService(Integer mlId) {
        String key = "" + mlId.intValue();
        if (mluserList.containsKey(key)) {
            unlockokcount++;//解锁次数
            MLUserService tempSv = mluserList.get(key);
            return tempSv.StopService();
        }
        return false;
    }

    public static void UnBind(String userId) {
        MLUserService ml = GetMLUserService(Integer.parseInt(userId));
        if (ml != null) {
            ml.UnBind(userId);
        }
    }

    public static void refreashMlUser(MlUser puser, boolean isClear) {
        String key = puser.getMlid().intValue() + "";

        System.out.println("refreashMlUser：userId=" + key);

        if (mluserList.containsKey(key) && !isClear) {
            UpdateOnlineTime(puser.getMlid());
        } else {
            MLUserService sv = GetMLUserService(puser.getMlid().intValue());//先充缓存里面取
            if (sv == null) {
                sv = new MLUserService();
            }
            sv.init(puser);
            mluserList.put(puser.getMlid().intValue() + "", sv);
//            log.info("AAAAAA  add service to list!!!!!!!!!!!!!!!!!!");
        }
    }
}

