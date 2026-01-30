package com.example.laundryapp.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.laundryapp.R;
import com.example.laundryapp.data.db.dao.OrderDao;
import com.example.laundryapp.data.db.model.OrderEntity;
import com.example.laundryapp.data.model.HistoryOrder;
import com.example.laundryapp.ui.history.HistoryAdapter;
import com.example.laundryapp.util.FormatUtil;
import com.example.laundryapp.util.LaundryLabel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HistoryFragment extends Fragment {

    private RecyclerView rv;
    private EditText etSearchHistory;
    private HistoryAdapter adapter;
    private List<HistoryOrder> fullList; // (untuk filtering)

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_history, container, false);

        rv = view.findViewById(R.id.rvHistory);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));

        // ✅ BIND SEARCH BAR
        etSearchHistory = view.findViewById(R.id.etSearchHistory);

        // ✅ SETUP SEARCH LISTENER
        etSearchHistory.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                filterOrders(s.toString());
            }
        });

        load();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        if (getContext() == null) return;

        OrderDao dao = new OrderDao(getContext());
        long now = System.currentTimeMillis();

        List<OrderEntity> rows = dao.getHistory(0, now, "ALL");
        List<HistoryOrder> list = new ArrayList<>();
        fullList = new ArrayList<>(); // ✅ SIMPAN KE FULL LIST

        for (OrderEntity o : rows) {
            String service = LaundryLabel.speedLabel(o.speed) + " - " + LaundryLabel.typeLabel(o.type);
            String detail = String.format(Locale.US, "%.1f kg", o.weight);
            String price = FormatUtil.rupiah(o.total);
            String status = LaundryLabel.statusLabel(o.status);
            String time = FormatUtil.dt(o.createdAt);

            HistoryOrder historyOrder = new HistoryOrder(
                    o.orderCode,
                    o.customerName,
                    service,
                    detail,
                    price,
                    status,
                    o.paymentStatus,
                    time,
                    o.note
            );

            // ✅ TAMBAH statusCode field (perlu update HistoryOrder model)
            historyOrder.statusCode = o.status; // RAW status code

            fullList.add(historyOrder);
        }
        // ✅ INITIALIZE ADAPTER dengan full list
        adapter = new HistoryAdapter(fullList);
        rv.setAdapter(adapter);

    }
    private void filterOrders(String query) {
        if (adapter == null || fullList == null) return;

        String searchText = query.toLowerCase().trim();

        if (searchText.isEmpty()) {
            // ✅ Show all orders jika search kosong
            adapter.updateList(fullList);
            return;
        }

        // ✅ Filter by Order ID atau Customer Name
        List<HistoryOrder> filtered = new ArrayList<>();
        for (HistoryOrder order : fullList) {
            boolean matchOrderId = order.orderId.toLowerCase().contains(searchText);
            boolean matchCustomer = order.customer.toLowerCase().contains(searchText);

            if (matchOrderId || matchCustomer) {
                filtered.add(order);
            }
        }

        // ✅ Update adapter dengan filtered list
        adapter.updateList(filtered);
    }
}
