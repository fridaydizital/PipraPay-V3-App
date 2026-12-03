package com.qube.piprapay_tool.Fragment;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.qube.piprapay_tool.Adapter.SmsLogAdapter;
import com.qube.piprapay_tool.Database.SmsLogDatabase;
import com.qube.piprapay_tool.Model.SmsLogEntry;
import com.qube.piprapay_tool.R;

import java.util.ArrayList;
import java.util.List;

public class SmsLogsFragment extends Fragment {

    private SwipeRefreshLayout swipeRefreshLogs;
    private RecyclerView rvSmsLogs;
    private LinearLayout llEmptyLogs;
    private EditText etSearchLogs;
    private TextView btnClearLogs;

    private boolean serverTab = false;
    private int requestGeneration = 0;
    private TextView monitorError;
    private com.qube.piprapay_tool.Utils.PrefManager pref;
    private boolean syncing = false;
    private SmsLogAdapter adapter;
    private List<SmsLogEntry> allLogs = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_sms_logs, container, false);

        initViews(view);
        loadLogs();

        return view;
    }

    private void initViews(View view) {
        swipeRefreshLogs = view.findViewById(R.id.swipeRefreshLogs);
        rvSmsLogs = view.findViewById(R.id.rvSmsLogs);
        llEmptyLogs = view.findViewById(R.id.llEmptyLogs);
        etSearchLogs = view.findViewById(R.id.etSearchLogs);
        btnClearLogs = view.findViewById(R.id.btnClearLogs);

        pref = com.qube.piprapay_tool.Utils.PrefManager.getInstance(requireContext());
        monitorError = view.findViewById(R.id.tvMonitorError);
        ((android.widget.RadioGroup)view.findViewById(R.id.monitorTabs)).setOnCheckedChangeListener((group, id) -> {
            serverTab = id == R.id.tabServer;
            btnClearLogs.setVisibility(serverTab ? View.GONE : View.VISIBLE);
            loadLogs();
        });
        view.findViewById(R.id.btnMonitorSync).setOnClickListener(v -> syncQueue());
        view.findViewById(R.id.btnMonitorScan).setOnClickListener(v -> startActivity(new android.content.Intent(requireContext(), com.qube.piprapay_tool.Activity.InboxSyncActivity.class)));
        adapter = new SmsLogAdapter(requireContext());
        rvSmsLogs.setLayoutManager(new LinearLayoutManager(getContext()));
        rvSmsLogs.setAdapter(adapter);

        swipeRefreshLogs.setColorSchemeResources(R.color.main_color);
        swipeRefreshLogs.setOnRefreshListener(this::loadLogs);

        btnClearLogs.setOnClickListener(v -> confirmClearLogs());

        etSearchLogs.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterLogs(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    public void loadLogs() {
        if (!isAdded()) return;

        swipeRefreshLogs.setRefreshing(true);
        allLogs = SmsLogDatabase.getInstance(requireContext()).getAllLogs();
        adapter.setData(allLogs);
        swipeRefreshLogs.setRefreshing(false);

        llEmptyLogs.setVisibility(allLogs.isEmpty() ? View.VISIBLE : View.GONE);
        rvSmsLogs.setVisibility(allLogs.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void filterLogs(String query) {
        if (query == null || query.trim().isEmpty()) {
            adapter.setData(allLogs);
            return;
        }

        String lower = query.trim().toLowerCase();
        List<SmsLogEntry> filtered = new ArrayList<>();
        for (SmsLogEntry entry : allLogs) {
            if (entry.getSender().toLowerCase().contains(lower) ||
                entry.getMessage().toLowerCase().contains(lower) ||
                entry.getStatus().toLowerCase().contains(lower) || entry.getAmount().toLowerCase().contains(lower) || entry.getTransactionId().toLowerCase().contains(lower)) {
                filtered.add(entry);
            }
        }
        adapter.setData(filtered);
    }

    private void loadServer(int generation) {
        allLogs = new ArrayList<>(); adapter.setData(allLogs);
        swipeRefreshLogs.setRefreshing(true);
        ((TextView)getView().findViewById(R.id.tvMonitorUsed)).setText("—\nUsed on server");
        com.qube.piprapay_tool.Api.PipraPayApi.getInstance(requireContext()).getAccountInfo(new com.qube.piprapay_tool.Api.PipraPayApi.ApiCallback<org.json.JSONObject>() {
            public void onSuccess(org.json.JSONObject response) {
                if (!isAdded() || getView() == null || generation != requestGeneration) return;
                if (!response.optBoolean("status", false)) { onError(response.optString("message", "Unable to load server records")); return; }
                for (String group : new String[]{"stored", "used", "error", "review"}) {
                    org.json.JSONArray rows = response.optJSONArray(group);
                    if (rows == null) continue;
                    for (int i=0; i<rows.length(); i++) {
                        org.json.JSONObject row=rows.optJSONObject(i); if(row==null) continue;
                        SmsLogEntry entry=new SmsLogEntry(row.optString("sender"), row.optString("message"), row.optString("simslot"), row.optString("timestamp"), row.optString("record_status", row.optString("status")), row.optString("reason"));
                        entry.setId(row.optLong("id"));
                        entry.setTransactionId(row.optString("transaction_id").replace("--", ""));
                        String currency=row.optString("currency");
                        entry.setAmount(currency.isEmpty() || currency.equals("--") ? "" : currency+" "+row.optString("amount"));
                        allLogs.add(entry);
                    }
                }
                java.util.Collections.sort(allLogs,(a,b)->Long.compare(b.getId(),a.getId()));
                filterLogs(etSearchLogs.getText().toString());
                swipeRefreshLogs.setRefreshing(false);
                llEmptyLogs.setVisibility(allLogs.isEmpty()?View.VISIBLE:View.GONE);
                rvSmsLogs.setVisibility(allLogs.isEmpty()?View.GONE:View.VISIBLE);
                ((TextView)getView().findViewById(R.id.tvMonitorUsed)).setText(response.optInt("used_count")+"\nUsed on server");
            }
            public void onError(String error) {
                if (!isAdded() || getView()==null || generation!=requestGeneration) return;
                swipeRefreshLogs.setRefreshing(false); llEmptyLogs.setVisibility(View.GONE);
                monitorError.setText("Server records unavailable. Check connection and pull to retry.\n"+error);
                monitorError.setVisibility(View.VISIBLE);
            }
        });
    }
    private void syncQueue() {
        if(syncing) return;
        java.util.List<com.qube.piprapay_tool.Model.SmsItem> queue=pref.getOfflineSmsQueue();
        if(queue.isEmpty()){Toast.makeText(requireContext(),"No queued SMS",Toast.LENGTH_SHORT).show();loadLogs();return;}
        syncing=true;
        com.qube.piprapay_tool.Api.PipraPayApi.getInstance(requireContext()).transmitSms(queue,new com.qube.piprapay_tool.Api.PipraPayApi.ApiCallback<org.json.JSONObject>() {
            public void onSuccess(org.json.JSONObject result){syncing=false;if(isAdded() && getView()!=null){Toast.makeText(requireContext(),"Queued SMS acknowledged",Toast.LENGTH_SHORT).show();loadLogs();}}
            public void onError(String error){syncing=false;if(isAdded() && getView()!=null){monitorError.setText(error+" — unacknowledged SMS remain queued.");monitorError.setVisibility(View.VISIBLE);}}
        });
    }
    @Override public void onDestroyView(){requestGeneration++;super.onDestroyView();}

    private void confirmClearLogs() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Clear SMS Logs")
                .setMessage("Are you sure you want to delete all local SMS history? This will not affect the server.")
                .setPositiveButton("Clear", (dialog, which) -> {
                    SmsLogDatabase.getInstance(requireContext()).clearLogs();
                    loadLogs();
                    Toast.makeText(getContext(), "Logs cleared", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadLogs();
    }
}