package com.kuaiji.app.ui.records;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.kuaiji.app.R;
import com.kuaiji.app.data.local.entity.SummaryRecord;
import com.kuaiji.app.util.Constants;
import com.kuaiji.app.util.TimeUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 记录列表适配器
 */
public class RecordsAdapter extends RecyclerView.Adapter<RecordsAdapter.ViewHolder> {

    private final List<SummaryRecord> records = new ArrayList<>();
    private final Context context;
    private OnItemClickListener listener;

    public RecordsAdapter(Context context) {
        this.context = context;
    }

    public void setData(List<SummaryRecord> data) {
        records.clear();
        if (data != null) {
            records.addAll(data);
        }
        notifyDataSetChanged();
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_record, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SummaryRecord record = records.get(position);
        holder.bind(record);
    }

    @Override
    public int getItemCount() {
        return records.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {

        private final ImageView ivFileType;
        private final TextView tvTitle;
        private final TextView tvTime;
        private final TextView tvStatus;
        private final TextView tvSummaryPreview;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivFileType = itemView.findViewById(R.id.iv_file_type);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvTime = itemView.findViewById(R.id.tv_time);
            tvStatus = itemView.findViewById(R.id.tv_status);
            tvSummaryPreview = itemView.findViewById(R.id.tv_summary_preview);

            itemView.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && listener != null) {
                    listener.onItemClick(records.get(pos));
                }
            });
        }

        void bind(SummaryRecord record) {
            // 标题
            tvTitle.setText(record.getTitle());

            // 时间
            tvTime.setText(TimeUtils.formatTime(record.getCreatedAt()));

            // 文件类型图标
            switch (record.getSourceType()) {
                case Constants.FILE_TYPE_TXT:
                    ivFileType.setImageResource(R.drawable.ic_file_txt);
                    break;
                case Constants.FILE_TYPE_WORD:
                    ivFileType.setImageResource(R.drawable.ic_file_word);
                    break;
                case Constants.FILE_TYPE_PDF:
                    ivFileType.setImageResource(R.drawable.ic_file_pdf);
                    break;
                default:
                    ivFileType.setImageResource(R.drawable.ic_records);
            }

            // 状态
            switch (record.getStatus()) {
                case Constants.STATUS_PARSING:
                    tvStatus.setText(R.string.status_parsing);
                    tvStatus.setTextColor(context.getResources().getColor(R.color.status_processing));
                    break;
                case Constants.STATUS_SUMMARIZING:
                    tvStatus.setText(R.string.status_summarizing);
                    tvStatus.setTextColor(context.getResources().getColor(R.color.status_processing));
                    break;
                case Constants.STATUS_COMPLETED:
                    tvStatus.setText(R.string.status_completed);
                    tvStatus.setTextColor(context.getResources().getColor(R.color.status_success));
                    break;
                case Constants.STATUS_FAILED:
                    tvStatus.setText(R.string.status_failed);
                    tvStatus.setTextColor(context.getResources().getColor(R.color.status_error));
                    break;
            }

            // 总结预览
            String preview = record.getSummaryPreview();
            if (preview != null && !preview.isEmpty()) {
                tvSummaryPreview.setVisibility(View.VISIBLE);
                tvSummaryPreview.setText(preview);
            } else {
                tvSummaryPreview.setVisibility(View.GONE);
            }
        }
    }

    public interface OnItemClickListener {
        void onItemClick(SummaryRecord record);
    }
}
