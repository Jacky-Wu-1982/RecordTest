package com.kuaiji.app.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.kuaiji.app.data.local.entity.AudioRecord;
import com.kuaiji.app.data.local.entity.SummaryRecord;

/**
 * 应用数据库
 */
@Database(entities = {SummaryRecord.class, AudioRecord.class}, version = 3, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "kuaiji_database";

    private static volatile AppDatabase instance;

    public abstract SummaryRecordDao summaryRecordDao();

    public abstract AudioRecordDao audioRecordDao();

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    DATABASE_NAME)
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instance;
    }
}
