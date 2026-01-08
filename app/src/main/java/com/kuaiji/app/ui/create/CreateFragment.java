package com.kuaiji.app.ui.create;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.kuaiji.app.R;
import com.kuaiji.app.data.local.entity.SummaryRecord;
import com.kuaiji.app.parser.FileParserFactory;
import com.kuaiji.app.repository.SummaryRepository;
import com.kuaiji.app.ui.detail.DetailActivity;
import com.kuaiji.app.ui.main.MainActivity;
import com.kuaiji.app.ui.recording.RecordingActivity;
import com.kuaiji.app.util.Constants;
import com.kuaiji.app.util.FileUtils;
import com.kuaiji.app.util.PreferenceManager;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 新建/导入 Fragment
 */
public class CreateFragment extends Fragment {

    private LinearLayout btnImport;
    private LinearLayout btnRecord;
    private LinearLayout loadingView;
    private TextView tvLoadingStatus;

    private SummaryRepository repository;
    private PreferenceManager prefManager;
    private ExecutorService executor;

    private ActivityResultLauncher<Intent> filePickerLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 注册文件选择器
        filePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getData();
                        if (uri != null) {
                            processFile(uri);
                        }
                    }
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_create, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        initData();
    }

    private void initViews(View view) {
        btnImport = view.findViewById(R.id.btn_import);
        btnRecord = view.findViewById(R.id.btn_record);
        loadingView = view.findViewById(R.id.loading_view);
        tvLoadingStatus = view.findViewById(R.id.tv_loading_status);

        btnImport.setOnClickListener(v -> openFilePicker());
        btnRecord.setOnClickListener(v -> openRecording());
    }

    private void initData() {
        repository = new SummaryRepository(requireContext());
        prefManager = new PreferenceManager(requireContext());
        executor = Executors.newSingleThreadExecutor();
    }

    /**
     * 打开文件选择器
     */
    private void openFilePicker() {
        // 检查 API Key
        if (!prefManager.hasApiKey()) {
            Toast.makeText(requireContext(), R.string.error_no_api_key, Toast.LENGTH_LONG).show();
            return;
        }

        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, FileUtils.getSupportedMimeTypes());

        filePickerLauncher.launch(intent);
    }

    /**
     * 打开录音页面
     */
    private void openRecording() {
        Intent intent = new Intent(requireContext(), RecordingActivity.class);
        startActivity(intent);
    }

    /**
     * 处理选中的文件
     */
    private void processFile(Uri uri) {
        String fileName = FileUtils.getFileName(requireContext(), uri);

        // 检查文件类型
        if (!FileUtils.isSupportedFile(fileName)) {
            Toast.makeText(requireContext(), R.string.error_file_parse, Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(getString(R.string.status_parsing));

        // 创建记录
        SummaryRecord record = new SummaryRecord();
        record.setTitle(fileName);
        record.setSourceType(FileUtils.getFileType(fileName));
        record.setStatus(Constants.STATUS_PARSING);

        repository.createRecord(record, new SummaryRepository.DataCallback<Long>() {
            @Override
            public void onSuccess(Long recordId) {
                // 在后台线程解析文件
                executor.execute(() -> {
                    try {
                        // 解析文件
                        String text = FileParserFactory.parseFromUri(requireContext(), uri, fileName);

                        // 更新状态
                        requireActivity().runOnUiThread(() -> {
                            tvLoadingStatus.setText(R.string.status_summarizing);
                        });

                        // 调用 OpenAI 生成总结
                        repository.processFile(recordId, text, new SummaryRepository.ProcessCallback() {
                            @Override
                            public void onParsed() {
                                // 解析完成，已在 processFile 中更新状态
                            }

                            @Override
                            public void onCompleted(String summary) {
                                hideLoading();
                                // 跳转到详情页
                                navigateToDetail(recordId);
                            }

                            @Override
                            public void onError(String error) {
                                hideLoading();
                                showError(error);
                            }
                        });

                    } catch (Exception e) {
                        // 解析失败
                        repository.updateError(recordId, e.getMessage(), new SummaryRepository.DataCallback<Void>() {
                            @Override
                            public void onSuccess(Void data) {
                                hideLoading();
                                showError(e.getMessage());
                            }

                            @Override
                            public void onError(String error) {
                                hideLoading();
                                showError(error);
                            }
                        });
                    }
                });
            }

            @Override
            public void onError(String error) {
                hideLoading();
                showError(error);
            }
        });
    }

    private void showLoading(String status) {
        btnImport.setVisibility(View.INVISIBLE);
        loadingView.setVisibility(View.VISIBLE);
        tvLoadingStatus.setText(status);
    }

    private void hideLoading() {
        if (isAdded()) {
            requireActivity().runOnUiThread(() -> {
                loadingView.setVisibility(View.GONE);
                btnImport.setVisibility(View.VISIBLE);
            });
        }
    }

    private void showError(String error) {
        if (isAdded()) {
            requireActivity().runOnUiThread(() -> {
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show();
            });
        }
    }

    private void navigateToDetail(long recordId) {
        if (isAdded()) {
            requireActivity().runOnUiThread(() -> {
                // 跳转到详情页
                Intent intent = new Intent(requireContext(), DetailActivity.class);
                intent.putExtra(Constants.EXTRA_RECORD_ID, recordId);
                startActivity(intent);

                // 切换到记录列表
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).switchToRecords();
                }
            });
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (executor != null && !executor.isShutdown()) {
            executor.shutdown();
        }
    }
}
