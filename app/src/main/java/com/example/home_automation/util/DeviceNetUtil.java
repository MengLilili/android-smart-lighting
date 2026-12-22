package com.example.home_automation.util;


import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.NetworkInfo.State;

public class DeviceNetUtil {
    private DeviceNetUtil() {

    }

    /**
     * 检查当前WIFI是否连接，两层意思——是否连接，连接是不是WIFI
     *
     * @param context
     * @return true表示当前网络处于连接状态，且是WIFI，否则返回false
     */
    public static boolean isWifiConnected(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo info = cm.getActiveNetworkInfo();
        if (info != null && info.isConnected() && ConnectivityManager.TYPE_WIFI == info.getType()) {
            return true;
        }
        return false;
    }

    public static abstract class ConnectivityChangeReceiver extends BroadcastReceiver {

        public static final IntentFilter FILTER = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);

        @Override
        public final void onReceive(Context context, Intent intent) {

            try {
                ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
                NetworkInfo wifiInfo = cm.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
                NetworkInfo gprsInfo = cm.getNetworkInfo(ConnectivityManager.TYPE_MOBILE);

                // 判断是否是Connected事件
                boolean wifiConnected = false;
                boolean gprsConnected = false;
                if (wifiInfo != null && wifiInfo.isConnected()) {
                    wifiConnected = true;
                }
                if (gprsInfo != null && gprsInfo.isConnected()) {
                    gprsConnected = true;
                }
                if (wifiConnected || gprsConnected) {
                    onConnected();
                    return;
                }

                // 判断是否是Disconnected事件，注意：处于中间状态的事件不上报给应用！上报会影响体验
                boolean wifiDisconnected = false;
                boolean gprsDisconnected = false;
                if (wifiInfo == null || wifiInfo != null && wifiInfo.getState() == State.DISCONNECTED) {
                    wifiDisconnected = true;
                }
                if (gprsInfo == null || gprsInfo != null && gprsInfo.getState() == State.DISCONNECTED) {
                    gprsDisconnected = true;
                }
                if (wifiDisconnected && gprsDisconnected) {
                    onDisconnected();
                    return;
                }
            } catch (Exception e) {

                //LogUtil.i("error", "DeviceNetUtil ConnectivityChangeReceiver->onReceive->" + e.getMessage());
            }
        }

        protected abstract void onDisconnected();

        protected abstract void onConnected();
    }
}