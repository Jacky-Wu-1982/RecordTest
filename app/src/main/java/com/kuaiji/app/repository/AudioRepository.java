package com.kuaiji.app.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.kuaiji.app.data.local.AppDatabase;
import com.kuaiji.app.data.local.AudioRecordDao;
import com.kuaiji.app.data.local.entity.AudioRecord;
import com.kuaiji.app.data.remote.OpenAiService;
import com.kuaiji.app.data.remote.TranscriptionService;
import com.kuaiji.app.util.Constants;

import java.io.File;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 录音数据仓库
 */
public class AudioRepository {

    private final AudioRecordDao dao;
    private final ExecutorService executor;
    private final Handler mainHandler;
    private final Context context;

    public AudioRepository(Context context) {
        this.context = context.getApplicationContext();
        this.dao = AppDatabase.getInstance(context).audioRecordDao();
        this.executor = Executors.newFixedThreadPool(2);
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    /**
     * 数据回调接口
     */
    public interface DataCallback<T> {
        void onSuccess(T data);
        void onError(String error);
    }

    /**
     * 获取所有录音记录
     */
    public void getAllRecords(DataCallback<List<AudioRecord>> callback) {
        executor.execute(() -> {
            try {
                List<AudioRecord> records = dao.getAll();
                mainHandler.post(() -> callback.onSuccess(records));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    /**
     * 根据 ID 获取录音记录
     */
    public void getRecordById(long id, DataCallback<AudioRecord> callback) {
        executor.execute(() -> {
            try {
                AudioRecord record = dao.getById(id);
                mainHandler.post(() -> callback.onSuccess(record));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    /**
     * 创建录音记录
     */
    public void createRecord(AudioRecord record, DataCallback<Long> callback) {
        executor.execute(() -> {
            try {
                long id = dao.insert(record);
                mainHandler.post(() -> callback.onSuccess(id));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    /**
     * 更新录音记录
     */
    public void updateRecord(AudioRecord record, DataCallback<Void> callback) {
        executor.execute(() -> {
            try {
                record.setUpdatedAt(System.currentTimeMillis());
                dao.update(record);
                mainHandler.post(() -> callback.onSuccess(null));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    /**
     * 删除录音记录（同时删除文件）
     */
    public void deleteRecord(long id, DataCallback<Void> callback) {
        executor.execute(() -> {
            try {
                // 先获取记录，以便删除文件
                AudioRecord record = dao.getById(id);
                if (record != null && record.getFilePath() != null) {
                    File file = new File(record.getFilePath());
                    if (file.exists()) {
                        file.delete();
                    }
                }
                // 删除数据库记录
                dao.deleteById(id);
                mainHandler.post(() -> callback.onSuccess(null));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    /**
     * 获取录音记录总数
     */
    public void getRecordCount(DataCallback<Integer> callback) {
        executor.execute(() -> {
            try {
                int count = dao.getCount();
                mainHandler.post(() -> callback.onSuccess(count));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    /**
     * 更新录音状态
     */
    public void updateStatus(long id, String status, DataCallback<Void> callback) {
        executor.execute(() -> {
            try {
                dao.updateStatus(id, status, System.currentTimeMillis());
                mainHandler.post(() -> callback.onSuccess(null));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    /**
     * 更新录音完成信息
     */
    public void updateRecordingComplete(long id, long duration, long fileSize, DataCallback<Void> callback) {
        executor.execute(() -> {
            try {
                dao.updateRecordingComplete(id, duration, fileSize, Constants.STATUS_COMPLETED, System.currentTimeMillis());
                mainHandler.post(() -> callback.onSuccess(null));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    /**
     * 获取录音文件存储目录
     */
    public File getRecordingsDir() {
        File dir = new File(context.getFilesDir(), "recordings");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    /**
     * 生成录音文件名
     */
    public String generateFileName() {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.getDefault());
        return "录音_" + sdf.format(new java.util.Date()) + ".wav";
    }

    /**
     * 生成录音文件完整路径
     */
    public String generateFilePath() {
        return new File(getRecordingsDir(), generateFileName()).getAbsolutePath();
    }

    // ========== V3.0 新增方法 - 录音总结相关 ==========

    /**
     * 转录和总结回调接口
     */
    public interface TranscribeSummaryCallback {
        void onTranscribing();
        void onTranscribed(String transcript);
        void onSummarizing();
        void onCompleted(String summary);
        void onError(String error);
    }

    /**
     * 更新总结状态
     */
    public void updateSummaryStatus(long id, String status, DataCallback<Void> callback) {
        executor.execute(() -> {
            try {
                dao.updateSummaryStatus(id, status, System.currentTimeMillis());
                mainHandler.post(() -> callback.onSuccess(null));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    /**
     * 转录并总结录音
     */
    public void transcribeAndSummarize(long recordId, String filePath, TranscribeSummaryCallback callback) {
        executor.execute(() -> {
            try {
                // Step 1: 更新状态为 TRANSCRIBING
                dao.updateSummaryStatus(recordId, Constants.STATUS_TRANSCRIBING, System.currentTimeMillis());
                mainHandler.post(callback::onTranscribing);

                // Step 2: 调用语音转文字 API
                TranscriptionService transcriptionService = new TranscriptionService();
                String transcript = transcriptionService.transcribeSync(filePath);

                // Step 3: 保存转录结果，更新状态为 SUMMARIZING
                dao.updateTranscript(recordId, transcript, Constants.STATUS_SUMMARIZING, System.currentTimeMillis());
                mainHandler.post(() -> {
                    callback.onTranscribed(transcript);
                    callback.onSummarizing();
                });

                // Step 4: 调用总结 API
                OpenAiService openAiService = new OpenAiService();
                String summary = openAiService.summarizeSync(transcript);

                // Step 5: 保存总结结果
                dao.updateSummary(recordId, summary, Constants.STATUS_SUMMARY_COMPLETED, System.currentTimeMillis());
                mainHandler.post(() -> callback.onCompleted(summary));

            } catch (Exception e) {
                // 保存错误信息
                dao.updateSummaryError(recordId, e.getMessage(), Constants.STATUS_SUMMARY_FAILED, System.currentTimeMillis());
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    /**
     * 重新生成总结（已有转录文字）
     */
    public void regenerateSummary(long recordId, String transcript, DataCallback<String> callback) {
        executor.execute(() -> {
            try {
                // 更新状态为 SUMMARIZING
                dao.updateSummaryStatus(recordId, Constants.STATUS_SUMMARIZING, System.currentTimeMillis());

                // 调用总结 API
                OpenAiService openAiService = new OpenAiService();
                String summary = openAiService.summarizeSync(transcript);

                // 保存总结结果
                dao.updateSummary(recordId, summary, Constants.STATUS_SUMMARY_COMPLETED, System.currentTimeMillis());
                mainHandler.post(() -> callback.onSuccess(summary));

            } catch (Exception e) {
                dao.updateSummaryError(recordId, e.getMessage(), Constants.STATUS_SUMMARY_FAILED, System.currentTimeMillis());
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }
}
