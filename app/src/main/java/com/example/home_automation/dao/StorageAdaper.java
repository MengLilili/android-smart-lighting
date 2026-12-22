package com.example.home_automation.dao;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.home_automation.R;
import com.example.home_automation.entity.RecyclerViewInfo_Database;

import java.util.List;

public class StorageAdaper extends RecyclerView.Adapter {
    private List<RecyclerViewInfo_Database> recyclerViewInfoDatabaseList;
    public StorageAdaper(List<RecyclerViewInfo_Database> recyclerViewInfoDatabaseList) {
        this.recyclerViewInfoDatabaseList = recyclerViewInfoDatabaseList;
    }
    /**
     * 相当于ListView方法中创建View和ViewHolder
     * @param parent   The ViewGroup into which the new View will be added after it is bound to
     *                 an adapter position.
     * @param viewType The view type of the new View.
     * @return
     */
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_excel, parent, false);
        return new sheetViewHolder(view);
    }
    /**相当于ListView绑定数据部分的代码
     * 数据和View绑定
     * @param holder   The ViewHolder which should be updated to represent the contents of the
     *                 item at the given position in the data set.
     * @param position The position of the item within the adapter's data set.
     */
    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        sheetViewHolder vh = (sheetViewHolder) holder;

        vh.getTv_sheetRow1().setText(recyclerViewInfoDatabaseList.get(position).getSheetRow1());
        vh.getTv_sheetRow2().setText(recyclerViewInfoDatabaseList.get(position).getSheetRow2());
        vh.getTv_sheetRow3().setText(recyclerViewInfoDatabaseList.get(position).getSheetRow3());
        vh.getTv_sheetRow4().setText(recyclerViewInfoDatabaseList.get(position).getSheetRow4());
        vh.getTv_sheetRow5().setText(recyclerViewInfoDatabaseList.get(position).getSheetRow5());
    }
    /**
     * 得到总条数
     */
    @Override
    public int getItemCount() {
        return recyclerViewInfoDatabaseList.size();
    }
    /**
     * 定义布局
     */
    public class sheetViewHolder extends RecyclerView.ViewHolder{
        public final View mView;
        public final TextView tv_sheetRow1;
        public final TextView tv_sheetRow2;
        public final TextView tv_sheetRow3;
        public final TextView tv_sheetRow4;
        public final TextView tv_sheetRow5;

        public sheetViewHolder(View itemView) {
            super(itemView);
            mView = itemView;

            tv_sheetRow1 = itemView.findViewById(R.id.tv_sheetRow1);
            tv_sheetRow2 = itemView.findViewById(R.id.tv_sheetRow2);
            tv_sheetRow3 = itemView.findViewById(R.id.tv_sheetRow3);
            tv_sheetRow4 = itemView.findViewById(R.id.tv_sheetRow4);
            tv_sheetRow5 = itemView.findViewById(R.id.tv_sheetRow5);
        }

        public TextView getTv_sheetRow1() {
            return tv_sheetRow1;
        }

        public TextView getTv_sheetRow2() {
            return tv_sheetRow2;
        }

        public TextView getTv_sheetRow3() {
            return tv_sheetRow3;
        }

        public TextView getTv_sheetRow4() {
            return tv_sheetRow4;
        }
        public TextView getTv_sheetRow5() {
            return tv_sheetRow5;
        }
    }
}
