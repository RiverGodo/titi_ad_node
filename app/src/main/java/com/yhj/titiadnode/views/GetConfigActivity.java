package com.yhj.titiadnode.views;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yhj.titiadnode.R;
import com.yhj.titiadnode.data.msg.adNodeToElevator.ElevatorFloor;
import com.yhj.titiadnode.data.msg.adNodeToElevator.ElevatorJson;
import com.yhj.titiadnode.data.msg.adnodeToadHost.AdHostInfo;
import com.yhj.titiadnode.network.http.INetCallBack;
import com.yhj.titiadnode.network.http.OkHttpUtils;
import com.yhj.titiadnode.utils.Constants;
import com.yhj.titiadnode.utils.DataUtils;
import com.yhj.titiadnode.utils.LogUtils;
import com.yhj.titiadnode.utils.SharedPreferenceUtil;

import java.util.LinkedHashMap;


public class GetConfigActivity extends Activity {
    private static final String TAG = "GetConfigActivity";
    private EditText userName;
    private EditText password;
    private EditText configAddress;
    private String getConfigUrl;
    private static final int REQUEST_RESULT_SUCCEED = 1;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_get_config);
        initView();
    }

    private void initView() {
        Button getConfig = findViewById(R.id.btn_get_config);
        password = findViewById(R.id.edt_password);
        EditText devNum = findViewById(R.id.dev_num);
        userName = findViewById(R.id.user_name);
        configAddress = findViewById(R.id.config_address);
        getConfig.setOnClickListener(v -> {

            JSONObject jsonObject = new JSONObject();
            jsonObject.put("deviceId", DataUtils.getUniqueIdentificationCode());
            jsonObject.put("id", Integer.parseInt(devNum.getText().toString()));
            String jsonStr = jsonObject.toJSONString();
            LogUtils.i(TAG, " params jsonStr " + jsonStr);
            getConfigUrl = Constants.HTTP_PREFIX + configAddress.getText().toString() + Constants.GET_CONFIG_INTERFACE;
            /*{
                "deviceID": 15601691300, //轿厢设备码
                "id": 1 //轿厢广告机ID
            }*/
            LogUtils.i(TAG, " params getConfigUrl " + getConfigUrl);
            OkHttpUtils.getInstance().doPostJson(getConfigUrl, jsonStr, new INetCallBack() {
                @Override
                public void onSuccess(String response) {
                    System.out.println("response data " + response);
                    parseAdHostParams(response, Integer.parseInt(devNum.getText().toString()));
                }

                @Override
                public void onFailed(Throwable ex) {
                    Toast.makeText(GetConfigActivity.this, "获取配置信息失败，请检查输入参数及网络情况", Toast.LENGTH_SHORT).show();
                    LogUtils.e(TAG, "onFailed " + ex.toString());
                }
            });
        });
    }

    private void parseAdHostParams(String textJson, int devNum) {
        JSONObject jsonObject = JSON.parseObject(textJson);
        int code = jsonObject.getIntValue("code");
        if (code != 200) {
            Toast.makeText(GetConfigActivity.this, jsonObject.getString("msg"), Toast.LENGTH_LONG).show();
            return;
        }

        SharedPreferenceUtil.getInstance().put(GetConfigActivity.this, Constants.GET_CONFIG_USER_NAME_KEY, userName.getText().toString());
        SharedPreferenceUtil.getInstance().put(GetConfigActivity.this, Constants.GET_CONFIG_PASSWORD_KEY, password.getText().toString());

        //存储需要的参数
        JSONObject data = jsonObject.getJSONObject("data");

        //存储大厅广告机数据
        JSONArray adHostArray = data.getJSONArray("hallAdHosts");
        for (int i = 0; i < adHostArray.size(); i++) {
            JSONObject adHostObj = adHostArray.getJSONObject(i);
            //存储 ip port
            int adHostNum = adHostObj.getIntValue("id");
            String adHostDeviceIp = adHostObj.getString("ip");
            int adHostNettyPort = adHostObj.getIntValue("port");
            String adHostDeviceNo = adHostObj.getString("deviceNo");

            AdHostInfo adHostInfo = new AdHostInfo(adHostNum, adHostDeviceNo, adHostDeviceIp, adHostNettyPort);
            String adHostInfoStr = JSON.toJSONString(adHostInfo);
            //存储本电梯关联的大厅广告机信息
            SharedPreferenceUtil.getInstance().put(GetConfigActivity.this, Constants.AD_HOST_ID_KEY + i, adHostInfoStr);
        }
        //存储本电梯关联的大厅广告机数量
        SharedPreferenceUtil.getInstance().put(GetConfigActivity.this, Constants.AD_HOST_SIZE_KEY, adHostArray.size());

        //电梯对象
        //当前轿厢机的信息
        JSONObject elevatorAdHost = data.getJSONObject("elevatorAdHost");
        JSONArray elevatorFloors = elevatorAdHost.getJSONArray("floors");
        LinkedHashMap<Integer, ElevatorFloor> elevatorFloorList = new LinkedHashMap<>();
        for (int k = 0; k < elevatorFloors.size(); k++) {
            JSONObject elevatorFloorObj = (JSONObject) elevatorFloors.get(k);
            int labelValue = elevatorFloorObj.getIntValue("label");
            LogUtils.i(TAG, "parseAdHostParams label " + labelValue + " " + elevatorFloorObj.get("label"));
            ElevatorFloor elevatorFloor = new ElevatorFloor(labelValue, elevatorFloorObj.getString("value"));
            elevatorFloorList.put(elevatorFloor.getFloorNumber(), elevatorFloor);
        }
        ElevatorJson elevatorJson = new ElevatorJson();
        elevatorJson.setFloorList(elevatorFloorList);
        elevatorJson.setElevatorNum(devNum);
        //存储本电梯信息
        SharedPreferenceUtil.getInstance().put(GetConfigActivity.this, Constants.ELEVATOR_STR_KEY, JSON.toJSONString(elevatorJson));


        String hintStr = GetConfigActivity.this.getString(R.string.get_adhost_config_hint, adHostArray.size());
        Toast.makeText(GetConfigActivity.this, hintStr, Toast.LENGTH_LONG).show();
        Intent intent = new Intent();
        //把返回数据存入Intent
        intent.putExtra("result", REQUEST_RESULT_SUCCEED);
        GetConfigActivity.this.setResult(RESULT_OK, intent);
        GetConfigActivity.this.finish();
    }
}
