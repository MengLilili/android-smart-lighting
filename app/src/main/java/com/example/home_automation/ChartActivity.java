package com.example.home_automation;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.home_automation.dao.StorageSystemDao;
import com.example.home_automation.entity.StorageInfo;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.util.ArrayList;

public class ChartActivity extends AppCompatActivity implements View.OnClickListener {

    private Button btn_return,btn_all,btn_rt;
    private LineChart line_temp,line_lx;
    ArrayList<StorageInfo> adata_th;
    ArrayList<StorageInfo> adata_lx;
    //1，首先创建一个Handler对象
    Handler handler=new Handler();
    Runnable runnable=new Runnable(){
        @Override
        public void run() {
            // TODO Auto-generated method stub
            //要做的事情，这里再次调用此Runnable对象，以实现每两秒实现一次的定时器操作
            handler.postDelayed(this, 2000);
            setLineData_lx();
            setLineData_temp();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chart);

        initview();
        //设置图标位置
        setLegend_temp();
        setLegend_lx();
        setAxis_lx();
        setAxis_temp();

        setLineData_lx();
        setLineData_temp();
    }

    public void initview(){
        btn_return = findViewById(R.id.btn_return);
        btn_return.setOnClickListener(this);

        btn_all = findViewById(R.id.btn_all);
        btn_all.setOnClickListener(this);

        btn_rt = findViewById(R.id.btn_rt);
        btn_rt.setOnClickListener(this);

        line_temp = findViewById(R.id.line_temp);
        //隐藏右边的Y轴
        line_temp.getAxisRight().setEnabled(false);
        //返回负责保存所有相关信息的图表的Description对象到显示在图表右下角的描述文本(默认情况下)。
        line_temp.getDescription().setEnabled(false);
        line_temp.animateX(1500);
        //line.setVisibleXRangeMaximum(20);// 当前统计图表中最多在x轴坐标线上显示的总量

        line_lx = findViewById(R.id.line_lx);
        //隐藏右边的Y轴
        line_lx.getAxisRight().setEnabled(false);
        //返回负责保存所有相关信息的图表的Description对象到显示在图表右下角的描述文本(默认情况下)。
        line_lx.getDescription().setEnabled(false);
        line_lx.animateX(1500);
        //line.setVisibleXRangeMaximum(20);// 当前统计图表中最多在x轴坐标线上显示的总量
    }

    /**
     * @Description 按钮点击事件
     */
    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btn_return){
            Intent intent0 = new Intent(this, MainActivity.class);
            startActivity(intent0);
        }
        if (v.getId() == R.id.btn_all){
            //4，关闭此定时器，可以这样操作
            handler.removeCallbacks(runnable);
            //移除所有的消息
            handler.removeCallbacksAndMessages(null);
            setDataTemp_all();
            setDataLx_all();
        }
        if (v.getId() == R.id.btn_rt){
            //3，使用PostDelayed方法，调用此Runnable对象
            handler.postDelayed(runnable, 1000);//开启定时器
        }
    }

    /**
     * @Description 设置图标位置
     */
    private void setLegend_temp() {
        //  获得图例的实例
        Legend legend = line_temp.getLegend();
        //  设置图例是否在图表控件内部显示
        legend.setDrawInside(false);
        //  设置图例的排列方向
        legend.setOrientation(Legend.LegendOrientation.VERTICAL);
        //  设置图例在图表控件中的水平对齐方向
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.RIGHT);
        //  设置图例在图表控件中的垂直对齐方向
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.TOP);
        //  设置图例的文字大小
        legend.setTextSize(10);
        //  设置图例的文字颜色
        legend.setTextColor(Color.BLACK);
    }

    private void setLegend_lx() {
        //  获得图例的实例
        Legend legend = line_lx.getLegend();
        //  设置图例是否在图表控件内部显示
        legend.setDrawInside(false);
        //  设置图例的排列方向
        legend.setOrientation(Legend.LegendOrientation.VERTICAL);
        //  设置图例在图表控件中的水平对齐方向
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.RIGHT);
        //  设置图例在图表控件中的垂直对齐方向
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.TOP);
        //  设置图例的文字大小
        legend.setTextSize(10);
        //  设置图例的文字颜色
        legend.setTextColor(Color.BLACK);
    }

    /**
     * @Description 设置XY轴位置
     */
    private void setAxis_temp() {
        //  获得X轴实例
        XAxis xl = line_temp.getXAxis();

        //  设置X轴显示位置
        xl.setPosition(XAxis.XAxisPosition.BOTTOM);
        //xl.setDrawAxisLine(false);
        //  设置X轴步长
        xl.setGranularity(1);
        //xl.setAxisMaximum(20f);//坐标轴最大值：如果设置那么轴不会根据传入数据自动设置
        xl.setLabelCount(10, false); // 设置X轴的刻度数量，第二个参数表示是否平均分配
        //xl.setAxisMinimum(0f);//设置坐标轴最小值：如果设置那么轴不会根据传入数据自动设置
        xl.setPosition(XAxis.XAxisPosition.BOTTOM);//设置x轴坐标在底部
        //  设置是否显示X轴的延伸线
        xl.setDrawGridLines(false);

        //  获得左边Y轴实例
        YAxis yl = line_temp.getAxisLeft();
        // 不画网格
        yl.setDrawGridLines(false);
        //  获得右边Y轴的实例
        YAxis yl_right = line_temp.getAxisRight();
        //  设置右边Y轴是否可用
        yl_right.setEnabled(false);
    }

    private void setAxis_lx() {
        //  获得X轴实例
        XAxis xl = line_lx.getXAxis();

        //  设置X轴显示位置
        xl.setPosition(XAxis.XAxisPosition.BOTTOM);
        //xl.setDrawAxisLine(false);
        //  设置X轴步长
        xl.setGranularity(1);
        //xl.setAxisMaximum(20f);//坐标轴最大值：如果设置那么轴不会根据传入数据自动设置
        xl.setLabelCount(10, false); // 设置X轴的刻度数量，第二个参数表示是否平均分配
        //xl.setAxisMinimum(0f);//设置坐标轴最小值：如果设置那么轴不会根据传入数据自动设置
        xl.setPosition(XAxis.XAxisPosition.BOTTOM);//设置x轴坐标在底部
        //  设置是否显示X轴的延伸线
        xl.setDrawGridLines(false);

        //  获得左边Y轴实例
        YAxis yl = line_lx.getAxisLeft();
        // 不画网格
        yl.setDrawGridLines(false);
        //  获得右边Y轴的实例
        YAxis yl_right = line_lx.getAxisRight();
        //  设置右边Y轴是否可用
        yl_right.setEnabled(false);
    }

    /**
     * @Description 添加数据源
     */
    private void setLineData_temp() {

        ArrayList<Entry> yVals1 = new ArrayList<Entry>();

        //1.调用 相关方法  查询数据
        StorageSystemDao adao=new StorageSystemDao(this);
        this.adata_th = adao.getSystemData();
        if (adata_th.size() == 0) {
            yVals1.add(new Entry(0, 0));
        } else if (adata_th.size()>10) {
            for (int i = (adata_th.size()-10); i < this.adata_th.size(); i++) {//
                //从仓库中 读取 第i条 记录
                StorageInfo tem = this.adata_th.get(i);
                //构建列表 每行显示内容
                int id = tem.getId();
                float Temperature = tem.getTemperature();

                yVals1.add(new Entry(id, Temperature));
            }
        } else {
            for (int i = 0; i < this.adata_th.size(); i++) {//
                //从仓库中 读取 第i条 记录
                StorageInfo tem = this.adata_th.get(i);
                //构建列表 每行显示内容
                int id = tem.getId();
                float Temperature = tem.getTemperature();
                yVals1.add(new Entry(id, Temperature));
            }
        }



        LineDataSet set1 = new LineDataSet(yVals1, "温度");
        set1.setColor(ColorTemplate.COLORFUL_COLORS[3]);//设置图标无背景色
        set1.setMode(LineDataSet.Mode.CUBIC_BEZIER);//线模式为圆滑曲线（默认折线)
        set1.setDrawValues(false);



        ArrayList<ILineDataSet> dataSets = new ArrayList<ILineDataSet>();
        dataSets.add(set1);

        //创建一个数据集的数据对象
        LineData data = new LineData(dataSets);

        line_temp.setData(data);
        line_temp.invalidate();
    }

    private void setLineData_lx(){

        ArrayList<Entry> yVals2 = new ArrayList<Entry>();
        StorageSystemDao adao1=new StorageSystemDao(this);
        this.adata_lx = adao1.getSystemData();
        if (adata_lx.size() == 0) {
            yVals2.add(new Entry(0, 0));
        } else if (adata_lx.size()>10) {
            for (int i = (adata_lx.size()-10); i < this.adata_lx.size(); i++) {//
                //从仓库中 读取 第i条 记录
                StorageInfo tem = this.adata_lx.get(i);
                //构建列表 每行显示内容
                int id = tem.getId();
                float light = tem.getLight();
                yVals2.add(new Entry(id, light));
            }
        } else {
            for (int i = 0; i < this.adata_lx.size(); i++) {//
                //从仓库中 读取 第i条 记录
                StorageInfo tem = this.adata_lx.get(i);
                //构建列表 每行显示内容
                int id = tem.getId();
                float light = tem.getLight();
                yVals2.add(new Entry(id, light));
            }
        }

        LineDataSet set2 = new LineDataSet(yVals2, "光照");
        set2.setColor(ColorTemplate.COLORFUL_COLORS[1]);
        set2.setMode(LineDataSet.Mode.CUBIC_BEZIER);//线模式为圆滑曲线（默认折线)
        set2.setDrawValues(false);

        ArrayList<ILineDataSet> dataSets = new ArrayList<ILineDataSet>();
        dataSets.add(set2);
        //创建一个数据集的数据对象
        LineData data = new LineData(dataSets);

        line_lx.setData(data);
        line_lx.invalidate();

    }

    /**
     * @Description 添加数据源
     */
    private void setDataTemp_all() {

        ArrayList<Entry> yVals1 = new ArrayList<Entry>();

        //1.调用 相关方法  查询数据
        StorageSystemDao adao=new StorageSystemDao(this);
        this.adata_th = adao.getSystemData();
        if (adata_th.size() == 0) {
            yVals1.add(new Entry(0, 0));
        } else {
            for (int i = 0; i < this.adata_th.size(); i++) {//
                //从仓库中 读取 第i条 记录
                StorageInfo tem = this.adata_th.get(i);
                //构建列表 每行显示内容
                int id = tem.getId();
                float Temperature = tem.getTemperature();
                yVals1.add(new Entry(id, Temperature));
            }
        }

        LineDataSet set1 = new LineDataSet(yVals1, "温度");
        set1.setColor(ColorTemplate.COLORFUL_COLORS[3]);//设置图标无背景色
        set1.setMode(LineDataSet.Mode.CUBIC_BEZIER);//线模式为圆滑曲线（默认折线
        set1.setDrawValues(false);

        ArrayList<ILineDataSet> dataSets = new ArrayList<ILineDataSet>();
        dataSets.add(set1);

        //创建一个数据集的数据对象
        LineData data = new LineData(dataSets);

        line_temp.setData(data);
        line_temp.invalidate();
    }

    private void setDataLx_all() {

        ArrayList<Entry> yVals2 = new ArrayList<Entry>();

        StorageSystemDao adao1=new StorageSystemDao(this);
        this.adata_lx = adao1.getSystemData();
        if (adata_lx.size() == 0) {
            yVals2.add(new Entry(0, 0));
        } else {
            for (int i = 0; i < this.adata_lx.size(); i++) {//
                //从仓库中 读取 第i条 记录
                StorageInfo tem = this.adata_lx.get(i);
                //构建列表 每行显示内容
                int id = tem.getId();
                float light = tem.getLight();
                yVals2.add(new Entry(id, light));
            }
        }

        LineDataSet set2 = new LineDataSet(yVals2, "光照");
        set2.setColor(ColorTemplate.COLORFUL_COLORS[1]);
        set2.setMode(LineDataSet.Mode.CUBIC_BEZIER);//线模式为圆滑曲线（默认折线
        set2.setDrawValues(false);

        ArrayList<ILineDataSet> dataSets = new ArrayList<ILineDataSet>();
        dataSets.add(set2);

        //创建一个数据集的数据对象
        LineData data = new LineData(dataSets);

        line_lx.setData(data);
        line_lx.invalidate();
    }

}