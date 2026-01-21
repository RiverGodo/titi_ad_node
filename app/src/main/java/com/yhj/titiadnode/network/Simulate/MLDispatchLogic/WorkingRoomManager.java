package com.yhj.titiadnode.network.Simulate.MLDispatchLogic;


import java.util.concurrent.ConcurrentHashMap;

public class WorkingRoomManager {

    private static ConcurrentHashMap<String, WorkingRoom> WorkingRoomList = new ConcurrentHashMap<String, WorkingRoom>();

    public static boolean BroadcastMsg(int agentId,String msgJson)
    {
        WorkingRoom wq= GetWorkingRoom(agentId);
        if(wq!=null)
        {
            wq.BroadcastMsg(msgJson);
            return true;
        }

        return false;
    }

    public static  boolean UserEnter(int mlid)
    {
        MLUserService mlS= MlUserManager.GetMLUserService(mlid);
        if(mlS==null)
        {
            return false;
        }

        if(mlS.getMlUser().getParentId()==null)
        {
            return  false;
        }

        int roomAdminId=mlS.getMlUser().getParentId().intValue();
        WorkingRoom wq= GetWorkingRoom(roomAdminId);
        wq.EnterUser(mlS);
        return true;
    }

    public static boolean UserLeave(int mlid) {
        MLUserService mlS= MlUserManager.GetMLUserService(mlid);
        if(mlS==null)
        {
            return false;
        }
        int roomAdminId=mlS.getMlUser().getParentId().intValue();
        WorkingRoom wq= GetWorkingRoom(roomAdminId);
        wq.UserLeave(mlS);
        return true;
    }
    public static boolean RemoveOrder(Integer mlid, String orderId) {
        MLUserService mlS= MlUserManager.GetMLUserService(mlid);
        if(mlS==null)
        {
            return false;
        }
        int roomAdminId=mlS.getMlUser().getParentId().intValue();
        WorkingRoom wq= GetWorkingRoom(roomAdminId);
        wq.RemoveOrder(orderId);
        return true;
    }
    private static WorkingRoom GetWorkingRoom(int roomAdminId) {
        WorkingRoom tempQueue = null;
        String key = roomAdminId+ "";
        if (WorkingRoomList.containsKey(key)) {
            return WorkingRoomList.get(key);
        }
        else
        {
            tempQueue=new WorkingRoom(roomAdminId);
            WorkingRoomList.put(key, tempQueue);
        }
        return tempQueue;
    }


}
