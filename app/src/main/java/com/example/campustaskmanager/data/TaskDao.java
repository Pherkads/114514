package com.example.campustaskmanager.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;

import com.example.campustaskmanager.data.TaskContract.TaskEntry;
import com.example.campustaskmanager.model.Task;

import java.util.ArrayList;
import java.util.List;

public class TaskDao {
    private final TaskDbHelper helper;

    public TaskDao(Context context) {
        helper = new TaskDbHelper(context);
    }

    // 插入任务记录，返回数据库自动生成的主键 id。
    public long insert(Task task) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues values = toValues(task);
        return db.insert(TaskEntry.TABLE_NAME, null, values);
    }

    // 更新任务记录，用于编辑任务信息。
    public int update(Task task) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.update(TaskEntry.TABLE_NAME, toValues(task), TaskEntry._ID + "=?",
                new String[]{String.valueOf(task.getId())});
    }

    public int updateStatus(long id, int status) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(TaskEntry.COL_STATUS, status);
        return db.update(TaskEntry.TABLE_NAME, values, TaskEntry._ID + "=?", new String[]{String.valueOf(id)});
    }

    public int delete(long id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.delete(TaskEntry.TABLE_NAME, TaskEntry._ID + "=?", new String[]{String.valueOf(id)});
    }

    public int countAll() {
        return countBySelection(null, null);
    }

    public int countByStatus(int status) {
        return countBySelection(TaskEntry.COL_STATUS + "=?", new String[]{String.valueOf(status)});
    }

    // 根据状态筛选和关键字组合查询条件，避免直接拼接用户输入。
    public List<Task> query(String filter, String keyword) {
        SQLiteDatabase db = helper.getReadableDatabase();
        ArrayList<String> selectionList = new ArrayList<>();
        ArrayList<String> argList = new ArrayList<>();

        if ("未完成".equals(filter)) {
            selectionList.add(TaskEntry.COL_STATUS + "=?");
            argList.add("0");
        } else if ("已完成".equals(filter)) {
            selectionList.add(TaskEntry.COL_STATUS + "=?");
            argList.add("1");
        }

        if (!TextUtils.isEmpty(keyword)) {
            String like = "%" + keyword.trim() + "%";
            selectionList.add("(" + TaskEntry.COL_TITLE + " LIKE ? OR "
                    + TaskEntry.COL_COURSE + " LIKE ? OR "
                    + TaskEntry.COL_NOTE + " LIKE ?) ");
            argList.add(like);
            argList.add(like);
            argList.add(like);
        }

        String selection = null;
        if (!selectionList.isEmpty()) {
            StringBuilder builder = new StringBuilder();
            for (int i = 0; i < selectionList.size(); i++) {
                if (i > 0) builder.append(" AND ");
                builder.append(selectionList.get(i));
            }
            selection = builder.toString();
        }

        Cursor cursor = db.query(TaskEntry.TABLE_NAME, null, selection,
                argList.toArray(new String[0]), null, null,
                TaskEntry.COL_STATUS + " ASC, " + TaskEntry.COL_DEADLINE + " ASC, " + TaskEntry._ID + " DESC");
        List<Task> result = new ArrayList<>();
        try {
            while (cursor.moveToNext()) {
                result.add(fromCursor(cursor));
            }
        } finally {
            cursor.close();
        }
        return result;
    }

    private int countBySelection(String selection, String[] args) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TaskEntry.TABLE_NAME
                + (selection == null ? "" : " WHERE " + selection), args);
        try {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        } finally {
            cursor.close();
        }
    }

    // 将实体对象转换为 ContentValues，统一数据库字段映射。
    private ContentValues toValues(Task task) {
        ContentValues values = new ContentValues();
        values.put(TaskEntry.COL_TITLE, task.getTitle());
        values.put(TaskEntry.COL_COURSE, task.getCourse());
        values.put(TaskEntry.COL_DEADLINE, task.getDeadline());
        values.put(TaskEntry.COL_PRIORITY, task.getPriority());
        values.put(TaskEntry.COL_STATUS, task.getStatus());
        values.put(TaskEntry.COL_NOTE, task.getNote());
        values.put(TaskEntry.COL_CREATED_AT, task.getCreatedAt() == 0 ? System.currentTimeMillis() : task.getCreatedAt());
        return values;
    }

    private Task fromCursor(Cursor cursor) {
        Task task = new Task();
        task.setId(cursor.getLong(cursor.getColumnIndexOrThrow(TaskEntry._ID)));
        task.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(TaskEntry.COL_TITLE)));
        task.setCourse(cursor.getString(cursor.getColumnIndexOrThrow(TaskEntry.COL_COURSE)));
        task.setDeadline(cursor.getString(cursor.getColumnIndexOrThrow(TaskEntry.COL_DEADLINE)));
        task.setPriority(cursor.getString(cursor.getColumnIndexOrThrow(TaskEntry.COL_PRIORITY)));
        task.setStatus(cursor.getInt(cursor.getColumnIndexOrThrow(TaskEntry.COL_STATUS)));
        task.setNote(cursor.getString(cursor.getColumnIndexOrThrow(TaskEntry.COL_NOTE)));
        task.setCreatedAt(cursor.getLong(cursor.getColumnIndexOrThrow(TaskEntry.COL_CREATED_AT)));
        return task;
    }
}
