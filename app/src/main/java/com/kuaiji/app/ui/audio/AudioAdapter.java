package com.kuaiji.app.ui.audio;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.kuaiji.app.R;
import com.kuaiji.app.audio.AudioPlayer;
import com.kuaiji.app.data.local.entity.AudioRecord;
import com.kuaiji.app.util.TimeUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 录音列表适配器
 */
public class AudioAdapter extends RecyclerView.Adapter<AudioAdapter.ViewHolder> {

    private final List<AudioRecord> records = new ArrayList<>();
    private final Context context;
    private final AudioPlayer audioPlayer;

    private OnDeleteClickListener deleteListener;
    private OnSummarizeClickListener summarizeListener;
    private int currentPlayingPosition = -1;

    public interface OnDeleteClickListener {
        void onDeleteClick(AudioRecord record);
    }

    public interface OnSummarizeClickListener {
        void onSummarizeClick(AudioRecord record);
    }

    public AudioAdapter(Context context) {
        this.context = context;
        this.audioPlayer = new AudioPlayer();
    }

    public void setData(List<AudioRecord> data) {
        records.clear();
        if (data != null) {
            records.addAll(data);
        }
        notifyDataSetChanged();
    }

    public void setOnDeleteClickListener(OnDeleteClickListener listener) {
        this.deleteListener = listener;
    }

    public void setOnSummarizeClickListener(OnSummarizeClickListener listener) {
        this.summarizeListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_audio_record, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AudioRecord record = records.get(position);
        holder.bind(record, position);
    }

    @Override
    public int getItemCount() {
        return records.size();
    }

    /**
     * 停止当前播放
     */
    public void stopPlayback() {
        audioPlayer.release();
        if (currentPlayingPosition >= 0 && currentPlayingPosition < records.size()) {
            notifyItemChanged(currentPlayingPosition);
        }
        currentPlayingPosition = -1;
    }

    /**
     * 释放资源
     */
    public void release() {
        audioPlayer.release();
    }

    class ViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvTitle;
        private final TextView tvInfo;
        private final ImageView btnPlay;
        private final SeekBar seekBar;
        private final TextView tvProgress;
        private final TextView btnSummarize;
        private final View btnDelete;

        private boolean isPlaying = false;
        private int recordPosition = -1;

        ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvTitle = itemView.findViewById(R.id.tv_title);
            tvInfo = itemView.findViewById(R.id.tv_info);
            btnPlay = itemView.findViewById(R.id.btn_play);
            seekBar = itemView.findViewById(R.id.seek_bar);
            tvProgress = itemView.findViewById(R.id.tv_progress);
            btnSummarize = itemView.findViewById(R.id.btn_summarize);
            btnDelete = itemView.findViewById(R.id.btn_delete);

            btnPlay.setOnClickListener(v -> togglePlayback());

            btnSummarize.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && summarizeListener != null) {
                    summarizeListener.onSummarizeClick(records.get(pos));
                }
            });

            seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser && audioPlayer.getCurrentFilePath() != null) {
                        int duration = audioPlayer.getDuration();
                        int position = (int) (duration * progress / 100.0);
                        audioPlayer.seekTo(position);
                    }
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {
                }

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {
                }
            });

            btnDelete.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && deleteListener != null) {
                    // 如果正在播放当前项，先停止
                    if (currentPlayingPosition == pos) {
                        stopPlayback();
                    }
                    deleteListener.onDeleteClick(records.get(pos));
                }
            });
        }

        void bind(AudioRecord record, int position) {
            this.recordPosition = position;

            tvTitle.setText(record.getTitle());

            String info = record.getFormattedDuration() + " · " +
                    record.getFormattedFileSize() + " · " +
                    TimeUtils.formatTime(record.getCreatedAt());
            tvInfo.setText(info);

            // 更新总结按钮状态
            updateSummarizeButton(record);

            // 检查是否是当前播放项
            boolean isCurrentPlaying = currentPlayingPosition == position;
            isPlaying = isCurrentPlaying && audioPlayer.isPlaying();

            updatePlayButtonIcon();

            if (isCurrentPlaying) {
                // 更新进度显示
                updateProgress(audioPlayer.getCurrentPosition(), audioPlayer.getDuration());
            } else {
                // 重置进度
                seekBar.setProgress(0);
                tvProgress.setText(formatTime(0) + "/" + formatTime(record.getDuration()));
            }
        }

        private void updateSummarizeButton(AudioRecord record) {
            if (record.isTranscribing() || record.isSummarizing()) {
                // 处理中
                btnSummarize.setText(R.string.processing);
                btnSummarize.setEnabled(false);
                btnSummarize.setTextColor(context.getResources().getColor(R.color.text_hint));
            } else if (record.hasSummary()) {
                // 已有总结
                btnSummarize.setText(R.string.view_summary);
                btnSummarize.setEnabled(true);
                btnSummarize.setTextColor(context.getResources().getColor(R.color.primary));
            } else {
                // 无总结
                btnSummarize.setText(R.string.summarize);
                btnSummarize.setEnabled(true);
                btnSummarize.setTextColor(context.getResources().getColor(R.color.primary));
            }
        }

        private void togglePlayback() {
            int pos = recordPosition;
            if (pos < 0 || pos >= records.size()) {
                return;
            }

            AudioRecord record = records.get(pos);

            if (currentPlayingPosition == pos && audioPlayer.isPlaying()) {
                // 暂停当前播放
                audioPlayer.pause();
                isPlaying = false;
                updatePlayButtonIcon();
            } else if (currentPlayingPosition == pos && !audioPlayer.isPlaying()) {
                // 继续播放
                audioPlayer.play();
                isPlaying = true;
                updatePlayButtonIcon();
            } else {
                // 播放新的录音
                if (currentPlayingPosition >= 0) {
                    // 停止之前的播放
                    int oldPosition = currentPlayingPosition;
                    audioPlayer.release();
                    notifyItemChanged(oldPosition);
                }

                currentPlayingPosition = pos;

                audioPlayer.setListener(new AudioPlayer.PlaybackListener() {
                    @Override
                    public void onPrepared(int duration) {
                        audioPlayer.play();
                        isPlaying = true;
                        updatePlayButtonIcon();
                    }

                    @Override
                    public void onProgress(int position, int duration) {
                        if (recordPosition == currentPlayingPosition) {
                            updateProgress(position, duration);
                        }
                    }

                    @Override
                    public void onCompletion() {
                        isPlaying = false;
                        updatePlayButtonIcon();
                        seekBar.setProgress(0);
                        tvProgress.setText(formatTime(0) + "/" + formatTime(record.getDuration()));
                    }

                    @Override
                    public void onError(String error) {
                        isPlaying = false;
                        updatePlayButtonIcon();
                    }
                });

                audioPlayer.prepare(record.getFilePath());
            }
        }

        private void updatePlayButtonIcon() {
            btnPlay.setImageResource(isPlaying ? R.drawable.ic_pause : R.drawable.ic_play);
        }

        private void updateProgress(int position, int duration) {
            if (duration > 0) {
                int progress = (int) (position * 100.0 / duration);
                seekBar.setProgress(progress);
            }
            tvProgress.setText(formatTime(position) + "/" + formatTime(duration));
        }

        private String formatTime(long ms) {
            long seconds = ms / 1000;
            long minutes = seconds / 60;
            seconds = seconds % 60;
            return String.format("%d:%02d", minutes, seconds);
        }
    }
}
