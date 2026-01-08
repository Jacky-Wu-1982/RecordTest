package com.kuaiji.app.ui.records;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.kuaiji.app.R;
import com.kuaiji.app.data.local.entity.SummaryRecord;
import com.kuaiji.app.repository.SummaryRepository;
import com.kuaiji.app.ui.detail.DetailActivity;
import com.kuaiji.app.util.Constants;

import java.util.List;

/**
 * 文档总结列表 Fragment
 */
public class SummaryListFragment extends Fragment {

    private RecyclerView recyclerView;
    private View emptyView;
    private ProgressBar progressBar;

    private RecordsAdapter adapter;
    private SummaryRepository repository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_summary_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        initData();
        loadData();
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recycler_view);
        emptyView = view.findViewById(R.id.empty_view);
        progressBar = view.findViewById(R.id.progress_bar);

        // 设置 RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new RecordsAdapter(requireContext());
        recyclerView.setAdapter(adapter);

        // 点击事件
        adapter.setOnItemClickListener(record -> {
            Intent intent = new Intent(requireContext(), DetailActivity.class);
            intent.putExtra(Constants.EXTRA_RECORD_ID, record.getId());
            startActivity(intent);
        });
    }

    private void initData() {
        repository = new SummaryRepository(requireContext());
    }

    private void loadData() {
        progressBar.setVisibility(View.VISIBLE);

        repository.getAllRecords(new SummaryRepository.DataCallback<List<SummaryRecord>>() {
            @Override
            public void onSuccess(List<SummaryRecord> data) {
                if (!isAdded()) return;

                progressBar.setVisibility(View.GONE);

                if (data == null || data.isEmpty()) {
                    showEmpty();
                } else {
                    showData(data);
                }
            }

            @Override
            public void onError(String error) {
                if (!isAdded()) return;

                progressBar.setVisibility(View.GONE);
                showEmpty();
            }
        });
    }

    private void showEmpty() {
        recyclerView.setVisibility(View.GONE);
        emptyView.setVisibility(View.VISIBLE);
    }

    private void showData(List<SummaryRecord> data) {
        recyclerView.setVisibility(View.VISIBLE);
        emptyView.setVisibility(View.GONE);
        adapter.setData(data);
    }

    /**
     * 刷新数据
     */
    public void refreshData() {
        if (isAdded()) {
            loadData();
        }
    }
}
