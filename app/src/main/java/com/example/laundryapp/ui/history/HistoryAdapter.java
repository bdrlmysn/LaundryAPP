package com.example.laundryapp.ui.history;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.laundryapp.R;
import com.example.laundryapp.data.model.HistoryOrder;
import com.example.laundryapp.ui.order.OrderDetailActivity;
import com.example.laundryapp.util.LaundryLabel;

import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    private List<HistoryOrder> list;

    public HistoryAdapter(List<HistoryOrder> list) {
        this.list = list;
    }

    // ✅ TAMBAH METHOD BARU untuk update list
    public void updateList(List<HistoryOrder> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        HistoryOrder o = list.get(pos);

        h.tvOrderId.setText(o.orderId);
        h.tvCustomer.setText(o.customer);
        h.tvService.setText(o.service);
        h.tvDetail.setText(o.detail);
        h.tvPrice.setText(o.price);
        h.tvStatus.setText(o.status);
        h.tvTime.setText(o.time);

        // ✅ STATUS COLOR INDICATOR (BARU)
        int statusColor = getStatusColor(o.statusCode);
        h.viewStatusIndicator.setBackgroundColor(statusColor);
        h.tvStatus.setTextColor(statusColor);

        // 🔴🟡 BADGE LOGIC
        if ("PAID".equalsIgnoreCase(o.paymentStatus)) {
            h.viewPaymentBadge.setBackgroundResource(R.drawable.bg_badge_yellow);
        } else {
            h.viewPaymentBadge.setBackgroundResource(R.drawable.bg_badge_red);
        }

        h.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), OrderDetailActivity.class);
            intent.putExtra("order", o);
            v.getContext().startActivity(intent);
        });
    }

    private int getStatusColor(String statusCode) {
        if (statusCode == null) return 0xFF757575; // Default gray

        switch (statusCode) {
            case LaundryLabel.ST_DITERIMA:
                return 0xFF2196F3; // 🔵 Biru - Diterima

            case LaundryLabel.ST_DICUCI:
                return 0xFF9C27B0; // 🟣 Ungu - Dicuci

            case LaundryLabel.ST_DIKERINGKAN:
                return 0xFFFF9800; // 🟠 Orange - Dikeringkan

            case LaundryLabel.ST_DISETRIKA:
                return 0xFFFFC107; // 🟡 Kuning - Disetrika

            case LaundryLabel.ST_SELESAI:
                return 0xFF4CAF50; // 🟢 Hijau - Selesai

            case LaundryLabel.ST_DIAMBIL:
                return 0xFF757575; // ⚫ Abu - Diambil

            default:
                return 0xFF757575; // Default gray
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvCustomer, tvService, tvDetail, tvPrice, tvStatus, tvTime;
        View viewPaymentBadge;
        View viewStatusIndicator; // ✅ TAMBAH INI

        ViewHolder(View v) {
            super(v);
            tvOrderId = v.findViewById(R.id.tvOrderId);
            tvCustomer = v.findViewById(R.id.tvCustomer);
            tvService = v.findViewById(R.id.tvService);
            tvDetail = v.findViewById(R.id.tvDetail);
            tvPrice = v.findViewById(R.id.tvPrice);
            tvStatus = v.findViewById(R.id.tvStatus);
            tvTime = v.findViewById(R.id.tvTime);
            viewPaymentBadge = v.findViewById(R.id.viewPaymentBadge);
            viewStatusIndicator = v.findViewById(R.id.viewStatusIndicator);
        }
    }
}
