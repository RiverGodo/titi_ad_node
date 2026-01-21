package com.yhj.titiadnode.network.Simulate.MLDispatchLogic;

import java.util.Date;

public class WorkingItem {

    public  String _orderId;
    public  Integer _accountType;
    public  Double _pAmt;
    public  String _account;


    //刷新权重

    private int _WeightOfPreemptiveOrder=0;//排序值按这个来重新调整，排序值=当前位置-权重，那么值越小，越靠前，那么排序位置重新按索引值赋值

    //当前位置

    private int _MyPositionIndex=0;

    public int GetOderIndex()
    {
        if(_WeightOfPreemptiveOrder<-10000)_WeightOfPreemptiveOrder=-10000;
        return  100000+ _MyPositionIndex+_WeightOfPreemptiveOrder;
    }

    public int get_WeightOfPreemptiveOrder() {
        return _WeightOfPreemptiveOrder;
    }

    public void set_WeightOfPreemptiveOrder(int _WeightOfPreemptiveOrder) {
        this._WeightOfPreemptiveOrder = _WeightOfPreemptiveOrder;
    }

    public int get_MyPositionIndex() {
        return _MyPositionIndex;
    }

    public void set_MyPositionIndex(int _MyPositionIndex) {
        this._MyPositionIndex = _MyPositionIndex;
    }


    public  WorkingItem(MLUserService pMlServie, String orderId, String account, Integer accountType, Double pAmt)
    {
        _MlServie=pMlServie;
        _orderId=orderId;
        _account=account;
        _accountType=accountType;
        _pAmt=pAmt;
        lastLockDate=new Date(new Date().getTime());
    }

    public  int mlId=0;

    public MLUserService _MlServie=null;

    private Date lastLockDate=new Date(new Date().getTime()-4*1000*60);//最后锁定时间 4 分钟
    public Date getlastLockDate() {
        return lastLockDate;
    }
    public void setlastLockDate(Date plastLockDate) {
        this.lastLockDate = plastLockDate;
    }
}
