package com.kuaiji.app.data.local;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.kuaiji.app.data.local.entity.AudioRecord;

import java.util.List;

/**
 * 录音记录 DAO 接口
 */
@Dao
public interface AudioRecordDao {

    /**
     * 插入录音记录
     */
    @Insert
    long insert(AudioRecord record);

    /**
     * 更新录音记录
     */
    @Update
    void update(AudioRecord record);

    /**
     * 删除录音记录
     */
    @Delete
    void delete(AudioRecord record);

    /**
     * 根据 ID 删除录音记录
     */
    @Query("DELETE FROM audio_records WHERE id = :id")
    void deleteById(long id);

    /**
     * 获取所有录音记录（按创建时间倒序）
     */
    @Query("SELECT * FROM audio_records ORDER BY createdAt DESC")
    List<AudioRecord> getAll();

    /**
     * 根据 ID 获取录音记录
     */
    @Query("SELECT * FROM audio_records WHERE id = :id")
    AudioRecord getById(long id);

    /**
     * 获取录音记录总数
     */
    @Query("SELECT COUNT(*) FROM audio_records")
    int getCount();

    /**
     * 获取已完成的录音记录数
     */
    @Query("SELECT COUNT(*) FROM audio_records WHERE status = 'COMPLETED'")
    int getCompletedCount();

    /**
     * 更新录音状态
     */
    @Query("UPDATE audio_records SET status = :status, updatedAt = :updatedAt WHERE id = :id")
    void updateStatus(long id, String status, long updatedAt);

    /**
     * 更新录音完成信息（时长、文件大小、状态）
     */
    @Query("UPDATE audio_records SET duration = :duration, fileSize = :fileSize, status = :status, updatedAt = :updatedAt WHERE id = :id")
    void updateRecordingComplete(long id, long duration, long fileSize, String status, long updatedAt);

    /**
     * 删除所有录音记录
     */
    @Query("DELETE FROM audio_records")
    void deleteAll();

    // ========== V3.0 新增方法 - 录音总结相关 ==========

    /**
     * 更新转录文字
     */
    @Query("UPDATE audio_records SET transcript = :transcript, summaryStatus = :status, updatedAt = :updatedAt WHERE id = :id")
    void updateTranscript(long id, String transcript, String status, long updatedAt);

    /**
     * 更新总结
     */
    @Query("UPDATE audio_records SET summary = :summary, summaryStatus = :status, updatedAt = :updatedAt WHERE id = :id")
    void updateSummary(long id, String summary, String status, long updatedAt);

    /**
     * 更新总结状态
     */
    @Query("UPDATE audio_records SET summaryStatus = :status, updatedAt = :updatedAt WHERE id = :id")
    void updateSummaryStatus(long id, String status, long updatedAt);

    /**
     * 更新总结错误信息
     */
    @Query("UPDATE audio_records SET errorMessage = :errorMessage, summaryStatus = :status, updatedAt = :updatedAt WHERE id = :id")
    void updateSummaryError(long id, String errorMessage, String status, long updatedAt);
}
