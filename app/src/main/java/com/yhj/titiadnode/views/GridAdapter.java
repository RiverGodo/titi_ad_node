package com.yhj.titiadnode.views;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.yhj.titiadnode.R;

import java.util.ArrayList;
import java.util.List;

public class GridAdapter extends BaseAdapter {

    private Context mContext;
    private List<Integer> datas = new ArrayList<>();

    public GridAdapter(Context context) {
        this.mContext = context;
        for (int i = 1; i < 6; i++) {
            datas.add(i);
        }
    }

    public void setDataSource(List<Integer> datas) {
        if (!compareByContainsAll(datas, this.datas)) {
            this.datas = datas;
        }
    }

    //方法一：使用list中的containsAll方法，此方法是判断list2是否是list的子集，即list2包含于list
    private boolean compareByContainsAll(List<Integer> list, List list2) {
        boolean flag = false;
        if (list.size() == list2.size()) {
            if (list.containsAll(list2)) {
                flag = true;
            }
        }
        return flag;
    }

    @Override
    public int getCount() {
        return datas.size();
    }

    @Override
    public Object getItem(int position) {
        return null;
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder viewHolder;
        if (convertView == null) {
            convertView = LayoutInflater.from(mContext).inflate(R.layout.layout_grid_item, parent, false);
            viewHolder = new ViewHolder();
            viewHolder.textView = (TextView) convertView.findViewById(R.id.iv_head);

            convertView.setTag(viewHolder);

        } else {
            viewHolder = (ViewHolder) convertView.getTag();
        }

        viewHolder.textView.setText(datas.get(position) + "");

        return convertView;
    }


    class ViewHolder {
        TextView textView;
    }
}