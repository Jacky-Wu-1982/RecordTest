package com.kuaiji.app.ui.audio;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.kuaiji.app.R;
import com.kuaiji.app.data.local.entity.AudioRecord;
import com.kuaiji.app.repository.AudioRepository;
import com.kuaiji.app.ui.detail.AudioDetailActivity;
import com.kuaiji.app.util.Constants;

import java.util.List;

/**
 * 录音列表 Fragment
 */
public class AudioListFragment extends Fragment {

    private RecyclerView recyclerView;
    private View emptyView;
    private ProgressBar progressBar;

    private AudioAdapter adapter;
    private AudioRepository repository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_audio_list, container, false);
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

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new AudioAdapter(requireContext());
        recyclerView.setAdapter(adapter);

        adapter.setOnDeleteClickListener(record -> showDeleteConfirmDialog(record));
        adapter.setOnSummarizeClickListener(record -> openAudioDetail(record));
    }

    private void openAudioDetail(AudioRecord record) {
        Intent intent = new Intent(requireContext(), AudioDetailActivity.class);
        intent.putExtra(Constants.EXTRA_AUDIO_ID, record.getId());
        // 如果还没有总结，自动开始总结流程
        if (!record.hasSummary() && !record.isTranscribing() && !record.isSummarizing()) {
            intent.putExtra("start_summarize", true);
        }
        startActivity(intent);
    }

    private void initData() {
        repository = new AudioRepository(requireContext());
    }

    private void loadData() {
        progressBar.setVisibility(View.VISIBLE);

        repository.getAllRecords(new AudioRepository.DataCallback<List<AudioRecord>>() {
            @Override
            public void onSuccess(List<AudioRecord> data) {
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

    private void showData(List<AudioRecord> data) {
        recyclerView.setVisibility(View.VISIBLE);
        emptyView.setVisibility(View.GONE);
        adapter.setData(data);
    }

    private void showDeleteConfirmDialog(AudioRecord record) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.delete_recording_title)
                .setMessage(R.string.delete_recording_message)
                .setPositiveButton(R.string.delete, (dialog, which) -> deleteRecord(record))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void deleteRecord(AudioRecord record) {
        repository.deleteRecord(record.getId(), new AudioRepository.DataCallback<Void>() {
            @Override
            public void onSuccess(Void data) {
                if (isAdded()) {
                    loadData();
                }
            }

            @Override
            public void onError(String error) {
                // 删除失败，可以显示提示
            }
        });
    }

    /**
     * 刷新数据
     */
    public void refreshData() {
        if (isAdded()) {
            loadData();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // 从详情页返回时刷新数据
        loadData();
    }

    @Override
    public void onPause() {
        super.onPause();
        // 暂停时停止播放
        if (adapter != null) {
            adapter.stopPlayback();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (adapter != null) {
            adapter.release();
        }
    }
}
