package com.yhj.titiadnode.logic;


import com.yhj.titiadnode.data.msg.adNodeToElevator.ElevatorFloor;
import com.yhj.titiadnode.data.msg.adNodeToElevator.ElevatorInfo;
import com.yhj.titiadnode.data.msg.adNodeToElevator.HeartBeatCommand;
import com.yhj.titiadnode.data.msg.adnodeToadHost.CancelQueueUpEntity;
import com.yhj.titiadnode.data.msg.adnodeToadHost.PassengerDataEntity;
import com.yhj.titiadnode.utils.DataUtils;
import com.yhj.titiadnode.data.msg.UserReqEntity;
import com.yhj.titiadnode.utils.Constants;
import com.yhj.titiadnode.utils.LogUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ElevatorProxy {
    private static final String TAG = "Elevator";
    private ElevatorInfo elevatorInfo;
    /**
     * 楼层列表，key：楼层值
     */
    private HashMap<Integer, ElevatorFloor> mFloorList = new HashMap<>();
    /**
     * 楼层映射map，楼层数值可能不是连续的，通过map建立映射关系
     */
    private HashMap<Integer, Integer> mFloorMap = new HashMap<>();
    /**
     * 当前电梯编号
     */
    private int elevatorNum;
    /**
     * 是否和下位机连接正常
     */
    private boolean isConnectNormal = false;
    /**
     * 下位机是否故障
     */
    private boolean isBreakDown = false;
    /**
     * 下位机是否检修中
     */
    private boolean isBeingRepaired = false;
    /**
     * 电梯上一次（none之前）运行状态
     */
    private int preUpDownState = Constants.ELEVATOR_DIRECTION_NONE;

    /**
     * 在电梯中的用户列表，用于整理用户ID上发到大厅广告机，及遍历下电梯的乘客数据
     */
    public HashMap<String, UserReqEntity> passengerInsideEleList = new HashMap<>();
    /**
     * 楼层中排队的乘客数据 mFloorPassenger[2][0].size = 2,mFloorPassenger[2][1].size =4 表示在2楼有两个人排队等电梯上行, 4人等电梯下行
     * TODO 是否要区分乘客是上行还是下行，理论上排队乘客和电梯上下行状态是一致的，实际可能有偏差，
     * 对应的是下位机楼层，不存在负数
     */
    private ArrayList[][] mFloorPassenger;
    /**
     * 已经在电梯中的乘客数据,mElePassenger[1]=2，表示在1楼有2个人下
     * 对应的是下位机楼层，不存在负数
     */
    public int[] mElePassenger;
    /**
     * 进入电梯乘客ID信息，只传达一层楼数据
     */
    public ArrayList<String> mEnterElePassengers;
    /**
     * 出电梯乘客ID信息，只传达一层楼数据
     */
    public ArrayList<String> mExitElePassengers;
    private int mMinFloorIndex = 0;
    private int mMaxFloorIndex = 11;

    public ElevatorProxy() {
    }

    public ElevatorProxy(ElevatorInfo data) {
        this.elevatorInfo = data;
    }

    public void setFloorList(LinkedHashMap<Integer, ElevatorFloor> floorList) {
        //TODO 根据配置信息配置停靠楼层信息
        this.mFloorList = floorList;
        //从1开始，
        int tempIndex = 0;
        mFloorPassenger = new ArrayList[floorList.size()][2];
        LogUtils.i(TAG, "setFloorList floorList.size() " + floorList.size());
        for (Map.Entry<Integer, ElevatorFloor> entry : floorList.entrySet()) {
            int floorIndex = entry.getKey();
            LogUtils.i(TAG, "setFloorList " + floorIndex + " " + tempIndex);
            mFloorMap.put(floorIndex, tempIndex);
            tempIndex++;
            // TODO 模拟器最大楼层定义为11楼，最小楼层定位为1楼
//            if (floorIndex > 0 && floorIndex < mMinFloorIndex) {
//                mMinFloorIndex = floorIndex;
//            }
//            if (floorIndex > mMaxFloorIndex) {
//                mMaxFloorIndex = floorIndex;
//            }
        }
        //从0开始的
        for (int i = 0; i < floorList.size(); i++) {
            for (int j = 0; j < 2; j++) {
                mFloorPassenger[i][j] = new ArrayList();
            }
        }
        mElePassenger = new int[floorList.size()];
        mEnterElePassengers = new ArrayList<>();
        mExitElePassengers = new ArrayList<>();
        NettyDataManager.getInstance().initFloorDataMaps(floorList);
        boolean isAvail = isAvailable();
        LogUtils.i(TAG, "setFloorList  " + isAvail);
        elevatorInfo.setAvailable(isAvail);
    }

    public int getElevatorNum() {
        return elevatorNum;
    }

    public ElevatorInfo getElevatorInfo() {
        return elevatorInfo;
    }

    public HashMap<Integer, ElevatorFloor> getFloors() {
        return mFloorList;
    }


    /**
     * 于下位机连接状态更新
     *
     * @param connectNormal
     */
    public void updateConnectNormal(boolean connectNormal) {
        isConnectNormal = connectNormal;
        LogUtils.i(TAG, " updateConnectNormal  " + isAvailable());
        elevatorInfo.setAvailable(isAvailable());
        if (!isConnectNormal) {
            clearFloorUserReq();
        } else {
            sendPassengerDataToHost();
        }
    }

    /**
     * 处理用户取消乘梯
     *
     * @param cancelQueueUpEntity
     */
    public void handlerPassengerCancel(CancelQueueUpEntity cancelQueueUpEntity) {
        int diff = cancelQueueUpEntity.getStartFloor() - cancelQueueUpEntity.getTargetFloor();
        boolean isRemove;
        if (diff < 0) {
            isRemove = mFloorPassenger[getFloorRealValue(cancelQueueUpEntity.getStartFloor())][0].removeIf(item -> cancelQueueUpEntity.getUserId().equals(item));
            LogUtils.i(TAG, " handlerPassengerCancel UP " + isRemove);
        } else {
            isRemove = mFloorPassenger[getFloorRealValue(cancelQueueUpEntity.getStartFloor())][1].removeIf(item -> cancelQueueUpEntity.getUserId().equals(item));
            LogUtils.i(TAG, " handlerPassengerCancel DOWN " + isRemove);
        }
        if (isRemove) {
            ElevatorFloor floorEntities = mFloorList.get(cancelQueueUpEntity.getStartFloor());
            floorEntities.passengerCancelQueue(cancelQueueUpEntity.getUserId());
        }
    }

    /**
     * 将描述数值转化为下位机对应数值
     * 通过key找value
     *
     * @param floorValue
     * @return
     */
    public int getFloorRealValue(int floorValue) {
        int index = -1;
        if (mFloorMap.containsKey(floorValue)) {
            index = mFloorMap.get(floorValue);
        }
        return index;
    }

    /**
     * 查找对应实际楼层显示值 包含负数
     * 通过value找key
     *
     * @param floorKey
     * @return
     */
    public int getFloorDescribe(int floorKey) {
        int keyValue = 0;
        for (Map.Entry<Integer, Integer> entry : mFloorMap.entrySet()) {
            if (entry.getValue().equals(floorKey)) {
                keyValue = entry.getKey();
                break;
            }
        }
        if (keyValue == 0) {
            LogUtils.i(TAG, " getFloorKey mFloorMap !contain " + floorKey);
        }
        return keyValue;
    }

    /**
     * 获取某一楼层排队乘客数量
     *
     * @param floor
     * @return
     */
    public int getFloorWaitPassengerCount(int floor) {
        if (floor > 0 && floor < mFloorPassenger.length) {
            if (elevatorInfo.getUpDownState() == Constants.ELEVATOR_DIRECTION_UP) {
                return mFloorPassenger[getFloorRealValue(floor)][0].size();
            } else if (elevatorInfo.getUpDownState() == Constants.ELEVATOR_DIRECTION_DOWN) {
                return mFloorPassenger[getFloorRealValue(floor)][1].size();
            }
        }
        return 0;
    }

    private void clearFloorUserReq() {
        for (Map.Entry<Integer, ElevatorFloor> entry : mFloorList.entrySet()) {
            entry.getValue().clearPassengerQueue();
        }
    }

    /**
     * 电梯故障设置
     *
     * @param breakDown
     */
    public void setBreakDown(boolean breakDown) {
        isBreakDown = breakDown;
    }

    /**
     * 电梯维修设置
     *
     * @param beingRepaired
     */
    public void setBeingRepaired(boolean beingRepaired) {
        isBeingRepaired = beingRepaired;
    }

    public boolean isAvailable() {
//        LogUtils.i(TAG , "isAvailable "+isConnectNormal+"  "+isBreakDown +" "+isBeingRepaired);
        return isConnectNormal && !isBreakDown && !isBeingRepaired;
    }

    public int getPreUpDownState() {
        return preUpDownState;
    }

    /**
     * 更新每一楼层中点亮的状态，此状态目前暂时没用到
     *
     * @param lightedKey
     */
    public void updateLightenFloor(byte[] lightedKey) {
        //同步更新到楼层信息中,需确认此时电梯数是否都是整数，如果存在负数，需做特别处理
        ArrayList<Integer> arrayList = DataUtils.byteArrayToIntList(lightedKey);
        LogUtils.i(TAG, " updateLightenFloor " + arrayList);
        //先全部清零 再重置值
        for (Map.Entry<Integer, ElevatorFloor> entry : mFloorList.entrySet()) {
            if (entry.getValue().getLightenState() == Constants.FLOOR_LIGHTEN_ALIGHT) {
                entry.getValue().setLightenState(Constants.FLOOR_LIGHTEN_NOT_LIGHT_UP);
            }
        }
        for (int i = 0; i < arrayList.size(); i++) {
            if (arrayList.get(i) > 0) {
                if (mFloorList.containsKey(arrayList.get(i))) {
                    mFloorList.get(arrayList.get(i)).setLightenState(Constants.FLOOR_LIGHTEN_ALIGHT);
                }
            }
        }
    }

    /**
     * 收到新用户的去楼层请求数据，保存用户请求数据，
     *
     * @param reqEntities 请求数据
     */
    public void addReqUserEntityToFloor(List<UserReqEntity> reqEntities) {
        mEnterElePassengers.clear();
        mExitElePassengers.clear();
        LogUtils.i(TAG, "passengerInside reqEntities.size  " + reqEntities.size());
        for (int i = 0; i < reqEntities.size(); i++) {
            UserReqEntity entity = reqEntities.get(i);
            if (entity.isBePeakPeriod()) {
                continue;
            }
            int currentFloor = entity.getCurrentFloor();
            if (mFloorList.containsKey(currentFloor)) {
                ElevatorFloor curFloorEntities = mFloorList.get(currentFloor);
                if (entity.getCurrentFloor() == elevatorInfo.getCurrentFloor()) {
                    //如果用户初始楼层和电梯当前楼层一致，默认直接上电梯，不排队 TODO 即下发时候电梯刚好是处于等待乘客状态，需要考虑实际乘梯是否也有这样的场景
                    passengerInsideEleList.put(entity.getUserId(), entity);
                    mElePassenger[getFloorRealValue(entity.getTargetFloor())]++;
                    mEnterElePassengers.add(entity.getUserId());
                    LogUtils.i(TAG, "passengerInside mElePassenger addReqUserEntityToFloor  " + entity.getCurrentFloor() + " 层上电梯");
                } else {
                    //初始楼层，在楼层中排队的乘客
                    curFloorEntities.addPassengerQueue(entity);
                    //在currentFloor排队人数加1
                    if (entity.getCurrentFloor() < entity.getTargetFloor()) {
                        mFloorPassenger[getFloorRealValue(currentFloor)][0].add(entity.getUserId());
                        LogUtils.i(TAG, "passengerInside addReqUserEntityToFloor  UP " + currentFloor + " " + getFloorRealValue(currentFloor) + "  层增加人排队 " + entity.getUserId());
                    } else {
                        mFloorPassenger[getFloorRealValue(currentFloor)][1].add(entity.getUserId());
                        LogUtils.i(TAG, "passengerInside addReqUserEntityToFloor  DOWN " + currentFloor + " " + getFloorRealValue(currentFloor) + "  层增加人排队 " + entity.getUserId());
                    }


                }
            }
        }
        sendPassengerDataToHost();
    }

    /**
     * 到达某个楼层后，清除目标楼层为该楼层的用户
     *
     * @param reachFloor 到达楼层
     */
    public void elevatorOpenDoor(int reachFloor) {
        //reachFloor 为下位机直接传上来的数值，不包含负数
        mEnterElePassengers.clear();
        mExitElePassengers.clear();
        elevatorInfo.setCurrentFloor((byte) getFloorDescribe(reachFloor));
        int upDownState = elevatorInfo.getUpDownState();
        if (upDownState == Constants.ELEVATOR_DIRECTION_NONE) {
            upDownState = getPreUpDownState();
        }
        if (upDownState == Constants.ELEVATOR_DIRECTION_NONE) {
            //如果还是none，说明电梯起始状态即在出发楼层
            int upSize = mFloorPassenger[reachFloor][Constants.ELEVATOR_DIRECTION_UP].size();
            if (upSize > 0) {
                upDownState = Constants.ELEVATOR_DIRECTION_UP;
            } else {
                upDownState = Constants.ELEVATOR_DIRECTION_DOWN;
            }
        }
        int next = getNextStopFloor(reachFloor, upDownState);
        LogUtils.i(TAG, " elevatorOpenDoor getNextStopFloor " + reachFloor + " " + upDownState + " " + next);
        if (next == 0) {
            //沿着原来方向 没有要上电梯的乘客了，电梯逆向
            upDownState = reversal(upDownState);

        }
        if (reachFloor == mMaxFloorIndex) {
            upDownState = Constants.ELEVATOR_DIRECTION_DOWN;
        }
        if (reachFloor == mMinFloorIndex) {
            upDownState = Constants.ELEVATOR_DIRECTION_UP;
        }

        if (mFloorList.containsKey(getFloorDescribe(reachFloor))) {
            ElevatorFloor floorEntities = mFloorList.get(getFloorDescribe(reachFloor));
            //乘客从楼层停止排队
            int peopleCountInside = elevatorInfo.getPeopleInsideCount();
            //减去了电梯内的、加上了下电梯的
            int restSpace = Constants.ELEVATOR_MAX_PASSENGER_INSIDE - peopleCountInside + mElePassenger[reachFloor];
            //restSpace 正常来说大于0
            LogUtils.i(TAG, "elevatorOpenDoor  restSpace " + upDownState + " " + reachFloor + "  " + restSpace + "  " + mFloorPassenger[reachFloor][upDownState].size());
            if (mFloorPassenger[reachFloor][upDownState].size() > 0 && restSpace >= mFloorPassenger[reachFloor][upDownState].size()) {
                //目前只处理可以全部搭载情况，则加到对应上电梯的list中
                HashMap<String, UserReqEntity> passengers = floorEntities.passengerEnterElevator(mFloorPassenger[reachFloor][upDownState]);
                passengerInsideEleList.putAll(passengers);
                for (Map.Entry<String, UserReqEntity> entry : passengers.entrySet()) {
                    if (!entry.getValue().isBePeakPeriod) {
                        mElePassenger[getFloorRealValue(entry.getValue().getTargetFloor())]++; //数量更新
                        mEnterElePassengers.add(entry.getValue().getUserId()); //用户ID更新
                    }
                }
                //全上电梯，清零
                mFloorPassenger[reachFloor][upDownState].clear();
            } else {
                //其余情况暂不处理，楼层数据可能有对应改变，可能部分上了电梯，直接清除
                if (mFloorPassenger[reachFloor][upDownState].size() > 0 && restSpace < mFloorPassenger[reachFloor][upDownState].size()) {
                    LogUtils.i(TAG, "elevatorOpenDoor  可能出现满载楼层  " + reachFloor + " " + restSpace + " " + mFloorPassenger[reachFloor][upDownState]);
                    //TODO 其余情况，即使不能全上电梯，都删除对应乘客数据
                    floorEntities.passengerEnterElevator(mFloorPassenger[reachFloor][upDownState]);
                    mFloorPassenger[reachFloor][upDownState].clear();
                }
            }
            //全上电梯，清零
            mFloorPassenger[reachFloor][upDownState].clear();
        } else {
            LogUtils.i(TAG, "elevatorOpenDoor  !mFloorList.containsKey ");
        }
        //电梯中目标楼层本本楼层的乘客全部下电梯
        for (Iterator<Map.Entry<String, UserReqEntity>> it = passengerInsideEleList.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<String, UserReqEntity> item = it.next();
            if (item.getValue().getTargetFloor() == getFloorDescribe(reachFloor)) {
                it.remove();
                if (!item.getValue().isBePeakPeriod) {
                    mExitElePassengers.add(item.getValue().getUserId());
                }
            }
        }
        //到目标楼层，直接置为0，默认到达目标楼层全部下电梯 TODO
        mElePassenger[reachFloor] = 0;
        int count = getFloorPassengerCount();
        //TODO
///     sendTargetFloorValue();
        //TODO
//      checkNextFloorStayOrNot();
        LogUtils.i(TAG, "passengerInside elevatorArrive 电梯中人数 " + passengerInsideEleList.size() + "  楼层总共人数 " + (passengerInsideEleList.size() + count));
        sendPassengerDataToHost();

    }

    private int reversal(int upDownState) {
        if (upDownState == Constants.ELEVATOR_DIRECTION_DOWN) {
            upDownState = Constants.ELEVATOR_DIRECTION_UP;
        } else if (upDownState == Constants.ELEVATOR_DIRECTION_UP) {
            upDownState = Constants.ELEVATOR_DIRECTION_DOWN;
        }
        return upDownState;
    }

    private int getNextStopFloor(int currentFloor, int upDownState) {
        int nextStopFloor = 0;
        if (upDownState == Constants.ELEVATOR_DIRECTION_UP) {
            for (int i = currentFloor; i < mMaxFloorIndex; i++) {
                if (mFloorPassenger[i][0].size() > 0) {
                    nextStopFloor = i;
                    break;
                }
            }
        } else if (upDownState == Constants.ELEVATOR_DIRECTION_DOWN) {
            for (int i = currentFloor; i > mMinFloorIndex; i--) {
                if (mFloorPassenger[i][1].size() > 0) {
                    nextStopFloor = i;
                    break;
                }
            }
        }
        return nextStopFloor;
    }

    private void sendPassengerDataToHost() {
        PassengerDataEntity passengerData = new PassengerDataEntity();
        passengerData.setElePassenger(mElePassenger);
        passengerData.setCurFloorNum(elevatorInfo.getCurrentFloor());
        passengerData.setFloorPassenger(mFloorPassenger);
        passengerData.setEnterElePassengers(mEnterElePassengers);
        passengerData.setExitElePassengers(mExitElePassengers);
        passengerData.setUnDisposedPassengerCount(NettyDataManager.getInstance().getCurUserReqCount());
        NettyDataManager.getInstance().putNettyDataOut(passengerData);
        LogUtils.i(TAG, " sendPassengerDataToHost  " + mEnterElePassengers + "  " + mExitElePassengers);
        LogUtils.i(TAG, " sendPassengerDataToHost  " + elevatorNum + " " + getFloorPassengerCount() + "  " + getElevatorInfo().getPeopleInsideCount());
    }

    /**
     * 电梯到达某一层时剩余多少空间
     *
     * @param floorNum
     * @return
     */
    public int getElevatorRestSpace(int floorNum) {
        int restSpace;
        int addFloorCount = 0;
        int exitEleCount = 0;
        int eleCurFloor = elevatorInfo.getCurrentFloor();
        int upDownState = elevatorInfo.getUpDownState();
        int peopleInsideCount = elevatorInfo.getPeopleInsideCount();
        int floorNumIndex = getFloorRealValue(floorNum);
        int eleCurFloorIndex = getFloorRealValue(eleCurFloor);
        if (upDownState == Constants.ELEVATOR_DIRECTION_DOWN) {
            if (floorNum < eleCurFloor) {
                //楼层可能不是连续的
                for (int i = floorNumIndex; i <= eleCurFloorIndex; i++) {
                    addFloorCount += mFloorPassenger[i][1].size();
                    exitEleCount += mElePassenger[i];
                }
            }

        } else if (upDownState == Constants.ELEVATOR_DIRECTION_UP) {
            if (floorNum > eleCurFloor) {
                //楼层可能不是连续的
                for (int i = eleCurFloorIndex; i <= floorNumIndex; i++) {
                    addFloorCount += mFloorPassenger[i][0].size();
                    exitEleCount += mElePassenger[i];
                }
            }
        } else {
            //NONE 默认为电梯闲置，空间满格  addFloorCount  exitEleCount   peopleInsideCount
            LogUtils.i(TAG, "getElevatorRestSpace NONE " + floorNum + "  " + upDownState + " " + addFloorCount + " " + exitEleCount + " " + peopleInsideCount);
        }
        restSpace = Constants.ELEVATOR_MAX_PASSENGER_INSIDE - addFloorCount + exitEleCount - peopleInsideCount;
//        -9 1 -13 11
        LogUtils.i(TAG, "getElevatorRestSpace restSpace " + floorNum + " " + restSpace + " " + addFloorCount + " " + exitEleCount + " " + peopleInsideCount);
        return restSpace;
    }

    public int getFloorPassengerCount() {
        int count = 0;
        LogUtils.i(TAG, " sendPassengerDataToHost getFloorPassengerCount start ");
        for (int i = 0; i < mFloorPassenger.length; i++) {
            for (int j = 0; j < mFloorPassenger[i].length; j++) {
                int temp = mFloorPassenger[i][j].size();
                if (temp > 0) {
                    LogUtils.i(TAG, " sendPassengerDataToHost getFloorPassengerCount  " + i + " 楼 " + j + " " + temp + " 人 ");
                    count += temp;
                }
            }
        }
        LogUtils.i(TAG, " sendPassengerDataToHost getFloorPassengerCount end ");
        return count;
    }

    private void sendTargetFloorValue() {
        //TODO 遍历电梯中乘客数据，找到为当前上来的乘客，下发目标楼层数据，如果点亮楼层不包含乘客的目标楼层，则下发点亮

    }

    private void checkNextFloorStayOrNot() {
        //TODO 1：首先判断当前电梯中人数是否满载==》满载==》2：获取下一层停靠楼层，确定是否有人下电梯，==》没人下电梯==》4：将点亮楼层覆盖，不在这层楼停留

    }

    public void setElevatorNum(int id) {
        this.elevatorNum = id;
    }

    public void updateElevatorInfo(HeartBeatCommand heartBeatCommand) {
        elevatorInfo.accelerationValue = heartBeatCommand.accelerationValue;
        elevatorInfo.beingRepaired = heartBeatCommand.beingRepaired;
        elevatorInfo.elevatorRunningState = heartBeatCommand.elevatorRunningState;
        elevatorInfo.upDownState = heartBeatCommand.upDownState;
        elevatorInfo.holdState = heartBeatCommand.holdState;
        elevatorInfo.currentFloor = (byte) getFloorDescribe(heartBeatCommand.currentFloor);
        elevatorInfo.infraredSwitchState = heartBeatCommand.infraredSwitchState;
        elevatorInfo.physicalButtonsOpenDoor = heartBeatCommand.physicalButtonsOpenDoor;
        elevatorInfo.peopleCountInside = heartBeatCommand.peopleCountInside;
        if (heartBeatCommand.upDownState != Constants.ELEVATOR_DIRECTION_NONE) {
            preUpDownState = heartBeatCommand.upDownState;
        }
        elevatorInfo.setAvailable(isAvailable());
    }

}
