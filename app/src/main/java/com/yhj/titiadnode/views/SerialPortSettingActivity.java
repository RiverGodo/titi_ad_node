package com.yhj.titiadnode.views;

import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.yhj.serialportlib.entity.SerialPortConfig;
import com.yhj.serialportlib.entity.SerialPortDataEntity;
import com.yhj.serialportlib.listener.SerialPortDataCallback;
import com.yhj.titiadnode.data.msg.adNodeToElevator.BreakDownCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.CloseDoorCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.ConfirmCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.ElevatorHeldCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.EnterDebuggingCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.ExitDebuggingModeCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.HeartBeatCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.HoldOpenCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.InfraredExecuteOnceCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.InfraredStateCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.MetalKeyCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.OpenDoorCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.RepairCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.TargetFloorCommand;
import com.yhj.titiadnode.data.msg.adNodeToElevator.WeightlessnessCommand;
import com.yhj.titiadnode.data.parsing.CommandEncoder;
import com.yhj.titiadnode.utils.DataUtils;
import com.yhj.serialportlib.utils.SerialPortFinderUtil;
import com.yhj.serialportlib.utils.SerialPortHelper;
import com.yhj.titiadnode.R;
import com.yhj.titiadnode.utils.LogUtils;


public class SerialPortSettingActivity extends AppCompatActivity implements AdapterView.OnItemSelectedListener, View.OnClickListener {
    private static String[] PERMISSIONS_STORAGE = {
            "android.permission.READ_EXTERNAL_STORAGE",
            "android.permission.WRITE_EXTERNAL_STORAGE"};


    private static final String TAG = "SerialPortSettingActivity";

    private SerialPortHelper serialPortHelper;

    private TextView mShowReceiveTxt;

    private Button mSendBtn;
    private Button mOpenBtn;

    private EditText mSendDataEt;

    private Spinner mPathSpinner;
    private Spinner mBaudRateSpinner;
    private Spinner mDataSpinner;
    private Spinner mCheckSpinner;
    private Spinner mStopSpinner;

    private int baudRate = 9600;
    private int dataBits = 8;
    private char checkBits = 'N';
    private int stopBits = 1;
    private String path;

    private SerialPortFinderUtil mSerialPortFinder;
    private String[] entryValues;
    private boolean isOpen;
    private StringBuilder receiveTxt = new StringBuilder();
    private static final int REQUEST_EXTERNAL_STORAGE = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_serial_port_setting);
        verifyStoragePermissions(this);
        init();
    }

    //被调用的方法
    public static void verifyStoragePermissions(Activity activity) {
        try {
            //检测是否有写的权限
            int permission = ActivityCompat.checkSelfPermission(activity,
                    "android.permission.WRITE_EXTERNAL_STORAGE");
            if (permission != PackageManager.PERMISSION_GRANTED) {
                // 没有写的权限，去申请写的权限，会弹出对话框
                ActivityCompat.requestPermissions(activity, PERMISSIONS_STORAGE, REQUEST_EXTERNAL_STORAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void init() {
        mPathSpinner = findViewById(R.id.sph_path);
        mBaudRateSpinner = findViewById(R.id.sph_baudRate);
        mDataSpinner = findViewById(R.id.sph_data);
        mCheckSpinner = findViewById(R.id.sph_check);
        mStopSpinner = findViewById(R.id.sph_stop);
        mOpenBtn = findViewById(R.id.sph_openBtn);
        mSendBtn = findViewById(R.id.sph_sendBtn);
        mShowReceiveTxt = findViewById(R.id.sph_showReceiveTxt);
        mSendDataEt = findViewById(R.id.sph_sendDataEt);

        mBaudRateSpinner.setSelection(13);
        mDataSpinner.setSelection(3);
        mCheckSpinner.setSelection(0);
        mStopSpinner.setSelection(0);

        mPathSpinner.setOnItemSelectedListener(this);
        mBaudRateSpinner.setOnItemSelectedListener(this);
        mDataSpinner.setOnItemSelectedListener(this);
        mCheckSpinner.setOnItemSelectedListener(this);
        mStopSpinner.setOnItemSelectedListener(this);

        mSerialPortFinder = new SerialPortFinderUtil();
        entryValues = mSerialPortFinder.getAllDevicesPath();
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this, android.R.layout.simple_spinner_item,
                entryValues);
        mPathSpinner.setAdapter(adapter);

        mSendBtn = findViewById(R.id.sph_sendBtn);
        mSendBtn.setOnClickListener(v -> {
            String sendTxt = mSendDataEt.getText().toString().trim();
            if (TextUtils.isEmpty(sendTxt)) {
                Toast.makeText(SerialPortSettingActivity.this, "请输入发送命令！", Toast.LENGTH_LONG).show();
                return;
            }
//            if (sendTxt.length() % 2 == 1) {
//                Toast.makeText(SerialPortSettingActivity.this, "命令错误！", Toast.LENGTH_LONG).show();
//                return;
//            }
            if (encodeCmd != null) {
                serialPortHelper.addCommands(encodeCmd);
            }
//            serialPortHelper.addCommands(sendTxt);
        });

        mOpenBtn.setOnClickListener(v -> {
            if (isOpen) {
                serialPortHelper.closeDevice();
                isOpen = false;
            } else {
                openSerialPort();
            }
            showState();
        });
        //协议测试
        findViewById(R.id.heart_data).setOnClickListener(this);
        findViewById(R.id.confirm_data).setOnClickListener(this);
        findViewById(R.id.weightlessness_data).setOnClickListener(this);
        findViewById(R.id.break_down_data).setOnClickListener(this);
        findViewById(R.id.target_floor_data).setOnClickListener(this);
        findViewById(R.id.open_door_data).setOnClickListener(this);
        findViewById(R.id.close_door_data).setOnClickListener(this);
        findViewById(R.id.hold_elevator_data).setOnClickListener(this);
        findViewById(R.id.metal_keys_clicked_data).setOnClickListener(this);
        findViewById(R.id.repair_data).setOnClickListener(this);
        findViewById(R.id.infrared_switch_data).setOnClickListener(this);
        findViewById(R.id.hold_open_data).setOnClickListener(this);
        findViewById(R.id.infrared_execute_once_data).setOnClickListener(this);
        findViewById(R.id.enter_debugging_mode_data).setOnClickListener(this);
        findViewById(R.id.exit_debugging_mode_data).setOnClickListener(this);

    }

    byte[] encodeCmd = null;

    @Override
    public void onClick(View v) {
        LogUtils.i(TAG, " onClick " + v.getId());

        if (v.getId() == R.id.heart_data) {
            HeartBeatCommand heartBeatCommand = new HeartBeatCommand();
            heartBeatCommand.setMaxFloor((byte) 27);
            heartBeatCommand.setCurrentFloor((byte) 5);
            heartBeatCommand.setBeingRepaired((byte) 0);
            heartBeatCommand.setUpDownState((byte) 1);
            heartBeatCommand.setAccelerationValue((byte) 20);
            heartBeatCommand.setElevatorRunningState((byte) 1);
            heartBeatCommand.setHoldState((byte) 0);
            heartBeatCommand.setPhysicalButtonsOpenDoor((byte) 0);
            heartBeatCommand.setMetalBtnState((byte) 0);
            heartBeatCommand.initialize();
            encodeCmd = CommandEncoder.encodeCmd(heartBeatCommand);

        } else if (v.getId() == R.id.confirm_data) {
            ConfirmCommand confirmCommand = new ConfirmCommand();
            confirmCommand.setExecutingState((byte) 1);
            confirmCommand.initialize();
            encodeCmd = CommandEncoder.encodeCmd(confirmCommand);

        } else if (v.getId() == R.id.weightlessness_data) {
            WeightlessnessCommand weightlessnessCommand = new WeightlessnessCommand();
            encodeCmd = CommandEncoder.encodeCmd(weightlessnessCommand);
        } else if (v.getId() == R.id.break_down_data) {
            BreakDownCommand breakDownCommand = new BreakDownCommand();
            breakDownCommand.setBreakDownFloor((byte) 3);
            breakDownCommand.setBreakDownType((byte) 1);
            encodeCmd = CommandEncoder.encodeCmd(breakDownCommand);
        } else if (v.getId() == R.id.target_floor_data) {
            TargetFloorCommand targetFloorCommand = new TargetFloorCommand();
            byte[] targets = new byte[16];
            targets[0] = 2;
            targets[2] = 5;
            targets[3] = 8;
            targets[4] = 12;
            targetFloorCommand.setTargetFloorValue(targets);
            encodeCmd = CommandEncoder.encodeCmd(targetFloorCommand);
        } else if (v.getId() == R.id.open_door_data) {
            OpenDoorCommand openDoorCommand = new OpenDoorCommand();
            openDoorCommand.setCurrentFloor((byte) 8);
            encodeCmd = CommandEncoder.encodeCmd(openDoorCommand);
        } else if (v.getId() == R.id.close_door_data) {
            CloseDoorCommand closeDoorCommand = new CloseDoorCommand();
            closeDoorCommand.setCloseDoorFloor((byte) 8);
            encodeCmd = CommandEncoder.encodeCmd(closeDoorCommand);
        } else if (v.getId() == R.id.hold_elevator_data) {
            ElevatorHeldCommand elevatorHeldCommand = new ElevatorHeldCommand();
            elevatorHeldCommand.setHoldState((byte) 1);
            elevatorHeldCommand.setHoldFloor((byte) 5);
            encodeCmd = CommandEncoder.encodeCmd(elevatorHeldCommand);
        } else if (v.getId() == R.id.metal_keys_clicked_data) {
            MetalKeyCommand metalKeyCommand = new MetalKeyCommand();
            encodeCmd = CommandEncoder.encodeCmd(metalKeyCommand);
        } else if (v.getId() == R.id.repair_data) {
            RepairCommand repairCommand = new RepairCommand();
            encodeCmd = CommandEncoder.encodeCmd(repairCommand);

        } else if (v.getId() == R.id.infrared_switch_data) {
            InfraredStateCommand infraredStateCommand = new InfraredStateCommand();
            infraredStateCommand.setInfraredState((byte) 1);
            encodeCmd = CommandEncoder.encodeCmd(infraredStateCommand);
        } else if (v.getId() == R.id.hold_open_data) {
            HoldOpenCommand holdOpenCommand = new HoldOpenCommand();
            holdOpenCommand.setHoldDoorFloor((byte) 3);
            encodeCmd = CommandEncoder.encodeCmd(holdOpenCommand);
        } else if (v.getId() == R.id.infrared_execute_once_data) {
            InfraredExecuteOnceCommand infraredExecuteOnceCommand = new InfraredExecuteOnceCommand();
            encodeCmd = CommandEncoder.encodeCmd(infraredExecuteOnceCommand);
        } else if (v.getId() == R.id.enter_debugging_mode_data) {
            EnterDebuggingCommand enterDebuggingCommand = new EnterDebuggingCommand();
            encodeCmd = CommandEncoder.encodeCmd(enterDebuggingCommand);
        } else if (v.getId() == R.id.exit_debugging_mode_data) {
            ExitDebuggingModeCommand exitDebuggingModeCommand = new ExitDebuggingModeCommand();
            encodeCmd = CommandEncoder.encodeCmd(exitDebuggingModeCommand);
        }
        mSendDataEt.setText(DataUtils.byteArrayToIntList(encodeCmd) + "");

    }


    /**
     * 打开串口
     */
    private void openSerialPort() {

        /**
         * 串口参数
         */
        SerialPortConfig serialPortConfig = new SerialPortConfig();
        serialPortConfig.mode = 0;
        serialPortConfig.path = path;
        serialPortConfig.baudRate = baudRate;
        serialPortConfig.dataBits = dataBits;
        serialPortConfig.parity = checkBits;
        serialPortConfig.stopBits = stopBits;


        // 初始化串口
        serialPortHelper = SerialPortHelper.getInstance();
        // 设置串口参数
        serialPortHelper.setConfigInfo(serialPortConfig);
        // 开启串口
        isOpen = serialPortHelper.openDevice();
        if (!isOpen) {
            Toast.makeText(this, "串口打开失败！", Toast.LENGTH_LONG).show();
        }

        serialPortHelper.setSphResultCallback(new SerialPortDataCallback() {
            @Override
            public void onSendData(SerialPortDataEntity sendCom) {
                Log.d(TAG, "发送命令：" + sendCom.commandsHex);
                runOnUiThread(() -> Toast.makeText(SerialPortSettingActivity.this, "发送成功", Toast.LENGTH_SHORT).show());

            }

            @Override
            public void onReceiveData(SerialPortDataEntity data) {
                Log.d(TAG, "收到命令：" + data.commandsHex);
                receiveTxt.append(data.commandsHex).append("\n");
                mShowReceiveTxt.setText(receiveTxt.toString());
                //收到指令，解析并处理
                byte[] dataByte = DataUtils.decodeHexString(data.commandsHex);

            }

            @Override
            public void onComplete() {
                Log.d(TAG, "完成");
            }

            @Override
            public void commTimeOut() {

            }
        });
    }

    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
        switch (parent.getId()) {
            case R.id.sph_path:
                path = entryValues[position];
                break;
            case R.id.sph_baudRate:
                String[] baud_rates = getResources().getStringArray(R.array.baud_rate_arr);
                baudRate = Integer.parseInt(baud_rates[position]);
                break;
            case R.id.sph_data:
                String[] data_rates = getResources().getStringArray(R.array.data_bits_arr);
                dataBits = Integer.parseInt(data_rates[position]);
                break;
            case R.id.sph_check:
                String[] check_rates = getResources().getStringArray(R.array.check_digit_arr);
                checkBits = check_rates[position].charAt(0);
                break;
            case R.id.sph_stop:
                String[] stop_rates = getResources().getStringArray(R.array.stop_bits_arr);
                stopBits = Integer.parseInt(stop_rates[position]);
                break;
            default:
                break;
        }
    }

    @Override
    public void onNothingSelected(AdapterView<?> parent) {

    }

    private void showState() {
        if (isOpen) {
            Toast.makeText(this, "串口打开成功！", Toast.LENGTH_LONG).show();
            mOpenBtn.setText("关闭串口");
            mOpenBtn.setTextColor(ContextCompat.getColor(this, R.color.org));
            mOpenBtn.setBackgroundResource(R.drawable.button_style_stroke);
        } else {
            mOpenBtn.setText("打开串口");
            mOpenBtn.setTextColor(ContextCompat.getColor(this, R.color.white));
            mOpenBtn.setBackgroundResource(R.drawable.button_style_org);
        }
    }


    public void clearSend(View view) {
        mSendDataEt.setText("");
    }

    public void clearReceive(View view) {
        receiveTxt = new StringBuilder();
        mShowReceiveTxt.setText("");
    }

}
