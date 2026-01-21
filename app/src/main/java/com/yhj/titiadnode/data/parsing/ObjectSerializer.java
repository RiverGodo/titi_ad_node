package com.yhj.titiadnode.data.parsing;


import android.util.Log;

import org.apache.mina.core.buffer.IoBuffer;

import java.nio.ByteOrder;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CharsetEncoder;
import java.util.*;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

public class ObjectSerializer {
    public static final ByteOrder GAME_ENCODER_ENDIAN = ByteOrder.LITTLE_ENDIAN;
    private static final String TAG = "ObjectSerializer";
    private static Charset charset = Charset.forName("UTF-8");
    private static CharsetEncoder msg_encoder = charset.newEncoder();
    private static CharsetDecoder msg_decoder = charset.newDecoder();

    private boolean readMode = false;
    private IoBuffer srcBytes = null;

    public ObjectSerializer(boolean isReadMode, IoBuffer bytes) {
        this.readMode = isReadMode;
        this.srcBytes = bytes;
        if (this.srcBytes != null) {
            this.srcBytes.setAutoExpand(true);
        }
    }

    public static byte[] compressObj(BaseObject obj) {
        if (obj == null) {
            return null;
        }

        IoBuffer buf = IoBuffer.allocate(512);
        buf.order(GAME_ENCODER_ENDIAN);

        buf.setAutoShrink(true);
        ObjectSerializer ar = new ObjectSerializer(false, buf);
        obj.serialize(ar);

        int buf_size = buf.position();

        byte[] src_bytes = new byte[buf_size];
        buf.limit(buf_size);
        buf.capacity(buf_size);
        buf.position(0);
        buf.get(src_bytes, 0, buf_size);

        Deflater compressor = new Deflater();

        compressor.setInput(src_bytes);

        compressor.finish();

        IoBuffer out_buf = IoBuffer.allocate(buf_size + 64);
        out_buf.order(GAME_ENCODER_ENDIAN);

        out_buf.setAutoExpand(true);

        int count = compressor.deflate(out_buf.array());

        byte[] bytes = new byte[count];
        out_buf.limit(count);
        out_buf.capacity(count);
        out_buf.position(0);
        out_buf.get(bytes, 0, count);

        System.out.println("len=" + bytes.length);

        return bytes;
    }

    public static byte[] compressObjArray(Object array_obj) {
        IoBuffer buf = IoBuffer.allocate(512);
        buf.order(GAME_ENCODER_ENDIAN);

        buf.setAutoShrink(true);
        ObjectSerializer ar = new ObjectSerializer(false, buf);
        ar.sObjArray(array_obj);

        int buf_size = buf.position();

        byte[] src_bytes = new byte[buf_size];
        buf.limit(buf_size);
        buf.capacity(buf_size);
        buf.position(0);
        buf.get(src_bytes, 0, buf_size);

        Deflater compressor = new Deflater();

        compressor.setInput(src_bytes);

        compressor.finish();

        IoBuffer out_buf = IoBuffer.allocate(buf_size + 64);
        out_buf.order(GAME_ENCODER_ENDIAN);

        out_buf.setAutoExpand(true);

        int count = compressor.deflate(out_buf.array());

        byte[] bytes = new byte[count];
        out_buf.limit(count);
        out_buf.capacity(count);
        out_buf.position(0);
        out_buf.get(bytes, 0, count);

        return bytes;
    }

    public static Object decompressObjArray(byte[] inBytes) {
        if ((inBytes == null) || (inBytes.length <= 0)) {
            return null;
        }
        List array_obj = new ArrayList();
        try {
            int len = inBytes.length;
            Inflater decompresser = new Inflater();
            decompresser.setInput(inBytes, 0, len);

            IoBuffer buf3 = IoBuffer.allocate(len * 10);
            buf3.order(GAME_ENCODER_ENDIAN);

            byte[] result = buf3.array();
            int resultLength = decompresser.inflate(result);
            decompresser.end();

            ObjectSerializer ar = new ObjectSerializer(true, buf3);
            ar.sObjArray(array_obj);
        } catch (Exception e) {
            Log.e(TAG, "decompressObjArray failed," + e);
        }

        return array_obj;
    }

    private BaseObject constructObj(String className) {
        BaseObject obj = null;
        try {
            Class c = Class.forName(className);
            obj = (BaseObject) c.newInstance();
        } catch (Exception e) {
            Log.e(TAG, "class not found:" + className, e);
        }

        return obj;
    }

    public int sInt(int value) {
        try {
            if (this.readMode)
                value = this.srcBytes.getInt();
            else {
                this.srcBytes.putInt(value);
            }
        } catch (Exception e) {
            Log.e(TAG, "serialize int failed", e);
        }

        return value;
    }

    public char sChar(char value) {
        try {
            if (this.readMode)
                value = this.srcBytes.getChar();
            else {
                this.srcBytes.putChar(value);
            }
        } catch (Exception e) {
            Log.e(TAG, "serialize int failed", e);
        }

        return value;
    }

    public short sShort(short value) {
        try {
            if (this.readMode)
                value = this.srcBytes.getShort();
            else {
                this.srcBytes.putShort(value);
            }
        } catch (Exception e) {
            Log.e(TAG, "serialize int failed", e);
        }

        return value;
    }

    public byte sByte(byte value) {
        try {
            if (this.readMode)
                value = this.srcBytes.get();
            else {
                this.srcBytes.put(value);
            }
        } catch (Exception e) {
            Log.e(TAG, "serialize int failed", e);
        }

        return value;
    }

    public byte[] sBytes(byte[] a) {
        try {
            if (this.readMode) {
                int bytes_size = this.srcBytes.getInt();
                if (bytes_size > 0) {
                    a = new byte[bytes_size];
                    this.srcBytes.get(a, 0, bytes_size);
                } else {
                    a = (byte[]) null;
                }
            } else {
                int bytes_size = 0;
                if (a != null) {
                    bytes_size = a.length;
                }
                this.srcBytes.putInt(bytes_size);
                if (a != null) {
                    this.srcBytes.put(a);
                }
            }

        } catch (Exception e) {
            Log.e(TAG, "serialize int failed", e);
        }

        return a;
    }

    public byte[] sBytesWithOffsetAndSize(byte[] a, int data_offset, int data_size) {
        try {
            if (this.readMode) {
                int bytes_size = this.srcBytes.getInt();
                if (bytes_size > 0) {
                    a = new byte[bytes_size];
                    this.srcBytes.get(a, 0, bytes_size);
                } else {
                    a = (byte[]) null;
                }
            } else {
                int bytes_size = data_size;
                if ((a == null) || (data_size > a.length) || (data_offset >= a.length)) {
                    bytes_size = 0;
                }
                this.srcBytes.putInt(bytes_size);
                if ((a != null) && (bytes_size > 0)) {
                    this.srcBytes.put(a, data_offset, data_size);
                }
            }

        } catch (Exception e) {
            Log.e(TAG, "serialize int failed", e);
        }

        return a;
    }

    public long sLong(long value) {
        try {
            if (this.readMode)
                value = this.srcBytes.getLong();
            else {
                this.srcBytes.putLong(value);
            }
        } catch (Exception e) {
            Log.e(TAG, "serialize long failed", e);
        }

        return value;
    }

    public long sBigIntAsDouble(long value) {
        try {
            double temp = 0.0D;
            if (this.readMode) {
                temp = this.srcBytes.getDouble();
                value = (long) temp;
            } else if (value > 281474976710655L) {
                this.srcBytes.putDouble(temp);
                Log.e(TAG, "sBigIntAsDouble failed,too big:" + value);
            } else {
                temp = value;
                this.srcBytes.putDouble(value);
            }

        } catch (Exception e) {
            Log.e(TAG, "serialize long failed", e);
        }

        return value;
    }

    public double sDouble(double value) {
        try {
            if (this.readMode)
                value = this.srcBytes.getDouble();
            else {
                this.srcBytes.putDouble(value);
            }
        } catch (Exception e) {
            Log.e(TAG, "serialize long failed", e);
        }

        return value;
    }

    public float sFloat(float value) {
        try {
            if (this.readMode)
                value = this.srcBytes.getFloat();
            else {
                this.srcBytes.putFloat(value);
            }
        } catch (Exception e) {
            Log.e(TAG, "serialize long failed", e);
        }

        return value;
    }

    public Date sDate(Date value) {
        double t = 0.0D;
        long times = 0L;
        try {
            if (this.readMode) {
                t = this.srcBytes.getDouble();
                times = (long) t;
                if (times > 0L)
                    value = new Date(times);
                else {
                    value = null;
                }
            } else if (value == null) {
                this.srcBytes.putDouble(0.0D);
            } else {
                times = value.getTime();
                if (times > 281474976710655L) {
                    this.srcBytes.putDouble(times);
                    Log.e(TAG, "sBigIntAsDouble failed,too big:" + value);
                } else {
                    t = times;
                    this.srcBytes.putDouble(t);
                }

            }

        } catch (Exception e) {
            Log.e(TAG, "serialize date failed", e);
        }

        return value;
    }

    public String sString(String value) {
        try {
            if (this.readMode) {
                value = this.srcBytes.getPrefixedString(msg_decoder);
                if (value.equals("null")) {
                    value = null;
                }

            } else if (value == null) {
                this.srcBytes.putPrefixedString("null", msg_encoder);
            } else {
                this.srcBytes.putPrefixedString(value, msg_encoder);
            }

        } catch (Exception e) {
            Log.e(TAG, "serialize string failed", e);
        }

        return value;
    }

    public BaseObject sObject(BaseObject value) {
        try {
            if (this.readMode) {
                String class_name = this.srcBytes.getPrefixedString(msg_decoder);
                BaseObject obj = null;
                if (!class_name.equals("null")) {
                    obj = constructObj(class_name);
                }
                value = obj;

                if (obj != null) {
                    obj.serialize(this);
                }

            } else if (value != null) {
                Class c = value.getClass();
                sString(c.getName());
                value.serialize(this);
            } else {
                this.srcBytes.putPrefixedString("null", msg_encoder);
            }

        } catch (Exception e) {
            Log.e(TAG, "serialize string failed", e);
        }

        return value;
    }

    public Object sStringObjMap(Object str_obj_map) {
        Map<String, BaseObject> map = (Map<String, BaseObject>) str_obj_map; //modify by yanther
        try {
            int map_length = 0;
            String key;
            if (this.readMode) {
                map_length = this.srcBytes.getInt();
                if (map == null)
                    map = new HashMap();
                else {
                    map.clear();
                }
                for (int i = 0; i < map_length; i++) {
                    key = this.srcBytes.getPrefixedString(msg_decoder);
                    BaseObject obj = sObject(null);
                    map.put(key, obj);
                }
            } else {
                if (map == null) {
                    map_length = 0;
                } else {
                    map_length = map.size();
                }

                this.srcBytes.putInt(map_length);

                if (map_length > 0) {
                    for (String objKey : map.keySet()) {
                        BaseObject obj = (BaseObject) map.get(objKey);
                        this.srcBytes.putPrefixedString(objKey, msg_encoder);
                        sObject(obj);
                    }
                }
            }

        } catch (Exception e) {
            Log.e(TAG, "serialize map failed", e);
        }

        return map;
    }

    public Object sObjArray(Object array_obj) {
        List array = (List) array_obj;
        try {
            int array_length = 0;
            if (this.readMode) {
                array_length = this.srcBytes.getInt();
                if (array == null)
                    array = new ArrayList();
                else {
                    array.clear();
                }
                if (array_length > 0) {
                    String class_name = this.srcBytes.getPrefixedString(msg_decoder);

                    for (int i = 0; i < array_length; i++) {
                        BaseObject obj = null;
                        if (!class_name.equals("null")) {
                            obj = constructObj(class_name);
                        }
                        if (obj != null) {
                            obj.serialize(this);
                        }
                        array.add(obj);
                    }
                }

            } else {
                if (array == null) {
                    array_length = 0;
                } else {
                    array_length = array.size();
                }

                this.srcBytes.putInt(array_length);

                if (array_length > 0) {
                    BaseObject obj0 = (BaseObject) array.get(0);
                    Class c = obj0.getClass();
                    sString(c.getName());

                    for (int i = 0; i < array_length; i++) {
                        BaseObject obj = (BaseObject) array.get(i);
                        obj.serialize(this);
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "serialize array failed", e);
        }

        return array;
    }

    public Object sNoneNullObjArray(Object array_obj, String class_name) {
        List array = (List) array_obj;
        try {
            int array_length = 0;
            if (this.readMode) {
                array_length = this.srcBytes.getInt();
                if (array == null)
                    array = new ArrayList();
                else {
                    array.clear();
                }
                for (int i = 0; i < array_length; i++) {
                    BaseObject obj = constructObj(class_name);
                    obj.serialize(this);
                    array.add(obj);
                }
            } else {
                if (array == null) {
                    array_length = 0;
                } else {
                    array_length = array.size();
                }

                this.srcBytes.putInt(array_length);

                for (int i = 0; i < array_length; i++) {
                    BaseObject obj = (BaseObject) array.get(i);
                    obj.serialize(this);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "serialize array failed", e);
        }

        return array;
    }

    public Object sIntArray(Object array_obj) {
        List array = (List) array_obj;
        try {
            int array_length = 0;
            if (this.readMode) {
                array_length = this.srcBytes.getInt();
                if (array == null)
                    array = new ArrayList();
                else {
                    array.clear();
                }
                for (int i = 0; i < array_length; i++) {
                    Integer ii = Integer.valueOf(this.srcBytes.getInt());
                    array.add(ii);
                }
            } else {
                if (array == null) {
                    array_length = 0;
                } else {
                    array_length = array.size();
                }

                this.srcBytes.putInt(array_length);

                for (int i = 0; i < array_length; i++) {
                    Integer obj = (Integer) array.get(i);
                    this.srcBytes.putInt(obj.intValue());
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "serialize sIntArray failed", e);
        }

        return array;
    }

    public Object sByteArray(Object array_obj) {
        List array = (List) array_obj;
        try {
            int array_length = 0;
            if (this.readMode) {
                array_length = this.srcBytes.getInt();
                if (array == null)
                    array = new ArrayList();
                else {
                    array.clear();
                }
                for (int i = 0; i < array_length; i++) {
                    Byte ii = Byte.valueOf(this.srcBytes.get());
                    array.add(ii);
                }
            } else {
                if (array == null) {
                    array_length = 0;
                } else {
                    array_length = array.size();
                }

                this.srcBytes.putInt(array_length);

                for (int i = 0; i < array_length; i++) {
                    Byte obj = (Byte) array.get(i);
                    this.srcBytes.put(obj.byteValue());
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "serialize sIntArray failed", e);
        }

        return array;
    }

    public Object sStringArray(Object array_obj) {
        List array = (List) array_obj;
        try {
            int array_length = 0;
            if (this.readMode) {
                array_length = this.srcBytes.getInt();
                if (array == null)
                    array = new ArrayList();
                else {
                    array.clear();
                }
                for (int i = 0; i < array_length; i++) {
                    String ii = this.srcBytes.getPrefixedString(msg_decoder);
                    if (ii.equals("null"))
                        array.add(null);
                    else
                        array.add(ii);
                }
            } else {
                if (array == null) {
                    array_length = 0;
                } else {
                    array_length = array.size();
                }

                this.srcBytes.putInt(array_length);

                for (int i = 0; i < array_length; i++) {
                    String obj = (String) array.get(i);
                    if (obj == null)
                        this.srcBytes.putPrefixedString("null", msg_encoder);
                    else
                        this.srcBytes.putPrefixedString(obj, msg_encoder);
                }
            }
        } catch (Exception e) {
//        Log.e(TAG, "serialize sStringArray failed", e);
        }

        return array;
    }

    public Boolean sBoolean(Boolean value) {
        try {
            if (this.readMode) {
                int temp = 0;
                temp = this.srcBytes.getInt();
                if (temp == 0)
                    value = Boolean.valueOf(false);
                else {
                    value = Boolean.valueOf(true);
                }

            } else if (value.booleanValue()) {
                this.srcBytes.putInt(1);
            } else {
                this.srcBytes.putInt(0);
            }

        } catch (Exception e) {
//        Log.e(TAG, "serialize Boolean failed", e);
        }

        return value;
    }

    public boolean isReadMode() {
        return this.readMode;
    }

    public void setReadMode(boolean readMode) {
        this.readMode = readMode;
    }

    public IoBuffer getSrcBytes() {
        return this.srcBytes;
    }

    public void setSrcBytes(IoBuffer srcBytes) {
        this.srcBytes = srcBytes;
    }
}

/* Location:           E:\csmj\csmj\tomcat6_logic\webapps\mainServer\WEB-INF\classes\
 * Qualified Name:     com.linyun.base.object.ObjectSerializer
 * JD-Core Version:    0.6.2
 */