package com.example.home_automation;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.home_automation.dao.ServiceConnect;
import com.example.home_automation.dao.StorageAdaper;
import com.example.home_automation.dao.StorageSystemDao;
import com.example.home_automation.entity.RecyclerViewInfo_Database;
import com.example.home_automation.entity.StorageInfo;
import com.example.home_automation.util.Bean;
import com.example.home_automation.util.DeviceNetUtil;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    String ipaddress, port;
    //ArrayList 类是一个可以动态修改的数组，与普通数组的区别就是它是没有固定大小的限制，我们可以添加或删除元素
    private List<Bean> data = new ArrayList<>();
    boolean connected = false, tcp_server = true;//默认为TCP Service 模式，断开连接;
    ArrayList<StorageInfo> adata;//存储 查询的结果
    private List<RecyclerViewInfo_Database> list_Databsae;
    private TextView tv_temperature, tv_light, tv_alarm, tv_sport, tv_time,tv_status;
    private EditText et_address, et_port, et_th, et_tl, et_light, et_time,et_led,et_min;
    private int[] mBtnArray = new int[]{
            R.id.btn_connected, R.id.btn_disconnected, R.id.btn_setting, R.id.btn_ledctrl,R.id.btn_people,
            R.id.btn_storage, R.id.btn_storage_end, R.id.btn_chart, R.id.btn_clear_date, R.id.btn_query,R.id.btn_end};
    public cmdReceiver cmdReceiver;
    private RecyclerView lv_storage;
    private double Temperature, light;
    String State, sport, time, Server,Status,Status0,LED_Status;
    String msg;
    int n = 0;
    private StorageAdaper storageAdaper;
    private int wifi_flag = 0,end_flag = 0;

    //查询历史信息的定时器
    //1，首先创建一个Handler对象
    Handler handler = new Handler();
    //2，然后创建一个Runnable对象
    Runnable runnable = new Runnable() {
        @Override
        public void run() {
            // TODO Auto-generated method stub
            //要做的事情，这里再次调用此Runnable对象，以实现每两秒实现一次的定时器操作
            handler.postDelayed(this, 4000);//表示每隔2秒执行一次下列操作
            msg = "data";
            sendmsg();
            n = 1;
        }
    };

    //判断断网重连定时器
    Handler handler2 = new Handler();
    Runnable runnable2 = new Runnable() {
        @Override
        public void run() {
            // TODO Auto-generated method stub
            //要做的事情，这里再次调用此Runnable对象，以实现每两秒实现一次的定时器操作
            handler2.postDelayed(this, 2000);//表示每隔2秒执行一次下列操作

            setWifi_flag();
            reconnected();
        }
    };

    //查询实时信息的定时器
    Handler handler3 = new Handler();
    //2，然后创建一个Runnable对象
    Runnable runnable3 = new Runnable() {
        @Override
        public void run() {
            // TODO Auto-generated method stub
            //要做的事情，这里再次调用此Runnable对象，以实现每两秒实现一次的定时器操作
            handler3.postDelayed(this, 4000);//表示每隔2秒执行一次下列操作
            led_ctrl();
        }
    };




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        UI_init();
        handler2.postDelayed(runnable2, 1000);	//启动计时器
        //show_date();
        Handler handler4 = new Handler();
        //2，然后创建一个Runnable对象
        Runnable runnable4 = new Runnable() {
            @Override
            public void run() {
                // TODO Auto-generated method stub
                //要做的事情，这里再次调用此Runnable对象，以实现每两秒实现一次的定时器操作
                show_date();
            }
        };
        //handler4.postDelayed(runnable4,50);
//        new Thread() {
//            public void run() {
//                while (true) {
//                    try {
//                        sleep(5000);
//                    } catch (InterruptedException e) {
//                        e.printStackTrace();
//                    }
//                    //执行主线程
//                    runOnUiThread(new Runnable() {
//                        @Override
//                        public void run() {
//                            setWifi_flag();
//                            reconnected();
//                        }
//                    });
//                }
//            }
//        }.start();
    }

    /**
     * @Description 控件初始化
     */
    private void UI_init() {
        //editview初始化
        et_address = findViewById(R.id.et_address);
        et_port = findViewById(R.id.et_port);
        et_light = findViewById(R.id.et_light);
        et_th = findViewById(R.id.et_th);
        et_tl = findViewById(R.id.et_tl);
        et_led = findViewById(R.id.et_led);
        et_time = findViewById(R.id.et_time);
        et_min = findViewById(R.id.et_min);
        //文本初始化
        tv_alarm = findViewById(R.id.tv_alarm);
        tv_status = findViewById(R.id.tv_status);
        tv_light = findViewById(R.id.tv_light);
        tv_sport = findViewById(R.id.tv_sport);
        tv_time = findViewById(R.id.tv_time);
        tv_temperature = findViewById(R.id.tv_temperature);

        //按键初始化
        for (int tempId : mBtnArray) {
            Button btnTemp = findViewById(tempId);
            btnTemp.setOnClickListener(this);
        }

        lv_storage = findViewById(R.id.lv_storage);

        //注册广播接收器
        cmdReceiver = new cmdReceiver();//定义接收器
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("com.example.communication.data");
        getApplication().registerReceiver(cmdReceiver, intentFilter);
    }

    public void reconnected() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                if (DeviceNetUtil.isWifiConnected(MainActivity.this)) {
                    if (wifi_flag == 1) {
                        //todo
                        wifi_flag = 0;
                        try {
                            connected();
                            Thread.sleep(500);
                            msg ="yes";
                            sendmsg();
                        } catch (InterruptedException e) {
                            throw new RuntimeException(e);
                        }
                    }
                }
            }
        }).start();
    }

    public void setWifi_flag() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                if (!(DeviceNetUtil.isWifiConnected(MainActivity.this))) {
                    //todo
                    try {
                        Thread.sleep(1000);
                        wifi_flag = 1;

                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
        }).start();
    }

    /**
     * @Description 点击事件
     */
    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btn_connected) {
            connected();
            Handler handler1 = new Handler();
            //2，然后创建一个Runnable对象
            Runnable runnable1 = new Runnable() {
                @Override
                public void run() {
                    // TODO Auto-generated method stub
                    //要做的事情，这里再次调用此Runnable对象，以实现每两秒实现一次的定时器操作
                    msg = "yes";
                    sendmsg();
                }
            };
            handler1.postDelayed(runnable1,500);

            //handler.postDelayed(runnable,4000);
//            handler3.postDelayed(runnable3,4000);
        }
        if (v.getId() == R.id.btn_disconnected) {
            disconnected();
        }
        if (v.getId() == R.id.btn_end) {
                handler3.removeCallbacks(runnable3);
                //移除所有的消息
                handler3.removeCallbacksAndMessages(null);
        }
        if (v.getId() == R.id.btn_storage) {
            handler.postDelayed(runnable, 3000);
        }
        if (v.getId() == R.id.btn_storage_end) {
            //4，关闭此定时器，可以这样操作
            handler.removeCallbacks(runnable);
            //移除所有的消息
            handler.removeCallbacksAndMessages(null);
        }
        if (v.getId() == R.id.btn_query) {
            show_All_date();
        }
        if (v.getId() == R.id.btn_ledctrl) {

            msg = "light";
            sendmsg();
        }
        if (v.getId() == R.id.btn_setting) {
            String lx = et_light.getText().toString();//时长
            if (lx.equals("") ) {
                msg = "ThYuzhi";
            } else {
                msg = "TimeYuzhi";
            }
            sendmsg();
        }
//        if (v.getId() == R.id.btn_chart) {
//            Intent intent0 = new Intent(this, ChartActivity.class);
//            startActivity(intent0);
//        }
        if (v.getId() == R.id.btn_clear_date) {
            StorageSystemDao adao = new StorageSystemDao(this);
            adao.deleteAll();
            Toast.makeText(this, "删除成功", Toast.LENGTH_SHORT).show();
        }
        if (v.getId() == R.id.btn_people) {
            msg = "resert";
            sendmsg();
        }
    }

    /**
     * @Description 接收数据
     */
    public class cmdReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            String receiveData = intent.getStringExtra("data");   //用于保存接收的数据
            DataHandle(receiveData);
        }
    }

    /**
     * @Description 数据处理
     */
    public void DataHandle(String RecvData) {
        if (isJson(RecvData)) {
            try {
                JSONObject jsonObject = new JSONObject(RecvData);
                Temperature = jsonObject.optDouble("Tem");
                light = jsonObject.optDouble("Light");//光照
                State = jsonObject.optString("State");
                sport = jsonObject.optString("sport");
                time = jsonObject.optString("Date");
                Server = jsonObject.optString("Server");
                Status = jsonObject.optString("Status");
                Status0 = jsonObject.optString("ST_Alarm");
                LED_Status = jsonObject.optString("Bulb");
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (Server.equals("yes")) {
                String temp = String.valueOf(Temperature);
                String light_data = String.valueOf(light);
                tv_temperature.setText(temp);
                tv_light.setText(light_data);
                tv_alarm.setText(State);
                tv_sport.setText(sport);
                tv_time.setText(time);
                tv_status.setText(Status);
                if (State.equals("1")) {
                    CloseDialog(2);
                    Toast.makeText(this, "高温预报", Toast.LENGTH_SHORT).show();
                }
            } else if (Server.equals("History")) {
                if (n == 1) {
                    StorageInfo tem = new StorageInfo();
                    float temperature = (float) Temperature;
                    float light_data = (float) light;
                    tem.setTemperature(temperature);
                    tem.setLight(light_data);
                    tem.setState(State);
                    tem.setSport(LED_Status);
                    StorageSystemDao adao = new StorageSystemDao(this);
                    //添加数据到数据库内
                    //Toast.makeText(this, temperature + "," + light_data, Toast.LENGTH_SHORT).show();
                    long l = adao.addSystemInfo(tem);
                    n = 0;
                }

            } else if (Server.equals("ST")) {
                    if (Status0.equals("1")) {
                        CloseDialog(1);
                    }
            }
        } else {
            Toast.makeText(this, RecvData, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * @Description 与服务器开启连接
     */
    public void connected() {
        port = et_port.getText().toString();
        ipaddress = et_address.getText().toString();
        if ((!(TextUtils.isEmpty(ipaddress))) && (!(TextUtils.isEmpty(ipaddress)))) {
            Intent mIntent = new Intent(getApplication(), ServiceConnect.class);
            mIntent.putExtra("ipaddress", ipaddress);
            mIntent.putExtra("port", port);
            getApplication().startService(mIntent);
            tcp_server = false;
            connected = true;
        } else {
            Toast.makeText(getApplicationContext(), "请输入IP地址与端口号", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * @Description 与服务器断开连接
     */
    public void disconnected() {
        //ServiceConnect.sendStr("APP:byebye");
        try {
            ServiceConnect.disconnected();
            connected = false;
            tcp_server = true;
            //设置需要弹出对话框信息
            Toast.makeText(MainActivity.this, "连接已断开", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 判断string字符串是不是json格式
     *
     * @param
     * @return
     */
    public static boolean isJson(String jsonStr) {
        JsonElement jsonElement;
        try {
            jsonElement = new JsonParser().parse(jsonStr);
        } catch (Exception e) {
            return false;
        }
        if (jsonElement == null) {
            return false;
        }
        if (!jsonElement.isJsonObject()) {
            return false;
        }
        return true;
    }

    /**
     * @Description 向服务器发送数据
     */
    public void sendmsg() {
        if (connected) {
            if (!tcp_server) {
                String des = null;
                JSONObject jsonObject = new JSONObject();
                String tl = et_tl.getText().toString();
                String th = et_th.getText().toString();
                String lx = et_light.getText().toString();
                String led = et_led.getText().toString();
                String time = et_time.getText().toString();
                String min = et_min.getText().toString();
                if (msg.equals("data")) {
                    try {
                        jsonObject.putOpt("android", msg);
                        des = jsonObject.toString();
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                    ServiceConnect.sendStr(des);
                }
                else if (msg.equals("light")) {
                    try {
                        jsonObject.putOpt("android", msg);
                        jsonObject.putOpt("light_ctrl", led);
                        des = jsonObject.toString();
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                    ServiceConnect.sendStr(des);
                    if (led.equals("0")) {
                        Toast.makeText(getApplicationContext(), "灯已关闭", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(getApplicationContext(), "灯已打开", Toast.LENGTH_LONG).show();
                    }
                }
                else if (msg.equals("ThYuzhi")) {
                    try {
                        jsonObject.putOpt("android", msg);
                        jsonObject.putOpt("THYuzhi", Integer.valueOf(th));
                        jsonObject.putOpt("TLYuzhi", Integer.valueOf(tl));
                        des = jsonObject.toString();
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                    ServiceConnect.sendStr(des);
                }
                else if (msg.equals("TimeYuzhi")) {
                    try {
                        jsonObject.putOpt("android", msg);
                        jsonObject.putOpt("ST", Integer.valueOf(lx));
                        des = jsonObject.toString();
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                    ServiceConnect.sendStr(des);
                }
                else if (msg.equals("yes")) {
                    try {
                        jsonObject.putOpt("android", msg);
                        des = jsonObject.toString();
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                    ServiceConnect.sendStr(des);
                }
                else if (msg.equals("resert")) {
                    try {
                        jsonObject.putOpt("android", msg);
                        jsonObject.putOpt("time", time);
                        jsonObject.putOpt("min", min);
                        des = jsonObject.toString();
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                    ServiceConnect.sendStr(des);
                }
            }
        } else {
            Toast.makeText(getApplicationContext(), "请先建立TCP连接", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * @Description 存储历史信息
     */
    public void show_All_date() {
        //1.调用 相关方法  查询数据
        StorageSystemDao adao = new StorageSystemDao(this);
        this.adata = adao.getSystemData();
        //2.构建列表搜需要的数据源
        list_Databsae = new ArrayList<RecyclerViewInfo_Database>();
        for (int i = 0; i < this.adata.size(); i++) {
            //从仓库中 读取 第i条 记录
            StorageInfo tem = this.adata.get(i);
            //构建列表 每行显示内容
            String id = String.valueOf(tem.getId());
            String temp = String.valueOf(tem.getTemperature());
            String light = String.valueOf(tem.getLight());
            String sport = tem.getSport();
            String state = tem.getState();
            //添加数据源
            list_Databsae.add(new RecyclerViewInfo_Database(id, temp, light, state, sport));
        }
        //数据源 与 列表 “桥”
        lv_storage.setLayoutManager(new LinearLayoutManager(this));//设置item的分割线
        /**分割线判空*/
        if (lv_storage.getItemDecorationCount() == 0) {
            lv_storage.addItemDecoration(new DividerItemDecoration(this,
                    DividerItemDecoration.VERTICAL));
        }
        storageAdaper = new StorageAdaper(list_Databsae);
        //设置列表的配置器
        lv_storage.setAdapter(storageAdaper);
    }


    /**
     * @Description 灯光反馈
    */
    public void led_ctrl(){
        //String status = tv_status.getText().toString();
        et_led.setText("0");
        msg = "light";
        sendmsg();
    }

    /**
     * @Description 弹出关闭应用的对话窗口
     */
    public void CloseDialog(int fun) {
        String tip_title="title",tip_con="conent";
        switch(fun)
        {
            case 1:
                tip_title="照明控制";
                tip_con="目前已白天，确定关闭灯光吗？";
                break;
            case 2:
                tip_title="高温预报";
                tip_con="房间已高温，请报警";
                break;
        }
        //创造一个builder的构造器
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        //设置标题、设置图片、设置消息内容、设置setPositiveButton确定按钮（当点击OK后，new是要去做啥事情）
        builder.setTitle(tip_title)
                .setMessage(tip_con)
                .setPositiveButton("确定", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        switch(fun)
                        {
                            case 1:
                                led_ctrl();
                                Toast.makeText(getApplicationContext(), "已关灯", Toast.LENGTH_SHORT).show();
                                break;
//                            case 2:
//                                //设置需要弹出对话框信息
//
//                                System.exit(0);
//                                break;
                        }
                    }
                    private int getAnInt() {
                        return fun;
                    }
                })
                .setNegativeButton("取消", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {//设置需要弹出对话框信息
                        Toast.makeText(getApplicationContext(),"取消",Toast.LENGTH_SHORT).show();
                    }
                });
        AlertDialog ad = builder.create();
        ad.show();
    }

    /**
     * @Description 存储历史信息
     */
    public void show_date() {
        //1.调用 相关方法  查询数据
        StorageSystemDao adao = new StorageSystemDao(this);
        this.adata = adao.getSystemData();;
        int i = this.adata.size()-1;
        //从仓库中 读取 第i条 记录
        StorageInfo tem = this.adata.get(i);
        //构建列表 每行显示内容
        String temp = String.valueOf(tem.getTemperature());
        String light = String.valueOf(tem.getLight());
        tv_temperature.setText(temp);
        tv_light.setText(light);
    }
}