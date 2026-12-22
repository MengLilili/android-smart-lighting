package com.example.home_automation.dao;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.home_automation.entity.StorageInfo;
import com.example.home_automation.util.MyDBHelper;

import java.util.ArrayList;

public class StorageSystemDao {
    MyDBHelper myhelper;//数据库的连接
    SQLiteDatabase st;//数据库管理员
    String TB_NAME="StorageSystem";
    String COL1="_id";
    String COL2="Temperature";
    String COL3="light";
    String COL4="state";
    String COL5="sport";

    /**
     *@Description 创建数据库表，并打开数据库表
     * @return long
     */
    public StorageSystemDao(Context context){
        this.myhelper=new MyDBHelper(context);
        //连接，初始化管理员
        try {
            this.st=this.myhelper.getWritableDatabase();//数据库的写链接
        } catch (Exception e) {
            this.st=this.myhelper.getReadableDatabase();//数据库的读连接
        }
        //创建表
        try {
            String sql = "create table if not exists "+TB_NAME+"("+COL1+"   integer primary key autoincrement , "+
                    COL2+"  float,"+COL3+"  float,"+COL4+"  vachar(500), "+COL5+"  vachar(500))";
            //发送指令
            this.st.execSQL(sql);
        } catch (Exception e) {
            // 数据表 创建 异常
            Log.e("信息表创建异常",e.toString());
        }

    }

    /**
     *@Description 添加信息
     * @return long
     */
    public long addSystemInfo(StorageInfo tem){
        ContentValues values=new ContentValues();
        values.put(COL2, tem.getTemperature());
        values.put(COL3, tem.getLight());
        values.put(COL4, tem.getState());
        values.put(COL5, tem.getSport());
        //发送管理员指令
        long n=this.st.insert(TB_NAME, null, values);
        this.free();
        return n;
    }

    /**
     *查询历史信息
     *@parma all
     *@return ArrayList<WaterSystemInfo>
     */
    public ArrayList<StorageInfo> getSystemData(){
        //初始化一个对象
        ArrayList<StorageInfo> adata=new ArrayList<StorageInfo>();
        //查询添加的学生信息表中所有的学生信息
        String sql="select * from  "+TB_NAME;
        //管理员 发送查寻指令
        Cursor cursor=this.st.rawQuery(sql, null);
        //从结果中逐条 取出 相关记录
        while(cursor.moveToNext()){
            //取出当前记录
            @SuppressLint("Range")
            int id=cursor.getInt(cursor.getColumnIndex(COL1));
            @SuppressLint("Range")
            float temperature = cursor.getFloat(cursor.getColumnIndex(COL2));
            @SuppressLint("Range")
            float light =cursor.getFloat(cursor.getColumnIndex(COL3));
            @SuppressLint("Range")
            String state =cursor.getString(cursor.getColumnIndex(COL4));
            @SuppressLint("Range")
            String sport =cursor.getString(cursor.getColumnIndex(COL5));

            //创建一个对象，进行初始化学生信息的相关bean
            StorageInfo tem=new StorageInfo();
            //用初始化的字段进行设置 相关的信息
            tem.setId(id);
            tem.setTemperature(temperature);
            tem.setLight(light);
            tem.setState(state);
            tem.setSport(sport);
            //将相关的数据进行添加到初始化的学生信息表的相关存储中...
            adata.add(tem);
        }
        cursor.close();//关闭查询
        this.st.close();//关闭管理员命令
        this.myhelper.close();//关闭数据库连接
        return adata;
    }

    /**
     * 删除所有数据，序号从1开始递增
     */
    public void deleteAll(){
        String sql3 = "delete from StorageSystem";
        st.execSQL (sql3,new String[]{});
        st.execSQL("update sqlite_sequence set seq=0 where name='StorageSystem'");
    }

    /**
     * 释放
     */
    public void free(){
        this.st.close();
        this.myhelper.close();
    }
}
