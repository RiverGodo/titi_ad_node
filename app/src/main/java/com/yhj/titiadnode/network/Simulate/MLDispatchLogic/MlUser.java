package com.yhj.titiadnode.network.Simulate.MLDispatchLogic;

import java.util.Date;

public class MlUser {
    private Integer parentId=0;
    boolean online=true;
    public Integer getParentId() {
        return parentId;
    }

    public Date getUpdated() {
        return  new Date();
    }

    public void setUpdated(Date date) {

    }

    public void setOnline(boolean b) {
        online=b;
    }
    Integer mlid=0;
    public Integer getMlid() {
        return mlid;

    }
    public void setMlid(Integer pmlid) {
          mlid=pmlid;
    }
}
