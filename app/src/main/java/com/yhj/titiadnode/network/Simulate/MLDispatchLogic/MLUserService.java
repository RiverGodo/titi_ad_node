package com.yhj.titiadnode.network.Simulate.MLDispatchLogic;

import com.yhj.titiadnode.network.Simulate.NettyServer.websocket.WebMessageManager;

import io.netty.channel.Channel;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MLUserService {
//    private final Logger log = LoggerFactory.getLogger(this.getClass());

    public IoSession _Session = null;

    public void Bind(Channel _Channel) {
        if (_Channel == null)
            return;
        if (_Session == null) {
            _Session = new IoSession();
        }
        _Session._UserSV = this;
        _Session._Channel = _Channel;

        if (user != null)//加入上级管理员房间
        {
            WorkingRoomManager.UserEnter((user.getMlid().intValue()));
        }

    }

    public void UnBind(String userId) {
        _Session._Channel = null;
    }

    /**
     * 最后心跳时间
     */
    private Date lastHertDate = new Date();  //当前的时间0秒
    //关联码农
    private MlUser user;

    public MlUser getMlUser() {
        return user;
    }

    public Date getUpdated() {
        if (user != null)
            return this.user.getUpdated();
        return new Date();
    }

    public void ClearGrabSheet() {
//        AlipayGrabSheet_List11.clear();
//        WxGrabSheet_List44.clear();
//        UpGrabSheet_List77.clear();
    }

    public void AddQrCode(MlUser puser, int AccountType) {
        String key = "" + AccountType;//判断变码

        MlQrcodes qr = new MlQrcodes();

        Integer taccountType = AccountType;
        ConcurrentHashMap<String, MlQrcodes> tlist = GetCodeList(taccountType);
        if (tlist != null && !tlist.containsKey(key)) {
            tlist.put(key, qr);
        } else {
//            log.info("key=" + key + " 找不到码池队列！");
        }
    }



    //使用中的码池表，锁定状态，不可以使用
    private ConcurrentHashMap<String, MlQrcodes> mMlQrcodesLockList = new ConcurrentHashMap<String, MlQrcodes>();



    public MlQrcodes QueryQrCode(String oderId, Integer accountType, Double pAmt) {
        ConcurrentHashMap<String, MlQrcodes> tlist = GetCodeList(accountType);

        return null;
    }

    //更加类型和金额 lock指定码
    public MlQrcodes lockQrCode(String oderId, Integer accountType, Double pAmt) {
        ConcurrentHashMap<String, MlQrcodes> tlist = GetCodeList(accountType);

        return null;
    }

    public double ddd = 0.00001;

    //刷新缓存账户余额
    public boolean update_waitTransAmt_cache(String account, Double pAmt) {
        return true;
    }

    //刷新保定金余额


    //刷新剩余额度

    //这里必须按照订单id 来解锁，要不后续人工解锁，会解锁别人的锁定码，造成混乱 add by lbl

    public boolean unlockQrCode(String orderId, String account, Integer accountType, Double pAmt) {
        //通过码农Id，账户account,账户类型 accountType,金额，解锁相关收款码
        String key = accountType + "_" + account + "_" + pAmt;//账户+金额 ，类型已经区分了，这里不做区分，一个账户可能同时存在两个类型，所以，类型也要加入key

        return false;
    }

    private ConcurrentHashMap<String, ConcurrentHashMap<String, MlQrcodes>> codelist = new ConcurrentHashMap<String, ConcurrentHashMap<String, MlQrcodes>>();

    private ConcurrentHashMap<String, MlQrcodes> GetCodeList(Integer AcctountType) {

        ConcurrentHashMap<String, MlQrcodes> tempList = null;

        if (AcctountType == null || AcctountType.intValue() == 0) {
            tempList = AlipayFixed_List1;
            tempList.putAll(AlipayChange_List2);
            tempList.putAll(AlipayTransfer_List3);
            tempList.putAll(WxFixed_List4);
            tempList.putAll(WxChange_List5);
            tempList.putAll(WxTransfer_List6);
            tempList.putAll(UpFixed_List7);
            tempList.putAll(UpChange_List8);
            tempList.putAll(UpTransfer_List9);
            tempList.putAll(AlipayGrabSheet_List11);
            tempList.putAll(WxGrabSheet_List44);
            tempList.putAll(UpGrabSheet_List77);
            return tempList;
        }

        String key = AcctountType.intValue() + "";
        int acci = AcctountType.intValue();
        if (codelist.containsKey(key)) {
            return codelist.get(key);
        }

        if (tempList != null)
            codelist.put(acci + "", tempList);

        return tempList;
    }

    //关联的付款账户  MlBindedAccounts
    private ConcurrentHashMap<String, Object> mMlBindedAccounts = new ConcurrentHashMap<String, Object>();


    //关联的付款码列表 MlQrcodes ,账号如果不是固码账号，那么会自动生成一张变码对象，插入到码表
    //轮询的时候只要针对码表就可以了
    private ConcurrentHashMap<String, MlQrcodes> AlipayFixed_List1 = new ConcurrentHashMap<String, MlQrcodes>();
    private ConcurrentHashMap<String, MlQrcodes> AlipayChange_List2 = new ConcurrentHashMap<String, MlQrcodes>();
    private ConcurrentHashMap<String, MlQrcodes> AlipayTransfer_List3 = new ConcurrentHashMap<String, MlQrcodes>();

    private ConcurrentHashMap<String, MlQrcodes> WxFixed_List4 = new ConcurrentHashMap<String, MlQrcodes>();
    private ConcurrentHashMap<String, MlQrcodes> WxChange_List5 = new ConcurrentHashMap<String, MlQrcodes>();
    private ConcurrentHashMap<String, MlQrcodes> WxTransfer_List6 = new ConcurrentHashMap<String, MlQrcodes>();

    private ConcurrentHashMap<String, MlQrcodes> UpFixed_List7 = new ConcurrentHashMap<String, MlQrcodes>();
    private ConcurrentHashMap<String, MlQrcodes> UpChange_List8 = new ConcurrentHashMap<String, MlQrcodes>();
    private ConcurrentHashMap<String, MlQrcodes> UpTransfer_List9 = new ConcurrentHashMap<String, MlQrcodes>();

    private ConcurrentHashMap<String, MlQrcodes> AlipayGrabSheet_List11 = new ConcurrentHashMap<String, MlQrcodes>();
    private ConcurrentHashMap<String, MlQrcodes> WxGrabSheet_List44 = new ConcurrentHashMap<String, MlQrcodes>();
    private ConcurrentHashMap<String, MlQrcodes> UpGrabSheet_List77 = new ConcurrentHashMap<String, MlQrcodes>();

    public void Clear() {

        codelist.clear();//

        mMlBindedAccounts.clear();//初始化，清空

        AlipayFixed_List1.clear();
        AlipayChange_List2.clear();
        AlipayTransfer_List3.clear();

        WxFixed_List4.clear();
        WxChange_List5.clear();
        WxTransfer_List6.clear();

        UpFixed_List7.clear();
        UpChange_List8.clear();
        UpTransfer_List9.clear();

        AlipayGrabSheet_List11.clear();
        WxGrabSheet_List44.clear();
        UpGrabSheet_List77.clear();
    }

    public ConcurrentHashMap<String, MlQrcodes> getMlQrcodes() {
        return AlipayFixed_List1;
    }

    public boolean CanForService() {

        //增加判断websocket 通道状态的判断，如果通道为活跃状态，那么标记为可服务状态，接收到任何消息流，都会刷新最后活动时间

        if (IsTimeOut())//心跳超过10秒判断为断线
        {
            return false;
        }
        //根据类型查找账号，如果没有账户，那么返回false
        if (mMlBindedAccounts == null || mMlBindedAccounts.size() <= 0)
            return false;
        return true;//
    }


    public int timeoutcount = 0;

    public boolean IsTimeOut() {

        //没有会话，通道被关闭，通道不是在活跃状态
//        if(_Session==null||_Session._Channel==null||!_Session._Channel.isActive())
//        {
//            return true;
//        }
        //心跳超过当前时间6秒，设置为停止状态
        //毫秒ms
        long diff = new Date().getTime() - lastHertDate.getTime();
        long diffSeconds = diff / 1000;

//        long diffMinutes = diff / (60 * 1000) % 60;
//        long diffHours = diff / (60 * 60 * 1000) % 24;
//        long diffDays = diff / (24 * 60 * 60 * 1000);

//        System.out.print("两个时间相差：");
//        System.out.print(diffDays + " 天, ");
//        System.out.print(diffHours + " 小时, ");
//        System.out.print(diffMinutes + " 分钟, ");
//        System.out.print(diffSeconds + " 秒.");
//等待21秒内没有重连成功的客户端
        if (diffSeconds > 60 * 60) //这离改为 1 小时 心跳超过30秒判断为断线，测试阶段 31 秒定义为掉线，这里要按心跳时间调整
        {
            timeoutcount++;
//            log.info("码农id=" + this.user.getMlid() + "  心跳超时，不在提供服务，超时1 小时！");
            return true;
        }

        return false;//
    }


    public void SetMlUser(MlUser mlUser) {
        user = mlUser;
    }

    public void setUpdated(Date date) {
        lastHertDate = date;
        timeoutcount = 0;//重置超时次数
        if (user != null) {
            user.setUpdated(date);
        }
    }

    public boolean StopService() {
        this.Clear();
        return true;
    }

    //这里要改造成一个消息队列，按顺序发送，要不同一个会话，会有问题
    public void SendMsg(String msg) {
        if (_Session != null && _Session._Channel != null && _Session._Channel.isActive()) {
            WebMessageManager.getInstance().SendMessage(this, msg);
        } else {
//            log.error("码农id=" + this.user.getMlid() + "  发送消息失败，没有Bind 绑定消息通道 ... ");
        }
    }


    public void init(MlUser puser) {
        Clear();//清空码池
        user = puser;
    }
}
