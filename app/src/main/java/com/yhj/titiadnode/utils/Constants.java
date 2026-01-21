package com.yhj.titiadnode.utils;

public class Constants {
    public static final byte COMMAND_HEAD_CODE = (byte) 0x0A;
    /**
     * 指令上发下发
     */
    public static final byte COMMAND_DISPATCH_UP = 0x00;
    public static final byte COMMAND_DISPATCH_DOWN = 0x01;
    /**
     * 指令集合
     */
    public static final byte HEART_BEAT_COMMAND = 0x01;
    public static final byte CONFIRM_COMMAND = 0x02;
    public static final byte WEIGHTLESSNESS_COMMAND = 0x03;
    public static final byte BREAK_DOWN_COMMAND = 0x04;
    public static final byte TARGET_FLOOR_COMMAND = 0x05;
    public static final byte ELEVATOR_OPEN_DOOR = 0x06;
    public static final byte CLOSE_DOOR_COMMAND = 0x07;
    public static final byte HOLD_ELEVATOR_COMMAND = 0x08;
    public static final byte METAL_KEYS_CLICKED_COMMAND = 0x09;
    public static final byte REPAIR_COMMAND = 0x10;
    public static final byte INFRARED_SWITCH_COMMAND = 0x0A;
    public static final byte HOLD_OPEN_COMMAND = 0x0B;
    public static final byte INFRARED_EXECUTE_ONCE_COMMAND = 0x0D;
    public static final byte ENTER_DEBUGGING_MODE_COMMAND = 0x0E;
    public static final byte EXIT_DEBUGGING_MODE_COMMAND = 0x0F;
    public static final byte MAX_FLOOR_NUM_COMMAND = 0x07;

    /**
     * 最大楼层，后续存储到sp中
     */
    public static int MAXIMUM_NUMBER_FLOORS = 24;
    public static final int FLOOR_LIGHTEN_ALIGHT = 1;
    public static final int FLOOR_LIGHTEN_NOT_LIGHT_UP = 0;
    /**
     * 用户请求乘梯数据类型
     */
    public static final byte USER_ELEVATOR_SCHEDULE_REQUEST = 0x11;
    public static final byte HEART_DATA_TYPE = 0x12;
    public static final byte PASSENGER_DATA_TYPE = 0x13;
    public static final byte  USER_CANCEL_QUEUE_UP_ELEVATOR = 0x15;

    /**
     * 大厅广告机请求发送授权信息
     */
    public static final byte ELEVATOR_AUTHENTICATION = 0x30;
    /**
     * 电梯运行状态
     */
    public static final int ELEVATOR_RUNNING_STATE_IDLE = 0;
    public static final int ELEVATOR_RUNNING_PREPARING_FOR_JOB = 1;
    public static final int ELEVATOR_RUNNING_GOING_UP = 2;
    public static final int ELEVATOR_RUNNING_GOING_DOWN = 3;
    public static final int ELEVATOR_RUNNING_STATE_WAITING_PASSENGERS = 4;

    /**
     * 电梯最大容量,包括电梯内与楼层等待电梯排队人数
     */
    public static final int ELEVATOR_MAX_PASSENGER_TAKE_IN = 50;
    /**
     * 电梯最大容量,仅仅包含电梯内的人数
     */
    public static final int ELEVATOR_MAX_PASSENGER_INSIDE = 15;

    /**
     * 一次点亮最多的用户请求数
     */
    public static final int MAX_HANDLE_USER_REQ_ONCE = 12;

    /**
     * 一次性安排楼层排队
     */
    public static final int FLOOR_PASSENGER_QUEUE_MAX_COUNT = 8;

    /**
     * 上下行状态
     */
    public static final int ELEVATOR_DIRECTION_UP = 0;
    public static final int ELEVATOR_DIRECTION_DOWN = 1;
    //理解为idle状态
    public static final int ELEVATOR_DIRECTION_NONE = 2;

    /**
     * SharedPreference 存储key值
     */
    public static final String AD_HOST_ID_KEY = "adHostId";
    public static final String ELEVATOR_STR_KEY = "elevator";
    public static final String AD_HOST_SIZE_KEY = "adHostSize";

    /**
     * 获取配置信息 应用类型
     */
    public static final int APP_TYPE_AD_NODE = 1;
    /**
     * 配置配置信息key值
     */
    public static final String GET_CONFIG_USER_NAME_KEY = "user_name_key";
    public static final String GET_CONFIG_PASSWORD_KEY = "password_key";
    public static final String HTTP_PREFIX = "http://";
    public static final String GET_CONFIG_INTERFACE = "/api/elevator/updateAdDeviceMsg";


}
