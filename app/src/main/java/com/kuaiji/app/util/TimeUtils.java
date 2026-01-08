package com.kuaiji.app.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * 时间格式化工具
 */
public class TimeUtils {

    private static final SimpleDateFormat TIME_FORMAT = new SimpleDateFormat("HH:mm", Locale.CHINA);
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("MM-dd HH:mm", Locale.CHINA);
    private static final SimpleDateFormat FULL_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA);

    /**
     * 格式化时间戳为友好的显示格式
     */
    public static String formatTime(long timestamp) {
        Date date = new Date(timestamp);
        Calendar now = Calendar.getInstance();
        Calendar target = Calendar.getInstance();
        target.setTimeInMillis(timestamp);

        // 同一天
        if (isSameDay(now, target)) {
            return "今天 " + TIME_FORMAT.format(date);
        }

        // 昨天
        now.add(Calendar.DAY_OF_YEAR, -1);
        if (isSameDay(now, target)) {
            return "昨天 " + TIME_FORMAT.format(date);
        }

        // 同一年
        now = Calendar.getInstance();
        if (now.get(Calendar.YEAR) == target.get(Calendar.YEAR)) {
            return DATE_FORMAT.format(date);
        }

        // 不同年
        return FULL_FORMAT.format(date);
    }

    /**
     * 格式化时长（毫秒转为可读格式）
     */
    public static String formatDuration(long durationMs) {
        long hours = TimeUnit.MILLISECONDS.toHours(durationMs);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(durationMs) % 60;
        long seconds = TimeUnit.MILLISECONDS.toSeconds(durationMs) % 60;

        if (hours > 0) {
            return String.format(Locale.CHINA, "%d:%02d:%02d", hours, minutes, seconds);
        } else {
            return String.format(Locale.CHINA, "%d:%02d", minutes, seconds);
        }
    }

    private static boolean isSameDay(Calendar cal1, Calendar cal2) {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR)
                && cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }
}
