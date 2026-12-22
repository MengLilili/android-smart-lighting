package com.example.home_automation.dao;

import android.app.Service;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.widget.Toast;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;


//绑定服务是客户端-服务器接口中的服务器。
// 借助绑定服务，组件（例如 Activity）可以绑定到服务、发送请求、接收响应，以及执行进程间通信 (IPC)。
// 绑定服务通常只在为其他应用组件提供服务时处于活动状态，不会无限期在后台运行。


//绑定服务是 Service类的实现，可让其他应用与其进行绑定和交互。
// 如需为服务提供绑定，您必须实现 onBind() 回调方法。
// 此方法会返回一个 IBinder 对象，该对象定义的编程接口可供客户端用来与服务进行交互。
public class ServiceConnect extends Service {
    public static Socket socket;
    public static PrintStream output;
    boolean conn = false;
    String ip = "192.168.71.1";
    String port = "8899";
    private Handler handler = new Handler(Looper.getMainLooper());

    public ServiceConnect() {

    }
//onBind方法是Service中唯一的一个抽象方法，即必须要在子类中实现
// 创建提供绑定的服务时，您必须提供 IBinder，用以提供编程接口，供客户端与服务进行交互之用
    @Override
    public IBinder onBind(Intent intent) {
        // TODO: Return the communication channel to the service.
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
// onStartCommand方法会在每次服务启动的时候调用，如果我们希望服务一旦启动就立刻去执行某个动作，就可以将逻辑写在其中
// onDestroy会在服务销毁的时候调用，在其中回收那些不再使用的资源
//  服务的启动停止方法主要借助Intent(意图)来实现
    public int onStartCommand(Intent intent, int flags, int startId) {
//        3.创建当前MyThread类的子类的对象
        MyThread myThread = new MyThread();
//        4.通过对象调用start方法来启动线程
        new Thread(myThread).start();
//********在最终应用时取消注释下行，用于动态改变的IP和端口的连接********
        ip = intent.getStringExtra("ipaddress");
        port = intent.getStringExtra("port");
        System.out.println("新的TCP连接，新的IP："+intent.getStringExtra("ipaddress")+"新的端口号："+intent.getStringExtra("port"));
//********可在其他activity中设置IP和端口号通过上面的方式进行获取******** return super.onStartCommand(intent, flags, startId);
        return super.onStartCommand(intent, flags, startId);
    }

    //socket连接线程
    class MyThread implements Runnable {
        @Override
        public void run() {
            try {
                socket = new Socket();
                SocketAddress socAddress = new InetSocketAddress(ip, Integer.parseInt(port));
                try {
                    socket.connect(socAddress, 5000);
                } catch (Exception e) {
                    e.printStackTrace();
                    toastMsg("连接失败");
                }
                if (socket.isConnected())
                {
                    toastMsg("连接成功");
                }
                InputStream inputstream = socket.getInputStream();
                /* 获取输出流 */
                output = new PrintStream(socket.getOutputStream(), true, "utf-8");
                conn = true;
                byte[] buffer = new byte[1024];//接收数组的长度
                int len2;
                String receiveData;
                //非阻塞式连接
                while (conn) {
                    //接收网络数据
                    if ((len2 = inputstream.read(buffer)) != -1) {
                        receiveData = new String(buffer, 0, len2);
                        Intent CMDintent = new Intent();
                        CMDintent.setAction("com.example.communication.data");
                        CMDintent.putExtra("data", receiveData);//buffer为数组，receivedata为文本
                        sendBroadcast(CMDintent);
                    } else {
                        break;
                    }
                }

//                output.close();
//                socket.close();
                try {
                    if (output != null) {
                        output.close(); //关闭输出流
                        output = null;
                    }
                    if(socket != null){
                        socket.close();  //关闭socket
                        socket = null;
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
                Looper.loop();
            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
                // Looper.prepare();
            }
        }
    }

    //发送字节
    public static void sendByte(final byte[] arr) {
        new Thread(new Runnable() {
            public void run() {
                if (socket.isConnected()) {
                    try {
                        output.write(arr);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        }).start();
    }

    //发送字符串
    public static void sendStr(final String arr) {

        new Thread(new Runnable() {
            public void run() {
                if (socket.isConnected()) {
                    try {
                        byte[] buf = arr.getBytes();
                        output.write(buf);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        }).start();
    }

    //断开连接
    public static void disconnected() throws IOException {
        output.close();
        socket.close();
    }
    public static void closeConnection(){
        try {
            if (output != null) {
                output.close(); //关闭输出流
                output = null;
            }
            if(socket != null){
                socket.close();  //关闭socket
                socket = null;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    /*因为Toast是要运行在主线程的   所以需要到主线程哪里去显示toast*/
    private void toastMsg(final String msg) {
        handler.post(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(getApplicationContext(), msg, Toast.LENGTH_SHORT).show();
            }
        });
    }
}