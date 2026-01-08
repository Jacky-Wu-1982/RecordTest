package com.kuaiji.app.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.card.MaterialCardView;
import com.kuaiji.app.R;
import com.kuaiji.app.repository.SummaryRepository;
import com.kuaiji.app.ui.settings.SettingsActivity;

/**
 * 我的 Fragment
 */
public class ProfileFragment extends Fragment {

    private TextView tvRecordCount;
    private MaterialCardView cardSettings;

    private SummaryRepository repository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        initData();
        loadData();
    }

    private void initViews(View view) {
        tvRecordCount = view.findViewById(R.id.tv_record_count);
        cardSettings = view.findViewById(R.id.card_settings);

        cardSettings.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), SettingsActivity.class);
            startActivity(intent);
        });
    }

    private void initData() {
        repository = new SummaryRepository(requireContext());
    }

    private void loadData() {
        repository.getRecordCount(new SummaryRepository.DataCallback<Integer>() {
            @Override
            public void onSuccess(Integer count) {
                if (isAdded()) {
                    tvRecordCount.setText(String.valueOf(count));
                }
            }

            @Override
            public void onError(String error) {
                if (isAdded()) {
                    tvRecordCount.setText("0");
                }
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
}
