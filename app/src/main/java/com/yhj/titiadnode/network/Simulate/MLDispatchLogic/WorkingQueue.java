package com.yhj.titiadnode.network.Simulate.MLDispatchLogic;



import com.yhj.titiadnode.network.Simulate.MLDispatchLogic.MlMessage.NewTaskReminderMsg;
import com.yhj.titiadnode.network.Simulate.MLDispatchLogic.MlMessage.UpdateUserQueueIndexMsg;
import com.yhj.titiadnode.network.Simulate.MLDispatchLogic.MlMessage.UserEnterMsg;
import com.yhj.titiadnode.network.Simulate.MLDispatchLogic.MlMessage.UserInworkingMsg;
import com.yhj.titiadnode.network.Simulate.MLDispatchLogic.MlMessage.UserLeaveMsg;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class WorkingQueue {

    private int AcctountType;

    public WorkingQueue(int pAcctountType) {
        AcctountType = pAcctountType;
    }

//    private static final Logger log = LoggerFactory.getLogger(MlUserManager.class);

    //用户点击【开始抢单】进入队列，用户点击停止抢单，雷凯等待队列
    private ConcurrentHashMap<String, WorkingItem> freeList = new ConcurrentHashMap<String, WorkingItem>();//迭代所有合集，找出按排序规则游戏的码农
    private ConcurrentHashMap<String, WorkingItem> workingList = new ConcurrentHashMap<String, WorkingItem>();//

    public boolean UnlockMlQrcode(String orderId, Integer mlId, String account, Integer accountType, Double pAmt) {
        String key = mlId.intValue() + "";
        WorkingItem item = workingList.remove(key);
        //通知可以重新接单
        if (item != null) {
            NotifyNewTaskReminderMsg(item);
        }
        return true;
    }

    //码农进入队列，开始接单
    //1 不在工作队列，也不在等待队列，那么追加到队列的尾部
    //如果在工作队列，或者在等待队列，那么不做任何操作
    public boolean EnterUser(MLUserService mlS, int payType) {

        CheckTimeOutWorkingItem();
        String key = mlS.getMlUser().getMlid().intValue() + "";
        if (workingList.containsKey(key)) {
            //通知客户端，正在收款工作中....
            //提醒不可以重新排队，如果客户端状态是，排队中，切换到不可以排队状态
            MsgHelper.SendErrorMsg(mlS, "有订单未处理,请5秒后重试！");
            NotifyInWorkingMsg(workingList.get(key));
            return true;
        }

        if (freeList.containsKey(key)) {
            //通知排队当前状态和位置
            WorkingItem work = freeList.get(key);
            NotifyUpdateUserQueueIndexMsg(work);
            return true;
        }


        return true;
    }

    /**
     * 获取排除中的码农列表
     * @return
     */
    public List<Map<String, Object>> getWorkingMlUserList(Integer accountType) {
        List<Map<String, Object>> mlUserList = new ArrayList<>();

        for (Map.Entry<String, WorkingItem> entry : freeList.entrySet()) {
            WorkingItem item = entry.getValue();
            if (item._MlServie == null) {
                continue;
            }

            if(accountType!=null && item._accountType!=null && item._accountType.intValue()!=accountType.intValue()){
               continue;
            }

            if (item._MlServie.getMlUser() != null) {
//                Map mlUser= MapUtil.fromObject(item._MlServie.getMlUser());
//                mlUser.put("accountType",item._accountType);
//                mlUser.put("position",item.get_MyPositionIndex());
//
//                mlUserList.add(mlUser);
            }
        }

        return mlUserList;
    }

    private void NotifyUserEnter(WorkingItem work) {
        work._MlServie.SendMsg(new UserEnterMsg(this.getAcctountType()).ToJosn());
    }

    private void NotifyUserLeve(WorkingItem work) {
        work._MlServie.SendMsg(new UserLeaveMsg(this.getAcctountType()).ToJosn());
    }

    private void NotifyUpdateUserQueueIndexMsg(WorkingItem mlS) {
        MLUserService mlServie = mlS._MlServie;
        UpdateUserQueueIndexMsg msg = new UpdateUserQueueIndexMsg(mlS.get_MyPositionIndex(), this.getAcctountType());//位置更新构造消息包
        mlServie.SendMsg(msg.ToJosn());
    }


    private void CheckTimeOutWorkingItem() {
        for (Map.Entry<String, WorkingItem> entry : workingList.entrySet()) {
            WorkingItem tUserSv = entry.getValue();
            long diff = new Date().getTime() - tUserSv.getlastLockDate().getTime();
            long diffSeconds = diff - 4 * 1000 * (60 + 1);//4分钟 比其他地方多4 秒超时 保证安全性
//            log.info("diff=" + diff + " diffSeconds=" + diffSeconds);
            //超时，自动解锁
            String keyUeserId = tUserSv._MlServie.getMlUser().getMlid().intValue() + "";
            if (diffSeconds > 0) {
                WorkingItem tempCode = workingList.remove(keyUeserId);
                //超时解锁订单
                tUserSv._MlServie.unlockQrCode(tUserSv._orderId, tUserSv._account, tUserSv._accountType, tUserSv._pAmt);
//                log.info(" 超时解锁工作对象 ===" + keyUeserId + " diffSeconds=" + diffSeconds);
                //先判断订单状态是否为未支付状态，是就取消订单，并解冻冻结部分保证金
                //通知客户端，可以新接单了
                NotifyNewTaskReminderMsg(tUserSv);

            }
        }

    }

    private void NotifyNewTaskReminderMsg(WorkingItem mlServie) {
        NewTaskReminderMsg msg = new NewTaskReminderMsg(this.getAcctountType());//没有在任务中，可以开始接单了
        mlServie._MlServie.SendMsg(msg.ToJosn());
    }

    //用户在工作队列，不可以离开
    //用户在等待队列，可以移除
    public boolean UserLeave(MLUserService mlS, int payType) {
        if (mlS == null) {
            return false;
        }
        int mlid = mlS.getMlUser().getMlid().intValue();
        String key = mlid + "";
        if (freeList.containsKey(key)) {
            WorkingItem work = freeList.remove(key);
            if (work == null)
                return false;
            ReOrderQueue();//重新排序并广播消息
            //发送离开成功消息
            NotifyUserLeve(work);
            return true;
        } else {
            if (workingList.containsKey(key)) {
                MsgHelper.SendErrorMsg(mlS, "用户还有订单未处理！！！");
                NotifyInWorkingMsg(workingList.get(key));
            } else {
                //发送失败信息
//                MsgHelper.SendErrorMsg(mlS, "用户已经不在工作队列！！！");
                NotifyUserLeve(mlS);
            }
        }
        return false;
    }

    private void NotifyUserLeve(MLUserService mlS) {
        mlS.SendMsg(new UserLeaveMsg(this.getAcctountType()).ToJosn());
    }


    //通知正在工作中...
    private void NotifyInWorkingMsg(WorkingItem workingItem) {
        UserInworkingMsg msg = new UserInworkingMsg(this.getAcctountType());
        workingItem._MlServie.SendMsg(msg.ToJosn());
    }

    //重新排序所有用户，并且广播通知所有人排队人
    public void ReOrderQueue() {
        //发送排队中的，所有码农，各自的消息
        TreeSet<WorkingItem> model = new TreeSet<WorkingItem>(new MyMlQueueOrderCompare());//自动排序合集,按时间排序
        for (Map.Entry<String, WorkingItem> entry : freeList.entrySet()) {
            WorkingItem work = entry.getValue();
            model.add(work);
        }
        int ssss = model.size();
        int step = ssss / 15;
        if (step == 0) step = 1;
        if (model.size() > 0) {
            int i = 0;
            for (Iterator iter = model.iterator(); iter.hasNext(); ) {
                WorkingItem work = (WorkingItem) iter.next();
                work.set_MyPositionIndex(i + 1);
                i++;
                //这里按人数过滤，在线人数多，那么间隔通知
                if (i > 10) {
                    if (ssss > 1000) {
                        step = 30;
                    } else if (ssss > 500) {
                        step = 16;
                    } else if (ssss > 250) {
                        step = 8;
                    } else if (ssss > 200) {
                        step = 6;
                    } else if (ssss > 50) {
                        step = 3;
                    } else {
                        step = 3;
                    }
                    if (i % step == 0) {
                        NotifyUpdateUserQueueIndexMsg(work);
                    }
                } else {
                        NotifyUpdateUserQueueIndexMsg(work);
                }

            }
        }
    }

    public MlQrcodes QueryMlQrcode(String shopID, boolean isprivate, String orderId, Integer accountType, Double pAmt) {
//检测超时的工作码农，并移除工作队列
        //不做任何排序规则判断，只按权重 排序
        // _WeightOfPreemptiveOrder=0;//排序值按这个来重新调整，排序值=当前位置-权重，那么值越小，越靠前，那么排序位置重新按索引值赋值
        TreeSet<WorkingItem> model = new TreeSet<WorkingItem>(new MyMlQueueOrderCompare());//自动排序合集,按时间排序
        for (Map.Entry<String, WorkingItem> entry : freeList.entrySet()) {
            WorkingItem work = entry.getValue();
            MLUserService tUser = work._MlServie;
            String error="";

        }

        if (model.size() > 0) {
            //匹配是否是指定商户是否使用私有码池，如果是，那么只匹配私有码农 ShopID
            //循环lock,第一个lock成功，那么就不继续
            for (Iterator iter = model.iterator(); iter.hasNext(); ) {
                WorkingItem work = (WorkingItem) iter.next();
                MLUserService tMlService = work._MlServie;
                MlQrcodes qrcode = tMlService.QueryQrCode(orderId, accountType, pAmt);
                String keyUeserId = tMlService.getMlUser().getMlid().intValue() + "";
                if (qrcode != null) {
                    return qrcode;
                } else {
                    //没有码，那么移除掉
                    freeList.remove(keyUeserId);
                    NotifyUserLeve(work);
                }
            }
        }
        return null;
    }

    public MlQrcodes LockMlQrcode(String ShopID, boolean isprivate, String orderId, Integer accountType, Double pAmt) {

        //检测超时的工作码农，并移除工作队列
        //不做任何排序规则判断，只按权重 排序
        // _WeightOfPreemptiveOrder=0;//排序值按这个来重新调整，排序值=当前位置-权重，那么值越小，越靠前，那么排序位置重新按索引值赋值
        TreeSet<WorkingItem> model = new TreeSet<WorkingItem>(new MyMlQueueOrderCompare());//自动排序合集,按时间排序
        for (Map.Entry<String, WorkingItem> entry : freeList.entrySet()) {
            WorkingItem work = entry.getValue();
            MLUserService tUser = work._MlServie;
            String error="";

        }

        if (model.size() > 0) {
            //匹配是否是指定商户是否使用私有码池，如果是，那么只匹配私有码农 ShopID
            //循环lock,第一个lock成功，那么就不继续
            for (Iterator iter = model.iterator(); iter.hasNext(); ) {
                WorkingItem work = (WorkingItem) iter.next();
                MLUserService tMlService = work._MlServie;
                MlQrcodes qrcode = tMlService.lockQrCode(orderId, accountType, pAmt);
                String keyUeserId = tMlService.getMlUser().getMlid().intValue() + "";
                if (qrcode != null) {
                    //移除空闲队列，进入到工作队列
                    freeList.remove(keyUeserId);
                    //推入工作队列
//                    WorkingItem ttwork = new WorkingItem(tMlService, orderId, qrcode.getBindedAccount(), accountType, pAmt);
//                    ttwork.setlastLockDate(new Date());
//                    workingList.put(keyUeserId, ttwork);
//                    //通知到队列其他人，重新排序
//                    ReOrderQueue();
                    return qrcode;
                } else {
                    //没有码，那么移除掉
                    freeList.remove(keyUeserId);
                }
            }
        }
        return null;
    }


    public int getAcctountType() {
        return AcctountType;
    }

    public void setAcctountType(int acctountType) {
        AcctountType = acctountType;
    }

    public boolean ReConnect(int mlid) {
        MLUserService mlS = MlUserManager.GetMLUserService(mlid);
        String key = mlid + "";
        if (workingList.containsKey(key)) {
            MsgHelper.SendErrorMsg(mlS, "有订单未处理,请5秒后重试！");
            NotifyInWorkingMsg(workingList.get(key));
            return true;
        }
        if (freeList.containsKey(key)) {
            //通知排队当前状态和位置
            WorkingItem work = freeList.get(key);
            NotifyUserEnter(work);
            NotifyUpdateUserQueueIndexMsg(work);
            return true;
        }
        return false;
    }

    public void UpdateUserPositon(int mlid) {
        MLUserService mlS = MlUserManager.GetMLUserService(mlid);
        String key = mlid + "";
        if (freeList.containsKey(key)) {
            WorkingItem work = freeList.get(key);
            if(work.get_WeightOfPreemptiveOrder()>=-3)//只给3次点击机会
            {
                work.set_WeightOfPreemptiveOrder(work.get_WeightOfPreemptiveOrder() - 1);
                MsgHelper.SendErrorMsg(mlS, "恭喜，你的排名已经提前，请不要重复申请！");
            }
        }
    }


}
