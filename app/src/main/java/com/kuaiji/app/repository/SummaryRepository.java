package com.kuaiji.app.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.kuaiji.app.data.local.AppDatabase;
import com.kuaiji.app.data.local.SummaryRecordDao;
import com.kuaiji.app.data.local.entity.SummaryRecord;
import com.kuaiji.app.data.remote.OpenAiService;
import com.kuaiji.app.util.Constants;
import com.kuaiji.app.util.PreferenceManager;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 总结记录仓库
 * 统一管理数据访问（本地数据库 + 远程API）
 */
public class SummaryRepository {

    private final SummaryRecordDao dao;
    private final PreferenceManager prefManager;
    private final ExecutorService executor;
    private final Handler mainHandler;

    public SummaryRepository(Context context) {
        this.dao = AppDatabase.getInstance(context).summaryRecordDao();
        this.prefManager = new PreferenceManager(context);
        this.executor = Executors.newFixedThreadPool(2);
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    // ======================= 数据库操作 =======================

    /**
     * 获取所有记录
     */
    public void getAllRecords(DataCallback<List<SummaryRecord>> callback) {
        executor.execute(() -> {
            try {
                List<SummaryRecord> records = dao.getAll();
                mainHandler.post(() -> callback.onSuccess(records));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    /**
     * 根据ID获取记录
     */
    public void getRecordById(long id, DataCallback<SummaryRecord> callback) {
        executor.execute(() -> {
            try {
                SummaryRecord record = dao.getById(id);
                mainHandler.post(() -> callback.onSuccess(record));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    /**
     * 创建新记录
     */
    public void createRecord(SummaryRecord record, DataCallback<Long> callback) {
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
     * 更新记录
     */
    public void updateRecord(SummaryRecord record, DataCallback<Void> callback) {
        executor.execute(() -> {
            try {
                dao.update(record);
                mainHandler.post(() -> callback.onSuccess(null));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    /**
     * 删除记录
     */
    public void deleteRecord(long id, DataCallback<Void> callback) {
        executor.execute(() -> {
            try {
                dao.deleteById(id);
                mainHandler.post(() -> callback.onSuccess(null));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    /**
     * 获取记录总数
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

    // ======================= 业务操作 =======================

    /**
     * 更新解析后的原文
     */
    public void updateOriginalText(long id, String originalText, DataCallback<Void> callback) {
        executor.execute(() -> {
            try {
                dao.updateOriginalText(id, originalText, Constants.STATUS_SUMMARIZING, System.currentTimeMillis());
                mainHandler.post(() -> callback.onSuccess(null));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    /**
     * 更新总结结果
     */
    public void updateSummary(long id, String summary, DataCallback<Void> callback) {
        executor.execute(() -> {
            try {
                dao.updateSummary(id, summary, Constants.STATUS_COMPLETED, System.currentTimeMillis());
                mainHandler.post(() -> callback.onSuccess(null));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    /**
     * 更新错误状态
     */
    public void updateError(long id, String errorMessage, DataCallback<Void> callback) {
        executor.execute(() -> {
            try {
                dao.updateError(id, errorMessage, System.currentTimeMillis());
                mainHandler.post(() -> callback.onSuccess(null));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    /**
     * 调用 OpenAI 生成总结
     */
    public void generateSummary(long recordId, String text, DataCallback<String> callback) {
        String apiKey = prefManager.getApiKey();
        if (apiKey == null || apiKey.isEmpty()) {
            callback.onError("请先配置 API Key");
            return;
        }

        executor.execute(() -> {
            try {
                OpenAiService service = new OpenAiService(apiKey);
                String summary = service.summarizeSync(text);

                // 保存到数据库
                dao.updateSummary(recordId, summary, Constants.STATUS_COMPLETED, System.currentTimeMillis());

                mainHandler.post(() -> callback.onSuccess(summary));
            } catch (Exception e) {
                // 更新错误状态
                dao.updateError(recordId, e.getMessage(), System.currentTimeMillis());
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    /**
     * 完整处理流程：解析文件 + 生成总结
     */
    public void processFile(long recordId, String text, ProcessCallback callback) {
        String apiKey = prefManager.getApiKey();
        if (apiKey == null || apiKey.isEmpty()) {
            callback.onError("请先配置 API Key");
            return;
        }

        executor.execute(() -> {
            try {
                // 1. 更新原文
                dao.updateOriginalText(recordId, text, Constants.STATUS_SUMMARIZING, System.currentTimeMillis());
                mainHandler.post(callback::onParsed);

                // 2. 生成总结
                OpenAiService service = new OpenAiService(apiKey);
                String summary = service.summarizeSync(text);

                // 3. 保存总结
                dao.updateSummary(recordId, summary, Constants.STATUS_COMPLETED, System.currentTimeMillis());
                mainHandler.post(() -> callback.onCompleted(summary));

            } catch (Exception e) {
                dao.updateError(recordId, e.getMessage(), System.currentTimeMillis());
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    // ======================= 回调接口 =======================

    public interface DataCallback<T> {
        void onSuccess(T data);
        void onError(String error);
    }

    public interface ProcessCallback {
        void onParsed();           // 解析完成
        void onCompleted(String summary);  // 总结完成
        void onError(String error);
    }
}
