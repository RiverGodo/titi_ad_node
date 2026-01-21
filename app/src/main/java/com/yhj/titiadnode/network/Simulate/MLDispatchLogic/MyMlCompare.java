package com.yhj.titiadnode.network.Simulate.MLDispatchLogic;


import java.util.Comparator;

class MyMlCompare implements Comparator<MLUserService>//定义比较器
{

    @Override
    public int compare(MLUserService o1, MLUserService o2) {
        MLUserService s1 = (MLUserService)o1;
        MLUserService s2 = (MLUserService)o2;
        int num = s2.getUpdated().compareTo(s1.getUpdated());//倒序排序,这里要确认结果
        //int compareTo = date1.compareTo(date2);
        return num;
    }
}