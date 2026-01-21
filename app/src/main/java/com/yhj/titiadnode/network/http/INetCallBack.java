package com.yhj.titiadnode.network.http;

public interface INetCallBack {
    void onSuccess(String response);
    void onFailed(Throwable ex );
}

