package com.kuaiji.app.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.kuaiji.app.data.local.AppDatabase;
import com.kuaiji.app.data.local.AudioRecordDao;
import com.kuaiji.app.data.local.entity.AudioRecord;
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
}
