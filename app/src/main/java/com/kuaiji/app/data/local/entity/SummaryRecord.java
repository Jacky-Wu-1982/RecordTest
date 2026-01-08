package com.kuaiji.app.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * 总结记录实体
 */
@Entity(tableName = "summary_records")
public class SummaryRecord {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private String title;           // 标题（默认：文件名）
    private String sourceType;      // 来源类型：FILE_TXT / FILE_WORD / FILE_PDF
    private String filePath;        // 源文件路径（可选保留）
    private String originalText;    // 原文内容
    private String summary;         // AI 总结结果
    private String status;          // 状态：PARSING / SUMMARIZING / COMPLETED / FAILED
    private String errorMessage;    // 错误信息（失败时记录）
    private long createdAt;         // 创建时间戳
    private long updatedAt;         // 更新时间戳

    public SummaryRecord() {
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }

    // Getters and Setters

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getOriginalText() {
        return originalText;
    }

    public void setOriginalText(String originalText) {
        this.originalText = originalText;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
        this.updatedAt = System.currentTimeMillis();
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * 获取总结预览（截取前100个字符）
     */
    public String getSummaryPreview() {
        if (summary == null || summary.isEmpty()) {
            return "";
        }
        if (summary.length() <= 100) {
            return summary;
        }
        return summary.substring(0, 100) + "...";
    }

    /**
     * 检查是否已完成
     */
    public boolean isCompleted() {
        return "COMPLETED".equals(status);
    }

    /**
     * 检查是否失败
     */
    public boolean isFailed() {
        return "FAILED".equals(status);
    }

    /**
     * 检查是否处理中
     */
    public boolean isProcessing() {
        return "PARSING".equals(status) || "SUMMARIZING".equals(status);
    }
}
