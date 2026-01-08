package com.kuaiji.app.ui.records;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.kuaiji.app.R;
import com.kuaiji.app.ui.audio.AudioListFragment;

/**
 * 记录列表 Fragment
 * 包含文档总结和录音记录两个 Tab
 */
public class RecordsFragment extends Fragment {

    private TabLayout tabLayout;
    private ViewPager2 viewPager;

    private SummaryListFragment summaryListFragment;
    private AudioListFragment audioListFragment;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_records, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupViewPager();
    }

    private void initViews(View view) {
        tabLayout = view.findViewById(R.id.tab_layout);
        viewPager = view.findViewById(R.id.view_pager);
    }

    private void setupViewPager() {
        // 创建 Fragment 实例
        summaryListFragment = new SummaryListFragment();
        audioListFragment = new AudioListFragment();

        // 设置 ViewPager 适配器
        viewPager.setAdapter(new RecordsPagerAdapter(this));

        // 关联 TabLayout 和 ViewPager
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0:
                    tab.setText(R.string.tab_documents);
                    break;
                case 1:
                    tab.setText(R.string.tab_recordings);
                    break;
            }
        }).attach();
    }

    /**
     * 刷新数据
     */
    public void refreshData() {
        if (isAdded()) {
            if (summaryListFragment != null) {
                summaryListFragment.refreshData();
            }
            if (audioListFragment != null) {
                audioListFragment.refreshData();
            }
        }
    }

    /**
     * 切换到录音 Tab
     */
    public void switchToRecordings() {
        if (viewPager != null) {
            viewPager.setCurrentItem(1, true);
        }
    }

    /**
     * ViewPager 适配器
     */
    private class RecordsPagerAdapter extends FragmentStateAdapter {

        public RecordsPagerAdapter(@NonNull Fragment fragment) {
            super(fragment);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            switch (position) {
                case 0:
                    return summaryListFragment;
                case 1:
                    return audioListFragment;
                default:
                    return summaryListFragment;
            }
        }

        @Override
        public int getItemCount() {
            return 2;
        }
    }
}
