package com.kuaiji.app.data.local;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.kuaiji.app.data.local.entity.SummaryRecord;

import java.util.List;

/**
 * 总结记录数据访问对象
 */
@Dao
public interface SummaryRecordDao {

    /**
     * 插入新记录
     */
    @Insert
    long insert(SummaryRecord record);

    /**
     * 更新记录
     */
    @Update
    void update(SummaryRecord record);

    /**
     * 删除记录
     */
    @Delete
    void delete(SummaryRecord record);

    /**
     * 根据ID删除
     */
    @Query("DELETE FROM summary_records WHERE id = :id")
    void deleteById(long id);

    /**
     * 获取所有记录（按创建时间倒序）
     */
    @Query("SELECT * FROM summary_records ORDER BY createdAt DESC")
    List<SummaryRecord> getAll();

    /**
     * 根据ID获取记录
     */
    @Query("SELECT * FROM summary_records WHERE id = :id")
    SummaryRecord getById(long id);

    /**
     * 获取记录总数
     */
    @Query("SELECT COUNT(*) FROM summary_records")
    int getCount();

    /**
     * 获取已完成的记录数
     */
    @Query("SELECT COUNT(*) FROM summary_records WHERE status = 'COMPLETED'")
    int getCompletedCount();

    /**
     * 更新状态
     */
    @Query("UPDATE summary_records SET status = :status, updatedAt = :updatedAt WHERE id = :id")
    void updateStatus(long id, String status, long updatedAt);

    /**
     * 更新原文
     */
    @Query("UPDATE summary_records SET originalText = :originalText, status = :status, updatedAt = :updatedAt WHERE id = :id")
    void updateOriginalText(long id, String originalText, String status, long updatedAt);

    /**
     * 更新总结
     */
    @Query("UPDATE summary_records SET summary = :summary, status = :status, updatedAt = :updatedAt WHERE id = :id")
    void updateSummary(long id, String summary, String status, long updatedAt);

    /**
     * 更新错误信息
     */
    @Query("UPDATE summary_records SET errorMessage = :errorMessage, status = 'FAILED', updatedAt = :updatedAt WHERE id = :id")
    void updateError(long id, String errorMessage, long updatedAt);

    /**
     * 清空所有记录
     */
    @Query("DELETE FROM summary_records")
    void deleteAll();
}
