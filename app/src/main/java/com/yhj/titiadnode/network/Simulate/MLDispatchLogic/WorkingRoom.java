package com.yhj.titiadnode.network.Simulate.MLDispatchLogic;

import com.yhj.titiadnode.network.Simulate.service.MlUserHelper;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

///二代工作间，实时订单，码农工作任务监控，一清二楚
public class WorkingRoom {

    private MLUserService mlAdminService;
    //在线码农队列
    ConcurrentHashMap<String, MLUserService> memberList = new ConcurrentHashMap<String, MLUserService>();//
    private int AdminId;

    public WorkingRoom(int proomAdminId) {
        AdminId = proomAdminId;
        MLUserService mlS = MlUserManager.GetMLUserService(proomAdminId);
        if (mlS == null) {
            //创建，并推入到队列
            MlUserHelper.getInstance().refreashMlUser(proomAdminId, false);
        }
        mlAdminService = MlUserManager.GetMLUserService(proomAdminId);
        if (mlAdminService == null) {
            //打印失败日志
//            log.info("初始化 二代房间失败  error workingRoom!!proomAdminId="+proomAdminId);
            mlAdminService = new MLUserService();
            mlAdminService.SetMlUser(new MlUser());
        }
    }

    //    private static final Logger log = LoggerFactory.getLogger(WorkingRoom.class);
    //工作间管理员
    private MlUser admin = null;

    public MlUser getAdmin() {
        return admin;
    }

    public void setAdmin(MlUser admin) {
        this.admin = admin;
    }

    public void EnterUser(MLUserService mlS) {

        MlUser puser = mlS.getMlUser();
        String key = puser.getMlid().intValue() + "";
        if (memberList.containsKey(key)) {

        } else {
            memberList.put(puser.getMlid().intValue() + "", mlS);
//            log.info("AAAAAA  EnterUser  to workingRoom!!key="+key);
        }

    }

    public void UserLeave(MLUserService mlS) {
        MlUser puser = mlS.getMlUser();
        String key = puser.getMlid().intValue() + "";
        if (memberList.containsKey(key)) {
            memberList.remove(key);
        }
    }

    //工作间最近50 条订单记录，满50，删除最后一条，新订单插入第一个位置 MlOrder
    ConcurrentHashMap<String, MlOrder> orderList = new ConcurrentHashMap<String, MlOrder>();//
    ConcurrentLinkedQueue<MlOrder> ids = new ConcurrentLinkedQueue<MlOrder>();
    TreeSet<MlOrder> model = new TreeSet<MlOrder>(new MyOrderCompare());//自动排序合集,按时间排序


    //ConcurrentLinkedQueue
    public void PushOrder(MlOrder order) {
        String key = order.getId();
        orderList.put(key, order);
//        ids.add(key);
        model.add(order);
        if (orderList.size() > 50) {
            MlOrder to = ids.poll();
            if (to != null) {
                RemoveOrder(to.getId());
            }
        }
    }

    public void RemoveOrder(String orderId) {
        if (orderList.containsKey(orderId)) {
            MlOrder order = orderList.remove(orderId);
            if (order != null) {
                model.remove(order);
                ids.remove(order);
            }
        }
    }

    public List<MlOrder> GetList() {
        List<MlOrder> rt = new ArrayList<MlOrder>();
        if (model.size() > 0) {
            for (Iterator iter = model.iterator(); iter.hasNext(); ) {
                MlOrder tMlService = (MlOrder) iter.next();
                rt.add(tMlService);
            }
        }
        return rt;
    }

    public boolean BroadcastMsg(String msgJson) {

        //memberList
        for (Map.Entry<String, MLUserService> entry : memberList.entrySet()) {
            MLUserService tUser = entry.getValue();
            MsgHelper.SendMsg(tUser, msgJson);
        }
        return false;
    }
}

class MyOrderCompare implements Comparator//定义比较器
{
    public int compare(Object o1, Object o2) {
        MlOrder s1 = (MlOrder) o1;
        MlOrder s2 = (MlOrder) o2;
        int num = s2.getCreated().compareTo(s1.getCreated());//倒序排序,这里要确认结果
        return num;
    }
}