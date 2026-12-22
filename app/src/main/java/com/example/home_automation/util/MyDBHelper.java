package com.example.home_automation.util;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

/*
 * 数据库操作帮助类
 * 作用为：创造数据库
 * */
public class MyDBHelper extends SQLiteOpenHelper {
    static String DB_NAME="smart.db";//数据库名称
    static int version=1;//版本号为1
    public MyDBHelper(@Nullable Context context) {
        super(context, DB_NAME, null, version);
    }
    /*该函数是用来创建表来存储数据*/
    @Override
    public void onCreate(SQLiteDatabase db) {

    }
    /*该函数是用来更新版本号的（不常用）*/
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

    }
}
