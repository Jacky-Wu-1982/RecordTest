package com.kuaiji.app.ui.recording;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.kuaiji.app.R;

import java.util.ArrayList;
import java.util.List;

/**
 * 波形显示自定义 View
 */
public class WaveformView extends View {

    private static final int MAX_AMPLITUDE = 32767;
    private static final int BAR_COUNT = 50;
    private static final float BAR_WIDTH_RATIO = 0.6f;

    private Paint barPaint;
    private Paint backgroundPaint;
    private List<Float> amplitudes;
    private boolean isAnimating = false;

    public WaveformView(Context context) {
        super(context);
        init();
    }

    public WaveformView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public WaveformView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        barPaint.setColor(ContextCompat.getColor(getContext(), R.color.primary));
        barPaint.setStrokeCap(Paint.Cap.ROUND);

        backgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        backgroundPaint.setColor(ContextCompat.getColor(getContext(), R.color.background));

        amplitudes = new ArrayList<>();
        for (int i = 0; i < BAR_COUNT; i++) {
            amplitudes.add(0.1f);
        }
    }

    /**
     * 更新振幅
     */
    public void addAmplitude(int amplitude) {
        // 归一化振幅 (0 - 1)
        float normalized = Math.min(1.0f, Math.max(0.1f, amplitude / (float) MAX_AMPLITUDE));

        // 添加到列表末尾
        amplitudes.add(normalized);

        // 保持固定数量
        if (amplitudes.size() > BAR_COUNT) {
            amplitudes.remove(0);
        }

        // 重绘
        invalidate();
    }

    /**
     * 清除波形
     */
    public void clear() {
        amplitudes.clear();
        for (int i = 0; i < BAR_COUNT; i++) {
            amplitudes.add(0.1f);
        }
        invalidate();
    }

    /**
     * 设置动画状态
     */
    public void setAnimating(boolean animating) {
        this.isAnimating = animating;
        if (!animating) {
            // 停止动画时，将所有振幅降低
            for (int i = 0; i < amplitudes.size(); i++) {
                amplitudes.set(i, Math.max(0.1f, amplitudes.get(i) * 0.5f));
            }
            invalidate();
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();

        if (width == 0 || height == 0 || amplitudes.isEmpty()) {
            return;
        }

        // 计算每个条的宽度和间距
        float totalBarWidth = (float) width / BAR_COUNT;
        float barWidth = totalBarWidth * BAR_WIDTH_RATIO;
        float spacing = totalBarWidth * (1 - BAR_WIDTH_RATIO);

        barPaint.setStrokeWidth(barWidth);

        float centerY = height / 2.0f;
        float maxBarHeight = height * 0.8f;

        for (int i = 0; i < amplitudes.size(); i++) {
            float amplitude = amplitudes.get(i);
            float barHeight = maxBarHeight * amplitude;

            float x = i * totalBarWidth + spacing / 2 + barWidth / 2;
            float topY = centerY - barHeight / 2;
            float bottomY = centerY + barHeight / 2;

            // 绘制条形
            canvas.drawLine(x, topY, x, bottomY, barPaint);
        }
    }

    /**
     * 设置波形颜色
     */
    public void setBarColor(int color) {
        barPaint.setColor(color);
        invalidate();
    }
}
