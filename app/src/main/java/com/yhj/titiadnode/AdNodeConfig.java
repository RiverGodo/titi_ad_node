package com.yhj.titiadnode;


import com.yhj.titiadnode.data.msg.adNodeToElevator.ElevatorFloor;
import com.yhj.titiadnode.data.msg.adnodeToadHost.AdHostInfo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

public class AdNodeConfig {
    public LinkedHashMap<Integer, ElevatorFloor> mFloorList = new LinkedHashMap<>();

    public List<AdHostInfo> adHostInfos = new ArrayList<>();

    public int elevatorDevNum;
}
