package com.example.campustaskmanager.data;

import android.provider.BaseColumns;

public final class TaskContract {
    private TaskContract() { }

    public static final class TaskEntry implements BaseColumns {
        public static final String TABLE_NAME = "tasks";
        public static final String COL_TITLE = "title";
        public static final String COL_COURSE = "course";
        public static final String COL_DEADLINE = "deadline";
        public static final String COL_PRIORITY = "priority";
        public static final String COL_STATUS = "status";
        public static final String COL_NOTE = "note";
        public static final String COL_CREATED_AT = "created_at";
    }
}
