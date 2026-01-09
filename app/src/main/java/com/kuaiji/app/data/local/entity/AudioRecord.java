package com.kuaiji.app.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * 录音记录实体类
 */
@Entity(tableName = "audio_records")
public class AudioRecord {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private String title;           // 标题: 录音_YYYYMMDD_HHmmss
    private String filePath;        // MP3文件路径
    private long duration;          // 时长(毫秒)
    private long fileSize;          // 文件大小(字节)
    private String status;          // RECORDING/ENCODING/COMPLETED/FAILED
    private long createdAt;         // 创建时间
    private long updatedAt;         // 更新时间

    // V3.0 新增字段 - 录音总结
    private String transcript;      // 转录文字（原文）
    private String summary;         // AI 总结
    private String summaryStatus;   // TRANSCRIBING/SUMMARIZING/SUMMARY_COMPLETED/SUMMARY_FAILED
    private String errorMessage;    // 错误信息

    public AudioRecord() {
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

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public long getDuration() {
        return duration;
    }

    public void setDuration(long duration) {
        this.duration = duration;
    }

    public long getFileSize() {
        return fileSize;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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
     * 格式化时长显示
     * @return 格式化的时长字符串，如 "5分32秒"
     */
    public String getFormattedDuration() {
        long seconds = duration / 1000;
        long minutes = seconds / 60;
        seconds = seconds % 60;
        if (minutes > 0) {
            return minutes + "分" + seconds + "秒";
        } else {
            return seconds + "秒";
        }
    }

    /**
     * 格式化文件大小显示
     * @return 格式化的文件大小字符串，如 "1.2MB"
     */
    public String getFormattedFileSize() {
        if (fileSize < 1024) {
            return fileSize + "B";
        } else if (fileSize < 1024 * 1024) {
            return String.format("%.1fKB", fileSize / 1024.0);
        } else {
            return String.format("%.1fMB", fileSize / (1024.0 * 1024.0));
        }
    }

    /**
     * 是否录音完成
     */
    public boolean isCompleted() {
        return "COMPLETED".equals(status);
    }

    /**
     * 是否录音失败
     */
    public boolean isFailed() {
        return "FAILED".equals(status);
    }

    /**
     * 是否正在处理中（录音中或编码中）
     */
    public boolean isProcessing() {
        return "RECORDING".equals(status) || "ENCODING".equals(status);
    }

    // ========== V3.0 新增方法 - 录音总结相关 ==========

    public String getTranscript() {
        return transcript;
    }

    public void setTranscript(String transcript) {
        this.transcript = transcript;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getSummaryStatus() {
        return summaryStatus;
    }

    public void setSummaryStatus(String summaryStatus) {
        this.summaryStatus = summaryStatus;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    /**
     * 是否有总结
     */
    public boolean hasSummary() {
        return summary != null && !summary.isEmpty();
    }

    /**
     * 是否正在转录
     */
    public boolean isTranscribing() {
        return "TRANSCRIBING".equals(summaryStatus);
    }

    /**
     * 是否正在生成总结
     */
    public boolean isSummarizing() {
        return "SUMMARIZING".equals(summaryStatus);
    }

    /**
     * 总结是否完成
     */
    public boolean isSummaryCompleted() {
        return "SUMMARY_COMPLETED".equals(summaryStatus);
    }

    /**
     * 总结是否失败
     */
    public boolean isSummaryFailed() {
        return "SUMMARY_FAILED".equals(summaryStatus);
    }

    /**
     * 是否正在处理总结（转录中或总结中）
     */
    public boolean isSummaryProcessing() {
        return isTranscribing() || isSummarizing();
    }

    /**
     * 获取转录预览（前100字）
     */
    public String getTranscriptPreview() {
        if (transcript == null || transcript.isEmpty()) {
            return "";
        }
        if (transcript.length() <= 100) {
            return transcript;
        }
        return transcript.substring(0, 100) + "...";
    }

    /**
     * 获取总结预览（前100字）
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
}
