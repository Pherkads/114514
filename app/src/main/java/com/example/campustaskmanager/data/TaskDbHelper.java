package com.example.campustaskmanager.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.campustaskmanager.data.TaskContract.TaskEntry;

public class TaskDbHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "campus_task_manager.db";
    private static final int DB_VERSION = 1;

    public TaskDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    // 首次安装应用时创建本地 SQLite 数据表。
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TaskEntry.TABLE_NAME + " ("
                + TaskEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + TaskEntry.COL_TITLE + " TEXT NOT NULL, "
                + TaskEntry.COL_COURSE + " TEXT, "
                + TaskEntry.COL_DEADLINE + " TEXT, "
                + TaskEntry.COL_PRIORITY + " TEXT, "
                + TaskEntry.COL_STATUS + " INTEGER DEFAULT 0, "
                + TaskEntry.COL_NOTE + " TEXT, "
                + TaskEntry.COL_CREATED_AT + " INTEGER"
                + ");";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TaskEntry.TABLE_NAME);
        onCreate(db);
    }
}
