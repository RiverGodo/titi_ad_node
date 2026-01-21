package com.yhj.titiadnode.logic;


import com.alibaba.fastjson.JSON;
import com.yhj.titiadnode.data.msg.adNodeToElevator.ElevatorFloor;
import com.yhj.titiadnode.data.msg.adnodeToadHost.CancelQueueUpEntity;
import com.yhj.titiadnode.data.msg.adnodeToadHost.ElevatorDoorOpenEntity;
import com.yhj.titiadnode.utils.DataUtils;
import com.yhj.titiadnode.data.msg.adNodeToElevator.TargetFloorCommand;
import com.yhj.titiadnode.data.msg.BaseDevEntity;
import com.yhj.titiadnode.data.msg.UserReqEntity;
import com.yhj.titiadnode.network.ToHostClient.NettyDataBean;
import com.yhj.titiadnode.thread.TaskThreadPool;
import com.yhj.titiadnode.utils.Constants;
import com.yhj.titiadnode.utils.LogUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;

import io.netty.channel.ChannelHandlerContext;

public class NettyDataManager {
    private static final String TAG = "NettyDataManager";
    public static NettyDataManager instance;
    private final int ELEVATOR_RUNNING_THRESHOLD_VALUE = 2;
    private Queue<NettyDataBean> inNettyMsgList = new ConcurrentLinkedQueue<>();
    private Queue<NettyDataBean> outNettyMsgList = new ConcurrentLinkedQueue<>();

    /**
     * 根据楼层存储上行乘客信息，方便调度，key实际乘梯楼层值，-1 到 23这样，正常没有0
     */

    private ConcurrentHashMap<Integer, CopyOnWriteArrayList<UserReqEntity>> upUserReqMaps = new ConcurrentHashMap<>();

    /**
     * 根据楼层存储下行乘客信息，方便调度，key实际乘梯楼层值，-1 到 23这样，正常没有0
     */
    private ConcurrentHashMap<Integer, CopyOnWriteArrayList<UserReqEntity>> downUserReqMaps = new ConcurrentHashMap<>();

    private ElevatorManager mElevatorManager;

    private HashMap<String, ChannelHandlerContext> contextList = new HashMap<>();
    private boolean mIsNettyDataProcessed;
    private long firstScheduleTime;
    private int mMinFloorIndex = 1;
    private int mMaxFloorIndex = 1;

    private NettyDataManager() {
        mElevatorManager = ElevatorManager.getInstance();
    }

    public static NettyDataManager getInstance() {
        if (instance == null) {
            instance = new NettyDataManager();
        }
        return instance;
    }

    /**
     * 根据楼层初始化用户集合
     *
     * @param floorList
     */
    public void initFloorDataMaps(HashMap<Integer, ElevatorFloor> floorList) {
        for (Map.Entry<Integer, ElevatorFloor> entry : floorList.entrySet()) {
            int floorIndex = entry.getKey();
            if (floorIndex > 0 && floorIndex < mMinFloorIndex) {
                mMinFloorIndex = floorIndex;
            }
            if (floorIndex > mMaxFloorIndex) {
                mMaxFloorIndex = floorIndex;
            }
            upUserReqMaps.put(floorIndex, new CopyOnWriteArrayList<>());
            downUserReqMaps.put(floorIndex, new CopyOnWriteArrayList<>());
            LogUtils.i(TAG, "initFloorDataMaps " + floorIndex);
        }
        LogUtils.i(TAG, "initFloorDataMaps " + mMinFloorIndex + " " + mMaxFloorIndex);
    }

    public void processMessage() {
        List<NettyDataBean> msgList = new ArrayList<>();
        int tempSize = inNettyMsgList.size();
        if (inNettyMsgList.size() > 0) {
            if (inNettyMsgList.size() > 10) {
                for (int i = 0; i < 10; i++) {
                    NettyDataBean nettyDataBean = inNettyMsgList.poll();
                    msgList.add(nettyDataBean);
                }
            } else {
                for (int i = 0; i < tempSize; i++) {
                    NettyDataBean UserMessagePkg = inNettyMsgList.poll();
                    msgList.add(UserMessagePkg);
                }
            }
        }
        if (msgList.size() > 0) {
            pushMsgToThreadPool(msgList);
        }
    }

    private void pushMsgToThreadPool(List<NettyDataBean> msgList) {
        for (int i = 0; i < msgList.size(); i++) {
            NettyDataBean nettyDataBean = msgList.get(i);
            TaskThreadPool.getInstance().createPool().execute(() -> handleNettyClientData(nettyDataBean));
        }
    }

    public int getCurUserReqCount() {
        return getUpUserCount() + getDownUserCount();
    }

    private int getUpUserCount() {
        int upCount = 0;
        for (Map.Entry<Integer, CopyOnWriteArrayList<UserReqEntity>> entry : upUserReqMaps.entrySet()) {
            if (entry.getValue().size() > 0) {
                upCount += entry.getValue().size();
            }
        }
        return upCount;
    }

    private int getDownUserCount() {
        int downCount = 0;
        for (Map.Entry<Integer, CopyOnWriteArrayList<UserReqEntity>> entry : downUserReqMaps.entrySet()) {
            if (entry.getValue().size() > 0) {
                downCount += entry.getValue().size();
            }
        }
        return downCount;
    }

    private void handleNettyClientData(NettyDataBean baseRequest) {
        String dataStr = baseRequest.getDataStr();
        LogUtils.i(TAG, "handleNettyClientData dataStr" + dataStr);
        switch (baseRequest.getDataType()) {
            case Constants.USER_ELEVATOR_SCHEDULE_REQUEST:
                //收到调度指令 ==》后续要根据摄像头反馈的真实乘梯人数做判断是否能继续接人
                UserReqEntity userRequestEntity = JSON.parseObject(dataStr, UserReqEntity.class);
                saveUserRequestEntity(userRequestEntity);
                handleSchedule();
                break;
            case Constants.USER_CANCEL_QUEUE_UP_ELEVATOR:
                CancelQueueUpEntity cancelQueueUpEntity = JSON.parseObject(dataStr, CancelQueueUpEntity.class);
                boolean isContain = removeUserEntityFromList(cancelQueueUpEntity);
                if (isContain) {
                    ElevatorManager.getInstance().getElevator().handlerPassengerCancel(cancelQueueUpEntity);
                }
                break;

        }
    }

    private boolean removeUserEntityFromList(CancelQueueUpEntity cancelQueueUpEntity) {
        int diff = cancelQueueUpEntity.getStartFloor() - cancelQueueUpEntity.getTargetFloor();
        if (diff < 0) {
            List<UserReqEntity> list = upUserReqMaps.get(cancelQueueUpEntity.getStartFloor());
            if (list.size() > 0) {
                return list.removeIf(item -> cancelQueueUpEntity.getUserId().equals(item.getUserId()));
            }
        } else {
            List<UserReqEntity> list = downUserReqMaps.get(cancelQueueUpEntity.getStartFloor());
            if (list.size() > 0) {
                return list.removeIf(item -> cancelQueueUpEntity.getUserId().equals(item.getUserId()));
            }
        }
        return false;
    }

    private void handleSchedule() {
        if (getUpUserCount() == 0 && getDownUserCount() == 0) {
            return;
        }
        boolean isEleIdle = isEleIdle();
        if (isEleIdle) {
//                    || downState == Constants.DIRECTION_NONE
            //idle状态，直接开启首次调度
            startFirstSchedule();
        } else {
            //中间其他过程收到用户请求，需要判断是否这时是否是合适时机去点亮电梯
            startSchedule();
        }
    }

    private boolean isEleIdle() {
        boolean temFlag = false;
        byte runningState = mElevatorManager.getElevator().getElevatorInfo().getElevatorRunningState();
        byte upDownState = mElevatorManager.getElevator().getElevatorInfo().getUpDownState();
        if (runningState == Constants.ELEVATOR_RUNNING_STATE_IDLE) {
            temFlag = true;
        }
//        if (upDownState == Constants.ELEVATOR_DIRECTION_NONE &&  runningState == Constants.ELEVATOR_RUNNING_STATE_WAITING_PASSENGERS) {
//            temFlag = true;
//        }
        return temFlag;
    }

    private void startSchedule() {
        LogUtils.i(TAG, " startSchedule upsize downSize " + getUpUserCount() + " " + getDownUserCount());
        byte[] lightedFloor = getSuitableUserReqData();
        if (lightedFloor.length > 0) {
            TargetFloorCommand targetFloorCommand = new TargetFloorCommand();
            LogUtils.i(TAG, "startSchedule  lightedFloor " + DataUtils.byteArrayToIntList(lightedFloor));
            //TODO 如果是真实电梯。这里需要做去重处理
            targetFloorCommand.setTargetFloorValue(lightedFloor);
            targetFloorCommand.initialize();
            SerialPortManager.getInstance().putSerialData(targetFloorCommand);
        } else {
            LogUtils.i(TAG, "startSchedule getSuitableFloorValue size == 0 ");
        }
    }

    /**
     * 电梯处于idle状态，开始首次调度
     */
    private void startFirstSchedule() {
        if (System.currentTimeMillis() - firstScheduleTime < 10 * 1000) {
            LogUtils.i(TAG, " startFirstSchedule repeat return ");
            return;
        }
        LogUtils.i(TAG, " startSchedule startFirstSchedule upsize downSize  " + getUpUserCount() + " " + getDownUserCount());
        firstScheduleTime = System.currentTimeMillis();
        byte[] lightedFloor = getFirstSuitableUserData();
        if (lightedFloor.length > 0) {
            TargetFloorCommand targetFloorCommand = new TargetFloorCommand();
            LogUtils.i(TAG, "startSchedule startFirstSchedule  lightedFloor " + DataUtils.byteArrayToIntList(lightedFloor));
            //TODO 如果是真实电梯。这里需要做去重处理
            targetFloorCommand.setTargetFloorValue(lightedFloor);
            targetFloorCommand.initialize();
            SerialPortManager.getInstance().putSerialData(targetFloorCommand);
        } else {
            LogUtils.i(TAG, "startSchedule startFirstSchedule  lightedFloor.length == 0 ");
        }
    }

    /**
     * 根据电梯当前运行状态下发用户请求数据
     *
     * @return
     */
    private byte[] getSuitableUserReqData() {
        List<UserReqEntity> suitableListReq = null;
        byte curFloor = mElevatorManager.getElevator().getElevatorInfo().getCurrentFloor();
        byte runningState = mElevatorManager.getElevator().getElevatorInfo().getElevatorRunningState();
        byte upDownState = mElevatorManager.getElevator().getElevatorInfo().getUpDownState();
        int preUpDownState = mElevatorManager.getElevator().getPreUpDownState();
        LogUtils.i(TAG, "getSuitableFloorValue   runningState curFloor " + runningState + " " + upDownState + " " + curFloor);
        if (runningState == Constants.ELEVATOR_RUNNING_GOING_UP) {
            suitableListReq = getNearestUpUserReqs(curFloor, ELEVATOR_RUNNING_THRESHOLD_VALUE);
        } else if (runningState == Constants.ELEVATOR_RUNNING_GOING_DOWN) {
            suitableListReq = getNearestDownUserReqs(curFloor, ELEVATOR_RUNNING_THRESHOLD_VALUE);
        } else if (runningState == Constants.ELEVATOR_RUNNING_STATE_WAITING_PASSENGERS || runningState == Constants.ELEVATOR_RUNNING_PREPARING_FOR_JOB) {
            //电梯到达某楼层，正在接乘客 threshold可以直接设置为1
            LogUtils.i(TAG, "getSuitableFloorValue  preUpDownState " + upDownState + " " + preUpDownState);
            if (upDownState == Constants.ELEVATOR_DIRECTION_UP) {
                //电梯接人 上行中
                suitableListReq = getNearestUpUserReqs(curFloor, 0);
                if (suitableListReq.size() == 0) {
                    //即电梯当前楼层以上，没有再上行的乘客了
                    if (getDownUserCount() > 0) {
                        //调度下行的乘客
                        suitableListReq = getNearestUpUserReqs((byte) mMaxFloorIndex, 0);
                    } else if (getUpUserCount() > 0) {
                        //从最低层开始筛选
                        suitableListReq = getNearestDownUserReqs((byte) mMinFloorIndex, 0);
                    }
                }
            } else if (upDownState == Constants.ELEVATOR_DIRECTION_DOWN) {
                //电梯接人 下行中
                suitableListReq = getNearestDownUserReqs(curFloor, 0);
                if (mElevatorManager.getElevator().getElevatorInfo().getPeopleInsideCount() == 0) {
                    if (suitableListReq.size() == 0) {
                        //即电梯当前楼层以下，没有再下行的乘客了
                        if (getUpUserCount() > 0) {
                            //调度上行的乘客
                            suitableListReq = getNearestUpUserReqs((byte) mMinFloorIndex, 0);
                        } else if (getDownUserCount() > 0) {
                            //从最高层开始筛选
                            suitableListReq = getNearestDownUserReqs((byte) mMaxFloorIndex, 0);
                        }
                    }
                }

            } else {
//                ELEVATOR_DIRECTION_NONE 状态，大概率就说idle状态 threshold 取值为0
                if (preUpDownState == Constants.ELEVATOR_DIRECTION_UP) {
                    //比如说4层以上的上行没有 那那
                    suitableListReq = getNearestUpUserReqs(curFloor, 0);
                    if (suitableListReq.size() == 0) {
                        //上行没有请求数据，直接获取下行数据
                        suitableListReq = getHighestDownUserReqs();
                    }
                } else {
                    suitableListReq = getNearestDownUserReqs(curFloor, 0);
                    if (suitableListReq.size() == 0) {
                        //下行没有请求数据，直接获取上行最底层数据
                        suitableListReq = getLowestUpUserReqs();
                    }
                }
            }
        }
        if (suitableListReq == null) {
            LogUtils.i(TAG, "getSuitableFloorValue   result size  " + suitableListReq.size());
        }
        return getLightenFloorData(suitableListReq);
    }

    /**
     * @return
     */
    private byte[] getFirstSuitableUserData() {
        int preUpDownState = mElevatorManager.getElevator().getPreUpDownState();
        LogUtils.i(TAG, " getFirstSuitableFloorValue preUpDownState " + preUpDownState);
        if (preUpDownState == Constants.ELEVATOR_DIRECTION_UP) {
            //判断是否还需继续上行
            return continueGoingUp();
        } else if (preUpDownState == Constants.ELEVATOR_DIRECTION_DOWN) {
            //判断是否还需继续下行
            return continueGoingDown();
        } else {
            return continueGoingUp();
        }

    }

    private byte[] continueGoingDown() {
        byte eleCurFloor = mElevatorManager.getElevator().getElevatorInfo().getCurrentFloor();
        List<UserReqEntity> nearestDownUserReqs = getNearestDownUserReqs(eleCurFloor, 0);
        LogUtils.i(TAG, " continueDownGoing nearestDownUserReqs size " + nearestDownUserReqs.size());
        List<UserReqEntity> tempList;
        if (nearestDownUserReqs.size() > 0) {
            return getLightenFloorData(nearestDownUserReqs);
        } else {
            //size 为0，说明没有电梯当前楼层继续下行的乘客，电梯则上行，找最低层上行乘客
            tempList = getLowestUpUserReqs();
            if (tempList.size() == 0) {
                //此时没有要上行的乘客，则下发下行的乘客
                tempList = getHighestDownUserReqs();
            }
        }
        return getLightenFloorData(tempList);
    }


    private byte[] continueGoingUp() {
        byte eleCurFloor = mElevatorManager.getElevator().getElevatorInfo().getCurrentFloor();
        LogUtils.i(TAG, " continueUpGoing eleCurFloor  " + eleCurFloor);
        List<UserReqEntity> nearestUpUserReqs = getNearestUpUserReqs(eleCurFloor, 0);
        LogUtils.i(TAG, " continueUpGoing nearestUpUserReqs size " + nearestUpUserReqs.size());
        List<UserReqEntity> tempList;
        if (nearestUpUserReqs.size() > 0) {
            return getLightenFloorData(nearestUpUserReqs);
        } else {
            //size 为0，说明没有电梯当前楼层继续上行的乘客，电梯则下行，找最高层下行乘客
            tempList = getHighestDownUserReqs();
            if (tempList.size() == 0) {
                //此时没有要下行的乘客，则下发上行的乘客
                tempList = getLowestUpUserReqs();
            }
        }
        return getLightenFloorData(tempList);
    }

    private void deleteItemsInDownList(CopyOnWriteArrayList<UserReqEntity> reqs, int floorIndex) {
        List<UserReqEntity> list = downUserReqMaps.get(floorIndex);
        for (int i = 0; i < reqs.size(); i++) {
            UserReqEntity userReq = reqs.get(i);
            if (list.contains(userReq)) {
                list.remove(userReq);
            }
        }
    }

    private void deleteItemsInUpList(CopyOnWriteArrayList<UserReqEntity> reqs, int floorIndex) {
        List<UserReqEntity> list = upUserReqMaps.get(floorIndex);
        for (int i = 0; i < reqs.size(); i++) {
            UserReqEntity userReq = reqs.get(i);
            if (list.contains(userReq)) {
                list.remove(userReq);
            }
        }
    }

    /**
     * 将用户请求转化为点亮楼层数组，下发下位机
     *
     * @param reqEntities
     * @return
     */
    private byte[] getLightenFloorData(List<UserReqEntity> reqEntities) {
        List<Integer> lightenFloor = new ArrayList<>();
        if (reqEntities != null && reqEntities.size() > 0) {
            for (int i = 0; i < reqEntities.size(); i++) {
                UserReqEntity userReq = reqEntities.get(i);
                lightenFloor.add(ElevatorManager.getInstance().getFloorIndex(userReq.getCurrentFloor()));
                lightenFloor.add(ElevatorManager.getInstance().getFloorIndex(userReq.getTargetFloor()));
                LogUtils.i(TAG, " getLightenFloorData== " + userReq.getCurrentFloor() + " " + userReq.getTargetFloor() + "  " + ElevatorManager.getInstance().getFloorIndex(userReq.getCurrentFloor())
                        +"  "+ ElevatorManager.getInstance().getFloorIndex(userReq.getTargetFloor()));
            }
            //将用户信息数据保存到楼层数据中
            mElevatorManager.getElevator().addReqUserEntityToFloor(reqEntities);
        }
        return DataUtils.listArrayToBytes(lightenFloor);
    }


    /**
     * 获取下行用户请求
     *
     * @param eleCurFloor
     * @param threshold   设置的间隔楼层值
     * @return
     */
    private List<UserReqEntity> getNearestDownUserReqs(byte eleCurFloor, int threshold) {
        int startFloor = eleCurFloor - threshold;
        if (startFloor < mMinFloorIndex) {
            startFloor = mMinFloorIndex;
        }
        List<UserReqEntity> tempList = getDownUserReqByFloors(startFloor);
        LogUtils.i(TAG, " getNearestDownUserReqs  tempList.SIZE == " + tempList.size());
        return tempList;
    }

    /**
     * 获取下行用户请求
     *
     * @param eleCurFloor
     * @param threshold   设置的间隔楼层值
     * @return
     */
    private List<UserReqEntity> getNearestUpUserReqs(byte eleCurFloor, int threshold) {
        int startFloor = eleCurFloor + threshold;
        if (startFloor > mMaxFloorIndex) {
            startFloor = mMaxFloorIndex;
        }
        List<UserReqEntity> tempList = getUpUserReqByFloors(startFloor);
        LogUtils.i(TAG, " getNearestUpUserReqs  tempList " + "  " + tempList.size());
        return tempList;
    }


    /**
     * 获取最低层上行用户请求数据,
     * 一次取12个，并没有考虑到楼层之间的级联关系，只是直接加进去了
     *
     * @return
     */
    private List<UserReqEntity> getLowestUpUserReqs() {
        int floorIndex = getLowestUpFloorIndex();
        List<UserReqEntity> tempList = getUpUserReqByFloors(floorIndex);
        LogUtils.i(TAG, " getLowestUpUserReqs validSpace tempList " + floorIndex + "  " + tempList.size());
        return tempList;
    }

    /**
     * 获取最高楼层下行用户信息
     *
     * @return
     */
    private List<UserReqEntity> getHighestDownUserReqs() {
        int floorIndex = getHighestDownFloorIndex();
        List<UserReqEntity> tempList = getDownUserReqByFloors(floorIndex);
        LogUtils.i(TAG, " getHighestDownUserReqs validSpace tempList " + floorIndex + "  " + tempList.size());
        return tempList;
    }


    private List<UserReqEntity> getUpUserReqByFloors(int floorIndex, int floorValidSpace) {
        CopyOnWriteArrayList<UserReqEntity> tempList = new CopyOnWriteArrayList<>();
        if (upUserReqMaps.get(floorIndex).size() < floorValidSpace) {
            //楼层已有的排队人数 小于允许空间
            tempList.addAll(upUserReqMaps.get(floorIndex));
            upUserReqMaps.get(floorIndex).clear();
        } else {
            //楼层已有的排队人数 大于允许空间 按时间戳排序后 再截取
            CopyOnWriteArrayList<UserReqEntity> upLists = upUserReqMaps.get(floorIndex);
            upLists.sort((o1, o2) -> (int) (o1.getReqTimestamp() - o2.getReqTimestamp()));
            List<UserReqEntity> subList = upLists.subList(0, floorValidSpace);
            tempList.addAll(subList);
            deleteItemsInUpList(tempList, floorIndex);
        }
        return tempList;
    }


    private List<UserReqEntity> getUpUserReqByFloors(int floorIndex) {
        //根据电梯当前剩余空间，从要求楼层开始
        List<UserReqEntity> tempList = Collections.synchronizedList(new ArrayList<>());
        int elevatorRestCount;
        for (int i = floorIndex; i < mMaxFloorIndex; i++) {
            if (!upUserReqMaps.containsKey(i)) {
                continue;
            }
            elevatorRestCount = mElevatorManager.getElevator().getElevatorRestSpace(i);
            LogUtils.i(TAG, " getUpUserReqByFloors elevatorRestCount floorIndex mMaxFloorIndex " + elevatorRestCount + " " + i + " " + mMaxFloorIndex);
            if (tempList.size() > 0) {
                //需要重新计算电梯空闲空间
                elevatorRestCount = elevatorRestCount - tempList.size() + getExitPassengerCount(i, tempList);
                LogUtils.i(TAG, " getUpUserReqByFloors elevatorRestCount bb " + elevatorRestCount);
            }

            if (elevatorRestCount > 0) {
                if (upUserReqMaps.get(i) != null && upUserReqMaps.get(i).size() > 0) {
                    tempList.addAll(getUpUserReqByFloors(i, elevatorRestCount));
                }
            } else {
                //原则上最终elevatorRestCount = 0
                break;
            }

        }
        return tempList;
    }

    private List<UserReqEntity> getDownUserReqByFloors(int floorIndex) {
        //根据电梯当前剩余空间，从要求楼层开始
        CopyOnWriteArrayList<UserReqEntity> tempList = new CopyOnWriteArrayList<>();
        int elevatorRestCount;
        for (int i = floorIndex; i >= mMinFloorIndex; i--) {
            if (!upUserReqMaps.containsKey(i)) {
                continue;
            }
            elevatorRestCount = mElevatorManager.getElevator().getElevatorRestSpace(i);
            LogUtils.i(TAG, " getDownUserReqByFloors elevatorRestCount floorIndex mMinFloorIndex " + elevatorRestCount + " " + i + " " + mMinFloorIndex);
            if (tempList.size() > 0) {
                //需要重新计算电梯空闲空间
                elevatorRestCount = elevatorRestCount - tempList.size() + getExitPassengerCount(i, tempList);
            }

            if (elevatorRestCount > 0) {
                LogUtils.i(TAG, " getDownUserReqByFloors elevatorRestCount floorIndex size " + i + " " + downUserReqMaps.get(i).size());
                if (downUserReqMaps.get(i).size() > 0) {
                    tempList.addAll(getDownUserReqByFloors(i, elevatorRestCount));
                }
            } else {
                //原则上最终elevatorRestCount = 0
                break;
            }

        }
        return tempList;
    }

    /**
     * 计算集合中在floorIndex下电梯的人数
     *
     * @param floorIndex
     * @param tempList
     * @return
     */
    private int getExitPassengerCount(int floorIndex, List<UserReqEntity> tempList) {
        int tempInt = 0;
        for (int i = 0; i < tempList.size(); i++) {
            if (tempList.get(i).getTargetFloor() == floorIndex) {
                tempInt++;
            }
        }
        return tempInt;
    }


    private List<UserReqEntity> getDownUserReqByFloors(int floorIndex, int floorValidSpace) {
        CopyOnWriteArrayList<UserReqEntity> tempList = new CopyOnWriteArrayList<>();
        if (downUserReqMaps.get(floorIndex).size() < floorValidSpace) {
            //楼层已有的排队人数 小于允许空间
            tempList.addAll(downUserReqMaps.get(floorIndex));
            downUserReqMaps.get(floorIndex).clear();
        } else {
            //楼层已有的排队人数 大于允许空间 按时间戳排序后 再截取
            List<UserReqEntity> upLists = downUserReqMaps.get(floorIndex);
            upLists.sort((o1, o2) -> (int) (o1.getReqTimestamp() - o2.getReqTimestamp()));

            List<UserReqEntity> subList = upLists.subList(0, floorValidSpace);
            tempList.addAll(subList);
            deleteItemsInDownList(tempList, floorIndex);
        }
        return tempList;
    }

    /**
     * 某一层中允许下发的人数，综合考虑电梯剩余空间和楼层中允许排队人数
     *
     * @param floorIndex
     * @return
     */
    private int getFloorValidSpace(int floorIndex) {
        int validSpace;
        int elevatorRestCount = mElevatorManager.getElevator().getElevatorRestSpace(floorIndex);
        int waitPassengerCount = mElevatorManager.getElevator().getFloorWaitPassengerCount(floorIndex);

        //控制楼层排队人数 TODO 实际情况可能不需要如此
        int freeSpace = Constants.FLOOR_PASSENGER_QUEUE_MAX_COUNT - waitPassengerCount;
        if (freeSpace <= 0) {
            validSpace = 0;
        } else {
            validSpace = elevatorRestCount < freeSpace ? elevatorRestCount : freeSpace;
        }
        // validSpace 正常大于0
        LogUtils.i(TAG, " getValidSpace floorIndex " + floorIndex + "  " + validSpace);
        return validSpace;
    }

    /**
     * 获取最高层下行用户请求数据
     * 可能出现楼层不连续 ，比如只去单层或者只去双层
     *
     * @return
     */
    private int getHighestDownFloorIndex() {
        for (int i = mMaxFloorIndex; i > mMinFloorIndex; i--) {
            if (downUserReqMaps.get(i) != null && downUserReqMaps.get(i).size() > 0) {
                return i;
            }
        }
        return 0;
    }

    /**
     * 获取最低层上行用户请求数据
     *
     * @return
     */
    private int getLowestUpFloorIndex() {
        for (int i = mMinFloorIndex; i < mMaxFloorIndex; i++) {
            if (upUserReqMaps.get(i) != null && upUserReqMaps.get(i).size() > 0) {
                return i;
            }
        }
        return 0;
    }


    /**
     * 获取最接近电梯当前楼层下行用户请求
     *
     * @param eleCurFloor
     * @param threshold
     * @return
     */
    private int getNearestDownFloorIndex(int eleCurFloor, int threshold) {
        //5  3 -- 1
        if (eleCurFloor - threshold <= mMinFloorIndex) {
            return 0;
        }
        for (int i = eleCurFloor - threshold; i > mMinFloorIndex; i--) {
            if (downUserReqMaps.containsKey(i) && downUserReqMaps.get(i).size() > 0) {
                return i;
            }
        }
        return 0;
    }

    /**
     * 获取最接近电梯当前楼层上行用户请求
     *
     * @param eleCurFloor
     * @param threshold
     * @return
     */
    private int getNearestUpFloorIndex(byte eleCurFloor, int threshold) {
        //5  7 -- 12
        if (eleCurFloor + threshold > mMaxFloorIndex) {
            return 0;
        }
        for (int i = eleCurFloor + threshold; i < mMaxFloorIndex; i++) {
            if (upUserReqMaps.containsKey(i) && upUserReqMaps.get(i).size() > 0) {
                return i;
            }
        }
        return 0;

    }

    private void saveUserRequestEntity(UserReqEntity entity) {
        if (entity.getTargetFloor() > entity.getCurrentFloor()) {
            upUserReqMaps.get(entity.getCurrentFloor()).add(entity);
        } else {
            downUserReqMaps.get(entity.getCurrentFloor()).add(entity);
        }
    }

    public void flushMessage() {
        if (outNettyMsgList.size() > 0 && !mIsNettyDataProcessed) {
            mIsNettyDataProcessed = true;
            int tempSize = outNettyMsgList.size();
            for (int i = 0; i < tempSize; i++) {
                NettyDataBean nettyDataBean = outNettyMsgList.poll();
                TaskThreadPool.getInstance().createPool().execute(() -> sendNettyMsg(nettyDataBean));
                if (i == (tempSize - 1)) {
                    mIsNettyDataProcessed = false;
                }
            }
        }
    }

    public void saveElevatorSession(ChannelHandlerContext ctx) {

        contextList.put(ctx.channel().remoteAddress().toString(), ctx);
    }

    public void removeElevatorSession(ChannelHandlerContext ctx) {

        contextList.remove(ctx.channel().remoteAddress().toString());
    }

    public void sendNettyMsg(NettyDataBean nettyDataBean) {
        try {
            for (Map.Entry<String, ChannelHandlerContext> entry : contextList.entrySet()) {
                ChannelHandlerContext channelHandlerContext = entry.getValue();
                if (channelHandlerContext != null) {
//                    Log.i(TAG, "writeNettyMsg 发送：" + channelHandlerContext.channel().remoteAddress().toString() + "==" + nettyDataBean);
                    channelHandlerContext.write(nettyDataBean);
                    channelHandlerContext.flush();
                }
            }
        } catch (Exception e) {
            LogUtils.e(TAG, "sendNettyMsg E " + e);
        }

    }

    public void putNettyDataIn(NettyDataBean dataBean) {
        inNettyMsgList.add(dataBean);
    }

    public void putNettyDataOut(BaseDevEntity baseEntity) {
        //需要上发到大厅广告机
        NettyDataBean nettyDataBean = new NettyDataBean();
        nettyDataBean.setReqTimestamp(System.currentTimeMillis());
        nettyDataBean.setDataType(baseEntity.getDataType());
        nettyDataBean.setDataStr(JSON.toJSONString(baseEntity));
        outNettyMsgList.add(nettyDataBean);
    }

    public void CheckTimeOut() {

    }

    public void handlerElevatorArrive(byte currentFloor) {
        ElevatorDoorOpenEntity elevatorDoorOpenEntity = new ElevatorDoorOpenEntity();
        elevatorDoorOpenEntity.setReachFloorNum(currentFloor);
        LogUtils.i(TAG, "Elevator handlerElevatorArrive shang_fa " + elevatorDoorOpenEntity.reachFloorNum);
        putNettyDataOut(elevatorDoorOpenEntity);

    }

    //电梯关门 开启新的调度
    public void startNewSchedule(byte floor) {
        //处理电梯到达，将集合中未清空的数据继续处理 runningState 一般是等于4
        LogUtils.i(TAG, "startNewSchedule " + floor + "  " + getUpUserCount() + " " + getDownUserCount());
        if (getUpUserCount() == 0 && getDownUserCount() == 0) {
            return;
        }
        byte runningState = mElevatorManager.getElevator().getElevatorInfo().getElevatorRunningState();
        byte downState = mElevatorManager.getElevator().getElevatorInfo().getUpDownState();
        LogUtils.i(TAG, "Elevator elevatorCloseDoor runningState downState  " + " " + runningState + " " + downState);
        if (runningState == Constants.ELEVATOR_RUNNING_STATE_IDLE) {
            //目前模拟器不会走这里
            startFirstSchedule();
        } else {
            startSchedule();
        }

    }
}
