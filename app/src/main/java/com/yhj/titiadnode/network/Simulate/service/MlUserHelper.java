package com.yhj.titiadnode.network.Simulate.service;

import com.google.android.datatransport.runtime.dagger.Component;
import com.yhj.titiadnode.logic.NettyDataManager;
import com.yhj.titiadnode.network.Simulate.MLDispatchLogic.MlUser;
import com.yhj.titiadnode.network.Simulate.MLDispatchLogic.MlUserManager;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class MlUserHelper {



    public static MlUserHelper mluserHelper;

    public void init() {
        mluserHelper = this;
    }

    private MlUserHelper() {
    }

    public static synchronized MlUserHelper getInstance() {
        if (mluserHelper == null) {
            mluserHelper = new MlUserHelper();
        }
        return mluserHelper;
    }

    public boolean UnlockMlQrcode(String orderId, Integer mlId, String account, Integer accountType, Double pAmt) {
        boolean bt = MlUserManager.UnlockMlQrcode(orderId, mlId, account, accountType, pAmt);
        return bt;
    }


    public boolean UpdateOnlineTime(Integer mlid) {
        return MlUserManager.UpdateOnlineTime(mlid);
    }


    public boolean IsMlInService(Integer mlIdKey) {
        return MlUserManager.IsMlInService(mlIdKey);
    }




    public boolean refreashMlUser(Integer mlId, boolean clear) {
        boolean bt = true;

        if (!MlUserManager.IsMlInService(mlId) || clear) {
            MlUser mlUser =new MlUser();
            mlUser.setMlid(mlId);
            MlUserManager.refreashMlUser(mlUser, clear);
        } else {
            MlUserManager.UpdateOnlineTime(mlId);
        }
        return bt;
    }


}
