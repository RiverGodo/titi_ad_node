package com.yhj.titiadnode.views;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.hardware.display.DisplayManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.Display;
import android.widget.GridView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import com.yhj.titiadnode.MyApplication;
import com.yhj.titiadnode.utils.DataUtils;
import com.yhj.titiadnode.R;
import com.yhj.titiadnode.data.msg.adNodeToElevator.ElevatorInfo;
import com.yhj.titiadnode.logic.ElevatorManager;
import com.yhj.titiadnode.service.AlarmService;
import com.yhj.titiadnode.service.AdNodeContextService;
import com.yhj.titiadnode.utils.Constants;
import com.yhj.titiadnode.utils.LogUtils;
import com.yhj.titiadnode.utils.SharedPreferenceUtil;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.TimeZone;
import java.util.stream.Collectors;


public class MainActivity extends Activity {

    private static final String TAG = "MainActivity";
    private Handler mHandler = new InnerHandler();
    private SecondPresentation myPresentation;
    private GridAdapter gridAdapter;
    private ElevatorManager mElevatorManager;
    private TextView mArriveFloor;
    private TextView mUpDownState;
    private static final int GET_CONFIG_REQUEST_CODE = 0;
    private static final int REQUEST_RESULT_SUCCEED = 1;
    private MyApplication myApplication;
    private class InnerHandler extends Handler {
        @Override
        public void handleMessage(@NonNull Message msg) {
            super.handleMessage(msg);
            switch (msg.what) {
                case Constants.TARGET_FLOOR_COMMAND:
                    ElevatorInfo elevatorInfo = mElevatorManager.getElevator().getElevatorInfo();
                    byte[] lightenFloors = elevatorInfo.getLightedKey();
                    ArrayList<Integer> list = DataUtils.byteArrayToIntList(lightenFloors);
                    Collections.sort(list);
                    List<Integer> list1 = list.stream().distinct().collect(Collectors.toList());
                    Iterator<Integer> iterator = list1.iterator();
                    while (iterator.hasNext()) {
                        Integer value = iterator.next();
                        if (value == 0) {
                            iterator.remove();
                        }
                    }
                    gridAdapter.setDataSource(list1);
                    gridAdapter.notifyDataSetChanged();
                    mArriveFloor.setText((int) elevatorInfo.getCurrentFloor() + "");
                    String str = getElevatorUpDownStr(elevatorInfo.getUpDownState());
                    mUpDownState.setText(str);
                    break;

            }

        }
    }

    private String getElevatorUpDownStr(byte upDownState) {
        String str;
        if (upDownState == -1) {
            str = getString(R.string.elevator_down);
        } else if (upDownState == 1) {
            str = getString(R.string.elevator_up);
        } else {
            str = getString(R.string.elevator_stop_running);
        }
        return str;
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        myApplication = (MyApplication) getApplication();
        myApplication.addActivity(this);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!isIgnoringBatteryOptimizations()) {
                requestIgnoreBatteryOptimizations();
            }
        }
        initData();
        initView();
//        showPresentation();
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    private boolean isIgnoringBatteryOptimizations() {
        boolean isIgnoring = false;
        PowerManager powerManager = (PowerManager) getSystemService(Context.POWER_SERVICE);
        if (powerManager != null) {
            isIgnoring = powerManager.isIgnoringBatteryOptimizations(getPackageName());
        }
        LogUtils.i(TAG, "isIgnoringBatteryOptimizations " + isIgnoring);
        return isIgnoring;
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    public void requestIgnoreBatteryOptimizations() {
        try {
            Intent intent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
            intent.setData(Uri.parse("package:" + getPackageName()));
            startActivity(intent);
            LogUtils.i(TAG, "requestIgnoreBatteryOptimizations " + getPackageName());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void initView() {
        GridView gridView = findViewById(R.id.gv_info);
        gridAdapter = new GridAdapter(this);
        gridView.setAdapter(gridAdapter);
        findViewById(R.id.serial_port_setting).setOnClickListener(v -> {
            startSerialPortSettingActivity();
        });
        mArriveFloor = findViewById(R.id.arrive_floor);
        mUpDownState = findViewById(R.id.up_down_state);
        ElevatorManager.getInstance().setHandler(mHandler);
        TextView getConfig = findViewById(R.id.get_config);

        getConfig.setOnClickListener(v -> {
            startGetConfigActivity();
        });
    }

    private void startSerialPortSettingActivity() {
        Intent intent = new Intent(MainActivity.this, SerialPortSettingActivity.class);
        startActivity(intent);
    }

    private void startGetConfigActivity() {
        Intent intent = new Intent(MainActivity.this, GetConfigActivity.class);
        startActivityForResult(intent, GET_CONFIG_REQUEST_CODE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (data != null) {
            int result = data.getExtras().getInt("result");//得到新Activity 关闭后返回的数据
            if (REQUEST_RESULT_SUCCEED == result) {
//                if (!AdNodeAppContext.getInstance().mIsAppContextStart) {
//                    startAdNodeContextService();
//                }
                new Thread(() -> {
                    try {
                        Thread.sleep(3000);
                        MyApplication.restartActivity();
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }).start();

            }
        }
    }


    private void initData() {
        mElevatorManager = ElevatorManager.getInstance();
        String elevatorStr = (String) SharedPreferenceUtil.getInstance().get(MainActivity.this, Constants.ELEVATOR_STR_KEY, "");
        if (elevatorStr.equals("")) {
            startGetConfigActivity();
        } else {
            startAdNodeContextService();
        }
//        mHandler.sendEmptyMessageDelayed(100, 8 * 1000);
//
//        List<Integer> list1 = new ArrayList<>();
//        for (int i = 0; i < 15; i++) {
//            list1.add(i);
//        }
//        List<Integer> list2 = new ArrayList<>();
//        list2.addAll(list1.subList(0, 10));
//        list1 = list1.subList(0 , 10);
//        Log.i(TAG, " initData " + list2);
//        list1.clear();
//        Log.i(TAG, " initData 22  " + list1);
//        List<UserReqEntity> downUserReqLists = new ArrayList<>();
//        Random random = new Random();
//        for (int i = 0; i < 10; i++) {
//            UserReqEntity userReq= new UserReqEntity();
//            userReq.setCurrentFloor((byte) random.nextInt(100));
//            userReq.setTargetFloor((byte) random.nextInt(100));
//            downUserReqLists.add(userReq);
//        }
//        Log.i(TAG, " initData downUserReqLists " + downUserReqLists);
////         降序
//        downUserReqLists.sort((o1, o2) -> o2.getCurrentFloor() - o1.getCurrentFloor());
//        Log.i(TAG, " initData downUserReqLists soft " + downUserReqLists);
//        startAlarmRepeatEveryDay();
//        startSerialPortSettingActivity();
    }


    private void startAdNodeContextService() {
        Intent intent = new Intent(this, AdNodeContextService.class);
        startService(intent);
    }

    private void stopAdNodeContextService() {
        Intent intent = new Intent(this, AdNodeContextService.class);
        stopService(intent);
    }

    private void startAlarmRepeatEveryDay() {
        Intent intent = new Intent(this, AlarmService.class);
        intent.setAction("com.alarm.notice");
        PendingIntent pendingIntent = PendingIntent.getService(this, 0, intent, 0);
        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);

        //设置提醒时间
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(System.currentTimeMillis());
        //这里时区需要设置一下，不然会有8个小时的时间差
        calendar.setTimeZone(TimeZone.getTimeZone("GMT+8"));
        calendar.set(Calendar.HOUR_OF_DAY, 9);
        calendar.set(Calendar.MINUTE, 31);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        long systemTime = System.currentTimeMillis();
        long selectTime = calendar.getTimeInMillis();
        //当前时间大于设置时间，说明今天提醒时间已经过去了，设置为明天的点来提醒
        if (systemTime > selectTime) {
            calendar.add(Calendar.DAY_OF_MONTH, 1);
            selectTime = calendar.getTimeInMillis();
        }

        alarmManager.setRepeating(AlarmManager.RTC_WAKEUP, selectTime, AlarmManager.INTERVAL_DAY, pendingIntent);
    }

    //显示副屏
    private void showPresentation() {

        //方式2
        DisplayManager mDisplayManager = (DisplayManager) getSystemService(Context.DISPLAY_SERVICE);
        Display[] displays = mDisplayManager.getDisplays();
        if (displays.length > 1) {
            //displays[0] 主屏，displays[1] 副屏
            myPresentation = new SecondPresentation(MainActivity.this, displays[1]);
            myPresentation.show();
        } else {
            Toast.makeText(MainActivity.this, "不支持分屏", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopAdNodeContextService();
        mHandler.removeCallbacksAndMessages(null);
    }
}
