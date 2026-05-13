package com.ghs.fueltopup.adapters;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.ghs.fueltopup.R;
import com.ghs.fueltopup.circletext.ColorGenerator;
import com.ghs.fueltopup.circletext.TextDrawable;
import com.ghs.fueltopup.model.PendingTransaction;

import java.util.List;

public class PendingTransactionAdapter extends BaseAdapter {

    Context context;
    List<PendingTransaction> rowItems;
    private ColorGenerator mColorGenerator = ColorGenerator.MATERIAL;
    private TextDrawable.IBuilder mDrawableBuilder;

    public PendingTransactionAdapter(Context context, List<PendingTransaction> items) {
        this.context = context;
        this.rowItems = items;
        mDrawableBuilder = TextDrawable.builder()
                .round();
    }

    private class ViewHolder {
        private TextView tv_tid,tv_ttime,tv_vno;

        private ViewHolder(View view) {

            tv_tid = (TextView) view.findViewById(R.id.tv_tid);
            tv_ttime = (TextView) view.findViewById(R.id.tv_ttime);
            tv_vno = (TextView)  view.findViewById(R.id.tv_vno);

        }
    }

    public View getView(int position, View convertView, ViewGroup parent) {
        final ViewHolder holder;
        if (convertView == null) {
            convertView = View.inflate(context, R.layout.pending_item, null);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        PendingTransaction rowItem = (PendingTransaction) getItem(position);

        int val = position + 1;
        TextDrawable drawable = mDrawableBuilder.build("" + val, mColorGenerator.getColor(position));
      //  holder.imageView.setImageDrawable(drawable);
        holder.tv_tid.setText("Transaction ID : " + rowItem.getTransactionId());
        holder.tv_ttime.setText("Transaction Date :  " + rowItem.getSwipeddate());
        holder.tv_vno.setText("Vehicle Number:" + rowItem.getVehicleId());



        return convertView;
    }


    @Override
    public int getCount() {
        return rowItems.size();
    }

    @Override
    public Object getItem(int position) {
        return rowItems.get(position);
    }

    @Override
    public long getItemId(int position) {
        return rowItems.indexOf(getItem(position));
    }


}
