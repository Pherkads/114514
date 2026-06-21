package com.example.campustaskmanager.repository;

import android.content.Context;

import com.example.campustaskmanager.data.TaskDao;
import com.example.campustaskmanager.model.Task;

import java.util.List;

public class TaskRepository {
    private final TaskDao dao;

    public TaskRepository(Context context) {
        this.dao = new TaskDao(context);
    }

    public long addTask(String title, String course, String deadline, String priority, String note) {
        Task task = new Task(title, course, deadline, priority, 0, note);
        return dao.insert(task);
    }

    public int saveTask(Task task) {
        return dao.update(task);
    }

    public int removeTask(long id) {
        return dao.delete(id);
    }

    public int switchStatus(Task task) {
        int newStatus = task.isDone() ? 0 : 1;
        return dao.updateStatus(task.getId(), newStatus);
    }

    public List<Task> loadTasks(String filter, String keyword) {
        return dao.query(filter, keyword);
    }

    public int countAll() { return dao.countAll(); }
    public int countTodo() { return dao.countByStatus(0); }
    public int countDone() { return dao.countByStatus(1); }

    // 首次运行时写入示例任务，便于验证列表和统计功能。
    public void initSampleDataIfEmpty() {
        if (dao.countAll() > 0) return;
        addTask("完成移动终端程序设计报告", "移动终端程序设计", "2026-06-25", "高", "整理功能截图、数据库设计和代码说明");
        addTask("复习计算机网络第 5 章", "计算机网络", "2026-06-23", "中", "重点复习 TCP、UDP 和 IP 报文字段");
        addTask("提交实验记录", "嵌入式系统", "2026-06-24", "低", "检查工程文件和实验现象");
    }
}
