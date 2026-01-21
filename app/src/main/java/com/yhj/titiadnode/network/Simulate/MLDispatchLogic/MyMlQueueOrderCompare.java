package com.yhj.titiadnode.network.Simulate.MLDispatchLogic;


import java.util.Comparator;

public class MyMlQueueOrderCompare implements Comparator<WorkingItem>//定义比较器
{
    @Override
    public int compare(WorkingItem o1, WorkingItem o2) {
        WorkingItem s1 = (WorkingItem)o1;
        WorkingItem s2 = (WorkingItem)o2;
        int num = s1.GetOderIndex()-(s2.GetOderIndex());// 升序排序,这里要确认结果
        //int compareTo = date1.compareTo(date2);
        if(num>0)num=1;
        if(num<0)num=-1;
        return num;
    }
}