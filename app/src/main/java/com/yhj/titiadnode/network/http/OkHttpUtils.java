package com.yhj.titiadnode.network.http;


import android.os.Handler;
import android.os.Looper;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.HashMap;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class OkHttpUtils {
    private Handler mUiHandler = new Handler(Looper.getMainLooper());
    private OkHttpClient mOkHttpClient;
    public final static int CONNECT_TIMEOUT = 60;
    public final static int READ_TIMEOUT = 100;
    public final static int WRITE_TIMEOUT = 60;

    private OkHttpUtils() {

        mOkHttpClient = new OkHttpClient.Builder()
                .readTimeout(READ_TIMEOUT, TimeUnit.SECONDS)// 设置读取超时时间
                .writeTimeout(WRITE_TIMEOUT, TimeUnit.SECONDS)// 设置写的超时时间
                .connectTimeout(CONNECT_TIMEOUT, TimeUnit.SECONDS)// 设置连接超时时间
                .build();

    }

    public static OkHttpUtils sInstance = new OkHttpUtils();

    public static OkHttpUtils getInstance() {
        return sInstance;
    }


    //GET：请求地址http://www.imooc.com/api/okhttp/getmethod?username=hyman&password=123

    public void doGet(String url, INetCallBack callBack) {

        Request request = new Request.Builder()
                .url(url)
                .build();
        executeRequest(callBack, request);

    }

    public void doPost(String url, HashMap<String, String> params,
                       INetCallBack callBack) {

        FormBody requestBody = null;
        FormBody.Builder formBodyBuilder = new FormBody.Builder();

        if (params != null) {
            for (String param : params.keySet()) {
                formBodyBuilder.add(param, params.get(param));
            }
        }
        Request request = new Request.Builder()
                .url(url)
                .post(formBodyBuilder.build())
                .build();
        executeRequest(callBack, request);
    }

    public void doPostMultiPart(String url, HashMap<String, String> params, INetCallBack callBack) {

        MultipartBody.Builder multipartBodyBuilder = new MultipartBody.Builder();
        multipartBodyBuilder.setType(MultipartBody.FORM);

        if (params != null) {
            for (String param : params.keySet()) {
                multipartBodyBuilder.addFormDataPart(param, params.get(param));
            }
        }

        Request request = new Request.Builder()
                .url(url)
                .post(multipartBodyBuilder.build())
                .build();
        executeRequest(callBack, request);
    }

    public void doPostJson(String url, String jsonStr, INetCallBack callBack) {
        MediaType JSON = MediaType.parse("application/json; charset=utf-8");
        RequestBody requestBody = RequestBody.create(jsonStr, JSON);
        Request request = new Request.Builder()
                .url(url)
                .post(requestBody)
                .build();
        executeRequest(callBack, request);
    }

    private void executeRequest(INetCallBack callBack, Request request) {
        Call call = mOkHttpClient.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(@NotNull Call call, @NotNull IOException e) {
                mUiHandler.post(() -> callBack.onFailed(e));
            }

            @Override
            public void onResponse(@NotNull Call call, @NotNull Response response) throws IOException {
                String resStr = null;
                try {
                    resStr = response.body().string();
                } catch (IOException e) {
                    mUiHandler.post(() -> callBack.onFailed(e));
                    return;
                }
                String finalRespStr = resStr;
                mUiHandler.post(() -> callBack.onSuccess(finalRespStr));

            }
        });
    }
}

